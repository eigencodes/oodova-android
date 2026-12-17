package com.oodova.app.ui

import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oodova.app.data.Catalog
import com.oodova.app.data.Course
import com.oodova.app.data.Language

private data class GoalOption(val points: Int, val emoji: String, val key: String, val tint: Color)

private val goalOptions = listOf(
    GoalOption(20, "🌱", "goal_casual", Oo.GreenLight),
    GoalOption(40, "⚡", "goal_regular", Oo.YellowLight),
    GoalOption(60, "🔥", "goal_intense", Oo.OrangeLight),
)

@Composable
fun OnboardingScreen(
    catalog: Catalog,
    initialLanguage: String,
    initialCourseId: String,
    initialGoal: Int,
    onFinish: (language: String, courseId: String, goal: Int) -> Unit,
) {
    var page by remember { mutableIntStateOf(0) }
    var language by remember { mutableStateOf(initialLanguage) }
    var courseId by remember { mutableStateOf(initialCourseId) }
    var goal by remember { mutableIntStateOf(initialGoal) }
    val t: (String) -> String = { key -> catalog.t(language, key) }
    val pages = 4

    Column(
        Modifier
            .fillMaxSize()
            .background(Oo.White)
            .systemBarsPadding()
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // Progress dots + wordmark
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0 until pages) {
                    Box(
                        Modifier
                            .height(8.dp)
                            .width(if (i == page) 26.dp else 8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (i <= page) Oo.Green else Oo.Line)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text("Oodova", color = Oo.Green, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
        Spacer(Modifier.height(10.dp))

        Crossfade(targetState = page, modifier = Modifier.weight(1f), label = "onboarding") { p ->
            when (p) {
                0 -> WelcomePage(t)
                1 -> LanguagePage(catalog, language, t) { language = it }
                2 -> CoursePage(catalog, courseId, t) { courseId = it }
                else -> GoalPage(goal, t) { goal = it }
            }
        }

        Spacer(Modifier.height(10.dp))
        ChunkyButton(
            text = if (page == pages - 1) t("start_learning") else t("continue"),
            onClick = {
                if (page == pages - 1) {
                    onFinish(language, courseId, goal)
                } else {
                    page++
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WelcomePage(t: (String) -> String) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Mascot(Modifier.size(190.dp))
        Spacer(Modifier.height(18.dp))
        Text("Oodova", color = Oo.Green, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(
            t("app_tagline"),
            color = Oo.Ink,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            t("ob_welcome_body"),
            color = Oo.Muted,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LanguagePage(
    catalog: Catalog,
    selected: String,
    t: (String) -> String,
    onSelect: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Text(t("ob_lang_title"), color = Oo.Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text(t("ob_lang_sub"), color = Oo.Muted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(catalog.languages) { lang ->
                LanguageCard(lang, lang.code == selected) { onSelect(lang.code) }
            }
        }
    }
}

@Composable
private fun LanguageCard(lang: Language, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Oo.GreenLight else Oo.White)
            .border(2.dp, if (selected) Oo.Green else Oo.Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column {
            Text(lang.native, color = Oo.Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(lang.english, color = Oo.Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun CoursePage(
    catalog: Catalog,
    selected: String,
    t: (String) -> String,
    onSelect: (String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(t("ob_course_title"), color = Oo.Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text(t("ob_course_sub"), color = Oo.Muted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(14.dp))
        for (course in catalog.courses) {
            CourseRow(
                course = course,
                selected = course.id == selected && course.available,
                enabled = course.available,
                t = t,
            ) { onSelect(course.id) }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CourseRow(
    course: Course,
    selected: Boolean,
    enabled: Boolean,
    t: (String) -> String,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.6f)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) Oo.GreenLight else Oo.White)
            .border(2.dp, if (selected) Oo.Green else Oo.Line, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) Oo.White else Oo.Surface),
            contentAlignment = Alignment.Center,
        ) {
            Text(course.emoji, fontSize = 26.sp)
        }
        Spacer(Modifier.width(14.dp))
        Text(
            course.title,
            color = Oo.Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f),
        )
        if (course.available) {
            if (selected) {
                Pill("✓", Oo.Green, Color.White)
            } else {
                Pill(t("start"), Oo.BlueLight, Oo.BlueDark)
            }
        } else {
            Pill(t("coming_soon"), Oo.Surface, Oo.Muted)
        }
    }
}

@Composable
private fun GoalPage(goal: Int, t: (String) -> String, onSelect: (Int) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(t("ob_goal_title"), color = Oo.Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text(t("ob_goal_sub"), color = Oo.Muted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(14.dp))
        for (opt in goalOptions) {
            val selected = goal == opt.points
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (selected) opt.tint else Oo.White)
                    .border(2.dp, if (selected) Oo.Green else Oo.Line, RoundedCornerShape(18.dp))
                    .clickable { onSelect(opt.points) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Oo.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(opt.emoji, fontSize = 26.sp)
                }
                Spacer(Modifier.width(14.dp))
                Text(
                    t(opt.key),
                    color = Oo.Ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                if (selected) {
                    Text("✓", color = Oo.GreenDark, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
