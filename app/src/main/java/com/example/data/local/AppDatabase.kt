package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ParkingSpotEntity::class,
        ParkingSessionEntity::class,
        TariffConfigEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun spotDao(): ParkingSpotDao
    abstract fun sessionDao(): ParkingSessionDao
    abstract fun tariffConfigDao(): TariffConfigDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "esi_parki_db"
                ).build().also { instance = it }
            }
        }
    }
}
