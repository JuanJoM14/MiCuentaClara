package com.micuentaclara.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.micuentaclara.data.dao.MovementDao
import com.micuentaclara.data.entity.MovementEntity

@Database(entities = [MovementEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movementDao(): MovementDao
}
