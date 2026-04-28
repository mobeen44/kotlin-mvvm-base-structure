package com.android.framework.mvvm.views.activity.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.android.framework.mvvm.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}