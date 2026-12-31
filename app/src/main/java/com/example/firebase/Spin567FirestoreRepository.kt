package com.example.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class FsUserProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val mobile: String = "",
    val currentBalance: Long = 0L,
    val winBalance: Long = 0L,
    val vipLevel: Int = 5,
    val role: String = "USER",
    val active: Boolean = true,
    val blocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsGameConfig(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val visible: Boolean = true,
    val minBet: Long = 10L,
    val maxBet: Long = 5000L,
    val maxMultiplier: String = "9x",
    val notice: String = "Live & running smoothly",
    val imageUrl: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsWalletRequest(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val type: String = "ADD_MONEY",
    val amount: Long = 0L,
    val status: String = "PENDING",
    val note: String = "",
    val utrNumber: String = "",
    val proofImageData: String = "",
    val upiId: String = "",
    val mobileVerified: Boolean = false,
    val dateTime: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsUpiConfig(
    @com.google.firebase.firestore.DocumentId val id: String = "singleton",
    val upiId: String = "",
    val mobileNumber: String = "",
    val payeeName: String = "Spin 567",
    val qrImageData: String = "",
    val quickAmounts: List<Long> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsLobbySlider(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val imageUrl: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsSupportChat(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val message: String = "",
    val reply: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsGameHistory(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val gameName: String = "",
    val betAmount: Long = 0L,
    val multiplier: String = "1.00x",
    val resultAmount: Long = 0L,
    val status: String = "LOSS", // WIN, LOSS, CASHOUT
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsPromoCode(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val code: String = "",
    val bonusAmount: Long = 0L,
    val usageLimit: Int = 100,
    val usedCount: Int = 0,
    val active: Boolean = true,
)

@Keep
@IgnoreExtraProperties
data class FsVipTier(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val level: Int = 1,
    val title: String = "",
    val minPoints: Long = 0L,
    val dailyBonus: Long = 0L,
)

@Keep
@IgnoreExtraProperties
data class FsAppConfig(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val maintenanceMode: Boolean = false,
    val signupBonus: Long = 100L,
    val minDeposit: Long = 100L,
    val minWithdrawal: Long = 200L,
    val supportPhone: String = "",
    val supportEmail: String = "",
    val supportTelegram: String = "",
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0.0",
    val forceUpdate: Boolean = false,
    val updateUrl: String = "",
    val updateNotes: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsAviatorControl(
    @com.google.firebase.firestore.DocumentId val id: String = "config",
    val autoSmallEnabled: Boolean = false,
    val sequenceCsv: String = "",
    val sequenceCount: Int = 0,
    val manualCrashOverride: Double = 0.0,
    val manualCrashToken: Long = 0L,
    val instantCrashToken: Long = 0L,
    val fileName: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsSpinWheelItem(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val number: Int = 1,
    val colorName: String = "Red",
    val colorHex: String = "#EF4444",
    val sortOrder: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

const val SPIN_GAME_SETTING_DOC_ID = "spin_game_setting"

@Keep
@IgnoreExtraProperties
data class FsSpinGameSetting(
    val mode: String = "MANUAL", // "MANUAL" or "AUTO"
    val randomMin: Int = 0,
    val randomMax: Int = 3,
    val updatedAtMillis: Long = 0L,
) {
    val isAuto: Boolean
        get() = mode.equals("AUTO", ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class FsAviatorLiveState(
    @com.google.firebase.firestore.DocumentId val id: String = "state",
    val status: String = "WAITING", // WAITING, FLYING, CRASHED
    val multiplier: Double = 1.00,
    val roundNumber: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsAviatorActiveBet(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val betAmount: Long = 0L,
    val roundNumber: Int = 0,
    val status: String = "IDLE", // QUEUED, ACTIVE, IDLE
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsPukaarConfig(
    @com.google.firebase.firestore.DocumentId val id: String = "singleton",
    val targetRtpPercent: Double = 92.0,
    val houseEdgePercent: Double = 8.0,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsPukaarSpinRecord(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val txId: String = "",
    val userId: String = "",
    val userName: String = "",
    val betAmount: Long = 0L,
    val reelGrid: String = "",
    val winningPayline: String = "NONE",
    val winningLabel: String = "",
    val multiplier: String = "1x",
    val winningAmount: Long = 0L,
    val finalBalance: Long = 0L,
    val isFreeRespin: Boolean = false,
    val configuredRtp: Double = 92.0,
    val status: String = "LOSS", // WIN, LOSS
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsPukaarUserStats(
    val paidSpinCount: Int = 0,
    val totalBets: Long = 0L,
    val totalPayouts: Long = 0L,
    val winCount: Int = 0,
    val lossCount: Int = 0,
) {
    val adminProfit: Long get() = totalBets - totalPayouts
}

@Keep
@IgnoreExtraProperties
data class FsWalletTransaction(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val txId: String = "",
    val spinTxId: String = "",
    val userId: String = "",
    val type: String = "BET_DEBIT", // BET_DEBIT, WIN_CREDIT
    val amount: Long = 0L,
    val balanceAfter: Long = 0L,
    val gameName: String = "Pukaar",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsAdminAuditLog(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val previousValue: String = "",
    val newValue: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

/**
 * Shared real-time Cloud Firestore repository connecting User & Admin panels on project `spin-e81bc`.
 * Always resolves database ID from R.string.firestore_database_id and scopes writes to Firebase Auth UID.
 */
class Spin567FirestoreRepository(
    private val db: FirebaseFirestore,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

    fun observeCurrentUserProfile(): Flow<FsUserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(FsUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) },
        )
    }

    fun observeGames(): Flow<List<FsGameConfig>> = flow {
        val uid = requireUserId()
        val path = "games"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(FsGameConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observePublicGames(): Flow<List<FsGameConfig>> {
        val path = "games"
        return db.collection(path)
            .snapshots()
            .map { snap -> snap.toObjects(FsGameConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error -> logPublicFlowError(error, OperationType.LIST, path) }
    }

    fun observeSliders(): Flow<List<FsLobbySlider>> = flow {
        val uid = requireUserId()
        val path = "sliders"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(FsLobbySlider::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observePublicSliders(): Flow<List<FsLobbySlider>> {
        val path = "sliders"
        return db.collection(path)
            .snapshots()
            .map { snap -> snap.toObjects(FsLobbySlider::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error -> logPublicFlowError(error, OperationType.LIST, path) }
    }

    fun observeMyRequests(): Flow<List<FsWalletRequest>> = flow {
        val uid = requireUserId()
        val path = "requests"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(FsWalletRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeAllUsersForAdmin(): Flow<List<FsUserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(FsUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeAllRequestsForAdmin(): Flow<List<FsWalletRequest>> = flow {
        val uid = requireUserId()
        val path = "requests"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(FsWalletRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeAllChatsForAdmin(): Flow<List<FsSupportChat>> = flow {
        val uid = requireUserId()
        val path = "chats"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(FsSupportChat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observePromos(): Flow<List<FsPromoCode>> = flow {
        val uid = requireUserId()
        val path = "promos"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(FsPromoCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeVipTiers(): Flow<List<FsVipTier>> = flow {
        val uid = requireUserId()
        val path = "vip_tiers"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(FsVipTier::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeAppConfig(): Flow<FsAppConfig?> = flow {
        val uid = requireUserId()
        val path = "app_config/singleton"
        emitAll(
            db.collection("app_config").document("singleton")
                .snapshots()
                .map { snap -> snap.toObject(FsAppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) },
        )
    }

    fun observeUpiConfig(): Flow<FsUpiConfig> = flow {
        val path = "upi_config/singleton"
        emitAll(
            db.collection("upi_config").document("singleton")
                .snapshots()
                .map { snap ->
                    snap.toObject(FsUpiConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: FsUpiConfig()
                }
                .catch { error -> logPublicFlowError(error, OperationType.GET, path) },
        )
    }

    fun observeRewardsTodayConfig(): Flow<RewardsTodayConfig> = flow {
        val path = "upi_config/rewards_today"
        emitAll(
            db.collection("upi_config").document("rewards_today")
                .snapshots()
                .map { snap ->
                    val raw = snap.getString("qrImageData").orEmpty()
                    RewardsTodayConfig.fromJsonString(raw)
                }
                .catch { error -> logPublicFlowError(error, OperationType.GET, path) },
        )
    }

    fun observeInviteRewardConfig(): Flow<InviteRewardConfig> = flow {
        val path = "upi_config/invite_rewards"
        emitAll(
            db.collection("upi_config").document("invite_rewards")
                .snapshots()
                .map { snap ->
                    val raw = snap.getString("qrImageData").orEmpty()
                    InviteRewardConfig.fromJsonString(raw)
                }
                .catch { error -> logPublicFlowError(error, OperationType.GET, path) },
        )
    }

    suspend fun upsertCurrentUserProfile(
        name: String,
        email: String,
        mobile: String,
    ): Result<FsUserProfile> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = name.trim().ifBlank { "Player 567" }.take(80)
                val safeEmail = email.trim().take(120)
                val safeMobile = mobile.trim().take(20)
                val createPayload = mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "email" to safeEmail,
                    "mobile" to safeMobile,
                    "currentBalance" to 0L,
                    "winBalance" to 0L,
                    "vipLevel" to 1,
                    "role" to "USER",
                    "active" to true,
                    "blocked" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(createPayload).await()
                Result.success(
                    FsUserProfile(
                        userId = uid,
                        name = safeName,
                        email = safeEmail,
                        mobile = safeMobile,
                        currentBalance = 0L,
                        winBalance = 0L,
                        vipLevel = 1,
                        role = "USER",
                        active = true,
                        blocked = false,
                    ),
                )
            } else {
                val existingProfile = snapshot.toObject(
                    FsUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                val resolvedName = name.trim().ifBlank {
                    existingProfile?.name?.ifBlank { "Player 567" } ?: "Player 567"
                }.take(80)
                val resolvedEmail = email.trim().ifBlank {
                    existingProfile?.email.orEmpty()
                }.take(120)
                val resolvedMobile = mobile.trim().ifBlank {
                    existingProfile?.mobile.orEmpty()
                }.take(20)
                val updatePayload = mapOf(
                    "name" to resolvedName,
                    "email" to resolvedEmail,
                    "mobile" to resolvedMobile,
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updatePayload).await()
                Result.success(
                    (existingProfile ?: FsUserProfile(userId = uid)).copy(
                        userId = uid,
                        name = resolvedName,
                        email = resolvedEmail,
                        mobile = resolvedMobile,
                        active = true,
                    ),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncWalletBalances(currentBalance: Long, winBalance: Long): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "currentBalance" to currentBalance.coerceAtLeast(0L),
                    "winBalance" to winBalance.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Atomically applies a local wallet delta (bet, win, refund, transfer) on top of the latest
     * Firestore server balances so concurrent Admin credits/debits are never overwritten.
     */
    suspend fun adjustMyWalletBalancesAtomic(
        deltaCurrent: Long,
        deltaWin: Long,
    ): Result<Pair<Long, Long>> {
        if (deltaCurrent == 0L && deltaWin == 0L) return Result.success(0L to 0L)
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val updatedPair = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val serverCurrent = snap.getLong("currentBalance") ?: 0L
                val serverWin = snap.getLong("winBalance") ?: 0L
                val nextCurrent = (serverCurrent + deltaCurrent).coerceAtLeast(0L)
                val nextWin = (serverWin + deltaWin).coerceAtLeast(0L)
                tx.update(
                    docRef,
                    mapOf(
                        "currentBalance" to nextCurrent,
                        "winBalance" to nextWin,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                nextCurrent to nextWin
            }.await()
            Result.success(updatedPair)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitWalletRequest(
        type: String,
        amount: Long,
        userName: String,
        note: String = "",
        utrNumber: String = "",
        proofImageData: String = "",
        upiId: String = "",
        mobileVerified: Boolean = false,
        dateTime: String = "",
    ): Result<Unit> {
        val path = "requests"
        return try {
            val uid = requireUserId()
            require(type in listOf("ADD_MONEY", "WITHDRAWAL"))
            require(amount > 0L)
            val docRef = db.collection(path).document()
            val payload = linkedMapOf<String, Any>(
                "userId" to uid,
                "userName" to userName.trim().ifBlank { "Player 567" }.take(80),
                "type" to type,
                "amount" to amount,
                "status" to "PENDING",
                "note" to note.trim().take(240),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (utrNumber.isNotBlank()) payload["utrNumber"] = utrNumber.trim().take(80)
            if (proofImageData.isNotBlank()) payload["proofImageData"] = proofImageData.take(350_000)
            if (upiId.isNotBlank()) payload["upiId"] = upiId.trim().take(120)
            if (mobileVerified) payload["mobileVerified"] = true
            if (dateTime.isNotBlank()) payload["dateTime"] = dateTime.trim().take(60)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveGameConfigForAdmin(game: FsGameConfig): Result<Unit> {
        val path = "games/${game.id}"
        return try {
            requireUserId()
            require(game.id.isNotBlank())
            val payload = mapOf(
                "title" to game.title.trim().take(60),
                "category" to game.category.trim().take(40),
                "visible" to game.visible,
                "minBet" to game.minBet.coerceAtLeast(1L),
                "maxBet" to game.maxBet.coerceAtLeast(game.minBet.coerceAtLeast(1L)),
                "maxMultiplier" to game.maxMultiplier.trim().take(20),
                "notice" to game.notice.trim().take(240),
                "imageUrl" to game.imageUrl.trim().take(350_000),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("games").document(game.id).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGameImageForAdmin(gameId: String, imageUrl: String): Result<Unit> {
        val path = "games/$gameId"
        return try {
            requireUserId()
            require(gameId.isNotBlank())
            db.collection("games").document(gameId).update(
                mapOf(
                    "imageUrl" to imageUrl.trim().take(350_000),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGameImageForAdmin(gameId: String): Result<Unit> {
        return updateGameImageForAdmin(gameId = gameId, imageUrl = "")
    }

    suspend fun deleteGameForAdmin(gameId: String): Result<Unit> {
        val path = "games/$gameId"
        return try {
            requireUserId()
            require(gameId.isNotBlank())
            db.collection("games").document(gameId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeMyChats(): Flow<List<FsSupportChat>> = flow {
        val uid = requireUserId()
        val path = "chats"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(FsSupportChat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    suspend fun submitSupportChat(userName: String, message: String): Result<Unit> {
        val path = "chats"
        return try {
            val uid = requireUserId()
            require(message.isNotBlank())
            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.trim().ifBlank { "Player 567" }.take(80),
                "message" to message.trim().take(500),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection(path).document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeMyGameHistory(): Flow<List<FsGameHistory>> = flow {
        val uid = requireUserId()
        val path = "game_history"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(FsGameHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeGameHistoryForUserForAdmin(userId: String): Flow<List<FsGameHistory>> = flow {
        val uid = requireUserId()
        val path = "game_history"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap -> snap.toObjects(FsGameHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeChatsForUserForAdmin(userId: String): Flow<List<FsSupportChat>> = flow {
        val uid = requireUserId()
        val path = "chats"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap -> snap.toObjects(FsSupportChat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    suspend fun recordGameHistory(
        userName: String,
        gameName: String,
        betAmount: Long,
        multiplier: String,
        resultAmount: Long,
        status: String,
    ): Result<Unit> {
        val path = "game_history"
        return try {
            val uid = requireUserId()
            val safeStatus = when (status.uppercase()) {
                "WIN" -> "WIN"
                "CASHOUT" -> "CASHOUT"
                else -> "LOSS"
            }
            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.trim().ifBlank { "Player 567" }.take(80),
                "gameName" to gameName.trim().ifBlank { "Game" }.take(60),
                "betAmount" to betAmount.coerceAtLeast(0L),
                "multiplier" to multiplier.trim().ifBlank { "1.00x" }.take(20),
                "resultAmount" to resultAmount.coerceAtLeast(0L),
                "status" to safeStatus,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            db.collection(path).document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendAdminReplyChat(
        targetUserId: String,
        targetUserName: String,
        replyMessage: String,
    ): Result<Unit> {
        val path = "chats"
        return try {
            requireUserId()
            require(targetUserId.isNotBlank() && replyMessage.isNotBlank())
            val payload = mapOf(
                "userId" to targetUserId,
                "userName" to targetUserName.trim().ifBlank { "Player 567" }.take(80),
                "message" to "Admin Support Message",
                "reply" to replyMessage.trim().take(500),
                "status" to "RESOLVED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection(path).document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserForAdmin(
        userId: String,
        name: String,
        mobile: String,
        currentBalance: Long,
        vipLevel: Int,
        role: String,
        active: Boolean,
        blocked: Boolean,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireUserId()
            require(userId.isNotBlank())
            db.collection("users").document(userId).update(
                mapOf(
                    "name" to name.trim().ifBlank { "Player 567" }.take(80),
                    "mobile" to mobile.trim().take(20),
                    "currentBalance" to currentBalance.coerceAtLeast(0L),
                    "vipLevel" to vipLevel.coerceIn(1, 20),
                    "role" to if (role == "ADMIN") "ADMIN" else "USER",
                    "active" to active,
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically credits or debits a user's currentBalance inside a Firestore transaction so
     * concurrent game bets never revert Admin updates.
     */
    suspend fun adjustUserBalanceForAdmin(
        userId: String,
        amount: Long,
        isCredit: Boolean,
    ): Result<Long> {
        val path = "users/$userId"
        return try {
            requireUserId()
            require(userId.isNotBlank() && amount > 0L)
            val docRef = db.collection("users").document(userId)
            val nextBalance = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val serverCurrent = snap.getLong("currentBalance") ?: 0L
                val updated = if (isCredit) {
                    serverCurrent + amount
                } else {
                    (serverCurrent - amount).coerceAtLeast(0L)
                }
                tx.update(
                    docRef,
                    mapOf(
                        "currentBalance" to updated,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                updated
            }.await()
            Result.success(nextBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRequestStatusForAdmin(requestId: String, status: String, note: String = ""): Result<Unit> {
        val path = "requests/$requestId"
        return try {
            requireUserId()
            require(status in listOf("APPROVED", "REJECTED"))
            db.collection("requests").document(requestId).update(
                mapOf(
                    "status" to status,
                    "note" to note.trim().take(240),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addSliderForAdmin(
        title: String,
        message: String,
        imageUrl: String = "",
    ): Result<Unit> {
        val path = "sliders"
        return try {
            requireUserId()
            val payload = mapOf(
                "title" to title.trim().ifBlank { "Spin 567 Banner" }.take(80),
                "message" to message.trim().ifBlank { "Live offer on Spin 567" }.take(280),
                "imageUrl" to imageUrl.trim().take(350_000),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            db.collection(path).document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSliderForAdmin(sliderId: String, active: Boolean): Result<Unit> {
        val path = "sliders/$sliderId"
        return try {
            requireUserId()
            db.collection("sliders").document(sliderId).update("active", active).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSliderForAdmin(sliderId: String): Result<Unit> {
        val path = "sliders/$sliderId"
        return try {
            requireUserId()
            db.collection("sliders").document(sliderId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun replyChatForAdmin(chatId: String, reply: String): Result<Unit> {
        val path = "chats/$chatId"
        return try {
            requireUserId()
            db.collection("chats").document(chatId).update(
                mapOf(
                    "reply" to reply.trim().take(500),
                    "status" to "RESOLVED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addPromoForAdmin(code: String, bonusAmount: Long, usageLimit: Int): Result<Unit> {
        val cleanCode = code.trim().uppercase().take(32)
        val path = "promos/$cleanCode"
        return try {
            requireUserId()
            val payload = mapOf(
                "code" to cleanCode,
                "bonusAmount" to bonusAmount.coerceAtLeast(1L),
                "usageLimit" to usageLimit.coerceAtLeast(1),
                "usedCount" to 0,
                "active" to true,
            )
            db.collection("promos").document(cleanCode).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePromoForAdmin(promoId: String, active: Boolean): Result<Unit> {
        val path = "promos/$promoId"
        return try {
            requireUserId()
            db.collection("promos").document(promoId).update("active", active).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePromoForAdmin(promoId: String): Result<Unit> {
        val path = "promos/$promoId"
        return try {
            requireUserId()
            db.collection("promos").document(promoId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveVipTierForAdmin(level: Int, title: String, minPoints: Long, dailyBonus: Long): Result<Unit> {
        val path = "vip_tiers/vip_$level"
        return try {
            requireUserId()
            val payload = mapOf(
                "level" to level.coerceIn(1, 20),
                "title" to title.trim().take(60),
                "minPoints" to minPoints.coerceAtLeast(0L),
                "dailyBonus" to dailyBonus.coerceAtLeast(0L),
            )
            db.collection("vip_tiers").document("vip_$level").set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppConfigForAdmin(config: FsAppConfig): Result<Unit> {
        val path = "app_config/singleton"
        return try {
            requireUserId()
            val payload = mapOf(
                "maintenanceMode" to config.maintenanceMode,
                "signupBonus" to config.signupBonus.coerceAtLeast(0L),
                "minDeposit" to config.minDeposit.coerceAtLeast(1L),
                "minWithdrawal" to config.minWithdrawal.coerceAtLeast(1L),
                "supportPhone" to config.supportPhone.trim().take(40),
                "supportEmail" to config.supportEmail.trim().take(120),
                "supportTelegram" to config.supportTelegram.trim().take(80),
                "latestVersionCode" to config.latestVersionCode.coerceAtLeast(1),
                "latestVersionName" to config.latestVersionName.trim().take(30),
                "forceUpdate" to config.forceUpdate,
                "updateUrl" to config.updateUrl.trim().take(300),
                "updateNotes" to config.updateNotes.trim().take(600),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("app_config").document("singleton").set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveUpiConfigForAdmin(
        upiId: String,
        mobileNumber: String,
        qrImageData: String,
        payeeName: String = "Spin 567",
    ): Result<Unit> {
        val path = "upi_config/singleton"
        return try {
            requireUserId()
            val payload = mapOf(
                "upiId" to upiId.trim().take(120),
                "mobileNumber" to mobileNumber.trim().take(20),
                "payeeName" to payeeName.trim().ifBlank { "Spin 567" }.take(80),
                "qrImageData" to qrImageData.trim().take(350_000),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("upi_config").document("singleton").set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuickDepositAmountsForAdmin(amounts: List<Long>): Result<Unit> {
        val path = "upi_config/singleton"
        return try {
            requireUserId()
            val cleanAmounts = amounts
                .filter { it in 1L..1_000_000L }
                .distinct()
                .sorted()
                .take(30)
            val payload = mapOf(
                "quickAmounts" to cleanAmounts,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("upi_config").document("singleton").set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveRewardsTodayConfigForAdmin(config: RewardsTodayConfig): Result<Unit> {
        val path = "upi_config/rewards_today"
        return try {
            requireUserId()
            val json = config.toJsonString()
            if (json.length > 350_000) {
                return Result.failure(IllegalArgumentException("Rewards Today config exceeds Firestore size limit."))
            }
            val payload = mapOf(
                "payeeName" to "rewards_today",
                "qrImageData" to json,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("upi_config").document("rewards_today").set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveInviteRewardConfigForAdmin(config: InviteRewardConfig): Result<Unit> {
        val path = "upi_config/invite_rewards"
        return try {
            requireUserId()
            val json = config.toJsonString()
            if (json.length > 350_000) {
                return Result.failure(IllegalArgumentException("Invite Reward config exceeds Firestore size limit."))
            }
            val payload = mapOf(
                "payeeName" to "invite_rewards",
                "qrImageData" to json,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("upi_config").document("invite_rewards").set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun seedCoreCatalogForAdmin(): Result<Unit> {
        return try {
            requireUserId()
            val games = listOf(
                FsGameConfig("spin_game", "Spin Game", "Wheel", true, 10L, 2000L, "9x", "Interactive 1× to 9× Spin & Win wheel game", ""),
                FsGameConfig("lottery_game", "Lottery", "Lotto", true, 20L, 1000L, "1000x", "Golden jackpot lotto globe draw preview", ""),
                FsGameConfig("teen_patti", "Teen Patti", "Cards", true, 50L, 5000L, "50x", "Royal Indian three-card table classic", ""),
                FsGameConfig("slots_777", "777 Game", "Slots", true, 10L, 1000L, "777x", "Classic triple-seven blazing golden reels", ""),
                FsGameConfig("lotus_game", "Lotus Game", "Fish", true, 20L, 2000L, "500x", "Royal golden lotus pond fortune challenge", ""),
                FsGameConfig("aviator", "Aviator", "Crash", true, 10L, 5000L, "1000x", "High-flying crash preview with soaring multipliers", ""),
                FsGameConfig("jono_jammer", "Jono Jammer", "Slots", true, 10L, 1000L, "500x", "Rhythm-packed jungle DJ reel adventure", ""),
                FsGameConfig("cappadocia", "Cappadocia", "Fish", true, 20L, 2000L, "250x", "Soaring hot-air balloon sky challenge", ""),
                FsGameConfig("jackpot_lotto", "Jackpot", "Lotto", true, 20L, 1000L, "1000x", "Classic red & gold lotto prize machine preview", ""),
            )
            val existingGames = db.collection("games").get().await()
            val existingIds = existingGames.documents.map { it.id }.toSet()
            existingIds.let { ids ->
                games.filter { it.id !in ids }.forEach { saveGameConfigForAdmin(it) }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "games")
            Result.failure(e)
        }
    }

    // ---- Real-Time Aviator Admin Control & Live Telemetry ----

    fun observeAviatorControl(): Flow<FsAviatorControl?> = flow {
        val uid = requireUserId()
        val path = "aviator_control/config"
        emitAll(
            db.collection("aviator_control").document("config")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(FsAviatorControl::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) },
        )
    }

    suspend fun saveAviatorControlForAdmin(
        autoSmallEnabled: Boolean,
        sequenceCsv: String,
        sequenceCount: Int,
        manualCrashOverride: Double,
        manualCrashToken: Long,
        instantCrashToken: Long = 0L,
        fileName: String,
    ): Result<Unit> {
        val path = "aviator_control/config"
        return try {
            requireUserId()
            val safeCsv = sequenceCsv.take(350_000)
            val safeOverride = if (manualCrashOverride > 0.0) manualCrashOverride.coerceIn(1.01, 10_000.0) else 0.0
            val payload = mapOf(
                "autoSmallEnabled" to autoSmallEnabled,
                "sequenceCsv" to safeCsv,
                "sequenceCount" to sequenceCount.coerceIn(0, 20_000),
                "manualCrashOverride" to safeOverride,
                "manualCrashToken" to manualCrashToken.coerceAtLeast(0L),
                "instantCrashToken" to instantCrashToken.coerceAtLeast(0L),
                "fileName" to fileName.trim().take(160),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("aviator_control").document("config").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Real-Time Spin Wheel Items (Admin CRUD + Public Live Read) ----

    fun observeSpinWheelItems(): Flow<List<FsSpinWheelItem>> = flow {
        val path = "spin_wheel_items"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsSpinWheelItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filterNot { it.id == SPIN_GAME_SETTING_DOC_ID }
                        .sortedWith(compareBy<FsSpinWheelItem> { it.sortOrder }.thenBy { it.createdAt?.toDate()?.time ?: 0L })
                }
                .catch { error -> logPublicFlowError(error, OperationType.LIST, path) },
        )
    }

    fun observeSpinGameSetting(): Flow<FsSpinGameSetting> = flow {
        val path = "spin_wheel_items/$SPIN_GAME_SETTING_DOC_ID"
        emitAll(
            db.collection("spin_wheel_items")
                .document(SPIN_GAME_SETTING_DOC_ID)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) {
                        FsSpinGameSetting()
                    } else {
                        val item = snap.toObject(FsSpinWheelItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        val rawMode = item?.colorName?.trim()?.uppercase().orEmpty()
                        val mode = if (rawMode == "AUTO") "AUTO" else "MANUAL"
                        val minVal = (item?.number ?: 0).coerceIn(0, 9999)
                        val maxVal = (item?.sortOrder ?: 3).coerceIn(minVal, 9999)
                        FsSpinGameSetting(
                            mode = mode,
                            randomMin = minVal,
                            randomMax = maxVal,
                            updatedAtMillis = item?.updatedAt?.toDate()?.time ?: 0L,
                        )
                    }
                }
                .catch { error -> logPublicFlowError(error, OperationType.GET, path) },
        )
    }

    suspend fun saveSpinGameSettingForAdmin(
        mode: String,
        randomMin: Int,
        randomMax: Int,
    ): Result<Unit> {
        val path = "spin_wheel_items/$SPIN_GAME_SETTING_DOC_ID"
        return try {
            requireUserId()
            val safeMode = if (mode.equals("AUTO", ignoreCase = true)) "AUTO" else "MANUAL"
            val safeMin = randomMin.coerceIn(0, 9999)
            val safeMax = randomMax.coerceIn(safeMin, 9999)
            val payload = mapOf(
                "number" to safeMin,
                "sortOrder" to safeMax,
                "colorName" to safeMode,
                "colorHex" to "#CFG",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("spin_wheel_items").document(SPIN_GAME_SETTING_DOC_ID).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addSpinWheelItemForAdmin(
        number: Int,
        colorName: String,
        colorHex: String,
        sortOrder: Int,
    ): Result<Unit> {
        val path = "spin_wheel_items"
        return try {
            requireUserId()
            val payload = mapOf(
                "number" to number.coerceIn(0, 9999),
                "colorName" to colorName.trim().ifBlank { "Red" }.take(40),
                "colorHex" to colorHex.trim().ifBlank { "#EF4444" }.take(16),
                "sortOrder" to sortOrder.coerceAtLeast(0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection(path).document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSpinWheelItemForAdmin(
        itemId: String,
        number: Int,
        colorName: String,
        colorHex: String,
        sortOrder: Int,
    ): Result<Unit> {
        val path = "spin_wheel_items/$itemId"
        return try {
            requireUserId()
            require(itemId.isNotBlank())
            db.collection("spin_wheel_items").document(itemId).update(
                mapOf(
                    "number" to number.coerceIn(0, 9999),
                    "colorName" to colorName.trim().ifBlank { "Red" }.take(40),
                    "colorHex" to colorHex.trim().ifBlank { "#EF4444" }.take(16),
                    "sortOrder" to sortOrder.coerceAtLeast(0),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSpinWheelItemForAdmin(itemId: String): Result<Unit> {
        val path = "spin_wheel_items/$itemId"
        return try {
            requireUserId()
            require(itemId.isNotBlank())
            db.collection("spin_wheel_items").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAviatorLiveState(): Flow<FsAviatorLiveState?> = flow {
        val uid = requireUserId()
        val path = "aviator_live/state"
        emitAll(
            db.collection("aviator_live").document("state")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(FsAviatorLiveState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) },
        )
    }

    suspend fun publishAviatorLiveState(
        status: String,
        multiplier: Double,
        roundNumber: Int,
    ): Result<Unit> {
        val path = "aviator_live/state"
        return try {
            requireUserId()
            val safeStatus = when (status.uppercase()) {
                "FLYING" -> "FLYING"
                "CRASHED" -> "CRASHED"
                else -> "WAITING"
            }
            val payload = mapOf(
                "status" to safeStatus,
                "multiplier" to multiplier.coerceIn(1.00, 10_000.0),
                "roundNumber" to roundNumber.coerceAtLeast(0),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("aviator_live").document("state").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeAllAviatorBetsForAdmin(): Flow<List<FsAviatorActiveBet>> = flow {
        val uid = requireUserId()
        val path = "aviator_bets"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsAviatorActiveBet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    suspend fun upsertMyAviatorBet(
        userName: String,
        betAmount: Long,
        status: String,
        roundNumber: Int,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val path = "aviator_bets/$uid"
            val safeStatus = when (status.uppercase()) {
                "ACTIVE" -> "ACTIVE"
                "QUEUED" -> "QUEUED"
                else -> "IDLE"
            }
            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.trim().ifBlank { "Player 567" }.take(80),
                "betAmount" to betAmount.coerceIn(0L, 100_000_000L),
                "roundNumber" to roundNumber.coerceAtLeast(0),
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("aviator_bets").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "aviator_bets")
            Result.failure(e)
        }
    }

    suspend fun clearMyAviatorBet(): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("aviator_bets").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "aviator_bets")
            Result.failure(e)
        }
    }

    // ---- Pukaar Slot Machine: Disclosed RTP Config, Atomic Ledger & Immutable Audit Logs ----

    fun observePukaarConfig(): Flow<FsPukaarConfig> = flow {
        val path = "pukaar_config/singleton"
        emitAll(
            db.collection("pukaar_config").document("singleton")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) FsPukaarConfig()
                    else snap.toObject(FsPukaarConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: FsPukaarConfig()
                }
                .catch { error -> logPublicFlowError(error, OperationType.GET, path) },
        )
    }

    suspend fun savePukaarConfigForAdmin(
        targetRtpPercent: Double,
        adminEmail: String,
    ): Result<Unit> {
        val path = "pukaar_config/singleton"
        return try {
            val uid = requireUserId()
            val safeRtp = targetRtpPercent.coerceIn(70.0, 98.0)
            val safeEdge = ((100.0 - safeRtp) * 100.0).toInt() / 100.0
            val configRef = db.collection("pukaar_config").document("singleton")
            val auditRef = db.collection("admin_audit_logs").document()

            db.runTransaction { tx ->
                val prevSnap = tx.get(configRef)
                val prevRtp = prevSnap.getDouble("targetRtpPercent") ?: 92.0
                val prevEdge = prevSnap.getDouble("houseEdgePercent") ?: 8.0
                tx.set(
                    configRef,
                    mapOf(
                        "targetRtpPercent" to safeRtp,
                        "houseEdgePercent" to safeEdge,
                        "updatedBy" to adminEmail.trim().take(120),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    auditRef,
                    mapOf(
                        "adminUid" to uid,
                        "adminEmail" to adminEmail.trim().ifBlank { "admin" }.take(120),
                        "action" to "UPDATE_PUKAAR_RTP",
                        "previousValue" to "RTP=$prevRtp%, Edge=$prevEdge%",
                        "newValue" to "RTP=$safeRtp%, Edge=$safeEdge%",
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeMyPukaarStats(): Flow<FsPukaarUserStats> = flow {
        val uid = requireUserId()
        val path = "pukaar_spins"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    val rows = snap.toObjects(
                        FsPukaarSpinRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    var paidCount = 0
                    var bets = 0L
                    var payouts = 0L
                    var wins = 0
                    var losses = 0
                    for (r in rows) {
                        if (!r.isFreeRespin && r.betAmount > 0L) paidCount++
                        bets += r.betAmount.coerceAtLeast(0L)
                        payouts += r.winningAmount.coerceAtLeast(0L)
                        if (r.winningAmount > 0L || r.status == "WIN") wins++ else losses++
                    }
                    FsPukaarUserStats(
                        paidSpinCount = paidCount,
                        totalBets = bets,
                        totalPayouts = payouts,
                        winCount = wins,
                        lossCount = losses,
                    )
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeAllPukaarSpinsForAdmin(): Flow<List<FsPukaarSpinRecord>> = flow {
        val uid = requireUserId()
        val path = "pukaar_spins"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsPukaarSpinRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    fun observeAdminAuditLogsForAdmin(): Flow<List<FsAdminAuditLog>> = flow {
        val uid = requireUserId()
        val path = "admin_audit_logs"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsAdminAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) },
        )
    }

    /**
     * Atomically verifies balance and deducts Pukaar bet exactly once using an idempotent
     * immutable BET_DEBIT record inside wallet_transactions.
     */
    suspend fun placePukaarBetAtomic(
        txId: String,
        betAmount: Long,
    ): Result<Pair<Long, Long>> {
        val path = "users/pukaar_bet"
        return try {
            val uid = requireUserId()
            require(txId.isNotBlank() && betAmount > 0L) { "Invalid bet request." }
            val userRef = db.collection("users").document(uid)
            val debitDocId = "${txId}_bet"
            val debitRef = db.collection("wallet_transactions").document(debitDocId)

            val updatedBalances = db.runTransaction { tx ->
                val existingDebit = tx.get(debitRef)
                val userSnap = tx.get(userRef)
                val serverCurrent = userSnap.getLong("currentBalance") ?: 0L
                val serverWin = userSnap.getLong("winBalance") ?: 0L
                if (existingDebit.exists()) {
                    // Idempotent guard: already deducted for this spin TX
                    return@runTransaction serverCurrent to serverWin
                }
                val totalAvailable = serverCurrent + serverWin
                if (totalAvailable < betAmount) {
                    throw IllegalStateException("Insufficient balance in server wallet.")
                }
                val deductFromCurrent = minOf(serverCurrent, betAmount)
                val deductFromWin = betAmount - deductFromCurrent
                val nextCurrent = serverCurrent - deductFromCurrent
                val nextWin = serverWin - deductFromWin
                val totalAfter = nextCurrent + nextWin

                tx.update(
                    userRef,
                    mapOf(
                        "currentBalance" to nextCurrent,
                        "winBalance" to nextWin,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    debitRef,
                    mapOf(
                        "txId" to debitDocId,
                        "spinTxId" to txId,
                        "userId" to uid,
                        "type" to "BET_DEBIT",
                        "amount" to betAmount,
                        "balanceAfter" to totalAfter,
                        "gameName" to "Pukaar",
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                nextCurrent to nextWin
            }.await()
            Result.success(updatedBalances)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically settles a completed Pukaar spin:
     * - Blocks duplicate payouts if pukaar_spins/{txId} already exists.
     * - Credits winAmount to winBalance (if > 0) and writes immutable WIN_CREDIT ledger entry.
     * - Writes immutable pukaar_spins/{txId} audit record + game_history/{txId} summary.
     */
    suspend fun settlePukaarSpinAtomic(
        txId: String,
        userName: String,
        betAmount: Long,
        reelGrid: String,
        winningPayline: String,
        winningLabel: String,
        multiplier: String,
        winAmount: Long,
        isFreeRespin: Boolean,
        configuredRtp: Double,
    ): Result<Pair<Long, Long>> {
        val path = "pukaar_spins/$txId"
        return try {
            val uid = requireUserId()
            require(txId.isNotBlank()) { "Transaction ID required." }
            val safeWin = winAmount.coerceAtLeast(0L)
            val userRef = db.collection("users").document(uid)
            val spinRef = db.collection("pukaar_spins").document(txId)
            val historyRef = db.collection("game_history").document(txId)
            val creditDocId = "${txId}_win"
            val creditRef = db.collection("wallet_transactions").document(creditDocId)

            val updatedBalances = db.runTransaction { tx ->
                val existingSpin = tx.get(spinRef)
                val userSnap = tx.get(userRef)
                val serverCurrent = userSnap.getLong("currentBalance") ?: 0L
                val serverWin = userSnap.getLong("winBalance") ?: 0L
                if (existingSpin.exists()) {
                    // Duplicate payout prevention
                    return@runTransaction serverCurrent to serverWin
                }

                val nextCurrent = serverCurrent
                val nextWin = if (safeWin > 0L) serverWin + safeWin else serverWin
                val finalBalance = nextCurrent + nextWin

                if (safeWin > 0L) {
                    tx.update(
                        userRef,
                        mapOf(
                            "winBalance" to nextWin,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    tx.set(
                        creditRef,
                        mapOf(
                            "txId" to creditDocId,
                            "spinTxId" to txId,
                            "userId" to uid,
                            "type" to "WIN_CREDIT",
                            "amount" to safeWin,
                            "balanceAfter" to finalBalance,
                            "gameName" to "Pukaar",
                            "createdAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }

                val status = if (safeWin > 0L) "WIN" else "LOSS"
                tx.set(
                    spinRef,
                    mapOf(
                        "txId" to txId,
                        "userId" to uid,
                        "userName" to userName.trim().ifBlank { "Player 567" }.take(80),
                        "betAmount" to betAmount.coerceAtLeast(0L),
                        "reelGrid" to reelGrid.take(240),
                        "winningPayline" to winningPayline.ifBlank { "NONE" }.take(24),
                        "winningLabel" to winningLabel.take(40),
                        "multiplier" to multiplier.ifBlank { "1x" }.take(20),
                        "winningAmount" to safeWin,
                        "finalBalance" to finalBalance,
                        "isFreeRespin" to isFreeRespin,
                        "configuredRtp" to configuredRtp.coerceIn(70.0, 98.0),
                        "status" to status,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    historyRef,
                    mapOf(
                        "userId" to uid,
                        "userName" to userName.trim().ifBlank { "Player 567" }.take(80),
                        "gameName" to "Pukaar",
                        "betAmount" to betAmount.coerceAtLeast(0L),
                        "multiplier" to multiplier.ifBlank { "0x" }.take(20),
                        "resultAmount" to safeWin,
                        "status" to status,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                nextCurrent to nextWin
            }.await()
            Result.success(updatedBalances)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, uid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    private fun logPublicFlowError(error: Throwable, op: OperationType, path: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }
}
