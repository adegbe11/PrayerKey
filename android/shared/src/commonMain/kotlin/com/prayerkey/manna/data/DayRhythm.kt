package com.prayerkey.manna.data

import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.platform.keyValues
import com.prayerkey.manna.platform.today
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The shape of a day with God: did you pray, did you read, did you write.
 * The walk counts any moment; this keeps which kind, so Home can show the
 * day's three steps filling in. Small, and only the last two months.
 */
enum class Rhythm { PRAY, READ, WRITE }

object DayRhythm {
    private const val FILE = "day_rhythm"
    private const val KEEP_DAYS = 60

    private val _today = MutableStateFlow<Set<Rhythm>>(emptySet())
    /** What has been done today, kept fresh for Home. */
    val todayDone: StateFlow<Set<Rhythm>> = _today.asStateFlow()

    private fun day() = today().toEpochDays().toLong()

    private fun read(context: PlatformContext): Set<String> =
        context.keyValues(FILE).getStringSet("done", emptySet()).orEmpty()

    fun load(context: PlatformContext): Set<Rhythm> {
        val d = day()
        val done = read(context).mapNotNull { e ->
            val (at, kind) = e.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
            if (at.toLongOrNull() == d) Rhythm.entries.firstOrNull { it.name == kind } else null
        }.toSet()
        _today.value = done
        return done
    }

    /** Every kept day, newest first, with what was done on it. */
    fun history(context: PlatformContext): List<Pair<Long, Set<Rhythm>>> =
        read(context).mapNotNull { e ->
            val at = e.substringBefore(':').toLongOrNull() ?: return@mapNotNull null
            val kind = Rhythm.entries.firstOrNull { it.name == e.substringAfter(':') } ?: return@mapNotNull null
            at to kind
        }.groupBy({ it.first }, { it.second }).map { (d, k) -> d to k.toSet() }.sortedByDescending { it.first }

    /** Marks today. Safe from any screen, any number of times; also walks the day. */
    fun mark(context: PlatformContext, kind: Rhythm) {
        val d = day()
        val entry = "$d:${kind.name}"
        val before = read(context)
        if (entry !in before) {
            val kept = before.filter { (it.substringBefore(':').toLongOrNull() ?: 0) > d - KEEP_DAYS }.toSet() + entry
            context.keyValues(FILE).edit().putStringSet("done", kept).apply()
        }
        _today.value = _today.value + kind
        runCatching { Walk.mark(context) }
    }
}
