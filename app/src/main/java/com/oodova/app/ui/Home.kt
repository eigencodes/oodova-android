package com.oodova.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oodova.app.data.Catalog
import com.oodova.app.data.Course
import com.oodova.app.data.Progress

@Composable
fun HomeScreen(
    catalog: Catalog,
    progress: Progress,
    t: (String) -> String,
    onContinue: () -> Unit,
    onSettings: () -> Unit,
) {
    val course = catalog.course(progress.courseId) ?: catalog.availableCourse()
    val lessons = course.units.flatMap { it.lessons }
    val nextLesson = lessons.firstOrNull { it.id !in progress.completed }
    val allDone = lessons.isNotEmpty() && nextLesson == null
    val lang = catalog.languages.firstOrNull { it.code == progress.language }
    val goalProgress = if (progress.goal > 0) progress.todayPoints.toFloat() / progress.goal else 0f

    Column(
        Modifier
            .fillMaxSize()
            .background(Oo.White)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(12.dp))

        // Top bar: language chip + streak + points
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Oo.BlueLight)
                    .clickable(onClick = onSettings)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("🌐", fontSize = 14.sp)
                Text(
                    lang?.native ?: "English",
                    color = Oo.BlueDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.weight(1f))
            StatChip("🔥", progress.activeStreak().toString())
            StatChip("💎", progress.points.toString())
        }
        Spacer(Modifier.height(16.dp))

        // Daily goal
        OoCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎯", fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        t("daily_goal"),
                        color = Oo.Ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (goalProgress >= 1f) t("goal_done") else "${progress.todayPoints} / ${progress.goal}",
                        color = if (goalProgress >= 1f) Oo.GreenDark else Oo.Muted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Spacer(Modifier.height(10.dp))
                ChunkyProgress(
                    progress = goalProgress,
                    color = if (goalProgress >= 1f) Oo.Green else Oo.Blue,
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // Continue learning
        OoCard(Modifier.fillMaxWidth(), bg = Oo.YellowLight, borderColor = Oo.Yellow) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mascot(Modifier.size(64.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            t("continue_learning"),
                            color = Oo.Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(2.dp))
                        val subtitle = if (allDone) {
                            t("all_done")
                        } else {
                            "${nextLesson?.emoji ?: ""} ${nextLesson?.let { t(it.titleKey) } ?: ""} · ${course.title}"
                        }
                        Text(
                            subtitle,
                            color = Oo.Muted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                ChunkyButton(
                    text = if (allDone) t("keep_going") else t("continue"),
                    onClick = onContinue,
                    color = Oo.Blue,
                    shadow = Oo.BlueDark,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        Text(t("courses"), color = Oo.Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))
        for (c in catalog.courses) {
            HomeCourseCard(course = c, t = t, enabled = c.available) { onContinue() }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun HomeCourseCard(course: Course, t: (String) -> String, enabled: Boolean, onClick: () -> Unit) {
    val lessonCount = course.units.sumOf { it.lessons.size }
    Row(
        Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.65f)
            .clip(RoundedCornerShape(18.dp))
            .background(Oo.White)
            .border(2.dp, Oo.Line, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Oo.Surface),
            contentAlignment = Alignment.Center,
        ) {
            Text(course.emoji, fontSize = 24.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(course.title, color = Oo.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            if (enabled) {
                Text("📚 $lessonCount", color = Oo.Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (enabled) {
            Pill("✓", Oo.GreenLight, Oo.GreenDark)
        } else {
            Pill(t("coming_soon"), Oo.Surface, Oo.Muted)
        }
    }
}
