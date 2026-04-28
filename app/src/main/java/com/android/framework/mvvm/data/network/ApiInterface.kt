package com.simply.rest.network

import com.android.framework.mvvm.data.network.ApiWrapper
import com.google.gson.JsonObject

import retrofit2.Call
import retrofit2.http.*

interface ApiInterface {
    @POST("/api/v1/auth/login")
    fun loginUser(
        @Body loginRequest: JsonObject
    ): Call<ApiWrapper<Nothing>>



    companion object {
        const val KEY_AUTH = "Authorization"
        const val KEY_REQUESTED_BY = "requestedBy"
    }
}