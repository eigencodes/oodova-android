package com.oodova.app.data

import android.content.res.AssetManager
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * Holds everything the app reads from assets: languages, courses and the
 * translation table. All user-facing text goes through t(lang, key) so a new
 * language is only a new block in i18n.json.
 */
class Catalog(
    val languages: List<Language>,
    val courses: List<Course>,
    private val i18n: Map<String, Map<String, String>>,
) {
    fun t(lang: String, key: String): String =
        i18n[lang]?.get(key) ?: i18n["en"]?.get(key) ?: key

    fun course(id: String): Course? = courses.firstOrNull { it.id == id }

    fun availableCourse(): Course =
        courses.firstOrNull { it.available } ?: courses.first()

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun load(assets: AssetManager): Catalog {
            fun read(name: String): String =
                assets.open(name).bufferedReader().use { it.readText() }

            val languages = json.decodeFromString<List<Language>>(read("languages.json"))
            val courses = json.decodeFromString<List<Course>>(read("content.json"))
            val i18n = mutableMapOf<String, Map<String, String>>()
            for (part in listOf("i18n_a.json", "i18n_b.json", "i18n_c.json")) {
                i18n.putAll(json.decodeFromString<Map<String, Map<String, String>>>(read(part)))
            }
            return Catalog(languages, courses, i18n)
        }
    }
}
