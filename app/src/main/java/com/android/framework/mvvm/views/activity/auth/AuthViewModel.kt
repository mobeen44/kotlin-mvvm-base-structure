package com.android.framework.mvvm.views.activity.auth

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.framework.mvvm.data.repository.UserRepositoryImp
import com.android.framework.mvvm.data.network.Resource
import com.android.framework.mvvm.utils.SingleLiveEvent
import com.android.framework.mvvm.views.BaseViewModel

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
open class AuthViewModel @Inject constructor(
    private val userRepositoryImp: UserRepositoryImp
) : BaseViewModel() {

    private val mutableLiveDataList: MutableLiveData<List<Any>> = MutableLiveData();

    private val _viewState = MutableSharedFlow<API_RESPONSE_STATUS>()
    val viewState: SharedFlow<API_RESPONSE_STATUS> get() = _viewState


    fun login(params: MutableMap<String, Any>) {
        viewModelScope.launch {
            _viewState.emit(API_RESPONSE_STATUS.Loading)
            when (val resource = userRepositoryImp.login(params)) {
                is Resource.Success-> {
                    _viewState.emit(API_RESPONSE_STATUS.Success(resource.payload,resource.message))
                }
                is Resource.Failure -> {
                    _viewState.emit(API_RESPONSE_STATUS.Error(resource.errorMessage))
                }  is Resource.Failure -> {
                    _viewState.emit(API_RESPONSE_STATUS.Error(resource.errorMessage))
                }
            }
        }
    }


}

