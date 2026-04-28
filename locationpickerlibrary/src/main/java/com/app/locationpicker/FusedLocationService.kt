package com.app.locationpicker

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.location.Location
import android.os.*
import android.preference.PreferenceManager
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.lifecycle.MutableLiveData
import com.app.locationpicker.BuildConfig.DEBUG
import com.app.locationpicker.LocationModel
import com.app.locationpicker.LocationPickerUtility
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.OnTokenCanceledListener
import java.text.DateFormat
import java.util.*

/**
 * Created by Saad on 11/26/2021.
 * Updated by Usama Sarwar 11/02/2021
 */
class FusedLocationService : Service(){
    companion object {
        private const val PACKAGE_NAME = BuildConfig.LIBRARY_PACKAGE_NAME
        private const val EXTRA_STARTED_FROM_NOTIFICATION =
            "$PACKAGE_NAME started_from_notification"

        private val TAG = FusedLocationService::class.java.simpleName
        const val KEY_REQUESTING_LOCATION_UPDATES = "requesting_location_updates"
        private const val NOTIFICATION_ID = 12345678
        private const val CHANNEL_ID = "channel_01"
        private const val SERVICE_PERIOD = (5 * 1000).toLong()
        private const val MIN_DISPLACEMENT: Long = 10 // 100

        private const val UPDATE_INTERVAL_IN_MILLISECONDS = (3 * 1000).toLong()
        private const val FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS =
            UPDATE_INTERVAL_IN_MILLISECONDS / 2
    }

    private val mBinder: IBinder = LocalBinder()
    private var mChangingConfiguration = false
    private var mNotificationManager: NotificationManager? = null
    private var slat: String? = null
    private var slon: String? = null
    private var mLocation: Location? = null
    private var mServiceHandler: Handler? = null
    private var mLocationRequest: LocationRequest? = null
    private var mLocationCallback: LocationCallback? = null
    private var mFusedLocationClient: FusedLocationProviderClient? = null
    private val mTimer: Timer? = null
    private var mListener: BoundServiceListener? = null


//    private fun sendMessageToActivity(context: Context, l: Location) {
//        val intent = Intent("GPSLocationUpdates")
//        val b = Bundle()
//        b.putParcelable("location", l)
//        intent.putExtra("location", b)
//        LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
//    }

    override fun onCreate() {
        super.onCreate()
        try {
            mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            mLocationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    super.onLocationResult(locationResult)
                    if (mLocation != null) {
                        mLocation?.let {
                            if (it.latitude == locationResult.lastLocation
                                    .latitude && it.longitude == locationResult.getLastLocation()
                                    .longitude
                            ) {
                                setLocationUpdate("old")
                                Log.e(
                                    "Same Location",
                                    "Same Location " + locationResult.lastLocation
                                        .latitude
                                        .toString() + " , " + locationResult.lastLocation
                                        .longitude
                                )
                            } else {
                                onNewLocation(locationResult.getLastLocation())
                            }
                        }
                    }
                }
            }

            val handlerThread = HandlerThread(TAG)
            handlerThread.start()
            mServiceHandler = Handler(handlerThread.looper)
            mNotificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

            // Android O requires a Notification Channel.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val name: CharSequence = getString(R.string.app_name)
                // Create the channel for the notification
                val mChannel =
                    NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_DEFAULT)

                // Set the Notification Channel for the Notification Manager.
                mNotificationManager?.createNotificationChannel(mChannel)
            }
        } catch (e: Exception) {
//            FileUtilForKml.INSTANCE.writeErrorLogFile(this, e);
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val startedFromNotification = intent!!.getBooleanExtra(EXTRA_STARTED_FROM_NOTIFICATION, false)
        startService()
        // We got here because the user decided to remove location updates from the notification.

        if (startedFromNotification) {
            removeLocationUpdates()
            stopSelf()
        }
        // Tells the system to not try to recreate the service after it has been killed.
        return START_NOT_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        mChangingConfiguration = true
    }

    override fun onBind(intent: Intent?): IBinder {
        // Called when a client (MainActivity in case of this sample) comes to the foreground
        // and binds with this service. The service should cease to be a foreground service
        // when that happens.

        // Called when a client (MainActivity in case of this sample) comes to the foreground
        // and binds with this service. The service should cease to be a foreground service
        // when that happens.
        Log.i(TAG, "in onBind()")
        val priority = intent!!.getIntExtra("priority", 0)
        val interval = intent.getLongExtra("interval", 0)
        val fastestInterval = intent.getLongExtra("fastest_interval", 0)
        createLocationRequest(interval, fastestInterval, priority)
        getLastLocation()
        stopForeground(true)
        mChangingConfiguration = false
        return mBinder
    }

    override fun onRebind(intent: Intent?) {
        // Called when a client (MainActivity in case of this sample) returns to the foreground
        // and binds once again with this service. The service should cease to be a foreground
        // service when that happens.

        // Called when a client (MainActivity in case of this sample) returns to the foreground
        // and binds once again with this service. The service should cease to be a foreground
        // service when that happens.
        Log.i(TAG, "in onRebind()")
        stopForeground(true)
        mChangingConfiguration = false
        super.onRebind(intent)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.i(TAG, "Last client unbound from service")

        // Called when the last client (MainActivity in case of this sample) unbinds from this
        // service. If this method is called due to a configuration change in MainActivity, we
        // do nothing. Otherwise, we make this service a foreground service.

        // Called when the last client (MainActivity in case of this sample) unbinds from this
        // service. If this method is called due to a configuration change in MainActivity, we
        // do nothing. Otherwise, we make this service a foreground service.
        if (!mChangingConfiguration && requestingLocationUpdates(this)) {
            Log.i(TAG, "Starting foreground service")
            startForeground(NOTIFICATION_ID, getNotification())
        }
        return true // Ensures onRebind() is called when a client re-binds.

    }

    override fun onDestroy() {
        super.onDestroy()
        mServiceHandler!!.removeCallbacksAndMessages(null)
        removeLocationUpdates()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_DETACH)
        } else {
            stopForeground(true)
        }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(NOTIFICATION_ID)
    }

    fun startService() {
        val CHANNEL_ID = "MVVM_ARCHITECTURE"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                packageName, NotificationManager.IMPORTANCE_DEFAULT
            )
            (application.getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(
                channel
            )
            val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Location Access")
                .setAutoCancel(true)
                .setOngoing(false)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentText("We are accessing your location for security purposes")
                .build()
            notification.flags = Notification.FLAG_AUTO_CANCEL
            startForeground(NOTIFICATION_ID, notification)
        } else {
            val builder = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Location Access")
                .setContentText("We are accessing your location for security purposes")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            val notification = builder.build()
            notification.flags = Notification.FLAG_AUTO_CANCEL
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    /**
     * Sets the location request parameters.
     */
    private fun createLocationRequest(interval: Long, fastestInterval: Long, priority: Int) {
        // mLocationRequest.setSmallestDisplacement(MIN_DISPLACEMENT);
        // mLocationRequest.setMaxWaitTime(UPDATE_INTERVAL_IN_MILLISECONDS);
        mLocationRequest = LocationRequest.create()

        mLocationRequest?.let {
            it.interval = interval
            it.fastestInterval = fastestInterval
            it.maxWaitTime = 1000
            it.setPriority(priority)
        }
    }

    /**
     * Makes a request for location updates. Note that in this sample we merely log the
     * [SecurityException].
     */
    @SuppressLint("MissingPermission")
    fun requestLocationUpdates() {
        Log.i(TAG, "Requesting location updates")
        setRequestingLocationUpdates(this, true)
        startService(Intent(applicationContext, FusedLocationService::class.java))
        try {
            mFusedLocationClient!!.requestLocationUpdates(
                mLocationRequest,
                mLocationCallback,
                Looper.myLooper()
            )
        } catch (unlikely: SecurityException) {
            setRequestingLocationUpdates(this, false)
            Log.e(
                TAG,
                "Lost location permission. Could not request updates. $unlikely"
            )
        }
    }

    /**
     * Returns the [NotificationCompat] used as part of the foreground service.
     */
    private fun getNotification(): Notification {
        val intent = Intent(this, FusedLocationService::class.java)
        val text: String = getLocationText(mLocation)

        // Extra to help us figure out if we arrived in onStartCommand via the notification or not.
        intent.putExtra(EXTRA_STARTED_FROM_NOTIFICATION, true)

        // The PendingIntent that leads to a call to onStartCommand() in this service.
        val servicePendingIntent = PendingIntent.getService(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT
        )

        // The PendingIntent to launch activity.
        val activityPendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(), PendingIntent.FLAG_UPDATE_CURRENT
        )
        val builder = NotificationCompat.Builder(this)
            .addAction(
                R.mipmap.ic_launcher,
                getString(R.string.launch_activity),
                activityPendingIntent
            )
            .addAction(
                R.drawable.crop_cancel,
                getString(R.string.remove_location_updates),
                servicePendingIntent
            )
            .setContentText(text)
            .setContentTitle(getLocationTitle(this))
            .setOngoing(true)
            .setPriority(Notification.PRIORITY_HIGH)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setTicker(text)
            .setWhen(System.currentTimeMillis())

        // Set the Channel ID for Android O.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setChannelId(CHANNEL_ID) // Channel ID
        }
        return builder.build()
    }

    @SuppressLint("MissingPermission")
    private fun getLastLocation() {
        try {
            mFusedLocationClient!!.lastLocation
                .addOnCompleteListener { task ->
                    if (task.isSuccessful && task.result != null) {
                        mLocation = task.result
                        if (mLocation != null) {
                            if (DEBUG) Toast.makeText(
                                applicationContext,
                                "Location fetched " + mLocation!!.getLatitude() + "," + mLocation!!.getLongitude(),
                                Toast.LENGTH_SHORT
                            ).show()
                            if (mLocation!!.getLatitude() == task.result.latitude && mLocation!!.getLongitude() == task.result.longitude) {
                                Log.e(
                                    "Same Location",
                                    "Same Location " + task.result.latitude + " , " + task.result.longitude
                                )
                            } else {
                                if (DEBUG) Toast.makeText(
                                    applicationContext,
                                    "Updated Location fetched " + mLocation!!.getLatitude() + "," + mLocation!!.getLongitude(),
                                    Toast.LENGTH_SHORT
                                ).show()
//                                sendMessageToActivity(
//                                    applicationContext,
//                                    task.result
//                                )

//                                locationUpdate.value = locationObject
                                setLocationUpdate("old")
                                mLocation = task.result
                                slat = mLocation!!.getLatitude().toString() + ""
                                slon = mLocation!!.getLongitude().toString() + ""
                                Log.e("lat", "lat$slat,lng$slon")
                            }
                        } else {
                            if (DEBUG) Toast.makeText(
                                applicationContext,
                                "Null Location fetched ",
                                Toast.LENGTH_SHORT
                            ).show()
                            /*if (DEBUG) Toast.makeText(
                                applicationContext,
                                "Null Location fetched " + mLocation!!.latitude + "," + mLocation!!.longitude,
                                Toast.LENGTH_SHORT
                            ).show()
                            FusedLocationService.sendMessageToActivity(
                                applicationContext,
                                task.result
                            )
                            mLocation = task.result
                            slat = mLocation.getLatitude().toString() + ""
                            slon = mLocation.getLongitude().toString() + ""
                            Log.e("lat", "lat$slat,lng$slon")*/
                        }
                    } else {
                        if (DEBUG) Toast.makeText(
                            applicationContext,
                            "Failed to get location.",
                            Toast.LENGTH_SHORT
                        ).show()
                        Log.w(TAG, "Failed to get location.")
                    }
                }
        } catch (unlikely: SecurityException) {
            Log.e(TAG, "Lost location permission.$unlikely")
        }
    }

    @SuppressLint("MissingPermission")
    fun getCurrentLocation() {
        try {
            mFusedLocationClient!!.getCurrentLocation(
                LocationRequest.PRIORITY_HIGH_ACCURACY,
                object : CancellationToken() {
                    override fun isCancellationRequested(): Boolean {
                        return false
                    }

                    override fun onCanceledRequested(onTokenCanceledListener: OnTokenCanceledListener): CancellationToken {
                        return this
                    }
                }).addOnCompleteListener { task ->
                if (task.isSuccessful && task.result != null) {
                    mLocation = task.result
                    if (mLocation != null) {
                        if (DEBUG) Toast.makeText(
                            applicationContext,
                            "Current Location fetched " + mLocation!!.getLatitude() + "," + mLocation!!.getLongitude(),
                            Toast.LENGTH_SHORT
                        ).show()
//                        sendMessageToActivity(applicationContext, task.result)
                        setLocationUpdate("Current")
                    } else {
                        if (DEBUG) Toast.makeText(
                            applicationContext,
                            "Current Location cannot be fetched " + mLocation!!.latitude + "," + mLocation!!.longitude,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    if (DEBUG) Toast.makeText(
                        applicationContext,
                        "Failed to get current location.",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.w(TAG, "Failed to get location.")
                }
            }
        } catch (unlikely: SecurityException) {
            Log.e(TAG, "Lost location permission.$unlikely")
        }
    }

    private fun onNewLocation(location: Location) {
        Log.i(TAG, "New location: $location")
        /*if (DEBUG) Toast.makeText(
            applicationContext,
            "Location fetched " + location.latitude + "," + location.longitude,
            Toast.LENGTH_SHORT
        ).show()*/
//        sendMessageToActivity(applicationContext, location)
        setLocationUpdate("new")
        mLocation = location
        slat = mLocation!!.getLatitude().toString() + ""
        slon = mLocation!!.getLongitude().toString() + ""
        Log.e("lat", "lat$slat,lng$slon")

        // Update notification content if running as a foreground service.
//        if (serviceIsRunningInForeground(this)) {
//            mNotificationManager.notify(NOTIFICATION_ID, getNotification());
//        }
    }

    private fun setLocationUpdate(locationType: String) {
        mListener?.sendLocationUpdate(locationType, mLocation!!)
    }

    /**
     * Removes location updates. Note that in this sample we merely log the
     * [SecurityException].
     */
    fun removeLocationUpdates() {
        Log.i(TAG, "Removing location updates")
        try {
            // mTimer.cancel();
            if (mFusedLocationClient != null && mLocationCallback != null) {
                mFusedLocationClient!!.removeLocationUpdates(mLocationCallback)
            }
            stopSelf()
        } catch (unlikely: SecurityException) {
            Log.e(
                TAG,
                "Lost location permission. Could not remove updates. $unlikely"
            )
        }
    }

    /**
     * Stores the location updates state in SharedPreferences.
     *
     * @param requestingLocationUpdates The location updates state.
     */
    fun setRequestingLocationUpdates(context: Context?, requestingLocationUpdates: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context)
            .edit()
            .putBoolean(
                KEY_REQUESTING_LOCATION_UPDATES,
                requestingLocationUpdates
            )
            .apply()
    }

    fun requestingLocationUpdates(context: Context?): Boolean {
        return PreferenceManager.getDefaultSharedPreferences(context)
            .getBoolean(
                KEY_REQUESTING_LOCATION_UPDATES,
                false
            )
    }

    fun getLocationText(location: Location?): String {
        return if (location == null) "Unknown location" else "(" + location.latitude + ", " + location.longitude + ")"
    }

    fun getLocationTitle(context: Context): String? {
        return context.getString(
            R.string.location_updated,
            DateFormat.getDateTimeInstance().format(Date())
        )
    }

    /**
     * Class used for the client Binder.  Since this service runs in the same process as its
     * clients, we don't need to deal with IPC.
     */
    inner class LocalBinder : Binder() {
        fun getService(): FusedLocationService {
            return this@FusedLocationService
        }
        fun setListener(listener: BoundServiceListener) {
            mListener = listener
        }
    }
}