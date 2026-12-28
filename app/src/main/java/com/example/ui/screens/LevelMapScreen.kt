package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.LevelProgress
import com.example.data.UserProfile
import com.example.game.LevelConfig
import com.example.game.LevelDefinitions
import com.example.ui.components.BackdropImage
import com.example.ui.components.CoinsPill
import com.example.ui.components.FruitSprite
import com.example.ui.components.GlossyCard
import com.example.ui.components.JuicyButton
import com.example.ui.components.LivesPill
import com.example.ui.components.ModalHeaderRibbon
import com.example.ui.components.StarRatingRow
import com.example.ui.components.formatMillisTimer
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BerryPinkDark
import com.example.ui.theme.CandyWhite
import com.example.ui.theme.CocoaText
import com.example.ui.theme.CocoaTextMuted
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintDark
import com.example.ui.theme.JuicyOrange
import com.example.ui.theme.SkyAqua
import com.example.ui.theme.SunlitGold
import com.example.ui.theme.TwilightPlum

@Composable
fun LevelMapScreen(
    profile: UserProfile,
    levelsProgress: List<LevelProgress>,
    nextLifeInMs: Long?,
    previewLevel: LevelConfig?,
    onBack: () -> Unit,
    onSelectLevel: (LevelConfig) -> Unit,
    onDismissPreview: () -> Unit,
    onStartLevel: (Int) -> Unit,
    onShopClick: () -> Unit,
    onLivesClick: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val progressByNumber = levelsProgress.associateBy { it.levelNumber.toInt() }
    val unlockedMax = profile.unlockedLevel.toInt().coerceIn(1, LevelDefinitions.levels.size)
    val pulseAnim = rememberInfiniteTransition(label = "nodePulse")
    val pulse by pulseAnim.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "activeNode"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        BackdropImage(
            drawableRes = R.drawable.img_orchard_bg,
            contentDescription = "Orchard level map background"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x661C0A16), Color(0x28000000), Color(0x88160812))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .shadow(5.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xEB2C1420))
                        .border(2.dp, SunlitGold, CircleShape)
                        .testTag("map_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CandyWhite)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LivesPill(
                        lives = profile.lives.toInt(),
                        timerText = nextLifeInMs?.let { formatMillisTimer(it) },
                        onClick = onLivesClick
                    )
                    CoinsPill(coins = profile.coins, onClick = onShopClick)
                }
            }

            // Map path list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ModalHeaderRibbon(
                            title = "Orchard Map  •  ${profile.totalStars}/45 ★",
                            startColor = BerryPink,
                            endColor = JuicyOrange
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                val reversed = LevelDefinitions.levels
                itemsIndexed(reversed, key = { _, lvl -> lvl.number }) { index, lvl ->
                    val prevChapter = if (index > 0) reversed[index - 1].chapter else null
                    if (lvl.chapter != prevChapter) {
                        ChapterBanner(lvl.chapter)
                        Spacer(Modifier.height(6.dp))
                    }

                    val prog = progressByNumber[lvl.number]
                    val unlocked = lvl.number <= unlockedMax
                    val isCurrent = lvl.number == unlockedMax
                    val waveOffsets = listOf(-80.dp, -24.dp, 48.dp, 84.dp, 36.dp, -42.dp)
                    val offsetX = waveOffsets[index % waveOffsets.size]
                    val nextOffsetX = waveOffsets[(index + 1) % waveOffsets.size]

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < reversed.lastIndex) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val start = Offset(size.width / 2f + offsetX.toPx(), size.height / 2f)
                                val end = Offset(size.width / 2f + nextOffsetX.toPx(), size.height * 1.55f)
                                drawLine(
                                    color = if (lvl.number < unlockedMax) SunlitGold else CandyWhite.copy(alpha = 0.65f),
                                    start = start,
                                    end = end,
                                    strokeWidth = 10f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))
                                )
                            }
                        }

                        LevelNode(
                            level = lvl,
                            stars = prog?.stars?.toInt() ?: 0,
                            unlocked = unlocked,
                            isCurrent = isCurrent,
                            pulseScale = if (isCurrent) pulse else 1f,
                            modifier = Modifier.offset(x = offsetX),
                            onClick = { if (unlocked) onSelectLevel(lvl) }
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (previewLevel != null) {
        val prog = progressByNumber[previewLevel.number]
        LevelPreviewDialog(
            level = previewLevel,
            bestScore = prog?.bestScore ?: 0L,
            stars = prog?.stars?.toInt() ?: 0,
            onDismiss = onDismissPreview,
            onPlay = { onStartLevel(previewLevel.number) }
        )
    }
}

@Composable
private fun ChapterBanner(chapter: String) {
    val bg = when (chapter) {
        "Sunny Meadow" -> listOf(EmeraldMint, EmeraldMintDark)
        "Citrus Grove" -> listOf(JuicyOrange, Color(0xFFD94A00))
        else -> listOf(TwilightPlum, Color(0xFF471691))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(bg))
                .border(2.dp, CandyWhite.copy(alpha = 0.9f), RoundedCornerShape(18.dp))
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Text(
                text = chapter,
                color = CandyWhite,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp)
            )
        }
    }
}

@Composable
private fun LevelNode(
    level: LevelConfig,
    stars: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    pulseScale: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bgColors = when {
        !unlocked -> listOf(Color(0xFF8C8794), Color(0xFF5D5866))
        isCurrent -> listOf(BerryPink, BerryPinkDark)
        stars >= 3 -> listOf(SunlitGold, Color(0xFFD98700))
        stars >= 1 -> listOf(EmeraldMint, EmeraldMintDark)
        else -> listOf(SkyAqua, Color(0xFF0077C2))
    }

    Column(
        modifier = modifier
            .scale(pulseScale)
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("level_node_${level.number}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .shadow(if (isCurrent) 10.dp else 6.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(bgColors))
                .border(
                    width = if (isCurrent) 4.dp else 3.dp,
                    color = if (isCurrent) SunlitGold else CandyWhite,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (unlocked) {
                Text(
                    text = "${level.number}",
                    color = CandyWhite,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Level ${level.number} locked",
                    tint = CandyWhite.copy(alpha = 0.85f),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xCC2C1420))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (s in 1..3) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (s <= stars) SunlitGold else Color(0x66FFFFFF),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun LevelPreviewDialog(
    level: LevelConfig,
    bestScore: Long,
    stars: Int,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        GlossyCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModalHeaderRibbon(title = "Level ${level.number}")
                Spacer(Modifier.height(8.dp))
                Text(
                    text = level.name,
                    color = CocoaText,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                StarRatingRow(stars = stars, starSize = 30.dp)
                Spacer(Modifier.height(10.dp))

                Text(
                    text = if (bestScore > 0L) "Best Score: $bestScore  •  ${level.moves} Moves"
                    else "Target: ${level.scoreTarget} pts  •  ${level.moves} Moves",
                    color = CocoaTextMuted,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    level.goals.forEach { goal ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFFFEED6))
                                .border(2.dp, SunlitGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            FruitSprite(goal.fruit, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "×${goal.target}",
                                color = CocoaText,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Reward: +${level.coinReward} Coins & Star Bonus",
                    color = Color(0xFF9C5E00),
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.height(18.dp))
                JuicyButton(
                    text = "PLAY!",
                    icon = Icons.Rounded.PlayArrow,
                    topColor = EmeraldMint,
                    bottomColor = EmeraldMintDark,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "preview_play_button",
                    onClick = onPlay
                )
            }
        }
    }
}
