package com.prayerkey.manna.data.discover

/**
 * One card in a deck: a name of God, an "in Christ" truth, a promise or a
 * blessing. Only references are kept here; the KJV words are read from the
 * offline Bible when the card is shown.
 */
data class DeckCard(
    /** Unique within its deck, e.g. "jehovah-jireh". */
    val id: String,
    val title: String,
    /** What the name means, or a short second line. Blank when there is none. */
    val subtitle: String = "",
    /** "Hebrew", "Greek" or "Aramaic" when [title] or [subtitle] is a name in that language. */
    val tongue: String = "",
    /** Plain meaning, one to three sentences. */
    val meaning: String,
    /** A short line to pray, declare or speak. */
    val pray: String,
    /** KJV references such as "Genesis 22:14" or "Isaiah 40:28-31". */
    val refs: List<String>,
    /** The need a promise answers ("Fear", "Provision"...), blank in other decks. */
    val group: String = "",
)

data class Deck(
    /** "names", "in-christ", "promises", "blessings". Also the DiscoverSaves kind. */
    val id: String,
    val title: String,
    /** The label above [DeckCard.pray]. */
    val prayLabel: String,
    val cards: List<DeckCard>,
)

/** A parsed reference: one chapter, a run of verses. */
data class DeckRef(val book: String, val chapter: Int, val first: Int, val last: Int) {
    companion object {
        private val pattern = Regex("""^(.+?)\s+(\d+):(\d+)(?:-(\d+))?$""")

        fun parse(ref: String): DeckRef? {
            val m = pattern.matchEntire(ref.trim()) ?: return null
            val first = m.groupValues[3].toInt()
            val last = m.groupValues[4].toIntOrNull() ?: first
            return DeckRef(m.groupValues[1], m.groupValues[2].toInt(), first, maxOf(first, last))
        }
    }
}

object Decks {
    val all: List<Deck> by lazy {
        listOf(
            Deck("names", "Names of God", "Pray it", DeckNames.cards),
            Deck("in-christ", "Who I am in Christ", "Declare it", DeckInChrist.cards),
            Deck("promises", "Promises of God", "Pray it", DeckPromises.cards),
            Deck("blessings", "Blessings", "Speak it", DeckBlessings.cards),
        )
    }

    fun byId(id: String?): Deck = all.firstOrNull { it.id == id } ?: all.first()

    /** The same card all day, a different one tomorrow. [epochDay] is today's day number. */
    fun cardOfTheDay(deck: Deck, epochDay: Long): Int {
        val salt = deck.id.hashCode().toLong() and 0xFFFF
        return ((epochDay * 7 + salt) % deck.cards.size).toInt().let { if (it < 0) it + deck.cards.size else it }
    }
}

/** "Jehovah Jireh" -> "jehovah-jireh". */
internal fun deckSlug(title: String): String =
    title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

internal fun deckCard(
    title: String,
    subtitle: String = "",
    tongue: String = "",
    refs: String,
    meaning: String,
    pray: String,
    group: String = "",
) = DeckCard(
    id = deckSlug(title),
    title = title,
    subtitle = subtitle,
    tongue = tongue,
    meaning = meaning,
    pray = pray,
    refs = refs.split(";").map { it.trim() }.filter { it.isNotEmpty() },
    group = group,
)
