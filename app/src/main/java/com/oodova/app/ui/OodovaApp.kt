package com.oodova.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.oodova.app.data.Catalog
import com.oodova.app.data.Lesson
import com.oodova.app.data.Progress
import com.oodova.app.data.ProgressStore

sealed interface Screen {
    data object Onboarding : Screen
    data object Home : Screen
    data object Map : Screen
    data class LessonPlay(val lesson: Lesson) : Screen
    data class Result(
        val lesson: Lesson,
        val earned: Int,
        val correct: Int,
        val failed: Boolean,
    ) : Screen

    data object Settings : Screen
}

@Composable
fun OodovaApp(catalog: Catalog, store: ProgressStore) {
    var progress by remember { mutableStateOf(store.load()) }
    var screen by remember {
        mutableStateOf<Screen>(if (progress.onboarded) Screen.Home else Screen.Onboarding)
    }

    val lang = progress.language
    val t: (String) -> String = { key -> catalog.t(lang, key) }
    val course = catalog.course(progress.courseId) ?: catalog.availableCourse()

    fun update(p: Progress) {
        progress = p
        store.save(p)
    }

    BackHandler(enabled = screen != Screen.Home && screen != Screen.Onboarding) {
        screen = when (screen) {
            is Screen.Result -> Screen.Map
            is Screen.Settings -> Screen.Home
            else -> Screen.Home
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Oo.White)
    ) {
        when (val s = screen) {
            Screen.Onboarding -> OnboardingScreen(
                catalog = catalog,
                initialLanguage = progress.language,
                initialCourseId = course.id,
                initialGoal = progress.goal,
                onFinish = { chosenLang, chosenCourse, chosenGoal ->
                    update(
                        progress.copy(
                            onboarded = true,
                            language = chosenLang,
                            courseId = chosenCourse,
                            goal = chosenGoal,
                        )
                    )
                    screen = Screen.Home
                },
            )

            Screen.Home -> HomeScreen(
                catalog = catalog,
                progress = progress,
                t = t,
                onContinue = { screen = Screen.Map },
                onSettings = { screen = Screen.Settings },
            )

            Screen.Map -> UnitMapScreen(
                catalog = catalog,
                course = course,
                progress = progress,
                t = t,
                onBack = { screen = Screen.Home },
                onStartLesson = { screen = Screen.LessonPlay(it) },
            )

            is Screen.LessonPlay -> LessonScreen(
                lesson = s.lesson,
                t = t,
                onQuit = { screen = Screen.Map },
                onFinished = { earned, correct, failed ->
                    val updated = store.recordLesson(progress, s.lesson.id, earned, !failed)
                    progress = updated
                    screen = Screen.Result(
                        lesson = s.lesson,
                        earned = if (failed) 0 else earned,
                        correct = correct,
                        failed = failed,
                    )
                },
            )

            is Screen.Result -> ResultScreen(
                lessonTitle = t(s.lesson.titleKey),
                earned = s.earned,
                correct = s.correct,
                total = s.lesson.tasks.size,
                failed = s.failed,
                t = t,
                onPrimary = {
                    screen = if (s.failed) Screen.LessonPlay(s.lesson) else Screen.Map
                },
                onQuit = { screen = Screen.Map },
            )

            Screen.Settings -> SettingsScreen(
                catalog = catalog,
                progress = progress,
                t = t,
                onBack = { screen = Screen.Home },
                onLanguage = { code -> update(progress.copy(language = code)) },
                onReset = { progress = store.reset(progress) },
            )
        }
    }
}
