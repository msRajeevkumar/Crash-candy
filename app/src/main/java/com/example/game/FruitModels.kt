package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.BoosterType
import com.example.ui.theme.FruitApple
import com.example.ui.theme.FruitBlueberry
import com.example.ui.theme.FruitGrape
import com.example.ui.theme.FruitLemon
import com.example.ui.theme.FruitOrange
import com.example.ui.theme.FruitStrawberry

const val BOARD_SIZE = 8

enum class FruitType(
    val displayName: String,
    val primaryColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
) {
    STRAWBERRY("Strawberry", FruitStrawberry, Color(0xFFFF8BA3), Color(0xFFA80028)),
    ORANGE("Orange", FruitOrange, Color(0xFFFFC16B), Color(0xFFBA4500)),
    LEMON("Lemon", FruitLemon, Color(0xFFFFF499), Color(0xFFB58900)),
    APPLE("Green Apple", FruitApple, Color(0xFFA5F78B), Color(0xFF1F7A0D)),
    BLUEBERRY("Blueberry", FruitBlueberry, Color(0xFF8CC4FF), Color(0xFF1246A6)),
    GRAPE("Grape", FruitGrape, Color(0xFFD699FF), Color(0xFF5A0DA6)),
}

enum class SpecialType {
    NONE,
    STRIPED_H,   // clears entire row
    STRIPED_V,   // clears entire column
    WRAPPED,     // clears 3x3 blast
    COLOR_BOMB,  // clears all fruits of swapped color
}

data class GridPos(val row: Int, val col: Int)

data class Tile(
    val id: Long,
    val fruit: FruitType,
    val special: SpecialType = SpecialType.NONE,
    val row: Int,
    val col: Int,
    val fromRow: Int = row,
    val fromCol: Int = col,
)

data class FruitGoal(
    val fruit: FruitType,
    val target: Int,
)

data class LevelConfig(
    val number: Int,
    val name: String,
    val chapter: String,
    val moves: Int,
    val fruitCount: Int, // 5 or 6
    val scoreTarget: Long,
    val starThresholds: Triple<Long, Long, Long>,
    val coinReward: Long,
    val goals: List<FruitGoal>,
    val blockedCells: Set<GridPos> = emptySet(),
)

data class ParticleBurst(
    val id: Long,
    val row: Int,
    val col: Int,
    val color: Color,
    val isBig: Boolean = false,
)

data class FloatingBanner(
    val id: Long,
    val text: String,
    val row: Int,
    val col: Int,
    val color: Color,
    val isComboCallout: Boolean = false,
)

enum class GamePhase {
    IDLE,
    ANIMATING,
    VICTORY,
    GAME_OVER,
}

data class SwapAnimState(
    val a: GridPos,
    val b: GridPos,
    val isReverting: Boolean = false,
)

data class ActiveGameState(
    val level: LevelConfig,
    val grid: Array<Array<Tile?>>,
    val score: Long = 0L,
    val movesLeft: Int = level.moves,
    val collected: Map<FruitType, Int> = emptyMap(),
    val selectedPos: GridPos? = null,
    val activeBooster: BoosterType? = null,
    val phase: GamePhase = GamePhase.IDLE,
    val comboCount: Int = 0,
    val hintPair: Pair<GridPos, GridPos>? = null,
    val clearingCells: Set<GridPos> = emptySet(),
    val swapAnim: SwapAnimState? = null,
    val dropTrigger: Int = 0,
    val particles: List<ParticleBurst> = emptyList(),
    val banners: List<FloatingBanner> = emptyList(),
    val calloutText: String? = null,
    val boardShakeToken: Int = 0,
    val earnedCoins: Long = 0L,
    val earnedStars: Int = 0,
    val isNewBest: Boolean = false,
    val shuffledMessage: String? = null,
    val isProcessingMove: Boolean = false,
    val lastLineBlastRow: Int? = null,
    val lastLineBlastCol: Int? = null,
) {
    fun currentStars(): Int = when {
        score >= level.starThresholds.third -> 3
        score >= level.starThresholds.second -> 2
        score >= level.starThresholds.first -> 1
        else -> 0
    }

    fun areGoalsComplete(): Boolean {
        val scoreOk = score >= level.scoreTarget
        val fruitsOk = level.goals.all { (collected[it.fruit] ?: 0) >= it.target }
        return scoreOk && fruitsOk
    }

    override fun equals(other: Any?): Boolean = false // Always emit fresh snapshots on updates
    override fun hashCode(): Int = System.identityHashCode(this)
}
