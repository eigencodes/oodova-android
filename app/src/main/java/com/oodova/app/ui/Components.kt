package com.oodova.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

/** Round, chunky button with a darker bottom edge that presses down. */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Oo.Green,
    shadow: Color = Oo.GreenDark,
    enabled: Boolean = true,
    height: Dp = 54.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val offset by animateDpAsState(if (pressed) 4.dp else 0.dp, label = "press")
    val fill = if (enabled) color else Oo.Disabled
    val edge = if (enabled) shadow else Oo.DisabledDark

    Box(modifier.height(height + 5.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .padding(top = 5.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(edge)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = offset)
                .clip(RoundedCornerShape(16.dp))
                .background(fill)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp,
            )
        }
    }
}

/** Rounded progress bar that fills smoothly. */
@Composable
fun ChunkyProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = Oo.Green,
    height: Dp = 16.dp,
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), label = "progress")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height))
            .background(Oo.Line)
    ) {
        if (animated > 0.01f) {
            Box(
                Modifier
                    .fillMaxWidth(animated)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(height))
                    .background(color)
            )
        }
    }
}

@Composable
fun HeartsRow(hearts: Int, modifier: Modifier = Modifier, max: Int = 5) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (i in 0 until max) {
            val alive = i < hearts
            Text(
                text = if (alive) "♥" else "♡",
                color = if (alive) Oo.Red else Oo.Line,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
            )
        }
    }
}

@Composable
fun Pill(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** Small stat chip: emoji + value. */
@Composable
fun StatChip(emoji: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Oo.Surface)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(emoji, fontSize = 15.sp)
        Text(value, color = Oo.Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** The mascot: a round, friendly owl-like buddy. */
@Composable
fun Mascot(
    modifier: Modifier = Modifier,
    bodyColor: Color = Oo.Green,
    bellyColor: Color = Oo.GreenLight,
) {
    Canvas(modifier) {
        val s = size.width / 100f
        val body = bodyColor

        // Ear tufts
        val tuftL = Path().apply {
            moveTo(18f * s, 24f * s)
            lineTo(25f * s, 4f * s)
            lineTo(39f * s, 15f * s)
            close()
        }
        val tuftR = Path().apply {
            moveTo(82f * s, 24f * s)
            lineTo(75f * s, 4f * s)
            lineTo(61f * s, 15f * s)
            close()
        }
        drawPath(tuftL, body)
        drawPath(tuftR, body)

        // Body
        drawOval(body, topLeft = Offset(12f * s, 10f * s), size = Size(76f * s, 82f * s))

        // Belly
        drawOval(bellyColor, topLeft = Offset(26f * s, 47f * s), size = Size(48f * s, 39f * s))

        // Feet
        drawRoundRect(
            Oo.Orange,
            topLeft = Offset(33f * s, 86f * s),
            size = Size(13f * s, 9f * s),
            cornerRadius = CornerRadius(4f * s),
        )
        drawRoundRect(
            Oo.Orange,
            topLeft = Offset(54f * s, 86f * s),
            size = Size(13f * s, 9f * s),
            cornerRadius = CornerRadius(4f * s),
        )

        // Eyes
        drawCircle(Color.White, radius = 15f * s, center = Offset(36f * s, 39f * s))
        drawCircle(Color.White, radius = 15f * s, center = Offset(64f * s, 39f * s))
        drawCircle(Oo.Ink, radius = 7f * s, center = Offset(38f * s, 40f * s))
        drawCircle(Oo.Ink, radius = 7f * s, center = Offset(62f * s, 40f * s))
        drawCircle(Color.White, radius = 2.4f * s, center = Offset(40.5f * s, 37f * s))
        drawCircle(Color.White, radius = 2.4f * s, center = Offset(64.5f * s, 37f * s))

        // Beak
        val beak = Path().apply {
            moveTo(44f * s, 48f * s)
            lineTo(56f * s, 48f * s)
            lineTo(50f * s, 58f * s)
            close()
        }
        drawPath(beak, Oo.Orange)

        // Cheeks
        drawCircle(Oo.Yellow.copy(alpha = 0.55f), radius = 4.5f * s, center = Offset(26f * s, 51f * s))
        drawCircle(Oo.Yellow.copy(alpha = 0.55f), radius = 4.5f * s, center = Offset(74f * s, 51f * s))
    }
}

private data class ConfettiPiece(
    val x: Float,
    val phase: Float,
    val speed: Float,
    val color: Color,
    val size: Float,
)

/** Falling confetti, used on the lesson-complete screen. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val palette = listOf(Oo.Green, Oo.Blue, Oo.Yellow, Oo.Red, Oo.Purple, Oo.Orange)
    val pieces = remember {
        List(40) { i ->
            ConfettiPiece(
                x = Random.nextFloat(),
                phase = Random.nextFloat(),
                speed = 0.55f + Random.nextFloat() * 0.9f,
                color = palette[i % palette.size],
                size = 6f + Random.nextFloat() * 8f,
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "confetti")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 2600, easing = LinearEasing)),
        label = "t",
    )
    Canvas(modifier) {
        for (piece in pieces) {
            val y = ((t * piece.speed + piece.phase) % 1f) * size.height
            val x = piece.x * size.width
            drawRect(
                color = piece.color.copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(piece.size, piece.size * 1.7f),
            )
        }
    }
}

/** Card container used across screens. */
@Composable
fun OoCard(
    modifier: Modifier = Modifier,
    bg: Color = Oo.White,
    borderColor: Color = Oo.Line,
    borderWidth: Dp = 2.dp,
    corner: Dp = 20.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .clip(RoundedCornerShape(corner))
            .background(bg)
            .border(borderWidth, borderColor, RoundedCornerShape(corner))
    ) {
        content()
    }
}

/** Screen title used at the top of screens. */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Oo.Ink,
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Start,
    )
}
