package com.example.game

object LevelDefinitions {
    private val cornerCutouts = setOf(
        GridPos(0, 0), GridPos(0, 7), GridPos(7, 0), GridPos(7, 7)
    )

    private val diamondCutouts = setOf(
        GridPos(0, 0), GridPos(0, 1), GridPos(1, 0),
        GridPos(0, 6), GridPos(0, 7), GridPos(1, 7),
        GridPos(6, 0), GridPos(7, 0), GridPos(7, 1),
        GridPos(6, 7), GridPos(7, 6), GridPos(7, 7),
    )

    private val sideNotches = setOf(
        GridPos(3, 0), GridPos(4, 0), GridPos(3, 7), GridPos(4, 7)
    )

    val levels: List<LevelConfig> = listOf(
        // Chapter 1: Sunny Meadow
        LevelConfig(
            number = 1,
            name = "Berry Meadow",
            chapter = "Sunny Meadow",
            moves = 18,
            fruitCount = 5,
            scoreTarget = 1200L,
            starThresholds = Triple(1200L, 2000L, 3000L),
            coinReward = 60L,
            goals = listOf(FruitGoal(FruitType.STRAWBERRY, 14)),
        ),
        LevelConfig(
            number = 2,
            name = "Honey Blossom",
            chapter = "Sunny Meadow",
            moves = 20,
            fruitCount = 5,
            scoreTarget = 1600L,
            starThresholds = Triple(1600L, 2600L, 3800L),
            coinReward = 70L,
            goals = listOf(FruitGoal(FruitType.ORANGE, 16), FruitGoal(FruitType.LEMON, 12)),
        ),
        LevelConfig(
            number = 3,
            name = "Dewdrop Lane",
            chapter = "Sunny Meadow",
            moves = 20,
            fruitCount = 5,
            scoreTarget = 2000L,
            starThresholds = Triple(2000L, 3200L, 4600L),
            coinReward = 80L,
            goals = listOf(FruitGoal(FruitType.APPLE, 18), FruitGoal(FruitType.STRAWBERRY, 14)),
            blockedCells = cornerCutouts,
        ),
        LevelConfig(
            number = 4,
            name = "Sweet Picnic",
            chapter = "Sunny Meadow",
            moves = 22,
            fruitCount = 5,
            scoreTarget = 2400L,
            starThresholds = Triple(2400L, 3600L, 5200L),
            coinReward = 90L,
            goals = listOf(FruitGoal(FruitType.BLUEBERRY, 20), FruitGoal(FruitType.LEMON, 16)),
        ),
        LevelConfig(
            number = 5,
            name = "Sunbeam Bridge",
            chapter = "Sunny Meadow",
            moves = 22,
            fruitCount = 5,
            scoreTarget = 3000L,
            starThresholds = Triple(3000L, 4500L, 6200L),
            coinReward = 120L,
            goals = listOf(
                FruitGoal(FruitType.STRAWBERRY, 18),
                FruitGoal(FruitType.ORANGE, 18),
            ),
            blockedCells = sideNotches,
        ),

        // Chapter 2: Citrus Grove
        LevelConfig(
            number = 6,
            name = "Tangerine Hill",
            chapter = "Citrus Grove",
            moves = 22,
            fruitCount = 6,
            scoreTarget = 2800L,
            starThresholds = Triple(2800L, 4200L, 5800L),
            coinReward = 100L,
            goals = listOf(FruitGoal(FruitType.ORANGE, 22), FruitGoal(FruitType.GRAPE, 14)),
        ),
        LevelConfig(
            number = 7,
            name = "Lemon Fizz",
            chapter = "Citrus Grove",
            moves = 24,
            fruitCount = 6,
            scoreTarget = 3200L,
            starThresholds = Triple(3200L, 4800L, 6600L),
            coinReward = 110L,
            goals = listOf(FruitGoal(FruitType.LEMON, 24), FruitGoal(FruitType.APPLE, 18)),
            blockedCells = cornerCutouts,
        ),
        LevelConfig(
            number = 8,
            name = "Orchard Fountain",
            chapter = "Citrus Grove",
            moves = 24,
            fruitCount = 6,
            scoreTarget = 3600L,
            starThresholds = Triple(3600L, 5200L, 7200L),
            coinReward = 120L,
            goals = listOf(FruitGoal(FruitType.BLUEBERRY, 22), FruitGoal(FruitType.GRAPE, 18)),
            blockedCells = setOf(GridPos(3, 3), GridPos(3, 4), GridPos(4, 3), GridPos(4, 4)),
        ),
        LevelConfig(
            number = 9,
            name = "Juicy Harvest",
            chapter = "Citrus Grove",
            moves = 25,
            fruitCount = 6,
            scoreTarget = 4000L,
            starThresholds = Triple(4000L, 5800L, 7800L),
            coinReward = 130L,
            goals = listOf(
                FruitGoal(FruitType.STRAWBERRY, 20),
                FruitGoal(FruitType.APPLE, 20),
            ),
        ),
        LevelConfig(
            number = 10,
            name = "Citrus Carnival",
            chapter = "Citrus Grove",
            moves = 26,
            fruitCount = 6,
            scoreTarget = 4600L,
            starThresholds = Triple(4600L, 6600L, 8800L),
            coinReward = 160L,
            goals = listOf(
                FruitGoal(FruitType.ORANGE, 24),
                FruitGoal(FruitType.LEMON, 22),
            ),
            blockedCells = diamondCutouts,
        ),

        // Chapter 3: Berry Twilight
        LevelConfig(
            number = 11,
            name = "Firefly Garden",
            chapter = "Berry Twilight",
            moves = 25,
            fruitCount = 6,
            scoreTarget = 4800L,
            starThresholds = Triple(4800L, 6800L, 9200L),
            coinReward = 150L,
            goals = listOf(FruitGoal(FruitType.BLUEBERRY, 26), FruitGoal(FruitType.STRAWBERRY, 22)),
            blockedCells = sideNotches,
        ),
        LevelConfig(
            number = 12,
            name = "Plum Lanterns",
            chapter = "Berry Twilight",
            moves = 26,
            fruitCount = 6,
            scoreTarget = 5200L,
            starThresholds = Triple(5200L, 7400L, 9800L),
            coinReward = 165L,
            goals = listOf(FruitGoal(FruitType.GRAPE, 28), FruitGoal(FruitType.LEMON, 20)),
            blockedCells = cornerCutouts,
        ),
        LevelConfig(
            number = 13,
            name = "Starlight Jam",
            chapter = "Berry Twilight",
            moves = 26,
            fruitCount = 6,
            scoreTarget = 5800L,
            starThresholds = Triple(5800L, 8200L, 10800L),
            coinReward = 180L,
            goals = listOf(
                FruitGoal(FruitType.STRAWBERRY, 24),
                FruitGoal(FruitType.GRAPE, 24),
            ),
        ),
        LevelConfig(
            number = 14,
            name = "Crystal Canopy",
            chapter = "Berry Twilight",
            moves = 27,
            fruitCount = 6,
            scoreTarget = 6400L,
            starThresholds = Triple(6400L, 9000L, 11800L),
            coinReward = 200L,
            goals = listOf(
                FruitGoal(FruitType.APPLE, 28),
                FruitGoal(FruitType.BLUEBERRY, 26),
            ),
            blockedCells = setOf(GridPos(2, 2), GridPos(2, 5), GridPos(5, 2), GridPos(5, 5)),
        ),
        LevelConfig(
            number = 15,
            name = "Royal Berry Gala",
            chapter = "Berry Twilight",
            moves = 28,
            fruitCount = 6,
            scoreTarget = 7200L,
            starThresholds = Triple(7200L, 10000L, 13200L),
            coinReward = 300L,
            goals = listOf(
                FruitGoal(FruitType.STRAWBERRY, 28),
                FruitGoal(FruitType.ORANGE, 24),
                FruitGoal(FruitType.GRAPE, 24),
            ),
            blockedCells = cornerCutouts,
        ),
    )

    fun byNumber(levelNumber: Int): LevelConfig =
        levels.firstOrNull { it.number == levelNumber } ?: levels.first()
}
