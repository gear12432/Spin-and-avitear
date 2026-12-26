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
    val currentBalance: Long = 1000L,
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsLobbySlider(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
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

    suspend fun upsertCurrentUserProfile(
        name: String,
        email: String,
        mobile: String,
        currentBalance: Long,
        winBalance: Long,
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val exists = docRef.get().await().exists()
            if (!exists) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "name" to name.trim().ifBlank { "Player 567" }.take(80),
                    "email" to email.trim().take(120),
                    "mobile" to mobile.trim().take(20),
                    "currentBalance" to currentBalance.coerceAtLeast(0L),
                    "winBalance" to winBalance.coerceAtLeast(0L),
                    "vipLevel" to 5,
                    "role" to "USER",
                    "active" to true,
                    "blocked" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "name" to name.trim().ifBlank { "Player 567" }.take(80),
                    "email" to email.trim().take(120),
                    "mobile" to mobile.trim().take(20),
                    "currentBalance" to currentBalance.coerceAtLeast(0L),
                    "winBalance" to winBalance.coerceAtLeast(0L),
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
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

    suspend fun submitWalletRequest(type: String, amount: Long, userName: String, note: String = ""): Result<Unit> {
        val path = "requests"
        return try {
            val uid = requireUserId()
            require(type in listOf("ADD_MONEY", "WITHDRAWAL"))
            require(amount > 0L)
            val docRef = db.collection(path).document()
            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.trim().ifBlank { "Player 567" }.take(80),
                "type" to type,
                "amount" to amount,
                "status" to "PENDING",
                "note" to note.trim().take(240),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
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

    suspend fun addSliderForAdmin(title: String, message: String): Result<Unit> {
        val path = "sliders"
        return try {
            requireUserId()
            val payload = mapOf(
                "title" to title.trim().take(80),
                "message" to message.trim().take(280),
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

    suspend fun seedCoreCatalogForAdmin(): Result<Unit> {
        return try {
            requireUserId()
            val games = listOf(
                FsGameConfig("spin_game", "Spin Game", "Wheel", true, 10L, 2000L, "9x", "Live 1× to 9× multiplier wheel"),
                FsGameConfig("lottery_game", "Lottery Game", "Lotto", true, 20L, 1000L, "1000x", "Daily jackpot lotto draw"),
                FsGameConfig("teen_patti", "Teen Patti Game", "Cards", true, 50L, 5000L, "50x", "Classic 3-card table"),
                FsGameConfig("slots_777", "777 Game", "Slots", true, 10L, 1000L, "777x", "Triple seven golden reels"),
                FsGameConfig("lotus_game", "Lotus Game", "Cards", true, 20L, 2000L, "500x", "Emerald lotus challenge"),
                FsGameConfig("aviator", "Aviator Game", "Crash", true, 10L, 5000L, "1000x", "Soaring multiplier preview"),
            )
            val existingGames = db.collection("games").get().await()
            if (existingGames.isEmpty) {
                games.forEach { saveGameConfigForAdmin(it) }
            }
            val existingSliders = db.collection("sliders").get().await()
            if (existingSliders.isEmpty) {
                addSliderForAdmin("Welcome to Spin 567", "Live: Spin Game, Lottery, Teen Patti, 777 Game, Lotus Game & Aviator!")
            }
            val configDoc = db.collection("app_config").document("singleton").get().await()
            if (!configDoc.exists()) {
                saveAppConfigForAdmin(
                    FsAppConfig(
                        id = "singleton",
                        supportPhone = "+91 98765 43210",
                        supportEmail = "support@spin567.demo",
                        supportTelegram = "@spin567_support",
                    ),
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "games")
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
}
