package com.android.framework.mvvm.data.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.android.framework.mvvm.BuildConfig
import com.android.framework.mvvm.constent.AppConst
import com.android.framework.mvvm.data.database.AppDatabase
import com.android.framework.mvvm.data.network.CustomOkHttpClient
import com.android.framework.mvvm.data.network.interfaces.ApiService
import com.android.framework.mvvm.utilities.DATABASE_NAME
import com.android.framework.mvvm.utils.ValidationUtility
import com.simply.rest.network.ApiInterface
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.reactivex.disposables.CompositeDisposable
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class ApplicationModule {

    @Singleton
    @Provides
    fun provideAppContext(@ApplicationContext appContext: Context): Context {
        return appContext
    }

    @Provides
    fun provideBaseUrl() = BuildConfig.BASE_URL

    @Singleton
    @Provides
    fun validationUtility() = ValidationUtility()

    @Provides
    @Singleton
    fun provideOkHttpClient() = CustomOkHttpClient().createOkHttpClient()

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        BASE_URL: String
    ): Retrofit =
        Retrofit.Builder()
            .addConverterFactory(MoshiConverterFactory.create())
            .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .build()


    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService = retrofit.create(ApiService::class.java)

    @Provides
    @Singleton
    fun providerAppDataBase(@ApplicationContext appContext: Context): AppDatabase {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
            }
        }

        return synchronized(this) {
            Room.databaseBuilder(appContext, AppDatabase::class.java, DATABASE_NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
        }
    }

    @Provides
    @Singleton
    fun providerCompositeDisposable(): CompositeDisposable = CompositeDisposable()

    @Provides
    @Named("header")
    @Singleton
    fun getHeader(): HashMap<String, String> {
        val headerMap: HashMap<String, String> = HashMap()
        headerMap["Accept"] = "application/json"
        headerMap["X-APP-KEY"] = AppConst.HASHKEY
        return headerMap
    }

    @Provides
    @Named("loginHeader")
    @Singleton
    fun providerLoginHeader(): HashMap<String, String> {
        val headerMap: HashMap<String, String> = HashMap()
        headerMap["Accept"] = "application/test"
        headerMap["Test"] = "test"
        headerMap["X-APP-KEY"] = AppConst.HASHKEY
        return headerMap
    }

    @Provides
    @Singleton
    fun providesApiInterface(retrofit: Retrofit): ApiInterface =
        retrofit.create(ApiInterface::class.java)
}