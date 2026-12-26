package com.example.admin.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "admin_users")
data class AdminUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val balance: Long = 1000L,
    val vipLevel: Int = 1,
    val role: String = "USER", // USER or ADMIN
    val isActive: Boolean = true,
    val isBlocked: Boolean = false,
    val joinedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "admin_games")
data class AdminGameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val isVisible: Boolean = true,
    val minBet: Long = 10L,
    val maxBet: Long = 5000L,
    val maxMultiplier: String = "9x",
    val notice: String = "Live & running smoothly",
)

@Entity(tableName = "admin_requests")
data class AdminRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val type: String, // ADD_MONEY or WITHDRAWAL
    val amount: Long,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "admin_sliders")
data class AdminSliderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "admin_chats")
data class AdminChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userName: String,
    val message: String,
    val reply: String = "",
    val status: String = "OPEN", // OPEN or RESOLVED
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "admin_promos")
data class AdminPromoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val bonusAmount: Long,
    val usageLimit: Int = 100,
    val usedCount: Int = 0,
    val isActive: Boolean = true,
)

@Entity(tableName = "admin_vip_tiers")
data class AdminVipEntity(
    @PrimaryKey val level: Int,
    val title: String,
    val minPoints: Long,
    val dailyBonus: Long,
)

@Entity(tableName = "admin_config")
data class AdminConfigEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val maintenanceMode: Boolean = false,
    val signupBonus: Long = 100L,
    val minDeposit: Long = 100L,
    val minWithdrawal: Long = 200L,
    val supportPhone: String = "+91 98765 43210",
    val supportEmail: String = "support@spin567.demo",
    val supportTelegram: String = "@spin567_support",
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0.0",
    val forceUpdate: Boolean = false,
    val updateUrl: String = "https://example.com/spin567",
    val updateNotes: String = "Performance improvements and new game lobby cards.",
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
