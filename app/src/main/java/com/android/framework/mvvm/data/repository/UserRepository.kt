package com.android.framework.mvvm.data.repository

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.android.framework.mvvm.data.network.interfaces.ApiService
import com.android.framework.mvvm.data.database.table.User
import com.android.framework.mvvm.data.database.AppDatabase
import com.android.framework.mvvm.utils.DebugHelperUtility
import com.android.framework.mvvm.utils.Resource
import com.android.framework.mvvm.utils.Status
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Named

class UserRepository @Inject constructor(
    private val apiService: ApiService,
    private val appDatabase: AppDatabase,
    private val compositeDisposable: CompositeDisposable,
    @Named("header") private val loginHeader: HashMap<String, String>
) {
    suspend fun getUser(): Response<List<User>> {
        return apiService.getUsers()
    }

    fun getUserList(userList: MutableLiveData<Resource<List<User>>>) {
        compositeDisposable.add(
            apiService.getUsersList(loginHeader).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread()).subscribe({ response ->
                    if (response.isSuccessful) {
                        userList.postValue(Resource.success(response.body()))
                    } else userList.postValue(
                        Resource.error(
                            response.errorBody().toString(),
                            null
                        )
                    )
                }, { t -> userList.postValue(Resource.error(t.message.toString(), null)) })
        )
    }

    fun insertUser(users: List<User>): MutableLiveData<Status> {
        val insertSuccess: MutableLiveData<Status> = MutableLiveData()

        val completable = appDatabase.userDao().insert(users)
            .andThen(appDatabase.userDao().insert(users))

        val disposable = completable
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                insertSuccess.value = Status.SUCCESS
                Log.i("DbInsertion", "Success")
            }, {
                insertSuccess.value = Status.ERROR
                deleteAllData()
            })
        compositeDisposable.add(disposable)

        return insertSuccess
    }

    fun fetchUsers(): MutableLiveData<List<User>> {
        val mutableLiveData: MutableLiveData<List<User>> = MutableLiveData()
        val disposable = appDatabase.userDao().getUserData()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ users ->
                mutableLiveData.value = users
                DebugHelperUtility.printInfo("Users select data successfully")

            }, {
                DebugHelperUtility.printError("Users select ", Error(it))
            })

        compositeDisposable.add(disposable)
        return mutableLiveData
    }

    private fun deleteAllData() {
        val disposable = appDatabase.userDao().deleteAll()
            .andThen(appDatabase.userDao().deleteAll())
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                DebugHelperUtility.printInfo("dbDeletion", "Success")
            }, {
                DebugHelperUtility.printError("dbDeletion", Error(it))
            })
        compositeDisposable.add(disposable)
    }
}