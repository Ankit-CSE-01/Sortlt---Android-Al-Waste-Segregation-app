package com.example.project.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ScanEntity::class], version = 1, exportSchema = false)
abstract class SortItDatabase : RoomDatabase() {
    abstract fun scanDao(): ScanDao
}
