package com.android.framework.mvvm.data.network

import retrofit2.Response

/**
 * Copied from Architecture components google sample:
 * https://github.com/googlesamples/android-architecture-components/blob/master/GithubBrowserSample/app/src/main/java/com/android/example/github/api/ApiResponse.kt
 */
@Suppress("unused") // T is used in extending classes
sealed class GenericApiResponse<T> {

    /**
     * separate class for HTTP 204 responses so that we can make ApiSuccessResponse's body non-null.
     */
    class ApiEmptyResponse<T> : GenericApiResponse<T>()
    data class ApiSuccessResponse<T>(val data: T, val message: String) : GenericApiResponse<T>()
    data class ApiErrorResponse<T>(val code: Int, val errorMessage: String) :
        GenericApiResponse<T>()

    companion object {
        private const val TAG: String = "AppDebug"

        fun <T> create(error: Throwable): ApiErrorResponse<T> {
            return ApiErrorResponse(-1, error.message ?: "unknown error")
        }

        fun <T> create(response: Response<ApiWrapper<T>>): GenericApiResponse<T> {
          /*  if (BuildTypeUtil.isDebug()) {
                Log.d(TAG, "GenericApiResponse: response: $response")
                Log.d(TAG, "GenericApiResponse: raw: ${response.raw()}")
                Log.d(TAG, "GenericApiResponse: headers: ${response.headers()}")
                Log.d(TAG, "GenericApiResponse: message: ${response.message()}")
            }*/

            if (response.isSuccessful) {
                val body = response.body()
                return if (body == null || response.code() == 204) {
                    ApiEmptyResponse()
                } else if (response.code() == 200 || response.code() == 201) {
                    if (body.status == 1) {
                        ApiSuccessResponse(body.payload!!, body.message ?: "Unknown error")
                    } else {
                        ApiErrorResponse(body.status, body.message ?: "Unknown error")
                    }
                } else {
                    ApiErrorResponse(response.code(), response.message())
                }
            } else {
                try {
                    val errorCode = response.code()
                    val errorRes = response.errorBody()!!.string()
//                    val errorObj = JsonUtil.parseObject(errorRes)
//                    val errorMessage = errorObj["message"].asString
                    if (response.code() == 401) {
//                        UserData.logout()
//                        CommonUtil.showToast(R.string.message_session_expired)
//                        val intent = Intent(AppController.context, LoginActivity::class.java)
//                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
//                        AppController.context.startActivity(intent)
                    } else {
                        return ApiErrorResponse(errorCode, "errorMessage")
                    }
                } catch (ex: Exception) {
                    return ApiErrorResponse(-1, ex.message ?: "Unknown error")
                }
                return ApiErrorResponse(response.code(), response.message())
            }
        }
    }
}
