package com.android.framework.mvvm.data.network.utils

import android.app.Dialog
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.os.Build
import android.util.Base64
import com.android.framework.mvvm.BuildConfig
import com.android.framework.mvvm.utils.AppUtil
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import java.io.File
import java.lang.Exception
import java.lang.NullPointerException
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.util.HashMap

/**
 * Created by Saad on 11/26/2021.
 */
object NetworkUtils {
    var BASE_URL = ""
    var BASE_URL_API = ""
    var API_SEC_KEY = ""
    var APP_SEC_KEY = ""
    var dialog: Dialog? = null

    fun isNetworkAvailable(context: Context): Boolean {
        var available = false
        try {
            val connectivity =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            if (connectivity != null) {
                val info = connectivity.allNetworkInfo
                if (info != null) {
                    for (element in info) {
                        if (element.state == NetworkInfo.State.CONNECTED) {
                            available = true
                        }
                    }
                }
            }
            if (available == false) {
                val wiMax = connectivity.getNetworkInfo(ConnectivityManager.TYPE_WIMAX)
                if (wiMax != null && wiMax.isConnected) {
                    available = true
                }
            }
        } catch (exception: NullPointerException) {
            exception.printStackTrace()
        }
        return available
    }

    fun getAppSecret(mContext: Context, getPackageType: String?): String? {
        val info: PackageInfo
        try {
            info = mContext.packageManager.getPackageInfo(
                getPackageType!!,
                PackageManager.GET_SIGNATURES
            )
            for (signature in info.signatures) {
                val md: MessageDigest
                md = MessageDigest.getInstance("SHA")
                md.update(signature.toByteArray())
                val hash_key = String(Base64.encode(md.digest(), 0))
                val output: ByteArray? = Crypto.instance?.encrypt(hash_key)
                return Crypto.instance?.bytesToHex(output)
            }
        } catch (e1: PackageManager.NameNotFoundException) {
        } catch (e: NoSuchAlgorithmException) {
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    fun getDefaultHeaders(accessToken: Boolean): Map<String, String>? {
        val header: MutableMap<String, String> = HashMap()
        header["APP_VERSION_NO"] = BuildConfig.VERSION_NAME.toString() + ""
        header["DEVICE_TYPE"] = "android"
        header["DEVICE_MODEL"] = AppUtil.getDeviceName()!!
        header["OS_VERSION"] = Build.VERSION.SDK_INT.toString() + ""
        header["Accept"] = "application/json"
        header["X-API-KEY"] = API_SEC_KEY
        header["APP-KEY"] = APP_SEC_KEY
        /*if (accessToken) {
            header["Authorization"] = "Bearer " + DataManager.getUserToken()
        }*/
        return header
    }

    fun toRequestBody(value: String): RequestBody {
        return RequestBody.create("text/plain".toMediaTypeOrNull(), value)
    }

    fun toRequestBodyFile(file: File?): RequestBody {
        return RequestBody.create("multipart/form-data".toMediaTypeOrNull(), file!!)
    }

    fun showLoader(text: String?) {
//        if (BaseApplication.getInstance().getActiveActivity() != null) {
//            dialog = new Dialog(BaseApplication.getInstance().getActiveActivity(), android.R.style.Theme_Black_NoTitleBar_Fullscreen);
//            dialog.setContentView(R.layout.layout_loader);
//            TextView mTvLoader = dialog.findViewById(R.id.tv_loader);
//            mTvLoader.setText(text);
//        }
    }

    fun hideLoader() {
        if (dialog != null) {
            dialog!!.dismiss()
        }
    }
}