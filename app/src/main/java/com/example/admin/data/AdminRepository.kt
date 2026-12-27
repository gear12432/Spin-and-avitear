package com.example.admin.data

import androidx.room.withTransaction

/**
 * Legacy Room database cleanup helper for Admin upgrades.
 * Demo data seeding has been completely removed — Admin Panel loads strictly from Cloud Firestore in real time.
 */
class AdminRepository(
    private val database: AdminDatabase,
) {
    private val dao = database.adminDao()

    suspend fun clearAllLegacyDemoData() {
        database.withTransaction {
            dao.clearUsers()
            dao.clearGames()
            dao.clearRequests()
            dao.clearSliders()
            dao.clearChats()
            dao.clearPromos()
            dao.clearVipTiers()
            dao.clearConfig()
        }
    }
}
