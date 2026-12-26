package com.example.admin.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AdminUserEntity::class,
        AdminGameEntity::class,
        AdminRequestEntity::class,
        AdminSliderEntity::class,
        AdminChatEntity::class,
        AdminPromoEntity::class,
        AdminVipEntity::class,
        AdminConfigEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AdminDatabase : RoomDatabase() {
    abstract fun adminDao(): AdminDao

    companion object {
        @Volatile
        private var INSTANCE: AdminDatabase? = null

        fun getInstance(context: Context): AdminDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AdminDatabase::class.java,
                    "admin_spin567_db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
