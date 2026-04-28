package com.android.framework.mvvm

import android.app.Activity
import android.app.Application.ActivityLifecycleCallbacks
import android.os.Bundle
import androidx.multidex.MultiDexApplication
import com.android.framework.mvvm.constent.AppConst
import com.android.framework.mvvm.utils.RSAUtils
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import javax.inject.Provider

@HiltAndroidApp
class MyApplication : MultiDexApplication(){

    private var activeActivity: Activity? = null

    override fun onCreate() {
        super.onCreate()
        setupActivity()
        AppConst.PUBLIC_KEY = "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUF0ZjhsUGVRaHFHWkRBM1dnRE1nMApDNGFtSzRzK2o0Rms5Mm1MTXZyeGNlYnU0L2FMck1rMmFRWFpRalNBQjFuYTQ0b0hzbWtuajBLY2prYzJzNkRmCkMxOTlSeThpTmp2QmYyR3Y0NXJvUnBoZEF5VW1aWFc1aXBUWTRrODRkZUJXd0JDMnB0clhPOUhtTzdBd1MzSUkKOFhhclFMWkVDOVZjQWRzbnNWSUlmSjFHSThXQWZ3MjhCUDZ4TDVLMnRCQ0lSWC9jMjFKSVRDVzkyZEluRll2WAplc2JNbmo3aDZHK3NUanBGRUQzMnBuNnpCMXVZem94azgwNVhUa3VvWVdaMWEwUmlwZE1ibXRoeU1SbEFUdDBVCnFqQzV4ZkdPYmJWNWZURWRwSzRJVEh4TXZFU29XU3orb1BpU1BwM2VEL2pnU3pXOEY1dE1UdUNvdkRYd1VjS0kKQ3dJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0t"
        AppConst.HASHKEY = RSAUtils.getEncryptedHashKeyInHexFormat(this)

    }

    private fun setupActivity() {
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                activeActivity = activity
            }

            override fun onActivityStarted(activity: Activity) {
                activeActivity = activity
            }

            override fun onActivityResumed(activity: Activity) {
                activeActivity = activity
            }

            override fun onActivityPaused(activity: Activity) {
            }

            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
            // public key is in form of base64

        })
    }

    companion object{
        private val instance: MyApplication? = null
        //Getter Setter
        fun getInstance(): MyApplication? {
            return instance
        }
    }


    fun getActiveActivity(): Activity? {
        return activeActivity
    }
}