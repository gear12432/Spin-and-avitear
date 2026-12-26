package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WalletEntity::class, SpinRecordEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SpinWinDatabase : RoomDatabase() {
    abstract fun spinWinDao(): SpinWinDao

    companion object {
        @Volatile
        private var INSTANCE: SpinWinDatabase? = null

        fun getInstance(context: Context): SpinWinDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SpinWinDatabase::class.java,
                    "spin_win_db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
