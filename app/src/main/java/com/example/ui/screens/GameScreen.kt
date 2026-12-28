package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlusOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BoosterType
import com.example.data.UserProfile
import com.example.game.ActiveGameState
import com.example.game.BOARD_SIZE
import com.example.game.GamePhase
import com.example.game.GridPos
import com.example.game.ParticleBurst
import com.example.ui.components.BackdropImage
import com.example.ui.components.FruitSprite
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BerryPinkDark
import com.example.ui.theme.BoardCellDark
import com.example.ui.theme.BoardCellLight
import com.example.ui.theme.BoardFrameBorder
import com.example.ui.theme.CandyWhite
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintDark
import com.example.ui.theme.JuicyOrange
import com.example.ui.theme.SkyAqua
import com.example.ui.theme.SunlitGold
import com.example.ui.theme.TwilightPlum
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameScreen(
    gameState: ActiveGameState,
    profile: UserProfile,
    onCellTapped: (GridPos) -> Unit,
    onSwipeSwap: (GridPos, GridPos) -> Unit,
    onBoosterSelected: (BoosterType) -> Unit,
    onHintClick: () -> Unit,
    onPauseClick: () -> Unit,
    onNextLevel: () -> Unit,
    onReplayLevel: () -> Unit,
    onBackToMap: () -> Unit,
    onUseExtraMovesRescue: () -> Unit,
    showPauseDialog: Boolean,
    onDismissPause: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    BackHandler {
        if (gameState.phase == GamePhase.IDLE || gameState.phase == GamePhase.ANIMATING) {
            onPauseClick()
        } else {
            onBackToMap()
        }
    }

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(gameState.boardShakeToken) {
        if (gameState.boardShakeToken > 0) {
            listOf(-12f, 12f, -8f, 8f, -4f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(35))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BackdropImage(
            drawableRes = R.drawable.img_board_bg,
            contentDescription = "Twilight orchard game background"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x6606181B), Color(0x22000000), Color(0x99061619))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Game HUD
            GameHudHeader(
                gameState = gameState,
                onHintClick = onHintClick,
                onPauseClick = onPauseClick
            )

            // Active Booster Targeting Hint Banner
            AnimatedVisibility(
                visible = gameState.activeBooster != null || gameState.shuffledMessage != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                val bannerText = when {
                    gameState.shuffledMessage != null -> gameState.shuffledMessage
                    gameState.activeBooster == BoosterType.HAMMER -> "Tap any fruit to SMASH it!"
                    gameState.activeBooster == BoosterType.BOMB -> "Tap any spot to blast a 3×3 Juice Bomb!"
                    gameState.activeBooster == BoosterType.COLOR_BOMB -> "Tap any fruit to clear ALL of that color!"
                    else -> ""
                }
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(BerryPink, JuicyOrange)))
                        .border(2.dp, CandyWhite, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = bannerText,
                        color = CandyWhite,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Center Interactive Match-3 Board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Match3Board(
                    gameState = gameState,
                    shakeOffsetPx = shakeOffset.value,
                    onCellTapped = onCellTapped,
                    onSwipeSwap = onSwipeSwap
                )

                // Big Combo Callout ("JUICY!", "TASTY!", "DIVINE!", "FRUITY CRUSH!")
                androidx.compose.animation.AnimatedVisibility(
                    visible = gameState.calloutText != null,
                    enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    Text(
                        text = gameState.calloutText.orEmpty(),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 36.sp,
                            brush = Brush.verticalGradient(
                                listOf(CandyWhite, SunlitGold, JuicyOrange)
                            ),
                            shadow = Shadow(
                                color = BerryPinkDark,
                                offset = Offset(0f, 5f),
                                blurRadius = 10f
                            )
                        )
                    )
                }
            }

            // Bottom Booster Dock
            BoosterDock(
                profile = profile,
                activeBooster = gameState.activeBooster,
                onBoosterSelected = onBoosterSelected
            )
        }
    }

    // Overlays: Pause / Victory / Game Over
    if (showPauseDialog) {
        PauseDialog(
            levelNumber = gameState.level.number,
            onResume = onDismissPause,
            onRestart = {
                onDismissPause()
                onReplayLevel()
            },
            onSettings = {
                onDismissPause()
                onSettingsClick()
            },
            onMap = {
                onDismissPause()
                onBackToMap()
            }
        )
    }

    if (gameState.phase == GamePhase.VICTORY) {
        VictoryDialog(
            level = gameState.level,
            score = gameState.score,
            stars = gameState.earnedStars,
            coinsEarned = gameState.earnedCoins,
            isNewBest = gameState.isNewBest,
            hasNextLevel = gameState.level.number < 15,
            onNextLevel = onNextLevel,
            onReplay = onReplayLevel,
            onMap = onBackToMap
        )
    }

    if (gameState.phase == GamePhase.GAME_OVER) {
        GameOverDialog(
            level = gameState.level,
            score = gameState.score,
            extraMovesCount = profile.extraMovesCount,
            onRescueExtraMoves = onUseExtraMovesRescue,
            onRetry = onReplayLevel,
            onMap = onBackToMap
        )
    }
}

@Composable
private fun GameHudHeader(
    gameState: ActiveGameState,
    onHintClick: () -> Unit,
    onPauseClick: () -> Unit,
) {
    val lowMoves = gameState.movesLeft <= 5
    val pulseTransition = rememberInfiniteTransition(label = "movesPulse")
    val movesScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (lowMoves) 1.12f else 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "lowMoves"
    )
    val maxThreshold = gameState.level.starThresholds.third.coerceAtLeast(1L)
    val progress = (gameState.score.toFloat() / maxThreshold.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(progress, tween(300), label = "scoreBar")
    val earnedStars = gameState.currentStars()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xE8133238))
            .border(2.5.dp, BoardFrameBorder, RoundedCornerShape(24.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Moves badge
            Column(
                modifier = Modifier
                    .scale(movesScale)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            if (lowMoves) listOf(BerryPink, BerryPinkDark)
                            else listOf(EmeraldMint, EmeraldMintDark)
                        )
                    )
                    .border(2.dp, CandyWhite, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${gameState.movesLeft}",
                    color = CandyWhite,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp)
                )
                Text(
                    text = "MOVES",
                    color = CandyWhite.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                )
            }

            // Center Level + Goals
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "LVL ${gameState.level.number}  •  ${gameState.score} pts",
                    color = SunlitGold,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    gameState.level.goals.forEach { goal ->
                        val got = gameState.collected[goal.fruit] ?: 0
                        val rem = (goal.target - got).coerceAtLeast(0)
                        val done = rem == 0
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (done) Color(0x8819C37D) else Color(0x66000000))
                                .border(1.5.dp, if (done) EmeraldMint else CandyWhite.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FruitSprite(goal.fruit, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(3.dp))
                            if (done) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Goal complete",
                                    tint = CandyWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = "$rem",
                                    color = CandyWhite,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            // Hint & Pause actions (48dp touch targets)
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = onHintClick,
                    modifier = Modifier.testTag("hint_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF285E67))
                            .border(1.5.dp, SunlitGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Lightbulb,
                            contentDescription = "Show hint",
                            tint = SunlitGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onPauseClick,
                    modifier = Modifier.testTag("pause_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF285E67))
                            .border(1.5.dp, CandyWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Pause,
                            contentDescription = "Pause game",
                            tint = CandyWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Score progress bar with live 3-star milestones
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x88081C20))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(listOf(EmeraldMint, SunlitGold, BerryPink))
                        )
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (i in 1..3) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (i <= earnedStars) SunlitGold else Color(0x55FFFFFF),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Match3Board(
    gameState: ActiveGameState,
    shakeOffsetPx: Float,
    onCellTapped: (GridPos) -> Unit,
    onSwipeSwap: (GridPos, GridPos) -> Unit,
) {
    val density = LocalDensity.current
    val hintPulseTransition = rememberInfiniteTransition(label = "hintGlow")
    val hintScale by hintPulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
        label = "hintScale"
    )

    // Particle burst progress driver
    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(gameState.particles) {
        if (gameState.particles.isNotEmpty()) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, tween(260))
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .offset { IntOffset(shakeOffsetPx.roundToInt(), 0) }
            .shadow(14.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xD90A2226))
            .border(3.5.dp, BoardFrameBorder, RoundedCornerShape(22.dp))
            .padding(6.dp)
    ) {
        val boardPx = with(density) { maxWidth.toPx() }
        val cellPx = boardPx / BOARD_SIZE
        val cellDp = maxWidth / BOARD_SIZE

        // Track drag start for smooth swipe-to-swap
        var dragStartCell by remember { mutableStateOf<GridPos?>(null) }
        var dragAccum by remember { mutableStateOf(Offset.Zero) }
        var dragFired by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("match3_board")
                .pointerInput(gameState.phase, gameState.isProcessingMove, gameState.activeBooster) {
                    detectTapGestures { offset ->
                        val col = (offset.x / cellPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                        val row = (offset.y / cellPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                        onCellTapped(GridPos(row, col))
                    }
                }
                .pointerInput(gameState.phase, gameState.isProcessingMove, gameState.activeBooster) {
                    detectDragGestures(
                        onDragStart = { start ->
                            val col = (start.x / cellPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                            val row = (start.y / cellPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                            dragStartCell = GridPos(row, col)
                            dragAccum = Offset.Zero
                            dragFired = false
                        },
                        onDragCancel = {
                            dragStartCell = null
                            dragFired = false
                        },
                        onDragEnd = {
                            dragStartCell = null
                            dragFired = false
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val start = dragStartCell ?: return@detectDragGestures
                            if (dragFired) return@detectDragGestures
                            dragAccum += dragAmount
                            val threshold = cellPx * 0.28f
                            if (abs(dragAccum.x) > threshold || abs(dragAccum.y) > threshold) {
                                dragFired = true
                                val target = if (abs(dragAccum.x) > abs(dragAccum.y)) {
                                    GridPos(start.row, start.col + if (dragAccum.x > 0) 1 else -1)
                                } else {
                                    GridPos(start.row + if (dragAccum.y > 0) 1 else -1, start.col)
                                }
                                if (target.row in 0 until BOARD_SIZE && target.col in 0 until BOARD_SIZE) {
                                    onSwipeSwap(start, target)
                                }
                            }
                        }
                    )
                }
        ) {
            // Checkerboard cells
            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    val pos = GridPos(r, c)
                    if (pos in gameState.level.blockedCells) continue
                    val isSelected = gameState.selectedPos == pos
                    val isHint = gameState.hintPair?.let { it.first == pos || it.second == pos } == true
                    val cellColor = if ((r + c) % 2 == 0) BoardCellLight else BoardCellDark
                    Box(
                        modifier = Modifier
                            .offset(x = cellDp * c, y = cellDp * r)
                            .size(cellDp)
                            .padding(1.5.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isSelected -> SunlitGold.copy(alpha = 0.45f)
                                    isHint -> EmeraldMint.copy(alpha = 0.38f)
                                    else -> cellColor
                                }
                            )
                            .then(
                                if (isSelected) Modifier.border(2.5.dp, SunlitGold, RoundedCornerShape(10.dp))
                                else if (isHint) Modifier.border(2.dp, EmeraldMint, RoundedCornerShape(10.dp))
                                else Modifier
                            )
                    )
                }
            }

            // Active line blast laser beam flash
            if (gameState.lastLineBlastRow != null) {
                Box(
                    modifier = Modifier
                        .offset(y = cellDp * gameState.lastLineBlastRow)
                        .fillMaxWidth()
                        .height(cellDp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, SunlitGold.copy(alpha = 0.85f), CandyWhite, SunlitGold.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                )
            }
            if (gameState.lastLineBlastCol != null) {
                Box(
                    modifier = Modifier
                        .offset(x = cellDp * gameState.lastLineBlastCol)
                        .width(cellDp)
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, SunlitGold.copy(alpha = 0.85f), CandyWhite, SunlitGold.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                )
            }

            // Fruit tiles with drop + swap + clear pop animations
            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    val tile = gameState.grid[r][c] ?: continue
                    key(tile.id) {
                        val pos = GridPos(r, c)
                        val isClearing = pos in gameState.clearingCells
                        val isSelected = gameState.selectedPos == pos
                        val isHint = gameState.hintPair?.let { it.first == pos || it.second == pos } == true

                        // Drop offset calculation
                        val animOffsetY = remember(tile.id) { Animatable((tile.fromRow - tile.row) * cellPx) }
                        LaunchedEffect(tile.row, tile.id, gameState.dropTrigger) {
                            animOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }

                        // Swap displacement calculation
                        var swapDx = 0f
                        var swapDy = 0f
                        gameState.swapAnim?.let { sa ->
                            if (sa.a == pos && !sa.isReverting) {
                                swapDx = (sa.b.col - sa.a.col) * cellPx
                                swapDy = (sa.b.row - sa.a.row) * cellPx
                            } else if (sa.b == pos && !sa.isReverting) {
                                swapDx = (sa.a.col - sa.b.col) * cellPx
                                swapDy = (sa.a.row - sa.b.row) * cellPx
                            }
                        }
                        val animSwapX by animateFloatAsState(swapDx, tween(150), label = "sx")
                        val animSwapY by animateFloatAsState(swapDy, tween(150), label = "sy")

                        val clearScale by animateFloatAsState(
                            targetValue = if (isClearing) 0.1f else 1f,
                            animationSpec = tween(220),
                            label = "clearScale"
                        )
                        val clearAlpha by animateFloatAsState(
                            targetValue = if (isClearing) 0f else 1f,
                            animationSpec = tween(220),
                            label = "clearAlpha"
                        )
                        val displayScale = when {
                            isClearing -> clearScale
                            isSelected -> 1.14f
                            isHint -> hintScale
                            else -> 1f
                        }

                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (c * cellPx + animSwapX).roundToInt(),
                                        y = (r * cellPx + animOffsetY.value + animSwapY).roundToInt()
                                    )
                                }
                                .size(cellDp)
                                .scale(displayScale)
                                .alpha(clearAlpha)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            FruitSprite(
                                fruit = tile.fruit,
                                special = tile.special,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Juice Splash Particle Bursts
            if (gameState.particles.isNotEmpty()) {
                val p = burstProgress.value
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawParticleBursts(gameState.particles, cellPx, p)
                }
            }

            // Floating Score Popups
            gameState.banners.forEach { banner ->
                key(banner.id) {
                    val rise = remember { Animatable(0f) }
                    LaunchedEffect(banner.id) {
                        rise.animateTo(-42f, tween(360))
                    }
                    Text(
                        text = banner.text,
                        color = banner.color,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (banner.isComboCallout) 22.sp else 17.sp,
                            fontWeight = FontWeight.Bold,
                            shadow = Shadow(Color(0xCC000000), Offset(0f, 3f), 6f)
                        ),
                        modifier = Modifier.offset {
                            IntOffset(
                                x = ((banner.col * cellPx) - 10f).roundToInt().coerceAtLeast(8),
                                y = ((banner.row * cellPx) + rise.value).roundToInt().coerceAtLeast(4)
                            )
                        }
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawParticleBursts(
    particles: List<ParticleBurst>,
    cellPx: Float,
    progress: Float,
) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    for (burst in particles) {
        val cx = (burst.col + 0.5f) * cellPx
        val cy = (burst.row + 0.5f) * cellPx
        val count = if (burst.isBig) 10 else 6
        val maxDist = cellPx * (if (burst.isBig) 1.25f else 0.78f)
        for (i in 0 until count) {
            val angle = (i * (360f / count) + (burst.id % 37)) * PI / 180.0
            val dist = maxDist * progress
            val px = cx + (cos(angle) * dist).toFloat()
            val py = cy + (sin(angle) * dist).toFloat()
            val r = (cellPx * if (burst.isBig) 0.14f else 0.10f) * (1f - progress * 0.55f)
            drawCircle(
                color = burst.color.copy(alpha = alpha),
                radius = r.coerceAtLeast(2f),
                center = Offset(px, py)
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.8f),
                radius = (r * 0.45f).coerceAtLeast(1f),
                center = Offset(px - r * 0.2f, py - r * 0.2f)
            )
        }
    }
}

@Composable
private fun BoosterDock(
    profile: UserProfile,
    activeBooster: BoosterType?,
    onBoosterSelected: (BoosterType) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xEB133238))
            .border(2.5.dp, BoardFrameBorder, RoundedCornerShape(24.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BoosterButton(
            type = BoosterType.HAMMER,
            icon = Icons.Rounded.Hardware,
            color = BerryPink,
            count = profile.hammerCount,
            selected = activeBooster == BoosterType.HAMMER,
            onClick = { onBoosterSelected(BoosterType.HAMMER) }
        )
        BoosterButton(
            type = BoosterType.BOMB,
            icon = Icons.Rounded.LocalFireDepartment,
            color = JuicyOrange,
            count = profile.bombBoosterCount,
            selected = activeBooster == BoosterType.BOMB,
            onClick = { onBoosterSelected(BoosterType.BOMB) }
        )
        BoosterButton(
            type = BoosterType.SHUFFLE,
            icon = Icons.Rounded.Shuffle,
            color = SkyAqua,
            count = profile.shuffleCount,
            selected = false,
            onClick = { onBoosterSelected(BoosterType.SHUFFLE) }
        )
        BoosterButton(
            type = BoosterType.COLOR_BOMB,
            icon = Icons.Rounded.AutoAwesome,
            color = TwilightPlum,
            count = profile.colorBombCount,
            selected = activeBooster == BoosterType.COLOR_BOMB,
            onClick = { onBoosterSelected(BoosterType.COLOR_BOMB) }
        )
        BoosterButton(
            type = BoosterType.EXTRA_MOVES,
            icon = Icons.Rounded.PlusOne,
            color = EmeraldMint,
            count = profile.extraMovesCount,
            selected = false,
            onClick = { onBoosterSelected(BoosterType.EXTRA_MOVES) }
        )
    }
}

@Composable
private fun BoosterButton(
    type: BoosterType,
    icon: ImageVector,
    color: Color,
    count: Long,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag("booster_${type.name.lowercase()}")
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp)
    ) {
        Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(if (selected) 8.dp else 4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (selected) 3.5.dp else 2.dp,
                        color = if (selected) SunlitGold else CandyWhite,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = type.title,
                    tint = CandyWhite,
                    modifier = Modifier.size(23.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (count > 0) SunlitGold else BerryPinkDark)
                    .border(1.5.dp, CandyWhite, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (count > 0) "$count" else "+",
                    color = if (count > 0) Color(0xFF3E1800) else CandyWhite,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                )
            }
        }
        Text(
            text = type.shortLabel,
            color = CandyWhite,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            maxLines = 1
        )
    }
}
