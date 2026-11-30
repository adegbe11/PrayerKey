package com.prayerkey.manna.data.discover

import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.platform.keyValues
import com.prayerkey.manna.platform.today
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** One day in the jar: the date as "2026-11-29" and up to three thank-yous. */
@Serializable
data class GratitudeDay(val date: String, val items: List<String> = emptyList())

object GratitudeStore {
    const val PerDay = 3

    /** The verse shown over the jar. */
    val verse: HeartVerse = v("1 Thessalonians", 5, 18)

    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(GratitudeDay.serializer())

    /** Newest day first. */
    fun load(context: PlatformContext): List<GratitudeDay> {
        val raw = context.keyValues("discover_gratitude").getString("days", "").orEmpty()
        return runCatching { json.decodeFromString(serializer, raw) }.getOrDefault(emptyList())
            .filter { it.items.isNotEmpty() }
            .sortedByDescending { it.date }
    }

    fun save(context: PlatformContext, days: List<GratitudeDay>) {
        val clean = days.filter { it.items.isNotEmpty() }.sortedByDescending { it.date }
        context.keyValues("discover_gratitude").edit().putString("days", json.encodeToString(serializer, clean)).apply()
    }

    fun todayKey(): String = today().toString()

    /** Adds one thank-you to today. Returns the new list, or the same list when today is full or the text is blank. */
    fun add(context: PlatformContext, days: List<GratitudeDay>, text: String): List<GratitudeDay> {
        val t = text.trim()
        if (t.isEmpty()) return days
        val key = todayKey()
        val current = days.firstOrNull { it.date == key }
        if (current != null && current.items.size >= PerDay) return days
        val updated = if (current == null) listOf(GratitudeDay(key, listOf(t))) + days
        else days.map { if (it.date == key) it.copy(items = it.items + t) else it }
        save(context, updated)
        return load(context)
    }

    fun remove(context: PlatformContext, days: List<GratitudeDay>, date: String, index: Int): List<GratitudeDay> {
        val updated = days.map { d ->
            if (d.date == date) d.copy(items = d.items.filterIndexed { i, _ -> i != index }) else d
        }
        save(context, updated)
        return load(context)
    }

    /** Days in a row with at least one thank-you, counting back from today (or from yesterday if today is still empty). */
    fun streak(days: List<GratitudeDay>): Int {
        val have = days.filter { it.items.isNotEmpty() }.map { it.date }.toSet()
        var d: LocalDate = today()
        if (d.toString() !in have) d = d.minus(DatePeriod(days = 1))
        var n = 0
        while (d.toString() in have) {
            n++
            d = d.minus(DatePeriod(days = 1))
        }
        return n
    }
}
