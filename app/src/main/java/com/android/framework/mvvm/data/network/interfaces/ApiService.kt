package com.android.framework.mvvm.data.network.interfaces

import com.android.framework.mvvm.data.database.table.User
import io.reactivex.Observable
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.HeaderMap

interface ApiService {
    @GET("users")
    suspend fun getUsers(): Response<List<User>>

    @GET("users")
    fun getUsersList(): Observable<Response<List<User>>> //Single

    @GET("users")
    fun getUsersList(@HeaderMap headerMap: HashMap<String, String>): Observable<Response<List<User>>>
}