package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SpinWinDao {
    @Query("SELECT * FROM wallet_state WHERE id = :id LIMIT 1")
    fun observeWallet(id: Int = WalletEntity.SINGLETON_ID): Flow<WalletEntity?>

    @Query("SELECT * FROM wallet_state WHERE id = :id LIMIT 1")
    suspend fun getWalletOnce(id: Int = WalletEntity.SINGLETON_ID): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: WalletEntity)

    @Query("SELECT * FROM spin_history ORDER BY timestamp DESC LIMIT 100")
    fun observeHistory(): Flow<List<SpinRecordEntity>>

    @Insert
    suspend fun insertHistory(record: SpinRecordEntity)

    @Query("DELETE FROM spin_history")
    suspend fun clearHistory()
}
