package com.app.locationpicker

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.location.Location
import android.os.IBinder
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest

/**
 * Created by Usama Sarwar on 12/02/2021.
 */

class LocationPickerUtility(
    var context: Context, private var interval: Long = 500, private var fastestInterval: Long = 500,
    private var priority: Int = LocationRequest.PRIORITY_HIGH_ACCURACY
) {

    private val TAG = "location"

    //    private var mTrackingLocation: Boolean = true
    private var mLocationCallback: LocationCallback? = null

    //    val permissionsLiveData: MutableLiveData<Int> = MutableLiveData()
    val locationObject: MutableLiveData<LocationModel> = MutableLiveData()
    var locationValues: LocationModel = LocationModel()
    lateinit var fusedLocationService: FusedLocationService
    var connection: ServiceConnection
    private var mBound: Boolean = false


    /**
     * Sets up the location request.
     *
     * @return The LocationRequest object containing the desired parameters.
     */

    private val locationRequest: LocationRequest
        get() {
            val locationRequest = LocationRequest()
            locationRequest.interval = interval
            locationRequest.fastestInterval = fastestInterval
            locationRequest.priority = priority
            return locationRequest
        }

    init {

//        // Initialize the location callbacks.
//        mLocationCallback = object : LocationCallback() {
//
//            override fun onLocationResult(locationResult: LocationResult?) {
//
//                locationResult?.lastLocation?.let { it }
//                setLocationUpdate(
//                    "old",
//                    locationResult!!.lastLocation.longitude.toString(),
//                    locationResult!!.lastLocation.latitude.toString()
//                )
//
//            }
//        }


        connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as FusedLocationService.LocalBinder
                fusedLocationService = binder.getService()
                fusedLocationService.requestLocationUpdates()
                binder.setListener(object : BoundServiceListener {
                    override fun sendLocationUpdate(locationType: String, location: Location) {
                        locationValues._latitude = location.latitude.toString()
                        locationValues._longitude = location.latitude.toString()
                        locationValues._locationType = locationType
                        locationObject.value = locationValues
                    }
                })
                mBound = true
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                mBound = false
            }
        }

        var permissionHelper = (context as FragmentActivity).supportFragmentManager
            .findFragmentByTag(TAG) as LocationPermissionHelper?
        if (permissionHelper == null) {
            permissionHelper =
                LocationPermissionHelper.newInstance(object :
                    LocationPermissionHelper.PermissionListener {

                    override fun permissionStatus(permissionValue: Boolean) {

                        if (permissionValue) {
                            val serviceIntent = Intent(context, FusedLocationService::class.java)
                            serviceIntent.putExtra("interval", interval)
                            serviceIntent.putExtra("fastest_interval", fastestInterval)
                            serviceIntent.putExtra("priority", priority)
                            context.bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE)
                        }else {
                            if (::fusedLocationService.isInitialized)
                                fusedLocationService.removeLocationUpdates()
                        }

                    }


                    override fun settingStatus(settingValue: Boolean) {
                        if (settingValue) {
                            permissionHelper?.getPermissions()
                        }else {
//                            locationPickerCallBack.locationSettingFailed()
//                            permissionsLiveData.value = 3 // setting error
//                            showAlertLocation(activity)
                        }

                    }

                    override fun stopLocationUpdates() {
                        //StopUpdates
                        if (::fusedLocationService.isInitialized)
                            fusedLocationService.removeLocationUpdates()

                    }

                })
            (context as FragmentActivity).supportFragmentManager.beginTransaction().add(permissionHelper, TAG)
                .commit()

            permissionHelper.setLocationRequest(locationRequest)
        }

    }

    private fun stopLocationUpdates() {

//        if (llTracking != null) {
//            llTracking.visibility = View.GONE
//        }

        context.stopService(
            Intent(
                context,
                FusedLocationService::class.java
            )
        )
        if (this::fusedLocationService.isInitialized)
            fusedLocationService.removeLocationUpdates()

        if (mBound) {
            context.unbindService(connection)
            mBound = false
        }
    }

    fun onStop(){
        stopLocationUpdates()
    }
}
