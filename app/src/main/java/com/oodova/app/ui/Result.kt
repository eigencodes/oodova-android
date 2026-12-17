package com.oodova.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ResultScreen(
    lessonTitle: String,
    earned: Int,
    correct: Int,
    total: Int,
    failed: Boolean,
    t: (String) -> String,
    onPrimary: () -> Unit,
    onQuit: () -> Unit,
) {
    val accuracy = if (total > 0) correct * 100 / total else 0

    Box(
        Modifier
            .fillMaxSize()
            .background(Oo.White)
            .systemBarsPadding()
    ) {
        if (!failed) {
            Confetti(Modifier.matchParentSize())
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val transition = rememberInfiniteTransition(label = "bounce")
            val scale by transition.animateFloat(
                initialValue = 1f,
                targetValue = if (failed) 1f else 1.06f,
                animationSpec = infiniteRepeatable(tween(durationMillis = 600), repeatMode = RepeatMode.Reverse),
                label = "scale",
            )
            Mascot(
                Modifier
                    .size(170.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = if (failed) t("hearts_out") else t("lesson_complete"),
                color = if (failed) Oo.RedDark else Oo.GreenDark,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = lessonTitle,
                color = Oo.Muted,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            if (!failed) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        emoji = "💎",
                        value = "+$earned",
                        label = t("earned_points"),
                        tint = Oo.YellowLight,
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        emoji = "🎯",
                        value = "$accuracy%",
                        label = t("accuracy"),
                        tint = Oo.BlueLight,
                    )
                }
                Spacer(Modifier.height(28.dp))
            }
            ChunkyButton(
                text = if (failed) t("try_again") else t("keep_going"),
                onClick = onPrimary,
                modifier = Modifier.fillMaxWidth(),
                color = if (failed) Oo.Blue else Oo.Green,
                shadow = if (failed) Oo.BlueDark else Oo.GreenDark,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = t("cancel"),
                color = Oo.Muted,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onQuit)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    value: String,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(tint)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = Oo.Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Oo.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
