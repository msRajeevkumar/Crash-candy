package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoosterType
import com.example.data.DAY_MILLIS
import com.example.data.FULL_LIVES_REFILL_COST
import com.example.data.FruityRepository
import com.example.data.LIFE_REGEN_INTERVAL_MS
import com.example.data.LevelProgress
import com.example.data.MAX_LIVES
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.game.ActiveGameState
import com.example.game.BOARD_SIZE
import com.example.game.FloatingBanner
import com.example.game.FruitType
import com.example.game.GamePhase
import com.example.game.GridPos
import com.example.game.LevelConfig
import com.example.game.LevelDefinitions
import com.example.game.Match3Engine
import com.example.game.ParticleBurst
import com.example.game.SoundManager
import com.example.game.SpecialType
import com.example.game.SwapAnimState
import com.example.game.Tile
import com.example.ui.theme.SunlitGold
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object LevelMap : AppScreen
    data class Game(val levelNumber: Int) : AppScreen
}

class FruityViewModel(
    private val repository: FruityRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?,
    private val soundManager: SoundManager,
) : ViewModel() {

    private val engine = Match3Engine()
    private var effectIdCounter = 1L
    private var hintJob: Job? = null

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Failed to load player profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val levelsState: StateFlow<UiState<List<LevelProgress>>> = repository.observeLevels(currentUserId)
        .map<List<LevelProgress>, UiState<List<LevelProgress>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Failed to load levels"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _gameState = MutableStateFlow<ActiveGameState?>(null)
    val gameState: StateFlow<ActiveGameState?> = _gameState.asStateFlow()

    private val _nextLifeInMs = MutableStateFlow<Long?>(null)
    val nextLifeInMs: StateFlow<Long?> = _nextLifeInMs.asStateFlow()

    private val _showDailyDialog = MutableStateFlow(false)
    val showDailyDialog: StateFlow<Boolean> = _showDailyDialog.asStateFlow()

    private val _showShopDialog = MutableStateFlow(false)
    val showShopDialog: StateFlow<Boolean> = _showShopDialog.asStateFlow()

    private val _showSettingsDialog = MutableStateFlow(false)
    val showSettingsDialog: StateFlow<Boolean> = _showSettingsDialog.asStateFlow()

    private val _showLivesDialog = MutableStateFlow(false)
    val showLivesDialog: StateFlow<Boolean> = _showLivesDialog.asStateFlow()

    private val _selectedMapLevel = MutableStateFlow<LevelConfig?>(null)
    val selectedMapLevel: StateFlow<LevelConfig?> = _selectedMapLevel.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfile(currentUserId, initialDisplayName)
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is UiState.Success) {
                    val p = state.data
                    if (p != null) {
                        soundManager.updateSettings(p.sfxEnabled, p.musicEnabled, p.hapticsEnabled)
                    }
                }
            }
        }
        startLifeRegenTicker()
    }

    private fun currentProfile(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    private fun currentLevels(): List<LevelProgress> =
        (levelsState.value as? UiState.Success)?.data.orEmpty()

    private fun startLifeRegenTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val profile = currentProfile() ?: continue
                if (profile.lives >= MAX_LIVES.toLong()) {
                    _nextLifeInMs.value = null
                    continue
                }
                val now = System.currentTimeMillis()
                val start = if (profile.lastLifeLostAtMs > 0L) profile.lastLifeLostAtMs else now
                val elapsed = (now - start).coerceAtLeast(0L)
                val gained = elapsed / LIFE_REGEN_INTERVAL_MS
                if (gained > 0L) {
                    val updatedLives = (profile.lives + gained).coerceAtMost(MAX_LIVES.toLong())
                    val updatedTimer = if (updatedLives >= MAX_LIVES.toLong()) 0L
                    else start + gained * LIFE_REGEN_INTERVAL_MS
                    repository.syncLives(currentUserId, updatedLives, updatedTimer)
                } else {
                    _nextLifeInMs.value = LIFE_REGEN_INTERVAL_MS - elapsed
                }
            }
        }
    }

    // ---- Navigation ----
    fun navigateToHome() {
        soundManager.playButtonClick()
        hintJob?.cancel()
        _screen.value = AppScreen.Home
        _gameState.value = null
    }

    fun navigateToLevelMap() {
        soundManager.playButtonClick()
        hintJob?.cancel()
        _screen.value = AppScreen.LevelMap
        _gameState.value = null
    }

    fun previewLevel(level: LevelConfig?) {
        if (level != null) soundManager.playButtonClick()
        _selectedMapLevel.value = level
    }

    fun startPlayCurrentUnlocked() {
        val unlocked = (currentProfile()?.unlockedLevel?.toInt() ?: 1).coerceIn(1, LevelDefinitions.levels.size)
        startLevel(unlocked)
    }

    fun startLevel(levelNumber: Int) {
        val profile = currentProfile()
        if (profile != null && profile.lives <= 0L) {
            soundManager.playInvalidSwap()
            _showLivesDialog.value = true
            return
        }
        soundManager.playButtonClick()
        _selectedMapLevel.value = null
        val config = LevelDefinitions.byNumber(levelNumber)
        val board = engine.createInitialBoard(config)
        _screen.value = AppScreen.Game(config.number)
        _gameState.value = ActiveGameState(
            level = config,
            grid = board,
            movesLeft = config.moves,
            phase = GamePhase.IDLE,
        )
        scheduleHintTimer()
    }

    // ---- Dialogs ----
    fun setDailyDialogVisible(show: Boolean) {
        soundManager.playButtonClick()
        _showDailyDialog.value = show
    }

    fun setShopDialogVisible(show: Boolean) {
        soundManager.playButtonClick()
        _showShopDialog.value = show
    }

    fun setSettingsDialogVisible(show: Boolean) {
        soundManager.playButtonClick()
        _showSettingsDialog.value = show
    }

    fun setLivesDialogVisible(show: Boolean) {
        soundManager.playButtonClick()
        _showLivesDialog.value = show
    }

    // ---- Economy & Settings ----
    fun claimDailyReward() {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val today = System.currentTimeMillis() / DAY_MILLIS
            val res = repository.claimDailyReward(currentUserId, profile, today)
            res.onSuccess { tier ->
                soundManager.playColorBomb()
                _toastMessage.tryEmit("Claimed ${tier.label}!")
            }.onFailure {
                _toastMessage.tryEmit(it.message ?: "Already claimed today!")
            }
        }
    }

    fun buyBooster(type: BoosterType) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = repository.purchaseBooster(currentUserId, profile, type)
            res.onSuccess {
                soundManager.playCoin()
                _toastMessage.tryEmit("Got +${type.packSize} ${type.title}!")
            }.onFailure {
                soundManager.playInvalidSwap()
                _toastMessage.tryEmit("Need ${type.coinCost} coins for ${type.title}")
            }
        }
    }

    fun refillLivesWithCoins() {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = repository.refillLivesWithCoins(currentUserId, profile.coins)
            res.onSuccess {
                soundManager.playCoin()
                _showLivesDialog.value = false
                _toastMessage.tryEmit("Lives refilled to $MAX_LIVES!")
            }.onFailure {
                soundManager.playInvalidSwap()
                _toastMessage.tryEmit("Need $FULL_LIVES_REFILL_COST coins to refill lives")
            }
        }
    }

    fun updateAudio(sfx: Boolean, music: Boolean, haptics: Boolean) {
        val profile = currentProfile() ?: return
        soundManager.updateSettings(sfx, music, haptics)
        viewModelScope.launch {
            repository.updateAudioSettings(currentUserId, sfx, music, haptics)
        }
    }

    // ---- Gameplay Actions ----
    fun showHintNow() {
        val state = _gameState.value ?: return
        if (state.phase != GamePhase.IDLE) return
        val hint = engine.findFirstValidMove(state.grid, state.level)
        soundManager.playButtonClick()
        _gameState.value = state.copy(hintPair = hint)
    }

    private fun scheduleHintTimer() {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(4500L)
            val state = _gameState.value ?: return@launch
            if (state.phase == GamePhase.IDLE && !state.isProcessingMove) {
                val hint = engine.findFirstValidMove(state.grid, state.level)
                _gameState.value = state.copy(hintPair = hint)
            }
        }
    }

    fun selectBooster(type: BoosterType) {
        val state = _gameState.value ?: return
        val profile = currentProfile() ?: return
        if (state.phase != GamePhase.IDLE && !(type == BoosterType.EXTRA_MOVES && state.phase == GamePhase.GAME_OVER)) {
            return
        }
        if (profile.countFor(type) <= 0L) {
            soundManager.playInvalidSwap()
            _showShopDialog.value = true
            _toastMessage.tryEmit("Out of ${type.title}! Buy more with coins.")
            return
        }
        when (type) {
            BoosterType.SHUFFLE -> applyShuffleBooster(profile)
            BoosterType.EXTRA_MOVES -> applyExtraMovesBooster(profile)
            BoosterType.HAMMER, BoosterType.BOMB, BoosterType.COLOR_BOMB -> {
                soundManager.playButtonClick()
                val next = if (state.activeBooster == type) null else type
                _gameState.value = state.copy(activeBooster = next, selectedPos = null)
            }
        }
    }

    private fun applyShuffleBooster(profile: UserProfile) {
        val state = _gameState.value ?: return
        viewModelScope.launch {
            val res = repository.consumeBooster(currentUserId, profile, BoosterType.SHUFFLE)
            if (res.isFailure) {
                _toastMessage.tryEmit("Could not use Shuffle booster")
                return@launch
            }
            soundManager.playBlast()
            val shuffled = engine.shuffleBoard(state.grid, state.level)
            _gameState.value = state.copy(
                grid = shuffled,
                selectedPos = null,
                activeBooster = null,
                hintPair = null,
                dropTrigger = state.dropTrigger + 1,
                calloutText = "SHUFFLED!",
            )
            delay(850L)
            _gameState.value?.let { cur ->
                if (cur.calloutText == "SHUFFLED!") _gameState.value = cur.copy(calloutText = null)
            }
            scheduleHintTimer()
        }
    }

    private fun applyExtraMovesBooster(profile: UserProfile) {
        val state = _gameState.value ?: return
        viewModelScope.launch {
            val res = repository.consumeBooster(currentUserId, profile, BoosterType.EXTRA_MOVES)
            if (res.isFailure) {
                _toastMessage.tryEmit("Could not use +5 Moves")
                return@launch
            }
            soundManager.playCoin()
            _gameState.value = state.copy(
                movesLeft = state.movesLeft + 5,
                phase = GamePhase.IDLE,
                activeBooster = null,
                calloutText = "+5 MOVES!",
            )
            delay(900L)
            _gameState.value?.let { cur ->
                if (cur.calloutText == "+5 MOVES!") _gameState.value = cur.copy(calloutText = null)
            }
            scheduleHintTimer()
        }
    }

    fun onCellTapped(pos: GridPos) {
        val state = _gameState.value ?: return
        if (state.phase != GamePhase.IDLE || state.isProcessingMove) return
        if (!engine.isPlayable(state.level, pos.row, pos.col)) return
        if (state.grid[pos.row][pos.col] == null) return

        // Handle active targeting booster first
        val booster = state.activeBooster
        if (booster != null) {
            triggerTargetedBooster(booster, pos)
            return
        }

        val selected = state.selectedPos
        if (selected == null) {
            soundManager.playButtonClick()
            _gameState.value = state.copy(selectedPos = pos, hintPair = null)
            return
        }
        if (selected == pos) {
            _gameState.value = state.copy(selectedPos = null)
            return
        }
        if (engine.areAdjacent(selected, pos)) {
            attemptSwap(selected, pos)
        } else {
            soundManager.playButtonClick()
            _gameState.value = state.copy(selectedPos = pos, hintPair = null)
        }
    }

    fun onSwipeSwap(from: GridPos, to: GridPos) {
        val state = _gameState.value ?: return
        if (state.phase != GamePhase.IDLE || state.isProcessingMove) return
        if (state.activeBooster != null) return
        if (!engine.isPlayable(state.level, from.row, from.col) ||
            !engine.isPlayable(state.level, to.row, to.col)
        ) return
        if (!engine.areAdjacent(from, to)) return
        attemptSwap(from, to)
    }

    private fun triggerTargetedBooster(type: BoosterType, pos: GridPos) {
        val state = _gameState.value ?: return
        val profile = currentProfile() ?: return
        hintJob?.cancel()
        viewModelScope.launch {
            val consumed = repository.consumeBooster(currentUserId, profile, type)
            if (consumed.isFailure) {
                _toastMessage.tryEmit("Booster unavailable")
                _gameState.value = state.copy(activeBooster = null)
                return@launch
            }

            val gridCopy = engine.copyGrid(state.grid)
            when (type) {
                BoosterType.HAMMER -> {
                    soundManager.playBlast()
                    val toClear = mutableSetOf(pos)
                    engine.expandSpecialChain(gridCopy, state.level, toClear)
                    _gameState.value = state.copy(
                        activeBooster = null,
                        phase = GamePhase.ANIMATING,
                        isProcessingMove = true,
                        hintPair = null,
                    )
                    runClearAndCascade(
                        grid = gridCopy,
                        toClear = toClear,
                        spawns = emptyMap(),
                        comboStart = 1,
                        movesAfter = state.movesLeft, // Boosters don't cost a move!
                        mega = false,
                        blastRow = null,
                        blastCol = null,
                    )
                }
                BoosterType.BOMB -> {
                    soundManager.playBlast()
                    val toClear = mutableSetOf<GridPos>()
                    engine.addArea(state.level, pos.row, pos.col, 1, toClear)
                    engine.expandSpecialChain(gridCopy, state.level, toClear)
                    _gameState.value = state.copy(
                        activeBooster = null,
                        phase = GamePhase.ANIMATING,
                        isProcessingMove = true,
                        hintPair = null,
                    )
                    runClearAndCascade(
                        grid = gridCopy,
                        toClear = toClear,
                        spawns = emptyMap(),
                        comboStart = 1,
                        movesAfter = state.movesLeft,
                        mega = true,
                        blastRow = null,
                        blastCol = null,
                    )
                }
                BoosterType.COLOR_BOMB -> {
                    soundManager.playColorBomb()
                    val targetFruit = gridCopy[pos.row][pos.col]?.fruit ?: FruitType.STRAWBERRY
                    val toClear = mutableSetOf(pos)
                    for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
                        if (gridCopy[r][c]?.fruit == targetFruit) toClear.add(GridPos(r, c))
                    }
                    engine.expandSpecialChain(gridCopy, state.level, toClear)
                    _gameState.value = state.copy(
                        activeBooster = null,
                        phase = GamePhase.ANIMATING,
                        isProcessingMove = true,
                        hintPair = null,
                    )
                    runClearAndCascade(
                        grid = gridCopy,
                        toClear = toClear,
                        spawns = emptyMap(),
                        comboStart = 2,
                        movesAfter = state.movesLeft,
                        mega = true,
                        blastRow = null,
                        blastCol = null,
                    )
                }
                else -> Unit
            }
        }
    }

    private fun attemptSwap(a: GridPos, b: GridPos) {
        val state = _gameState.value ?: return
        hintJob?.cancel()
        viewModelScope.launch {
            soundManager.playSwap()
            _gameState.value = state.copy(
                selectedPos = null,
                hintPair = null,
                phase = GamePhase.ANIMATING,
                isProcessingMove = true,
                swapAnim = SwapAnimState(a, b, isReverting = false),
            )
            delay(165L)

            val candidate = engine.copyGrid(state.grid)
            engine.swapInPlace(candidate, a, b)

            val specialRes = engine.resolveSpecialSwap(candidate, state.level, a, b)
            val clusters = if (specialRes == null) engine.findMatchClusters(candidate) else emptyList()

            if (specialRes == null && clusters.isEmpty()) {
                soundManager.playInvalidSwap()
                _gameState.value = (_gameState.value ?: state).copy(
                    swapAnim = SwapAnimState(a, b, isReverting = true),
                )
                delay(165L)
                _gameState.value = (_gameState.value ?: state).copy(
                    swapAnim = null,
                    phase = GamePhase.IDLE,
                    isProcessingMove = false,
                )
                scheduleHintTimer()
                return@launch
            }

            val resolution = specialRes ?: engine.resolveClusters(
                candidate,
                state.level,
                clusters,
                preferredPositions = setOf(a, b)
            )
            val newMoves = (state.movesLeft - 1).coerceAtLeast(0)
            _gameState.value = (_gameState.value ?: state).copy(
                grid = candidate,
                swapAnim = null,
                movesLeft = newMoves,
                comboCount = 1,
            )

            runClearAndCascade(
                grid = candidate,
                toClear = resolution.toClear,
                spawns = resolution.specialsToSpawn,
                comboStart = 1,
                movesAfter = newMoves,
                mega = resolution.hasMegaBlast,
                blastRow = resolution.triggeredLineRow,
                blastCol = resolution.triggeredLineCol,
            )
        }
    }

    private suspend fun runClearAndCascade(
        grid: Array<Array<Tile?>>,
        toClear: Set<GridPos>,
        spawns: Map<GridPos, Pair<FruitType, SpecialType>>,
        comboStart: Int,
        movesAfter: Int,
        mega: Boolean,
        blastRow: Int?,
        blastCol: Int?,
    ) {
        var curGrid = grid
        var curToClear = toClear
        var curSpawns = spawns
        var combo = comboStart
        var curMega = mega
        var curBlastRow = blastRow
        var curBlastCol = blastCol

        while (curToClear.isNotEmpty()) {
            val snapshot = _gameState.value ?: return
            if (curMega || curBlastRow != null || curBlastCol != null) {
                soundManager.playBlast()
            } else {
                soundManager.playMatch(combo)
            }

            // Build bursts & collected counts
            val newParticles = mutableListOf<ParticleBurst>()
            val newCollected = snapshot.collected.toMutableMap()
            var pointsEarned = 0L
            for (pos in curToClear) {
                val tile = curGrid[pos.row][pos.col] ?: continue
                newCollected[tile.fruit] = (newCollected[tile.fruit] ?: 0) + 1
                newParticles.add(
                    ParticleBurst(
                        id = effectIdCounter++,
                        row = pos.row,
                        col = pos.col,
                        color = tile.fruit.primaryColor,
                        isBig = curMega || tile.special != SpecialType.NONE
                    )
                )
                pointsEarned += if (tile.special != SpecialType.NONE) 120L else 50L
            }
            val multiplier = combo.coerceAtMost(5)
            pointsEarned = (pointsEarned * multiplier)
            val center = curToClear.first()
            val callout = when {
                curMega && curToClear.size >= 14 -> "FRUITY CRUSH!"
                combo >= 4 -> "DIVINE!"
                combo == 3 -> "TASTY!"
                combo == 2 -> "JUICY!"
                curToClear.size >= 5 -> "AWESOME!"
                else -> null
            }

            val banner = FloatingBanner(
                id = effectIdCounter++,
                text = "+$pointsEarned",
                row = center.row,
                col = center.col,
                color = if (combo >= 2) SunlitGold else androidx.compose.ui.graphics.Color.White,
                isComboCallout = combo >= 2
            )

            _gameState.value = snapshot.copy(
                clearingCells = curToClear,
                particles = newParticles,
                banners = listOf(banner),
                calloutText = callout ?: snapshot.calloutText,
                boardShakeToken = if (curMega) snapshot.boardShakeToken + 1 else snapshot.boardShakeToken,
                score = snapshot.score + pointsEarned,
                collected = newCollected,
                comboCount = combo,
                lastLineBlastRow = curBlastRow,
                lastLineBlastCol = curBlastCol,
            )

            delay(230L)

            // Remove cleared cells & place newly earned specials
            for (pos in curToClear) {
                curGrid[pos.row][pos.col] = null
            }
            for ((pos, specPair) in curSpawns) {
                curGrid[pos.row][pos.col] = Tile(
                    id = engine.nextId(),
                    fruit = specPair.first,
                    special = specPair.second,
                    row = pos.row,
                    col = pos.col,
                )
            }

            // Gravity drop & refill
            val dropped = engine.applyGravityAndRefill(curGrid, snapshot.level)
            curGrid = dropped
            val postDrop = _gameState.value ?: return
            _gameState.value = postDrop.copy(
                grid = curGrid,
                clearingCells = emptySet(),
                particles = emptyList(),
                lastLineBlastRow = null,
                lastLineBlastCol = null,
                dropTrigger = postDrop.dropTrigger + 1,
            )
            delay(240L)

            // Check cascades
            val nextClusters = engine.findMatchClusters(curGrid)
            if (nextClusters.isNotEmpty()) {
                combo++
                val nextRes = engine.resolveClusters(curGrid, snapshot.level, nextClusters)
                curToClear = nextRes.toClear
                curSpawns = nextRes.specialsToSpawn
                curMega = nextRes.hasMegaBlast
                curBlastRow = nextRes.triggeredLineRow
                curBlastCol = nextRes.triggeredLineCol
            } else {
                curToClear = emptySet()
            }
        }

        // Turn settled — evaluate win / lose / shuffle
        val settled = _gameState.value ?: return
        if (settled.areGoalsComplete()) {
            // Bonus points for leftover moves!
            val moveBonus = movesAfter * 250L
            val finalScore = settled.score + moveBonus
            val finalStars = when {
                finalScore >= settled.level.starThresholds.third -> 3
                finalScore >= settled.level.starThresholds.second -> 2
                else -> 1
            }
            val coinsEarned = settled.level.coinReward + (finalStars * 20L)
            val existing = currentLevels().firstOrNull { it.levelNumber.toInt() == settled.level.number }
            val isNewBest = finalScore > (existing?.bestScore ?: 0L)

            soundManager.playVictory()
            _gameState.value = settled.copy(
                score = finalScore,
                earnedStars = finalStars,
                earnedCoins = coinsEarned,
                isNewBest = isNewBest,
                banners = emptyList(),
                calloutText = null,
                phase = GamePhase.VICTORY,
                isProcessingMove = false,
            )

            currentProfile()?.let { profile ->
                repository.recordLevelWin(
                    userId = currentUserId,
                    profile = profile,
                    existingProgress = existing,
                    levelNumber = settled.level.number,
                    score = finalScore,
                    starsEarned = finalStars,
                    coinsEarned = coinsEarned,
                    allLevels = currentLevels(),
                    maxLevelCount = LevelDefinitions.levels.size,
                )
            }
        } else if (movesAfter <= 0) {
            soundManager.playGameOver()
            val existing = currentLevels().firstOrNull { it.levelNumber.toInt() == settled.level.number }
            _gameState.value = settled.copy(
                banners = emptyList(),
                calloutText = null,
                phase = GamePhase.GAME_OVER,
                isProcessingMove = false,
            )
            currentProfile()?.let { profile ->
                repository.recordLevelAttemptOnLoss(
                    userId = currentUserId,
                    profile = profile,
                    existingProgress = existing,
                    levelNumber = settled.level.number,
                    score = settled.score,
                    nowMs = System.currentTimeMillis(),
                )
            }
        } else {
            // Auto-shuffle if no moves remain
            var finalGrid = curGrid
            var shuffledMsg: String? = null
            if (engine.findFirstValidMove(finalGrid, settled.level) == null) {
                finalGrid = engine.shuffleBoard(finalGrid, settled.level)
                shuffledMsg = "No moves — Auto Shuffled!"
                soundManager.playSwap()
            }
            _gameState.value = settled.copy(
                grid = finalGrid,
                banners = emptyList(),
                calloutText = null,
                shuffledMessage = shuffledMsg,
                phase = GamePhase.IDLE,
                isProcessingMove = false,
            )
            if (shuffledMsg != null) {
                delay(1100L)
                _gameState.value?.let { c ->
                    if (c.shuffledMessage == shuffledMsg) {
                        _gameState.value = c.copy(shuffledMessage = null)
                    }
                }
            }
            scheduleHintTimer()
        }
    }

    override fun onCleared() {
        super.onCleared()
        hintJob?.cancel()
    }
}
