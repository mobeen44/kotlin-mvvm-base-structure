package com.android.framework.mvvm.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.android.framework.mvvm.data.database.table.User
import com.android.framework.mvvm.data.database.dao.UserDao
import com.android.framework.mvvm.data.database.typeconverters.Convertors
import com.android.framework.mvvm.utilities.DATABASE_VERSION


@Database(
    entities = [User::class],
    version = DATABASE_VERSION
)

@TypeConverters(Convertors::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}