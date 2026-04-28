package com.app.locationpicker

import android.location.Location

/**
 * Created by Saad on 12/6/2021.
 */
interface BoundServiceListener {
    fun sendLocationUpdate(locationType: String, location: Location)
}