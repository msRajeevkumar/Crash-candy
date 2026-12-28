package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BerryPinkDark
import com.example.ui.theme.CandyWhite
import com.example.ui.theme.CocoaText
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintDark
import com.example.ui.theme.SunlitGold
import com.example.ui.theme.SunlitGoldDark

@Composable
fun BackdropImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else null

    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}

@Composable
fun JuicyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = EmeraldMint,
    bottomColor: Color = EmeraldMintDark,
    contentColor: Color = CandyWhite,
    icon: ImageVector? = null,
    height: Dp = 54.dp,
    fontSize: TextUnit = 19.sp,
    enabled: Boolean = true,
    tag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale = if (pressed && enabled) 0.95f else 1f
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .height(height.coerceAtLeast(48.dp))
            .shadow(if (pressed) 2.dp else 7.dp, shape, clip = false)
            .clip(shape)
            .background(
                if (enabled) bottomColor else Color(0xFF9EA4AB)
            )
            .border(
                width = 2.5.dp,
                color = CandyWhite.copy(alpha = if (enabled) 0.85f else 0.4f),
                shape = shape
            )
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = CandyWhite.copy(alpha = 0.35f)),
                onClick = onClick
            )
            .padding(bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        if (enabled) listOf(topColor.copy(alpha = 0.96f), topColor, bottomColor.copy(alpha = 0.88f))
                        else listOf(Color(0xFFB5BAC0), Color(0xFF90969E))
                    )
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            // Glossy top sheen strip
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 3.dp, start = 14.dp, end = 14.dp)
                    .fillMaxSize(fraction = 1f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            listOf(CandyWhite.copy(alpha = 0.42f), Color.Transparent)
                        )
                    )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = contentColor,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(
                            color = Color(0x55000000),
                            offset = Offset(0f, 2f),
                            blurRadius = 4f
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ResourcePill(
    icon: ImageVector,
    iconTint: Color,
    valueText: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    subText: String? = null,
    showPlus: Boolean = false,
    onClick: (() -> Unit)? = null,
    tag: String? = null,
) {
    val shape = RoundedCornerShape(24.dp)
    val baseModifier = modifier
        .minimumInteractiveComponentSize()
        .shadow(4.dp, shape)
        .clip(shape)
        .background(Color(0xEB2C1420))
        .border(1.8.dp, SunlitGold.copy(alpha = 0.85f), shape)
        .then(if (tag != null) Modifier.testTag(tag) else Modifier)
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
        .padding(horizontal = 10.dp, vertical = 6.dp)

    Row(
        modifier = baseModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = valueText,
            color = CandyWhite,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
            maxLines = 1
        )
        if (!subText.isNullOrBlank()) {
            Spacer(Modifier.width(4.dp))
            Text(
                text = subText,
                color = SunlitGold,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                maxLines = 1
            )
        }
        if (showPlus) {
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(EmeraldMint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add",
                    tint = CandyWhite,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
fun LivesPill(
    lives: Int,
    timerText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ResourcePill(
        icon = Icons.Rounded.Favorite,
        iconTint = Color(0xFFFF3A6E),
        valueText = "$lives",
        subText = timerText,
        showPlus = lives < 5,
        contentDescription = "Lives remaining: $lives",
        onClick = onClick,
        tag = "lives_pill",
        modifier = modifier
    )
}

@Composable
fun CoinsPill(
    coins: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ResourcePill(
        icon = Icons.Rounded.MonetizationOn,
        iconTint = SunlitGold,
        valueText = formatCompactNumber(coins),
        showPlus = true,
        contentDescription = "Coins: $coins",
        onClick = onClick,
        tag = "coins_pill",
        modifier = modifier
    )
}

@Composable
fun StarsPill(
    stars: Long,
    modifier: Modifier = Modifier,
) {
    ResourcePill(
        icon = Icons.Rounded.Star,
        iconTint = SunlitGold,
        valueText = "$stars",
        contentDescription = "Stars: $stars",
        tag = "stars_pill",
        modifier = modifier
    )
}

@Composable
fun StarRatingRow(
    stars: Int,
    starSize: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val earned = i <= stars
            Icon(
                imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (earned) "Star $i earned" else "Star $i locked",
                tint = if (earned) SunlitGold else Color(0x88D9C7B8),
                modifier = Modifier
                    .size(starSize)
                    .offset(y = if (i == 2) (-4).dp else 0.dp)
            )
        }
    }
}

@Composable
fun FruityLogoTitle(
    fontSize: TextUnit = 46.sp,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Thick cocoa outline simulation via offset shadow layers
        Text(
            text = "Fruity Crash",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = fontSize,
                lineHeight = fontSize * 1.05f,
                color = BerryPinkDark,
                shadow = Shadow(
                    color = Color(0x88000000),
                    offset = Offset(0f, 8f),
                    blurRadius = 10f
                )
            ),
            modifier = Modifier.offset(y = 4.dp)
        )
        Text(
            text = "Fruity Crash",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = fontSize,
                lineHeight = fontSize * 1.05f,
                brush = Brush.verticalGradient(
                    listOf(CandyWhite, Color(0xFFFFE57A), Color(0xFFFF8C24))
                ),
                shadow = Shadow(
                    color = BerryPink.copy(alpha = 0.7f),
                    offset = Offset(0f, 3f),
                    blurRadius = 6f
                )
            )
        )
    }
}

@Composable
fun GlossyCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xF5FFF8EE),
    borderColor: Color = SunlitGoldDark,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .shadow(12.dp, shape)
            .clip(shape)
            .background(backgroundColor)
            .border(3.dp, borderColor, shape)
    ) {
        content()
    }
}

fun formatCompactNumber(value: Long): String = when {
    value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
    value >= 10_000L -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}

fun formatMillisTimer(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format("%d:%02d", min, sec)
}

@Composable
fun ModalHeaderRibbon(
    title: String,
    startColor: Color = BerryPink,
    endColor: Color = Color(0xFFFF6B35),
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(startColor, endColor)))
            .border(2.5.dp, CandyWhite, shape)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = CandyWhite,
            style = MaterialTheme.typography.headlineMedium.copy(
                shadow = Shadow(
                    color = CocoaText.copy(alpha = 0.4f),
                    offset = Offset(0f, 2f),
                    blurRadius = 3f
                )
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
