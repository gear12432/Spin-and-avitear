package com.example.admin.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminDao {
    // Users
    @Query("SELECT * FROM admin_users ORDER BY role ASC, joinedAt DESC")
    fun observeUsers(): Flow<List<AdminUserEntity>>

    @Query("SELECT * FROM admin_users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): AdminUserEntity?

    @Query("SELECT COUNT(*) FROM admin_users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<AdminUserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: AdminUserEntity)

    @Update
    suspend fun updateUser(user: AdminUserEntity)

    // Games
    @Query("SELECT * FROM admin_games ORDER BY title ASC")
    fun observeGames(): Flow<List<AdminGameEntity>>

    @Query("SELECT COUNT(*) FROM admin_games")
    suspend fun countGames(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<AdminGameEntity>)

    @Update
    suspend fun updateGame(game: AdminGameEntity)

    // Requests (Add Money / Withdrawal)
    @Query("SELECT * FROM admin_requests ORDER BY createdAt DESC")
    fun observeRequests(): Flow<List<AdminRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequests(requests: List<AdminRequestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: AdminRequestEntity)

    @Update
    suspend fun updateRequest(request: AdminRequestEntity)

    // Sliders
    @Query("SELECT * FROM admin_sliders ORDER BY createdAt DESC")
    fun observeSliders(): Flow<List<AdminSliderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSliders(sliders: List<AdminSliderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlider(slider: AdminSliderEntity)

    @Update
    suspend fun updateSlider(slider: AdminSliderEntity)

    @Delete
    suspend fun deleteSlider(slider: AdminSliderEntity)

    // Chat Requests
    @Query("SELECT * FROM admin_chats ORDER BY createdAt DESC")
    fun observeChats(): Flow<List<AdminChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChats(chats: List<AdminChatEntity>)

    @Update
    suspend fun updateChat(chat: AdminChatEntity)

    // Promo Codes
    @Query("SELECT * FROM admin_promos ORDER BY id DESC")
    fun observePromos(): Flow<List<AdminPromoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromos(promos: List<AdminPromoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromo(promo: AdminPromoEntity)

    @Update
    suspend fun updatePromo(promo: AdminPromoEntity)

    @Delete
    suspend fun deletePromo(promo: AdminPromoEntity)

    // VIP Tiers
    @Query("SELECT * FROM admin_vip_tiers ORDER BY level ASC")
    fun observeVipTiers(): Flow<List<AdminVipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVipTiers(tiers: List<AdminVipEntity>)

    @Update
    suspend fun updateVipTier(tier: AdminVipEntity)

    // Config
    @Query("SELECT * FROM admin_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<AdminConfigEntity?>

    @Query("SELECT * FROM admin_config WHERE id = 1 LIMIT 1")
    suspend fun getConfigOnce(): AdminConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: AdminConfigEntity)

    // Purge any legacy cached demo records
    @Query("DELETE FROM admin_users")
    suspend fun clearUsers()

    @Query("DELETE FROM admin_games")
    suspend fun clearGames()

    @Query("DELETE FROM admin_requests")
    suspend fun clearRequests()

    @Query("DELETE FROM admin_sliders")
    suspend fun clearSliders()

    @Query("DELETE FROM admin_chats")
    suspend fun clearChats()

    @Query("DELETE FROM admin_promos")
    suspend fun clearPromos()

    @Query("DELETE FROM admin_vip_tiers")
    suspend fun clearVipTiers()

    @Query("DELETE FROM admin_config")
    suspend fun clearConfig()
}
