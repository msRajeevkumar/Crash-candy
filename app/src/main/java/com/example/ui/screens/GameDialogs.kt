package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlusOne
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.BoosterType
import com.example.data.DAILY_REWARD_SCHEDULE
import com.example.data.FULL_LIVES_REFILL_COST
import com.example.data.MAX_LIVES
import com.example.data.UserProfile
import com.example.game.LevelConfig
import com.example.ui.components.BackdropImage
import com.example.ui.components.GlossyCard
import com.example.ui.components.JuicyButton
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
import com.example.ui.theme.JuicyOrangeDark
import com.example.ui.theme.SkyAqua
import com.example.ui.theme.SkyAquaDark
import com.example.ui.theme.SunlitGold
import com.example.ui.theme.SunlitGoldDark
import com.example.ui.theme.TwilightPlum
import com.example.ui.theme.TwilightPlumDark

@Composable
fun VictoryDialog(
    level: LevelConfig,
    score: Long,
    stars: Int,
    coinsEarned: Long,
    isNewBest: Boolean,
    hasNextLevel: Boolean,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onMap: () -> Unit,
) {
    Dialog(onDismissRequest = {}) {
        GlossyCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModalHeaderRibbon(
                    title = "Level ${level.number} Clear!",
                    startColor = EmeraldMint,
                    endColor = SunlitGoldDark
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, SunlitGold, RoundedCornerShape(18.dp))
                ) {
                    BackdropImage(
                        drawableRes = R.drawable.img_reward_banner,
                        contentDescription = "Victory treasure celebration"
                    )
                }
                Spacer(Modifier.height(10.dp))
                StarRatingRow(stars = stars, starSize = 40.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isNewBest) "NEW BEST SCORE: $score" else "Score: $score",
                    color = CocoaText,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFEAB8))
                        .border(2.dp, SunlitGoldDark, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SunlitGoldDark, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("+$coinsEarned Coins", color = Color(0xFF6B3A00), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(16.dp))
                if (hasNextLevel) {
                    JuicyButton(
                        text = "Next Level",
                        icon = Icons.Rounded.PlayArrow,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "victory_next_button",
                        onClick = onNextLevel
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    JuicyButton(
                        text = "Replay",
                        icon = Icons.Rounded.Replay,
                        topColor = SkyAqua,
                        bottomColor = SkyAquaDark,
                        modifier = Modifier.weight(1f),
                        height = 48.dp,
                        fontSize = 15.sp,
                        tag = "victory_replay_button",
                        onClick = onReplay
                    )
                    JuicyButton(
                        text = "Map",
                        icon = Icons.Rounded.Map,
                        topColor = JuicyOrange,
                        bottomColor = JuicyOrangeDark,
                        modifier = Modifier.weight(1f),
                        height = 48.dp,
                        fontSize = 15.sp,
                        tag = "victory_map_button",
                        onClick = onMap
                    )
                }
            }
        }
    }
}

@Composable
fun GameOverDialog(
    level: LevelConfig,
    score: Long,
    extraMovesCount: Long,
    onRescueExtraMoves: () -> Unit,
    onRetry: () -> Unit,
    onMap: () -> Unit,
) {
    Dialog(onDismissRequest = {}) {
        GlossyCard(modifier = Modifier.fillMaxWidth(), borderColor = BerryPinkDark) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModalHeaderRibbon(
                    title = "Out of Moves!",
                    startColor = BerryPink,
                    endColor = BerryPinkDark
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Level ${level.number}  •  ${level.name}",
                    color = CocoaText,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Score: $score / ${level.scoreTarget}",
                    color = CocoaTextMuted,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(16.dp))
                if (extraMovesCount > 0L) {
                    JuicyButton(
                        text = "Continue (+5 Moves • $extraMovesCount)",
                        icon = Icons.Rounded.PlusOne,
                        topColor = EmeraldMint,
                        bottomColor = EmeraldMintDark,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 15.sp,
                        tag = "gameover_continue_button",
                        onClick = onRescueExtraMoves
                    )
                    Spacer(Modifier.height(10.dp))
                }
                JuicyButton(
                    text = "Try Again",
                    icon = Icons.Rounded.Replay,
                    topColor = SkyAqua,
                    bottomColor = SkyAquaDark,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "gameover_retry_button",
                    onClick = onRetry
                )
                Spacer(Modifier.height(10.dp))
                JuicyButton(
                    text = "Back to Map",
                    icon = Icons.Rounded.Map,
                    topColor = JuicyOrange,
                    bottomColor = JuicyOrangeDark,
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    fontSize = 16.sp,
                    tag = "gameover_map_button",
                    onClick = onMap
                )
            }
        }
    }
}

@Composable
fun PauseDialog(
    levelNumber: Int,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onMap: () -> Unit,
) {
    Dialog(onDismissRequest = onResume) {
        GlossyCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModalHeaderRibbon(title = "Paused  •  Lvl $levelNumber", startColor = TwilightPlum, endColor = BerryPink)
                Spacer(Modifier.height(4.dp))
                JuicyButton(text = "Resume", icon = Icons.Rounded.PlayArrow, modifier = Modifier.fillMaxWidth(), tag = "pause_resume_button", onClick = onResume)
                JuicyButton(text = "Restart", icon = Icons.Rounded.Replay, topColor = SkyAqua, bottomColor = SkyAquaDark, modifier = Modifier.fillMaxWidth(), tag = "pause_restart_button", onClick = onRestart)
                JuicyButton(text = "Audio & Settings", icon = Icons.Rounded.Settings, topColor = TwilightPlum, bottomColor = TwilightPlumDark, modifier = Modifier.fillMaxWidth(), fontSize = 16.sp, tag = "pause_settings_button", onClick = onSettings)
                JuicyButton(text = "Level Map", icon = Icons.Rounded.Map, topColor = JuicyOrange, bottomColor = JuicyOrangeDark, modifier = Modifier.fillMaxWidth(), tag = "pause_map_button", onClick = onMap)
            }
        }
    }
}

@Composable
fun DailyRewardsDialog(
    profile: UserProfile,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
) {
    val canClaim = profile.canClaimDaily()
    val nextDay = profile.nextDailyStreak()
    val claimedUpTo = if (canClaim) nextDay - 1 else profile.dailyStreak.toInt()

    Dialog(onDismissRequest = onDismiss) {
        GlossyCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModalHeaderRibbon(title = "Daily Rewards", startColor = BerryPink, endColor = JuicyOrange)
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, SunlitGold, RoundedCornerShape(16.dp))
                ) {
                    BackdropImage(R.drawable.img_reward_banner, contentDescription = "Daily gift treasure chest")
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (canClaim) "Day $nextDay gift is ready to claim!" else "Come back tomorrow for Day ${((profile.dailyStreak % 7L) + 1L)}!",
                    color = CocoaText,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DAILY_REWARD_SCHEDULE.forEach { tier ->
                        val claimed = tier.day <= claimedUpTo
                        val isToday = canClaim && tier.day == nextDay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        isToday -> Color(0xFFFFDF94)
                                        claimed -> Color(0xFFD9F7E8)
                                        else -> Color(0xFFFFEFE0)
                                    }
                                )
                                .border(
                                    width = if (isToday) 2.5.dp else 1.dp,
                                    color = if (isToday) BerryPink else SunlitGold.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (claimed) Icons.Rounded.Check else Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = if (claimed) EmeraldMintDark else BerryPink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Day ${tier.day}", color = CocoaText, style = MaterialTheme.typography.labelLarge)
                            }
                            Text(
                                text = tier.label,
                                color = if (claimed) EmeraldMintDark else Color(0xFF7D3E00),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                JuicyButton(
                    text = if (canClaim) "Claim Gift!" else "Claimed Today",
                    enabled = canClaim,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "daily_claim_button",
                    onClick = onClaim
                )
                Spacer(Modifier.height(8.dp))
                JuicyButton(
                    text = "Close",
                    topColor = SkyAqua,
                    bottomColor = SkyAquaDark,
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    fontSize = 15.sp,
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
fun BoosterShopDialog(
    profile: UserProfile,
    onBuy: (BoosterType) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        GlossyCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModalHeaderRibbon(title = "Booster Shop", startColor = JuicyOrange, endColor = BerryPink)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFEAB8))
                        .border(2.dp, SunlitGoldDark, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SunlitGoldDark, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Your Coins: ${profile.coins}", color = CocoaText, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoosterType.entries.forEach { booster ->
                        val icon = when (booster) {
                            BoosterType.HAMMER -> Icons.Rounded.Hardware
                            BoosterType.BOMB -> Icons.Rounded.LocalFireDepartment
                            BoosterType.SHUFFLE -> Icons.Rounded.Shuffle
                            BoosterType.COLOR_BOMB -> Icons.Rounded.AutoAwesome
                            BoosterType.EXTRA_MOVES -> Icons.Rounded.PlusOne
                        }
                        val color = when (booster) {
                            BoosterType.HAMMER -> BerryPink
                            BoosterType.BOMB -> JuicyOrange
                            BoosterType.SHUFFLE -> SkyAqua
                            BoosterType.COLOR_BOMB -> TwilightPlum
                            BoosterType.EXTRA_MOVES -> EmeraldMint
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFFFF0DC))
                                .border(1.5.dp, SunlitGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(2.dp, CandyWhite, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = CandyWhite, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${booster.title} (+${booster.packSize})",
                                    color = CocoaText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp)
                                )
                                Text(
                                    text = "Owned: ${profile.countFor(booster)}  •  ${booster.description}",
                                    color = CocoaTextMuted,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                    maxLines = 2
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            JuicyButton(
                                text = "${booster.coinCost}",
                                icon = Icons.Rounded.MonetizationOn,
                                height = 48.dp,
                                fontSize = 14.sp,
                                topColor = SunlitGold,
                                bottomColor = SunlitGoldDark,
                                contentColor = Color(0xFF3E1C00),
                                enabled = profile.coins >= booster.coinCost,
                                tag = "buy_${booster.name.lowercase()}",
                                onClick = { onBuy(booster) }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                JuicyButton(
                    text = "Done",
                    topColor = SkyAqua,
                    bottomColor = SkyAquaDark,
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
fun LivesDialog(
    profile: UserProfile,
    nextLifeInMs: Long?,
    onRefillWithCoins: () -> Unit,
    onDismiss: () -> Unit,
) {
    val full = profile.lives >= MAX_LIVES.toLong()
    Dialog(onDismissRequest = onDismiss) {
        GlossyCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModalHeaderRibbon(title = "Hearts & Lives", startColor = BerryPink, endColor = BerryPinkDark)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 1..MAX_LIVES) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = if (i <= profile.lives) BerryPink else Color(0x44888888),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (full) "Your hearts are completely full!"
                    else "Next heart in ${nextLifeInMs?.let { formatMillisTimer(it) } ?: "20:00"}",
                    color = CocoaText,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Hearts refill automatically every 20 minutes, or refill right now with coins.",
                    color = CocoaTextMuted,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                if (!full) {
                    JuicyButton(
                        text = "Refill All  •  $FULL_LIVES_REFILL_COST Coins",
                        icon = Icons.Rounded.MonetizationOn,
                        enabled = profile.coins >= FULL_LIVES_REFILL_COST,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 15.sp,
                        tag = "refill_lives_button",
                        onClick = onRefillWithCoins
                    )
                    Spacer(Modifier.height(10.dp))
                }
                JuicyButton(
                    text = "Close",
                    topColor = SkyAqua,
                    bottomColor = SkyAquaDark,
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
fun SettingsDialog(
    profile: UserProfile,
    onToggleSfx: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        GlossyCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModalHeaderRibbon(title = "Settings", startColor = TwilightPlum, endColor = SkyAquaDark)
                Spacer(Modifier.height(14.dp))

                SettingToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    label = "Sound Effects",
                    checked = profile.sfxEnabled,
                    onCheckedChange = onToggleSfx
                )
                SettingToggleRow(
                    icon = Icons.Rounded.MusicNote,
                    label = "Background Music",
                    checked = profile.musicEnabled,
                    onCheckedChange = onToggleMusic
                )
                SettingToggleRow(
                    icon = Icons.Rounded.Vibration,
                    label = "Vibration Haptics",
                    checked = profile.hapticsEnabled,
                    onCheckedChange = onToggleHaptics
                )

                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFFEFE0), Color(0xFFFFF8EE))))
                        .border(1.dp, SunlitGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Signed in as ${profile.displayName}\nCloud Save Active • v1.0",
                        color = CocoaTextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(14.dp))
                JuicyButton(
                    text = "Done",
                    modifier = Modifier.fillMaxWidth(),
                    height = 50.dp,
                    onClick = onDismiss
                )
                Spacer(Modifier.height(8.dp))
                JuicyButton(
                    text = "Sign Out",
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    topColor = BerryPink,
                    bottomColor = BerryPinkDark,
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    fontSize = 15.sp,
                    tag = "sign_out_button",
                    onClick = onSignOut
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFF0DC))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = BerryPink, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(label, color = CocoaText, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CandyWhite,
                checkedTrackColor = EmeraldMint,
                uncheckedThumbColor = CandyWhite,
                uncheckedTrackColor = Color(0xFFB5A5AD)
            )
        )
    }
}
