package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FruityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
        }
        return uid
    }

    private fun sanitizeDisplayName(raw: String?): String {
        val cleaned = raw?.trim().orEmpty().take(60)
        return if (cleaned.isNotEmpty()) cleaned else "Berry Player"
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLevels(userId: String): Flow<List<LevelProgress>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/levels"
        emitAll(
            db.collection("users").document(uid).collection("levels")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LevelProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.levelNumber }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfile(userId: String, rawDisplayName: String?): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to sanitizeDisplayName(rawDisplayName),
                    "coins" to 350L,
                    "lives" to MAX_LIVES.toLong(),
                    "lastLifeLostAtMs" to 0L,
                    "unlockedLevel" to 1L,
                    "totalStars" to 0L,
                    "totalScore" to 0L,
                    "hammerCount" to 3L,
                    "shuffleCount" to 2L,
                    "bombBoosterCount" to 2L,
                    "colorBombCount" to 1L,
                    "extraMovesCount" to 2L,
                    "dailyStreak" to 0L,
                    "lastDailyClaimDay" to 0L,
                    "sfxEnabled" to true,
                    "musicEnabled" to true,
                    "hapticsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateAudioSettings(
        userId: String,
        sfxEnabled: Boolean,
        musicEnabled: Boolean,
        hapticsEnabled: Boolean,
    ): Result<Unit> = updateProfileFields(
        userId,
        mapOf(
            "sfxEnabled" to sfxEnabled,
            "musicEnabled" to musicEnabled,
            "hapticsEnabled" to hapticsEnabled,
        )
    )

    suspend fun syncLives(
        userId: String,
        lives: Long,
        lastLifeLostAtMs: Long,
    ): Result<Unit> = updateProfileFields(
        userId,
        mapOf(
            "lives" to lives.coerceIn(0L, MAX_LIVES.toLong()),
            "lastLifeLostAtMs" to lastLifeLostAtMs.coerceAtLeast(0L),
        )
    )

    suspend fun refillLivesWithCoins(
        userId: String,
        currentCoins: Long,
    ): Result<Unit> {
        if (currentCoins < FULL_LIVES_REFILL_COST) {
            return Result.failure(IllegalStateException("Not enough coins to refill lives."))
        }
        return updateProfileFields(
            userId,
            mapOf(
                "coins" to (currentCoins - FULL_LIVES_REFILL_COST).coerceAtLeast(0L),
                "lives" to MAX_LIVES.toLong(),
                "lastLifeLostAtMs" to 0L,
            )
        )
    }

    suspend fun purchaseBooster(
        userId: String,
        profile: UserProfile,
        type: BoosterType,
    ): Result<Unit> {
        if (profile.coins < type.coinCost) {
            return Result.failure(IllegalStateException("Not enough coins!"))
        }
        val newCoins = (profile.coins - type.coinCost).coerceAtLeast(0L)
        val newCount = (profile.countFor(type) + type.packSize).coerceAtMost(999L)
        return updateProfileFields(
            userId,
            mapOf(
                "coins" to newCoins,
                type.fieldName to newCount,
            )
        )
    }

    suspend fun consumeBooster(
        userId: String,
        profile: UserProfile,
        type: BoosterType,
    ): Result<Unit> {
        val current = profile.countFor(type)
        if (current <= 0L) {
            return Result.failure(IllegalStateException("No ${type.title} boosters left."))
        }
        return updateProfileFields(
            userId,
            mapOf(
                type.fieldName to (current - 1L).coerceAtLeast(0L),
            )
        )
    }

    suspend fun claimDailyReward(
        userId: String,
        profile: UserProfile,
        todayEpochDay: Long,
    ): Result<DailyRewardTier> {
        if (!profile.canClaimDaily(todayEpochDay)) {
            return Result.failure(IllegalStateException("Daily reward already claimed today!"))
        }
        val streakDay = profile.nextDailyStreak(todayEpochDay)
        val tier = DAILY_REWARD_SCHEDULE[(streakDay - 1).coerceIn(0, DAILY_REWARD_SCHEDULE.lastIndex)]
        val updates = mutableMapOf<String, Any>(
            "coins" to (profile.coins + tier.coins).coerceAtMost(10_000_000L),
            "dailyStreak" to streakDay.toLong(),
            "lastDailyClaimDay" to todayEpochDay,
        )
        tier.booster?.let { booster ->
            updates[booster.fieldName] = (profile.countFor(booster) + tier.boosterCount).coerceAtMost(999L)
        }
        val res = updateProfileFields(userId, updates)
        return if (res.isSuccess) Result.success(tier) else Result.failure(res.exceptionOrNull()!!)
    }

    suspend fun recordLevelWin(
        userId: String,
        profile: UserProfile,
        existingProgress: LevelProgress?,
        levelNumber: Int,
        score: Long,
        starsEarned: Int,
        coinsEarned: Long,
        allLevels: List<LevelProgress>,
        maxLevelCount: Int,
    ): Result<Unit> {
        val levelDocId = "level_$levelNumber"
        val levelPath = "users/$userId/levels/$levelDocId"
        return try {
            val uid = requireUserId(userId)
            val safeStars = starsEarned.coerceIn(1, 3).toLong()
            val safeScore = score.coerceIn(0L, 10_000_000L)
            val levelRef = db.collection("users").document(uid).collection("levels").document(levelDocId)

            val newBest = maxOf(existingProgress?.bestScore ?: 0L, safeScore)
            val newStars = maxOf(existingProgress?.stars ?: 0L, safeStars)
            val newPlays = ((existingProgress?.plays ?: 0L) + 1L).coerceAtMost(1_000_000L)

            if (existingProgress == null) {
                val levelCreate = mapOf(
                    "userId" to uid,
                    "levelNumber" to levelNumber.toLong().coerceIn(1L, 30L),
                    "bestScore" to newBest,
                    "stars" to newStars,
                    "completed" to true,
                    "plays" to newPlays,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                levelRef.set(levelCreate).await()
            } else {
                levelRef.update(
                    mapOf(
                        "bestScore" to newBest,
                        "stars" to newStars,
                        "completed" to true,
                        "plays" to newPlays,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            // Recompute total stars & score across levels safely
            val starsDelta = (newStars - (existingProgress?.stars ?: 0L)).coerceAtLeast(0L)
            val scoreDelta = (newBest - (existingProgress?.bestScore ?: 0L)).coerceAtLeast(0L)
            val computedTotalStars = (allLevels.sumOf { it.stars } + starsDelta).coerceIn(0L, 90L)
            val computedTotalScore = (allLevels.sumOf { it.bestScore } + scoreDelta).coerceIn(0L, 100_000_000L)
            val nextUnlocked = maxOf(
                profile.unlockedLevel,
                (levelNumber + 1L).coerceAtMost(maxLevelCount.toLong())
            ).coerceIn(1L, 30L)

            updateProfileFields(
                uid,
                mapOf(
                    "coins" to (profile.coins + coinsEarned).coerceAtMost(10_000_000L),
                    "unlockedLevel" to nextUnlocked,
                    "totalStars" to computedTotalStars,
                    "totalScore" to computedTotalScore,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, levelPath)
            Result.failure(e)
        }
    }

    suspend fun recordLevelAttemptOnLoss(
        userId: String,
        profile: UserProfile,
        existingProgress: LevelProgress?,
        levelNumber: Int,
        score: Long,
        nowMs: Long,
    ): Result<Unit> {
        val levelDocId = "level_$levelNumber"
        val levelPath = "users/$userId/levels/$levelDocId"
        return try {
            val uid = requireUserId(userId)
            val levelRef = db.collection("users").document(uid).collection("levels").document(levelDocId)
            val safeScore = score.coerceIn(0L, 10_000_000L)
            val newBest = maxOf(existingProgress?.bestScore ?: 0L, safeScore)
            val newPlays = ((existingProgress?.plays ?: 0L) + 1L).coerceAtMost(1_000_000L)
            if (existingProgress == null) {
                levelRef.set(
                    mapOf(
                        "userId" to uid,
                        "levelNumber" to levelNumber.toLong().coerceIn(1L, 30L),
                        "bestScore" to newBest,
                        "stars" to 0L,
                        "completed" to false,
                        "plays" to newPlays,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                levelRef.update(
                    mapOf(
                        "bestScore" to newBest,
                        "plays" to newPlays,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            val newLives = (profile.lives - 1L).coerceAtLeast(0L)
            val newTimer = if (profile.lives >= MAX_LIVES.toLong() || profile.lastLifeLostAtMs == 0L) {
                nowMs
            } else {
                profile.lastLifeLostAtMs
            }
            updateProfileFields(
                uid,
                mapOf(
                    "lives" to newLives,
                    "lastLifeLostAtMs" to newTimer,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, levelPath)
            Result.failure(e)
        }
    }

    private suspend fun updateProfileFields(
        userId: String,
        fields: Map<String, Any>,
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val payload = HashMap(fields)
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
