package com.android.framework.mvvm.views.activity.login

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Lifecycle
import com.android.framework.mvvm.R
import com.android.framework.mvvm.databinding.ActivityLoginBinding

import com.app.locationpicker.LocationPickerUtility
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.android.framework.mvvm.constent.AppConst
import com.android.framework.mvvm.utils.ValidationUtility
import com.android.framework.mvvm.views.BaseViewModel
import com.android.framework.mvvm.views.activity.auth.AuthViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
@AndroidEntryPoint
class LoginActivity : AppCompatActivity(){

    private val viewModel: LoginViewModel by viewModels()
    private lateinit var loginBinding: ActivityLoginBinding
    private lateinit var locationPickerHelper: LocationPickerUtility
    @Inject
    lateinit var validationUtility: ValidationUtility
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loginBinding = DataBindingUtil.setContentView(this, R.layout.activity_login)

        loginBinding.viewModel = viewModel
        loginBinding.lifecycleOwner = this
        loginBinding.loginModel = viewModel.loginModel
        locationPickerHelper = LocationPickerUtility(this)

        observeLocationLiveData()
        loginBinding.login.setOnClickListener {
           Log.v("@@-->Data",AppConst.HASHKEY)
        }
    }

    private fun observeLocationLiveData() {
        locationPickerHelper.locationObject.observe(this, Observer {
            Toast.makeText(
                this,
                "${it._locationType} ${it._longitude} , ${it._latitude}",
                Toast.LENGTH_SHORT
            ).show()
        })


    }

    private fun subscribeObservers() {
        lifecycleScope.launch {
           repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.viewState.collect { viewState ->
                    when (viewState) {
                        is BaseViewModel.API_RESPONSE_STATUS.Loading -> {
                        }

                        is BaseViewModel.API_RESPONSE_STATUS.Success<*> -> {

                        }

                        is BaseViewModel.API_RESPONSE_STATUS.Error -> {
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        locationPickerHelper.onStop()
        super.onStop()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

}