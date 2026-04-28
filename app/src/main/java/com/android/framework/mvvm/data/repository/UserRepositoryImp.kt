package com.android.framework.mvvm.data.repository

import android.content.Context
import com.android.framework.mvvm.data.database.AppDatabase
import com.android.framework.mvvm.data.network.Resource
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.simply.rest.network.ApiInterface

import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class UserRepositoryImp
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val apiInterfaceNew: ApiInterface,
    private val appDatabase: AppDatabase,
) : BaseRepository() {

    suspend fun login(loginParams: MutableMap<String, Any>): Resource<Nothing> {
        val jsonString = Gson().toJson(loginParams)
//        val loginRequest:LoginRequest = Gson().fromJson(jsonString,LoginRequest::class.java)
        return safeApiCall { apiInterfaceNew.loginUser(JsonObject()) }
    }
}