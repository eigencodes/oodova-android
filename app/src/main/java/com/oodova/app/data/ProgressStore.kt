package com.oodova.app.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

@Serializable
data class Progress(
    val onboarded: Boolean = false,
    val language: String = "en",
    val courseId: String = "python",
    val goal: Int = 40,
    val points: Int = 0,
    val todayPoints: Int = 0,
    val today: String = "",
    val streak: Int = 0,
    val lastLessonDay: String = "",
    val completed: List<String> = emptyList(),
) {
    /** Streak still counts only if the last lesson was today or yesterday. */
    fun activeStreak(): Int {
        val now = LocalDate.now()
        val last = lastLessonDay
        return when (last) {
            now.toString(), now.minusDays(1).toString() -> streak
            else -> 0
        }
    }
}

class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("oodova", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun load(): Progress {
        val raw = prefs.getString("progress", null) ?: return Progress()
        return try {
            json.decodeFromString<Progress>(raw)
        } catch (e: Exception) {
            Progress()
        }
    }

    fun save(p: Progress) {
        prefs.edit().putString("progress", json.encodeToString(p)).apply()
    }

    /** Keeps language and goal, clears points, streak and finished lessons. */
    fun reset(p: Progress): Progress {
        val fresh = p.copy(
            points = 0,
            todayPoints = 0,
            today = "",
            streak = 0,
            lastLessonDay = "",
            completed = emptyList(),
        )
        save(fresh)
        return fresh
    }

    fun recordLesson(p: Progress, lessonId: String, earned: Int, passed: Boolean): Progress {
        val today = LocalDate.now().toString()
        val todayPoints = if (p.today == today) p.todayPoints else 0
        if (!passed) {
            val failed = p.copy(today = today, todayPoints = todayPoints)
            save(failed)
            return failed
        }
        val yesterday = LocalDate.now().minusDays(1).toString()
        val streak = when (p.lastLessonDay) {
            today -> maxOf(p.streak, 1)
            yesterday -> p.streak + 1
            else -> 1
        }
        val completed = if (lessonId in p.completed) p.completed else p.completed + lessonId
        val next = p.copy(
            points = p.points + earned,
            today = today,
            todayPoints = todayPoints + earned,
            streak = streak,
            lastLessonDay = today,
            completed = completed,
        )
        save(next)
        return next
    }
}
