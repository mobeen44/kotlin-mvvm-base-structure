package com.android.framework.mvvm.data.network

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


class ApiWrapper<T> {
    @SerializedName("status")
    @Expose
    var status = 0

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("payload")
    @Expose
    var payload: T? = null
}