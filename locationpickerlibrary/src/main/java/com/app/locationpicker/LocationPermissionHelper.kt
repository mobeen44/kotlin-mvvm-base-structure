package com.app.locationpicker

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import pub.devrel.easypermissions.AfterPermissionGranted
import pub.devrel.easypermissions.EasyPermissions
import java.io.File


/**
 * Created by Usama Sarwar on 12/02/2021.
 */

class LocationPermissionHelper(permissionListener: PermissionListener) : Fragment(),
    LocationSettings.SettingCallback, EasyPermissions.PermissionCallbacks {

    val REQUEST_LOCATION_PERMISSION = 1
    companion object {
        fun newInstance(permissionListener: PermissionListener): LocationPermissionHelper {
            return LocationPermissionHelper(permissionListener)
        }
        val PERMISSIONS_LOCATION =
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        const val RC_LOCATION_PERM = 124
    }

    var fetchingLocation = false

    lateinit var activity: Activity

    lateinit var locationSettings: LocationSettings

    var permissionListener = permissionListener

    private lateinit var locationRequest: LocationRequest

    interface PermissionListener {
        fun permissionStatus(permissionValue: Boolean)
        fun settingStatus(settingValue: Boolean)
        fun stopLocationUpdates()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        retainInstance = true
        checkLocationSetting(locationRequest)
    }


    fun setLocationRequest(locationRequest: LocationRequest) {
        this.locationRequest = locationRequest
    }

    private fun checkLocationSetting(locationRequest: LocationRequest) {

        locationSettings = LocationSettings(this@LocationPermissionHelper, this)
        locationSettings.checkLocationSetting(locationRequest)

    }

    override fun onPause() {
        super.onPause()
        permissionListener.stopLocationUpdates()
    }

    @AfterPermissionGranted(RC_LOCATION_PERM)
    fun getPermissions() {
        if (EasyPermissions.hasPermissions(activity, *PERMISSIONS_LOCATION)) {
            fetchingLocation = true
            permissionListener.permissionStatus(true)
        } else {
            EasyPermissions.requestPermissions(
                this,
                "Application requires following permissions to work properly",
                RC_LOCATION_PERM,
                *PERMISSIONS_LOCATION
            )
        }
    }

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)
        try {
            this.activity = activity
        } catch (e: ClassCastException) {
            throw ClassCastException("$activity must implement OnHeadlineSelectedListener")
        }

    }


    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>,
        grantResults: IntArray
    ) {
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            permissionListener.permissionStatus(true)
        }
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        permissionListener.permissionStatus(false)
        Toast.makeText(requireContext(), "Permission denied. Please allow permissions to continue.", Toast.LENGTH_SHORT).show()
//        showToast("Permission denied. Please allow permissions to continue.")
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        locationSettings.setResult(requestCode, resultCode)

    }


    override fun setSettingStatus(status: Boolean) {
        permissionListener.settingStatus(status)
    }


}