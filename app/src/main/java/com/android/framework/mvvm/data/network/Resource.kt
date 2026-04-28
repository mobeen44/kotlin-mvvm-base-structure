package com.android.framework.mvvm.data.network

sealed class Resource<T> {
    class Success<T>(val payload: T, val message:String) : Resource<T>()
    class Failure<T>(val code: Int, val errorMessage: String) : Resource<T>()
}
