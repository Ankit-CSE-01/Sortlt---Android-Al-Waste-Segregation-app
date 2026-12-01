package com.example.project.di

import android.content.Context
import androidx.room.Room
import com.example.project.data.local.ScanDao
import com.example.project.data.local.SortItDatabase
import com.example.project.data.repository.ClassifierRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSortItDatabase(@ApplicationContext context: Context): SortItDatabase {
        return Room.databaseBuilder(
            context,
            SortItDatabase::class.java,
            "sortit_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideScanDao(database: SortItDatabase): ScanDao {
        return database.scanDao()
    }
}
