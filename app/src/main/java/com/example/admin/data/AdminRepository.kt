package com.example.admin.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AdminRepository(
    private val database: AdminDatabase,
) {
    private val dao = database.adminDao()

    val usersFlow: Flow<List<AdminUserEntity>> = dao.observeUsers()
    val gamesFlow: Flow<List<AdminGameEntity>> = dao.observeGames()
    val requestsFlow: Flow<List<AdminRequestEntity>> = dao.observeRequests()
    val slidersFlow: Flow<List<AdminSliderEntity>> = dao.observeSliders()
    val chatsFlow: Flow<List<AdminChatEntity>> = dao.observeChats()
    val promosFlow: Flow<List<AdminPromoEntity>> = dao.observePromos()
    val vipTiersFlow: Flow<List<AdminVipEntity>> = dao.observeVipTiers()
    val configFlow: Flow<AdminConfigEntity> = dao.observeConfig().map { it ?: AdminConfigEntity() }

    suspend fun ensureSeeded() {
        database.withTransaction {
            if (dao.countUsers() == 0) {
                dao.insertUsers(
                    listOf(
                        AdminUserEntity(name = "Main Admin", phone = "+91 90000 00001", balance = 50000L, vipLevel = 6, role = "ADMIN", isActive = true),
                        AdminUserEntity(name = "Support Admin", phone = "+91 90000 00002", balance = 12000L, vipLevel = 5, role = "ADMIN", isActive = true),
                        AdminUserEntity(name = "Rahul Verma", phone = "+91 98111 22334", balance = 4250L, vipLevel = 3, role = "USER", isActive = true),
                        AdminUserEntity(name = "Aman Sharma", phone = "+91 98222 33445", balance = 1800L, vipLevel = 2, role = "USER", isActive = true),
                        AdminUserEntity(name = "Priya Patel", phone = "+91 98333 44556", balance = 9600L, vipLevel = 5, role = "USER", isActive = true),
                        AdminUserEntity(name = "Rohan Das", phone = "+91 98444 55667", balance = 500L, vipLevel = 1, role = "USER", isActive = false),
                        AdminUserEntity(name = "Vikram Singh", phone = "+91 98555 66778", balance = 2400L, vipLevel = 4, role = "USER", isActive = true),
                    ),
                )
            }
            if (dao.countGames() == 0) {
                dao.insertGames(
                    listOf(
                        AdminGameEntity("spin_game", "Spin Game", "Wheel", true, 10L, 2000L, "9x", "Live 1× to 9× multiplier wheel"),
                        AdminGameEntity("lottery_game", "Lottery Game", "Lotto", true, 20L, 1000L, "1000x", "Daily draw preview"),
                        AdminGameEntity("teen_patti", "Teen Patti Game", "Cards", true, 50L, 5000L, "50x", "Classic 3-card table"),
                        AdminGameEntity("slots_777", "777 Game", "Slots", true, 10L, 1000L, "777x", "Triple seven golden reels"),
                        AdminGameEntity("lotus_game", "Lotus Game", "Cards", true, 20L, 2000L, "500x", "Emerald card challenge"),
                        AdminGameEntity("aviator", "Aviator Game", "Crash", true, 10L, 5000L, "1000x", "Soaring multiplier preview"),
                        AdminGameEntity("jono_jammer", "Jono Jammer", "Slots", true, 10L, 1000L, "500x", "Jungle DJ bonus reels"),
                        AdminGameEntity("cappadocia", "Cappadocia", "Sky", true, 20L, 2000L, "250x", "Balloon flight preview"),
                    ),
                )
                dao.insertRequests(
                    listOf(
                        AdminRequestEntity(userId = 3, userName = "Rahul Verma", type = "ADD_MONEY", amount = 500L, status = "PENDING", note = "Demo top-up"),
                        AdminRequestEntity(userId = 5, userName = "Priya Patel", type = "ADD_MONEY", amount = 1000L, status = "PENDING", note = "VIP refill"),
                        AdminRequestEntity(userId = 4, userName = "Aman Sharma", type = "WITHDRAWAL", amount = 800L, status = "PENDING", note = "Demo payout"),
                        AdminRequestEntity(userId = 7, userName = "Vikram Singh", type = "WITHDRAWAL", amount = 1200L, status = "APPROVED", note = "Processed"),
                    ),
                )
                dao.insertSliders(
                    listOf(
                        AdminSliderEntity(title = "Welcome Bonus", message = "Welcome to Spin 567 • Play Lucky Wheel 1× to 9×!", isActive = true),
                        AdminSliderEntity(title = "VIP 5 Rewards", message = "Daily virtual demo gifts available in VIP Club!", isActive = true),
                    ),
                )
                dao.insertChats(
                    listOf(
                        AdminChatEntity(userName = "Rahul Verma", message = "How do I transfer Win Balance to Current Balance?", status = "OPEN"),
                        AdminChatEntity(userName = "Aman Sharma", message = "When will the next Lotus Game update arrive?", status = "OPEN"),
                    ),
                )
                dao.insertPromos(
                    listOf(
                        AdminPromoEntity(code = "SPIN567", bonusAmount = 200L, usageLimit = 100, usedCount = 14, isActive = true),
                        AdminPromoEntity(code = "VIPBONUS", bonusAmount = 500L, usageLimit = 50, usedCount = 9, isActive = true),
                    ),
                )
                dao.insertVipTiers(
                    listOf(
                        AdminVipEntity(1, "VIP 1 Bronze", 0L, 100L),
                        AdminVipEntity(2, "VIP 2 Silver", 500L, 200L),
                        AdminVipEntity(3, "VIP 3 Gold", 2000L, 350L),
                        AdminVipEntity(4, "VIP 4 Platinum", 5000L, 500L),
                        AdminVipEntity(5, "VIP 5 Emerald", 10000L, 750L),
                        AdminVipEntity(6, "VIP 6 Royal", 25000L, 1500L),
                    ),
                )
            }
            if (dao.getConfigOnce() == null) {
                dao.upsertConfig(AdminConfigEntity())
            }
        }
    }

    suspend fun toggleGameVisibility(game: AdminGameEntity) {
        dao.updateGame(game.copy(isVisible = !game.isVisible))
    }

    suspend fun saveGame(game: AdminGameEntity) {
        dao.updateGame(game)
    }

    suspend fun addUser(name: String, phone: String, balance: Long, role: String) {
        dao.insertUser(AdminUserEntity(name = name, phone = phone, balance = balance, role = role, isActive = true))
    }

    suspend fun updateUser(user: AdminUserEntity) {
        dao.updateUser(user)
    }

    suspend fun processRequest(request: AdminRequestEntity, newStatus: String) {
        database.withTransaction {
            if (request.status != "PENDING") return@withTransaction
            dao.updateRequest(request.copy(status = newStatus))
            if (newStatus == "APPROVED") {
                val user = dao.getUserById(request.userId)
                if (user != null) {
                    val updatedBalance = if (request.type == "ADD_MONEY") {
                        user.balance + request.amount
                    } else {
                        (user.balance - request.amount).coerceAtLeast(0L)
                    }
                    dao.updateUser(user.copy(balance = updatedBalance))
                }
            }
        }
    }

    suspend fun addSlider(title: String, message: String) {
        dao.insertSlider(AdminSliderEntity(title = title, message = message, isActive = true))
    }

    suspend fun toggleSlider(slider: AdminSliderEntity) {
        dao.updateSlider(slider.copy(isActive = !slider.isActive))
    }

    suspend fun deleteSlider(slider: AdminSliderEntity) {
        dao.deleteSlider(slider)
    }

    suspend fun replyChat(chat: AdminChatEntity, replyText: String) {
        dao.updateChat(chat.copy(reply = replyText, status = "RESOLVED"))
    }

    suspend fun addPromo(code: String, bonusAmount: Long, limit: Int) {
        dao.insertPromo(AdminPromoEntity(code = code.uppercase(), bonusAmount = bonusAmount, usageLimit = limit))
    }

    suspend fun togglePromo(promo: AdminPromoEntity) {
        dao.updatePromo(promo.copy(isActive = !promo.isActive))
    }

    suspend fun deletePromo(promo: AdminPromoEntity) {
        dao.deletePromo(promo)
    }

    suspend fun updateVipTier(tier: AdminVipEntity) {
        dao.updateVipTier(tier)
    }

    suspend fun saveConfig(config: AdminConfigEntity) {
        dao.upsertConfig(config)
    }
}
