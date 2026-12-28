package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.game.FruitType
import com.example.game.LevelDefinitions
import com.example.game.SpecialType
import com.example.ui.components.BackdropImage
import com.example.ui.components.CoinsPill
import com.example.ui.components.FruitSprite
import com.example.ui.components.FruityLogoTitle
import com.example.ui.components.JuicyButton
import com.example.ui.components.LivesPill
import com.example.ui.components.StarsPill
import com.example.ui.components.formatMillisTimer
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BerryPinkDark
import com.example.ui.theme.CandyWhite
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintDark
import com.example.ui.theme.JuicyOrange
import com.example.ui.theme.JuicyOrangeDark
import com.example.ui.theme.SkyAqua
import com.example.ui.theme.SkyAquaDark
import com.example.ui.theme.SunlitGold
import com.example.ui.theme.TwilightPlum
import com.example.ui.theme.TwilightPlumDark

@Composable
fun HomeScreen(
    profile: UserProfile,
    nextLifeInMs: Long?,
    onPlayClick: () -> Unit,
    onMapClick: () -> Unit,
    onDailyClick: () -> Unit,
    onShopClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLivesClick: () -> Unit,
) {
    val floatAnim = rememberInfiniteTransition(label = "homePulse")
    val bob by floatAnim.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoBob"
    )
    val playPulse by floatAnim.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "playPulse"
    )
    val canClaimDaily = profile.canClaimDaily()
    val unlocked = profile.unlockedLevel.toInt().coerceIn(1, LevelDefinitions.levels.size)
    val levelInfo = LevelDefinitions.byNumber(unlocked)

    Box(modifier = Modifier.fillMaxSize()) {
        BackdropImage(
            drawableRes = R.drawable.img_orchard_bg,
            contentDescription = "Fruity Crash sunny orchard"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x55200B18), Color(0x11000000), Color(0x9E1C0A15))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Economy HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    LivesPill(
                        lives = profile.lives.toInt(),
                        timerText = nextLifeInMs?.let { formatMillisTimer(it) },
                        onClick = onLivesClick
                    )
                    CoinsPill(coins = profile.coins, onClick = onShopClick)
                    StarsPill(stars = profile.totalStars)
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xEB2C1420))
                        .border(2.dp, SunlitGold, CircleShape)
                        .testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = CandyWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Centerpiece Logo & Floating Fruits
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset(y = bob.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    FruitSprite(FruitType.GRAPE, modifier = Modifier.size(52.dp))
                    FruitSprite(FruitType.STRAWBERRY, SpecialType.STRIPED_H, modifier = Modifier.size(64.dp))
                    FruitSprite(FruitType.LEMON, SpecialType.COLOR_BOMB, modifier = Modifier.size(72.dp))
                    FruitSprite(FruitType.ORANGE, SpecialType.WRAPPED, modifier = Modifier.size(64.dp))
                    FruitSprite(FruitType.APPLE, modifier = Modifier.size(52.dp))
                }
                Spacer(Modifier.height(10.dp))
                FruityLogoTitle(fontSize = 52.sp)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xCC2C1420))
                        .border(1.8.dp, SunlitGold.copy(alpha = 0.9f), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${levelInfo.chapter}  •  Level $unlocked",
                        color = CandyWhite,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp)
                    )
                }
            }

            // Bottom Action Hub
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                JuicyButton(
                    text = "PLAY  LEVEL $unlocked",
                    icon = Icons.Rounded.PlayArrow,
                    topColor = EmeraldMint,
                    bottomColor = EmeraldMintDark,
                    height = 66.dp,
                    fontSize = 23.sp,
                    tag = "home_play_button",
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .scale(playPulse),
                    onClick = onPlayClick
                )

                JuicyButton(
                    text = "Level Map",
                    icon = Icons.Rounded.Map,
                    topColor = SkyAqua,
                    bottomColor = SkyAquaDark,
                    height = 54.dp,
                    fontSize = 18.sp,
                    tag = "home_map_button",
                    modifier = Modifier.fillMaxWidth(0.76f),
                    onClick = onMapClick
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        JuicyButton(
                            text = "Daily Gift",
                            icon = Icons.Rounded.CardGiftcard,
                            topColor = if (canClaimDaily) BerryPink else TwilightPlum,
                            bottomColor = if (canClaimDaily) BerryPinkDark else TwilightPlumDark,
                            height = 52.dp,
                            fontSize = 16.sp,
                            tag = "home_daily_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onDailyClick
                        )
                        if (canClaimDaily) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = (-6).dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SunlitGold)
                                    .border(2.dp, CandyWhite, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "CLAIM",
                                    color = Color(0xFF4A1800),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                                )
                            }
                        }
                    }

                    JuicyButton(
                        text = "Boosters",
                        icon = Icons.Rounded.Storefront,
                        topColor = JuicyOrange,
                        bottomColor = JuicyOrangeDark,
                        height = 52.dp,
                        fontSize = 16.sp,
                        tag = "home_shop_button",
                        modifier = Modifier.weight(1f),
                        onClick = onShopClick
                    )
                }

                Text(
                    text = "Welcome back, ${profile.displayName}!",
                    color = CandyWhite.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
