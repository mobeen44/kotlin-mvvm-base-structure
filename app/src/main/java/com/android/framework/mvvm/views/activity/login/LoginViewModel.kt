package com.android.framework.mvvm.views.activity.login

import android.content.Intent
import android.net.Uri
import android.view.View
import com.android.framework.mvvm.views.BaseViewModel
import com.android.framework.mvvm.model.LoginModel
import com.android.framework.mvvm.utils.imagepicker.ImagePickerUtility
import com.android.framework.mvvm.views.activity.main.MainActivity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

class LoginViewModel : BaseViewModel(), ImagePickerUtility.ImagePickerListener {
    val loginModel: LoginModel = LoginModel()
    lateinit var imagePickerBoth: ImagePickerUtility
    private val _viewState = MutableSharedFlow<API_RESPONSE_STATUS>()
    val viewState: SharedFlow<API_RESPONSE_STATUS> get() = _viewState
    fun onClickButtonLogin(view: View) {
        if (loginModel.isValidate(view.context)) {
            view.context.startActivity(
                Intent(
                    view.context, MainActivity::class.java
                )
            )
        }
    }

    fun onClickImagePicker(view: View) {
        imagePickerBoth = ImagePickerUtility(
            (view.context as LoginActivity), null,
            this, ImagePickerUtility.MODE_TAKE_PIC_OR_CHOOSE_ANY_FILE, true,
        )
    }

    override fun onImageRequestCompleted(filePath: String?, resultCode: Int, imageUri: Uri?) {
        if (filePath != null) {

        }
    }
}