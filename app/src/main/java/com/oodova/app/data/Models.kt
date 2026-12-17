package com.oodova.app.data

import kotlinx.serialization.Serializable

@Serializable
data class Course(
    val id: String,
    val emoji: String = "",
    val title: String,
    val available: Boolean = false,
    val units: List<CourseUnit> = emptyList(),
)

@Serializable
data class CourseUnit(
    val id: String,
    val emoji: String = "",
    val titleKey: String,
    val descKey: String = "",
    val lessons: List<Lesson> = emptyList(),
)

@Serializable
data class Lesson(
    val id: String,
    val emoji: String = "",
    val titleKey: String,
    val tasks: List<Task> = emptyList(),
)

@Serializable
data class Task(
    val type: String,
    val code: String = "",
    val options: List<String> = emptyList(),
    val answer: String = "",
    val lines: List<String> = emptyList(),
    val explainKey: String = "",
)

@Serializable
data class Language(
    val code: String,
    val native: String,
    val english: String,
    val rtl: Boolean = false,
)
