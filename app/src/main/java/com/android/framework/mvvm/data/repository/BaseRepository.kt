package com.android.framework.mvvm.data.repository



import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.android.framework.mvvm.data.network.ApiWrapper
import com.android.framework.mvvm.data.network.GenericApiResponse
import com.android.framework.mvvm.data.network.GenericApiResponse.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import com.android.framework.mvvm.data.network.Resource


abstract class BaseRepository {

    protected suspend fun <T> safeApiCall(
        call: () -> Call<ApiWrapper<T>>,
    ): Resource<T> = suspendCoroutine { continuation ->
        call.invoke().enqueue(object : Callback<ApiWrapper<T>> {
            override fun onResponse(
                call: Call<ApiWrapper<T>>,
                response: Response<ApiWrapper<T>>,
            ) {
                when (val apiResponse = GenericApiResponse.create(response)) {
                    is ApiSuccessResponse -> {
                        continuation.resume(Resource.Success(apiResponse.data, apiResponse.message))
                    }
                    is ApiErrorResponse -> {
                        continuation.resume(
                            Resource.Failure(
                                apiResponse.code,
                                apiResponse.errorMessage
                            )
                        )
                    }
                    is ApiEmptyResponse -> {
                        continuation.resume(Resource.Failure(204, "HTTP 204. Returned NOTHING."))
                    }
                }
            }

            override fun onFailure(call: Call<ApiWrapper<T>>, t: Throwable) {
                FirebaseCrashlytics.getInstance()
                    .setCustomKey("APICallback", "Failed: " + call.request().url.toString())
                FirebaseCrashlytics.getInstance().log("API request failed")
                FirebaseCrashlytics.getInstance().recordException(t)
                //Resource.Error(400, "Unable to send Request Please try again later")
                continuation.resume(
                    Resource.Failure(
                        0,
                        GenericApiResponse.create<Throwable>(t).errorMessage
                    )
                )
            }
        })
    }

    fun getUserToken(): String {
        return "";
    }



}