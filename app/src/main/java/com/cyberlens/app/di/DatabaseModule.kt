package com.cyberlens.app.di

import android.content.Context
import androidx.room.Room
import com.cyberlens.app.data.db.AppDatabase
import com.cyberlens.app.data.db.ScanDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "cyberlens.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideScanDao(database: AppDatabase): ScanDao = database.scanDao()
}
