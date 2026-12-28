package com.example.game

import kotlin.math.abs
import kotlin.random.Random

data class MatchCluster(
    val cells: Set<GridPos>,
    val fruit: FruitType,
    val horizontalMax: Int,
    val verticalMax: Int,
    val isHorizontalDominant: Boolean,
)

data class MatchResolution(
    val toClear: Set<GridPos>,
    val specialsToSpawn: Map<GridPos, Pair<FruitType, SpecialType>>,
    val triggeredLineRow: Int? = null,
    val triggeredLineCol: Int? = null,
    val hasMegaBlast: Boolean = false,
)

class Match3Engine(private val random: Random = Random.Default) {
    private var nextTileId = 1L

    fun nextId(): Long = nextTileId++

    fun availableFruits(level: LevelConfig): List<FruitType> =
        FruitType.entries.take(level.fruitCount.coerceIn(4, FruitType.entries.size))

    fun isPlayable(level: LevelConfig, row: Int, col: Int): Boolean =
        row in 0 until BOARD_SIZE &&
            col in 0 until BOARD_SIZE &&
            GridPos(row, col) !in level.blockedCells

    fun createInitialBoard(level: LevelConfig): Array<Array<Tile?>> {
        val fruits = availableFruits(level)
        var attempts = 0
        while (attempts < 40) {
            attempts++
            val grid = Array(BOARD_SIZE) { arrayOfNulls<Tile>(BOARD_SIZE) }
            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    if (!isPlayable(level, r, c)) continue
                    val forbidden = mutableSetOf<FruitType>()
                    if (c >= 2) {
                        val f1 = grid[r][c - 1]?.fruit
                        val f2 = grid[r][c - 2]?.fruit
                        if (f1 != null && f1 == f2) forbidden.add(f1)
                    }
                    if (r >= 2) {
                        val f1 = grid[r - 1][c]?.fruit
                        val f2 = grid[r - 2][c]?.fruit
                        if (f1 != null && f1 == f2) forbidden.add(f1)
                    }
                    val pool = fruits.filterNot { it in forbidden }.ifEmpty { fruits }
                    val chosen = pool[random.nextInt(pool.size)]
                    grid[r][c] = Tile(
                        id = nextId(),
                        fruit = chosen,
                        row = r,
                        col = c,
                        fromRow = r - BOARD_SIZE / 2,
                        fromCol = c,
                    )
                }
            }
            if (findFirstValidMove(grid, level) != null) return grid
        }
        return Array(BOARD_SIZE) { r ->
            Array(BOARD_SIZE) { c ->
                if (isPlayable(level, r, c)) {
                    Tile(nextId(), fruits[(r * 2 + c) % fruits.size], row = r, col = c)
                } else null
            }
        }
    }

    fun copyGrid(grid: Array<Array<Tile?>>): Array<Array<Tile?>> =
        Array(BOARD_SIZE) { r -> Array(BOARD_SIZE) { c -> grid[r][c] } }

    fun areAdjacent(a: GridPos, b: GridPos): Boolean =
        abs(a.row - b.row) + abs(a.col - b.col) == 1

    fun swapInPlace(grid: Array<Array<Tile?>>, a: GridPos, b: GridPos) {
        val ta = grid[a.row][a.col]
        val tb = grid[b.row][b.col]
        grid[a.row][a.col] = tb?.copy(row = a.row, col = a.col, fromRow = b.row, fromCol = b.col)
        grid[b.row][b.col] = ta?.copy(row = b.row, col = b.col, fromRow = a.row, fromCol = a.col)
    }

    /**
     * Finds connected horizontal/vertical runs of 3+ identical non-ColorBomb fruits and merges overlapping runs.
     */
    fun findMatchClusters(grid: Array<Array<Tile?>>): List<MatchCluster> {
        data class Run(val cells: List<GridPos>, val fruit: FruitType, val horizontal: Boolean)

        val runs = mutableListOf<Run>()

        // Horizontal runs
        for (r in 0 until BOARD_SIZE) {
            var c = 0
            while (c < BOARD_SIZE) {
                val t = grid[r][c]
                if (t == null || t.special == SpecialType.COLOR_BOMB) {
                    c++
                    continue
                }
                var end = c + 1
                while (end < BOARD_SIZE) {
                    val nt = grid[r][end]
                    if (nt != null && nt.special != SpecialType.COLOR_BOMB && nt.fruit == t.fruit) {
                        end++
                    } else break
                }
                if (end - c >= 3) {
                    runs.add(Run((c until end).map { GridPos(r, it) }, t.fruit, true))
                }
                c = end
            }
        }

        // Vertical runs
        for (c in 0 until BOARD_SIZE) {
            var r = 0
            while (r < BOARD_SIZE) {
                val t = grid[r][c]
                if (t == null || t.special == SpecialType.COLOR_BOMB) {
                    r++
                    continue
                }
                var end = r + 1
                while (end < BOARD_SIZE) {
                    val nt = grid[end][c]
                    if (nt != null && nt.special != SpecialType.COLOR_BOMB && nt.fruit == t.fruit) {
                        end++
                    } else break
                }
                if (end - r >= 3) {
                    runs.add(Run((r until end).map { GridPos(it, c) }, t.fruit, false))
                }
                r = end
            }
        }

        if (runs.isEmpty()) return emptyList()

        // Merge intersecting runs of the same fruit
        val visited = BooleanArray(runs.size)
        val clusters = mutableListOf<MatchCluster>()
        for (i in runs.indices) {
            if (visited[i]) continue
            visited[i] = true
            val queue = ArrayDeque<Int>()
            queue.add(i)
            val cells = mutableSetOf<GridPos>()
            var hMax = 0
            var vMax = 0
            val fruit = runs[i].fruit
            while (queue.isNotEmpty()) {
                val cur = runs[queue.removeFirst()]
                cells.addAll(cur.cells)
                if (cur.horizontal) hMax = maxOf(hMax, cur.cells.size)
                else vMax = maxOf(vMax, cur.cells.size)
                for (j in runs.indices) {
                    if (!visited[j] && runs[j].fruit == fruit && runs[j].cells.any { it in cells }) {
                        visited[j] = true
                        queue.add(j)
                    }
                }
            }
            clusters.add(
                MatchCluster(
                    cells = cells,
                    fruit = fruit,
                    horizontalMax = hMax,
                    verticalMax = vMax,
                    isHorizontalDominant = hMax >= vMax,
                )
            )
        }
        return clusters
    }

    /**
     * Handles special-to-special swaps (Color Bomb, Striped, Wrapped combinations).
     */
    fun resolveSpecialSwap(
        grid: Array<Array<Tile?>>,
        level: LevelConfig,
        a: GridPos,
        b: GridPos,
    ): MatchResolution? {
        val ta = grid[a.row][a.col] ?: return null
        val tb = grid[b.row][b.col] ?: return null
        val sA = ta.special
        val sB = tb.special

        // Both are standard fruits
        if (sA == SpecialType.NONE && sB == SpecialType.NONE) return null
        // Single special + standard fruit (only Color Bomb activates immediately with a normal fruit)
        val toClear = mutableSetOf<GridPos>()
        var blastRow: Int? = null
        var blastCol: Int? = null
        var mega = false

        when {
            sA == SpecialType.COLOR_BOMB && sB == SpecialType.COLOR_BOMB -> {
                mega = true
                for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
                    if (isPlayable(level, r, c) && grid[r][c] != null) toClear.add(GridPos(r, c))
                }
            }
            sA == SpecialType.COLOR_BOMB || sB == SpecialType.COLOR_BOMB -> {
                mega = true
                val targetFruit = if (sA == SpecialType.COLOR_BOMB) tb.fruit else ta.fruit
                val otherSpecial = if (sA == SpecialType.COLOR_BOMB) sB else sA
                toClear.add(a)
                toClear.add(b)
                for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
                    val t = grid[r][c]
                    if (t != null && t.fruit == targetFruit) {
                        toClear.add(GridPos(r, c))
                        if (otherSpecial == SpecialType.STRIPED_H || otherSpecial == SpecialType.STRIPED_V) {
                            if ((r + c) % 2 == 0) addRow(level, r, toClear) else addCol(level, c, toClear)
                        } else if (otherSpecial == SpecialType.WRAPPED) {
                            addArea(level, r, c, 1, toClear)
                        }
                    }
                }
            }
            sA != SpecialType.NONE && sB != SpecialType.NONE -> {
                mega = true
                val isAStriped = sA == SpecialType.STRIPED_H || sA == SpecialType.STRIPED_V
                val isBStriped = sB == SpecialType.STRIPED_H || sB == SpecialType.STRIPED_V
                when {
                    isAStriped && isBStriped -> {
                        addRow(level, b.row, toClear)
                        addCol(level, b.col, toClear)
                        blastRow = b.row
                        blastCol = b.col
                    }
                    sA == SpecialType.WRAPPED && sB == SpecialType.WRAPPED -> {
                        addArea(level, b.row, b.col, 2, toClear)
                    }
                    else -> {
                        // Striped + Wrapped = giant 3-row & 3-column cross!
                        for (dr in -1..1) addRow(level, b.row + dr, toClear)
                        for (dc in -1..1) addCol(level, b.col + dc, toClear)
                        blastRow = b.row
                        blastCol = b.col
                    }
                }
            }
            else -> return null
        }

        expandSpecialChain(grid, level, toClear)
        return MatchResolution(toClear, emptyMap(), blastRow, blastCol, mega)
    }

    /**
     * Resolves normal match clusters into cleared cells + spawned specials + chain-triggered specials.
     */
    fun resolveClusters(
        grid: Array<Array<Tile?>>,
        level: LevelConfig,
        clusters: List<MatchCluster>,
        preferredPositions: Set<GridPos> = emptySet(),
    ): MatchResolution {
        val toClear = mutableSetOf<GridPos>()
        val spawns = mutableMapOf<GridPos, Pair<FruitType, SpecialType>>()
        var blastRow: Int? = null
        var blastCol: Int? = null
        var mega = false

        for (cluster in clusters) {
            toClear.addAll(cluster.cells)
            val spawnSpecial = when {
                cluster.horizontalMax >= 5 || cluster.verticalMax >= 5 -> SpecialType.COLOR_BOMB
                cluster.horizontalMax >= 3 && cluster.verticalMax >= 3 -> SpecialType.WRAPPED
                cluster.horizontalMax == 4 -> SpecialType.STRIPED_V
                cluster.verticalMax == 4 -> SpecialType.STRIPED_H
                else -> SpecialType.NONE
            }
            if (spawnSpecial != SpecialType.NONE) {
                val anchor = cluster.cells.firstOrNull { it in preferredPositions } ?: cluster.cells.first()
                spawns[anchor] = cluster.fruit to spawnSpecial
                if (spawnSpecial == SpecialType.COLOR_BOMB || spawnSpecial == SpecialType.WRAPPED) {
                    mega = true
                }
            }
        }

        val chain = expandSpecialChain(grid, level, toClear)
        if (chain.first != null) blastRow = chain.first
        if (chain.second != null) blastCol = chain.second
        if (chain.third) mega = true

        return MatchResolution(toClear, spawns, blastRow, blastCol, mega)
    }

    fun expandSpecialChain(
        grid: Array<Array<Tile?>>,
        level: LevelConfig,
        toClear: MutableSet<GridPos>,
    ): Triple<Int?, Int?, Boolean> {
        val processed = mutableSetOf<GridPos>()
        val queue = ArrayDeque(toClear)
        var blastRow: Int? = null
        var blastCol: Int? = null
        var mega = false

        while (queue.isNotEmpty()) {
            val pos = queue.removeFirst()
            if (!processed.add(pos)) continue
            val tile = grid[pos.row][pos.col] ?: continue
            val extras = mutableSetOf<GridPos>()
            when (tile.special) {
                SpecialType.STRIPED_H -> {
                    addRow(level, pos.row, extras)
                    blastRow = pos.row
                }
                SpecialType.STRIPED_V -> {
                    addCol(level, pos.col, extras)
                    blastCol = pos.col
                }
                SpecialType.WRAPPED -> {
                    addArea(level, pos.row, pos.col, 1, extras)
                    mega = true
                }
                SpecialType.COLOR_BOMB -> {
                    val dominant = findMostCommonFruit(grid)
                    if (dominant != null) {
                        for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
                            if (grid[r][c]?.fruit == dominant) extras.add(GridPos(r, c))
                        }
                        mega = true
                    }
                }
                SpecialType.NONE -> Unit
            }
            for (ep in extras) {
                if (toClear.add(ep)) queue.add(ep)
            }
        }
        return Triple(blastRow, blastCol, mega)
    }

    fun findMostCommonFruit(grid: Array<Array<Tile?>>): FruitType? {
        val counts = mutableMapOf<FruitType, Int>()
        for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
            val t = grid[r][c]
            if (t != null && t.special != SpecialType.COLOR_BOMB) {
                counts[t.fruit] = (counts[t.fruit] ?: 0) + 1
            }
        }
        return counts.maxByOrNull { it.value }?.key
    }

    fun applyGravityAndRefill(
        grid: Array<Array<Tile?>>,
        level: LevelConfig,
    ): Array<Array<Tile?>> {
        val fruits = availableFruits(level)
        val result = Array(BOARD_SIZE) { arrayOfNulls<Tile>(BOARD_SIZE) }
        for (c in 0 until BOARD_SIZE) {
            val playableRows = (0 until BOARD_SIZE).filter { isPlayable(level, it, c) }
            val survivors = playableRows.mapNotNull { r -> grid[r][c] }
            val targetRows = playableRows.reversed()
            val survivorsReversed = survivors.reversed()
            for (idx in targetRows.indices) {
                val destR = targetRows[idx]
                if (idx < survivorsReversed.size) {
                    val old = survivorsReversed[idx]
                    result[destR][c] = old.copy(
                        row = destR,
                        col = c,
                        fromRow = old.row,
                        fromCol = old.col,
                    )
                } else {
                    val spawnOffset = (idx - survivorsReversed.size) + 1
                    result[destR][c] = Tile(
                        id = nextId(),
                        fruit = fruits[random.nextInt(fruits.size)],
                        row = destR,
                        col = c,
                        fromRow = -spawnOffset,
                        fromCol = c,
                    )
                }
            }
        }
        return result
    }

    fun findFirstValidMove(
        grid: Array<Array<Tile?>>,
        level: LevelConfig,
    ): Pair<GridPos, GridPos>? {
        val temp = copyGrid(grid)
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                if (!isPlayable(level, r, c) || temp[r][c] == null) continue
                val neighbors = listOf(GridPos(r, c + 1), GridPos(r + 1, c))
                for (nb in neighbors) {
                    if (!isPlayable(level, nb.row, nb.col) || temp[nb.row][nb.col] == null) continue
                    val p = GridPos(r, c)
                    val sA = temp[p.row][p.col]?.special ?: SpecialType.NONE
                    val sB = temp[nb.row][nb.col]?.special ?: SpecialType.NONE
                    if (sA == SpecialType.COLOR_BOMB || sB == SpecialType.COLOR_BOMB) {
                        return p to nb
                    }
                    if (sA != SpecialType.NONE && sB != SpecialType.NONE) {
                        return p to nb
                    }
                    swapInPlace(temp, p, nb)
                    val hasMatch = findMatchClusters(temp).isNotEmpty()
                    swapInPlace(temp, p, nb)
                    if (hasMatch) return p to nb
                }
            }
        }
        return null
    }

    fun shuffleBoard(grid: Array<Array<Tile?>>, level: LevelConfig): Array<Array<Tile?>> {
        val fruits = availableFruits(level)
        val playable = mutableListOf<GridPos>()
        for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
            if (isPlayable(level, r, c) && grid[r][c] != null) playable.add(GridPos(r, c))
        }
        val specials = playable.associateWith { grid[it.row][it.col]?.special ?: SpecialType.NONE }
        repeat(20) {
            val shuffledFruits = playable.map { grid[it.row][it.col]!!.fruit }.shuffled(random)
            val candidate = Array(BOARD_SIZE) { arrayOfNulls<Tile>(BOARD_SIZE) }
            playable.forEachIndexed { idx, pos ->
                candidate[pos.row][pos.col] = Tile(
                    id = nextId(),
                    fruit = shuffledFruits[idx],
                    special = specials[pos] ?: SpecialType.NONE,
                    row = pos.row,
                    col = pos.col,
                    fromRow = pos.row - 1,
                    fromCol = pos.col,
                )
            }
            if (findMatchClusters(candidate).isEmpty() && findFirstValidMove(candidate, level) != null) {
                return candidate
            }
        }
        // Fallback: generate fresh valid board preserving playable shape
        return createInitialBoard(level).also { fresh ->
            for (pos in playable) {
                val sp = specials[pos] ?: SpecialType.NONE
                if (sp != SpecialType.NONE) {
                    fresh[pos.row][pos.col] = fresh[pos.row][pos.col]?.copy(
                        special = sp,
                        fruit = fresh[pos.row][pos.col]?.fruit ?: fruits.first()
                    )
                }
            }
        }
    }

    fun addRow(level: LevelConfig, row: Int, out: MutableSet<GridPos>) {
        if (row !in 0 until BOARD_SIZE) return
        for (c in 0 until BOARD_SIZE) {
            if (isPlayable(level, row, c)) out.add(GridPos(row, c))
        }
    }

    fun addCol(level: LevelConfig, col: Int, out: MutableSet<GridPos>) {
        if (col !in 0 until BOARD_SIZE) return
        for (r in 0 until BOARD_SIZE) {
            if (isPlayable(level, r, col)) out.add(GridPos(r, col))
        }
    }

    fun addArea(level: LevelConfig, centerR: Int, centerC: Int, radius: Int, out: MutableSet<GridPos>) {
        for (r in (centerR - radius)..(centerR + radius)) {
            for (c in (centerC - radius)..(centerC + radius)) {
                if (isPlayable(level, r, c)) out.add(GridPos(r, c))
            }
        }
    }
}
