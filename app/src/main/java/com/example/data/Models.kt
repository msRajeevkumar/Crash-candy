package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class BoosterType(
    val title: String,
    val shortLabel: String,
    val description: String,
    val coinCost: Long,
    val packSize: Long,
    val fieldName: String,
) {
    HAMMER(
        title = "Lollipop Smash",
        shortLabel = "Smash",
        description = "Crush any single fruit on the board!",
        coinCost = 120L,
        packSize = 2L,
        fieldName = "hammerCount"
    ),
    BOMB(
        title = "Juice Bomb",
        shortLabel = "Bomb",
        description = "Blast a juicy 3×3 area around any fruit!",
        coinCost = 160L,
        packSize = 1L,
        fieldName = "bombBoosterCount"
    ),
    SHUFFLE(
        title = "Fruit Shuffle",
        shortLabel = "Shuffle",
        description = "Mix up every fruit for fresh combos!",
        coinCost = 100L,
        packSize = 2L,
        fieldName = "shuffleCount"
    ),
    COLOR_BOMB(
        title = "Disco Berry",
        shortLabel = "Disco",
        description = "Drop a Rainbow Berry to wipe one color!",
        coinCost = 220L,
        packSize = 1L,
        fieldName = "colorBombCount"
    ),
    EXTRA_MOVES(
        title = "+5 Moves",
        shortLabel = "+5 Moves",
        description = "Add 5 extra moves mid-game anytime!",
        coinCost = 150L,
        packSize = 1L,
        fieldName = "extraMovesCount"
    ),
}

data class DailyRewardTier(
    val day: Int,
    val coins: Long,
    val booster: BoosterType? = null,
    val boosterCount: Long = 0L,
    val label: String
)

val DAILY_REWARD_SCHEDULE = listOf(
    DailyRewardTier(1, 100L, null, 0L, "100 Coins"),
    DailyRewardTier(2, 150L, BoosterType.HAMMER, 1L, "150 + Smash"),
    DailyRewardTier(3, 200L, BoosterType.SHUFFLE, 1L, "200 + Shuffle"),
    DailyRewardTier(4, 250L, BoosterType.BOMB, 1L, "250 + Bomb"),
    DailyRewardTier(5, 300L, BoosterType.EXTRA_MOVES, 1L, "300 + 5 Moves"),
    DailyRewardTier(6, 400L, BoosterType.COLOR_BOMB, 1L, "400 + Disco"),
    DailyRewardTier(7, 750L, BoosterType.BOMB, 2L, "750 + 2 Bombs"),
)

const val MAX_LIVES = 5
const val LIFE_REGEN_INTERVAL_MS = 20L * 60L * 1000L // 20 minutes per life
const val FULL_LIVES_REFILL_COST = 180L
const val DAY_MILLIS = 86_400_000L

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Berry Player",
    val coins: Long = 350L,
    val lives: Long = MAX_LIVES.toLong(),
    val lastLifeLostAtMs: Long = 0L,
    val unlockedLevel: Long = 1L,
    val totalStars: Long = 0L,
    val totalScore: Long = 0L,
    val hammerCount: Long = 3L,
    val shuffleCount: Long = 2L,
    val bombBoosterCount: Long = 2L,
    val colorBombCount: Long = 1L,
    val extraMovesCount: Long = 2L,
    val dailyStreak: Long = 0L,
    val lastDailyClaimDay: Long = 0L,
    val sfxEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun countFor(type: BoosterType): Long = when (type) {
        BoosterType.HAMMER -> hammerCount
        BoosterType.BOMB -> bombBoosterCount
        BoosterType.SHUFFLE -> shuffleCount
        BoosterType.COLOR_BOMB -> colorBombCount
        BoosterType.EXTRA_MOVES -> extraMovesCount
    }

    fun canClaimDaily(todayEpochDay: Long = System.currentTimeMillis() / DAY_MILLIS): Boolean =
        todayEpochDay > lastDailyClaimDay

    fun nextDailyStreak(todayEpochDay: Long = System.currentTimeMillis() / DAY_MILLIS): Int {
        if (!canClaimDaily(todayEpochDay)) return dailyStreak.toInt().coerceIn(1, 7)
        return if (lastDailyClaimDay == todayEpochDay - 1L) {
            ((dailyStreak % 7L) + 1L).toInt()
        } else {
            1
        }
    }
}

@Keep
@IgnoreExtraProperties
data class LevelProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val levelNumber: Long = 1L,
    val bestScore: Long = 0L,
    val stars: Long = 0L,
    val completed: Boolean = false,
    val plays: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
