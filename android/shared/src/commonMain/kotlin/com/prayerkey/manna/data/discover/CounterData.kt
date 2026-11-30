package com.prayerkey.manna.data.discover

import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.platform.keyValues
import com.prayerkey.manna.platform.today
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.minus
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** A Bible place: a book named as in BibleCanon, a chapter, and a verse or a run of verses. */
@Serializable
data class HeartVerse(val book: String, val chapter: Int, val verse: Int, val to: Int = verse) {
    val reference: String get() = if (to > verse) "$book $chapter:$verse-$to" else "$book $chapter:$verse"
}

internal fun v(book: String, chapter: Int, verse: Int, to: Int = verse) = HeartVerse(book, chapter, verse, to)

/**
 * One prayer to say over and over. A breath prayer has two halves: [line] is
 * said breathing in, [second] breathing out. The words of [verse] are read from
 * the Bible at runtime.
 */
data class CounterPrayer(
    val id: String,
    val title: String,
    val line: String,
    val second: String = "",
    val verse: HeartVerse? = null,
    val breath: Boolean = false,
)

object CounterPrayers {
    val main: List<CounterPrayer> = listOf(
        CounterPrayer("jesus", "The Jesus Prayer", "Lord Jesus Christ, Son of God,", "have mercy on me.", v("Luke", 18, 38)),
        CounterPrayer("thanks", "Thank you, Jesus", "Thank you, Jesus.", verse = v("2 Corinthians", 9, 15)),
        CounterPrayer("holy", "Holy, holy, holy", "Holy, holy, holy,", "Lord God Almighty.", v("Revelation", 4, 8)),
        CounterPrayer("mercy", "His mercy endureth", "For his mercy", "endureth for ever.", v("Psalms", 136, 1)),
    )

    /** Isaiah 6:3 is shown beside Revelation 4:8 for the "Holy" prayer. */
    val holyAlso: HeartVerse = v("Isaiah", 6, 3)

    val breath: List<CounterPrayer> = listOf(
        CounterPrayer("b-still", "Be still", "Be still", "and know that I am God.", v("Psalms", 46, 10), true),
        CounterPrayer("b-shepherd", "My shepherd", "The Lord is my shepherd,", "I shall not want.", v("Psalms", 23, 1), true),
        CounterPrayer("b-rest", "Come and rest", "Come unto me,", "and I will give you rest.", v("Matthew", 11, 28), true),
        CounterPrayer("b-grace", "Enough grace", "My grace", "is sufficient for thee.", v("2 Corinthians", 12, 9), true),
        CounterPrayer("b-fear", "Fear not", "Fear thou not,", "for I am with thee.", v("Isaiah", 41, 10), true),
        CounterPrayer("b-clean", "A clean heart", "Create in me a clean heart,", "O God.", v("Psalms", 51, 10), true),
        CounterPrayer("b-peace", "My peace", "Peace I leave with you,", "my peace I give unto you.", v("John", 14, 27), true),
        CounterPrayer("b-strength", "My strength", "The Lord is my strength", "and my shield.", v("Psalms", 28, 7), true),
        CounterPrayer("b-christ", "Through Christ", "I can do all things", "through Christ which strengtheneth me.", v("Philippians", 4, 13), true),
        CounterPrayer("b-believe", "Help my unbelief", "Lord, I believe;", "help thou mine unbelief.", v("Mark", 9, 24), true),
        CounterPrayer("b-will", "Thy will", "Thy will be done", "in earth, as it is in heaven.", v("Matthew", 6, 10), true),
        CounterPrayer("b-hand", "Into thine hand", "Into thine hand", "I commit my spirit.", v("Psalms", 31, 5), true),
        CounterPrayer("b-speak", "Speak, Lord", "Speak, Lord;", "for thy servant heareth.", v("1 Samuel", 3, 9), true),
        CounterPrayer("b-abba", "Abba, Father", "Abba,", "Father.", v("Romans", 8, 15), true),
        CounterPrayer("b-search", "Search me", "Search me, O God,", "and know my heart.", v("Psalms", 139, 23), true),
    )

    val all: List<CounterPrayer> get() = main + breath

    fun custom(text: String) = CounterPrayer("custom", "My own prayer", text.trim())

    val targets: List<Int> = listOf(7, 12, 33, 40, 100, 0)
}

/** What the counter keeps: prayers said per day, the chosen prayer and target, and the user's own words. */
@Serializable
data class CounterState(
    /** "2026-11-29" to the number of prayers said that day. */
    val days: Map<String, Int> = emptyMap(),
    val prayerId: String = "jesus",
    val target: Int = 33,
    val custom: String = "",
    val pace: Boolean = false,
)

object CounterStore {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun load(context: PlatformContext): CounterState {
        val raw = context.keyValues("discover_counter").getString("state", "").orEmpty()
        return runCatching { json.decodeFromString(CounterState.serializer(), raw) }.getOrDefault(CounterState())
    }

    fun save(context: PlatformContext, state: CounterState) {
        /* Keep a few months, not forever. */
        val cutoff = today().minus(DatePeriod(days = 120)).toString()
        val trimmed = state.copy(days = state.days.filterKeys { it >= cutoff })
        context.keyValues("discover_counter").edit().putString("state", json.encodeToString(CounterState.serializer(), trimmed)).apply()
    }

    fun todayKey(): String = today().toString()

    /** The last [n] days, oldest first, as (date, count). */
    fun lastDays(state: CounterState, n: Int = 14): List<Pair<kotlinx.datetime.LocalDate, Int>> {
        val now = today()
        return (n - 1 downTo 0).map { back ->
            val d = now.minus(DatePeriod(days = back))
            d to (state.days[d.toString()] ?: 0)
        }
    }
}
