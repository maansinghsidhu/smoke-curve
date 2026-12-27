package com.northfield.smokecurve.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CookSessionEntity::class,
        ProbeLogEntity::class,
        CureBatchEntity::class,
        PitProfileEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class SmokeCurveDatabase : RoomDatabase() {
    abstract fun cookSessionDao(): CookSessionDao
    abstract fun probeLogDao(): ProbeLogDao
    abstract fun cureBatchDao(): CureBatchDao
    abstract fun pitProfileDao(): PitProfileDao

    companion object {
        @Volatile
        private var instance: SmokeCurveDatabase? = null

        fun getInstance(context: Context): SmokeCurveDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmokeCurveDatabase::class.java,
                    "smoke_curve.db",
                ).build().also { instance = it }
            }
        }
    }
}
