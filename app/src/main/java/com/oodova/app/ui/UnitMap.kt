package com.oodova.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oodova.app.data.Catalog
import com.oodova.app.data.Course
import com.oodova.app.data.Lesson
import com.oodova.app.data.Progress

@Composable
fun UnitMapScreen(
    catalog: Catalog,
    course: Course,
    progress: Progress,
    t: (String) -> String,
    onBack: () -> Unit,
    onStartLesson: (Lesson) -> Unit,
) {
    val allLessons = course.units.flatMap { it.lessons }
    val unlockedIds = mutableSetOf<String>()
    var prevDone = true
    for (l in allLessons) {
        if (prevDone) unlockedIds.add(l.id)
        prevDone = l.id in progress.completed
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Oo.White)
            .systemBarsPadding()
    ) {
        // Top bar
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Oo.Surface)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Text("←", color = Oo.Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "${course.emoji} ${course.title}",
                color = Oo.Ink,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            StatChip("🔥", progress.activeStreak().toString())
            Spacer(Modifier.width(6.dp))
            StatChip("💎", progress.points.toString())
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            for (unit in course.units) {
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Oo.Green)
                        .padding(16.dp)
                ) {
                    Text(
                        "${unit.emoji}  ${t(unit.titleKey)}",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    if (unit.descKey.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            t(unit.descKey),
                            color = Oo.GreenLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                for (lesson in unit.lessons) {
                    val done = lesson.id in progress.completed
                    val unlocked = lesson.id in unlockedIds
                    LessonRow(
                        lesson = lesson,
                        done = done,
                        unlocked = unlocked,
                        t = t,
                    ) { onStartLesson(lesson) }
                    Spacer(Modifier.height(10.dp))
                }
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LessonRow(
    lesson: Lesson,
    done: Boolean,
    unlocked: Boolean,
    t: (String) -> String,
    onClick: () -> Unit,
) {
    val bg = when {
        done -> Oo.White
        unlocked -> Oo.BlueLight
        else -> Oo.Surface
    }
    val border = when {
        done -> Oo.Green
        unlocked -> Oo.Blue
        else -> Oo.Line
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(2.dp, border, RoundedCornerShape(18.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(50))
                .background(if (done) Oo.Green else Oo.White)
                .border(2.dp, border, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = when {
                    done -> "✓"
                    unlocked -> lesson.emoji
                    else -> "🔒"
                },
                fontSize = if (done) 22.sp else 22.sp,
                color = if (done) Color.White else Oo.Ink,
                fontWeight = FontWeight.Black,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                t(lesson.titleKey),
                color = if (unlocked) Oo.Ink else Oo.Muted,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text("✏️ ${lesson.tasks.size}", color = Oo.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        when {
            unlocked && !done -> Pill(t("start"), Oo.Blue, Color.White)
            !unlocked -> Text(t("locked"), color = Oo.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
