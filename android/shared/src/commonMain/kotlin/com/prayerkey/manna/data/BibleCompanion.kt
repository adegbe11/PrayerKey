package com.prayerkey.manna.data

import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.platform.readAsset
import kotlin.concurrent.Volatile
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject

/** A place in the KJV. [verse] is null when only a chapter is meant. */
data class VersePlace(val book: String, val chapter: Int, val verse: Int?) {
    val label: String get() = if (verse != null) "$book $chapter:$verse" else "$book $chapter"
}

data class CompanionKeyVerse(val place: VersePlace, val note: String)

data class CompanionBook(
    val slug: String,
    val name: String,
    val overview: String,
    val themes: List<String>,
    val keyVerses: List<CompanionKeyVerse>,
    val relatedPrayers: List<String>,
)

data class GuideLink(val href: String, val label: String)

data class GuideSection(val heading: String, val paragraphs: List<String>, val links: List<GuideLink>)

data class Guide(
    val slug: String,
    val title: String,
    val metaDesc: String,
    val readMinutes: Int,
    val intro: String,
    val sections: List<GuideSection>,
    val faqs: List<Pair<String, String>>,
)

/** Modern wording someone may remember, pointing at the KJV verse it comes from. */
data class ModernQuote(val place: VersePlace, val phrases: List<String>)

data class BibleCompanionData(
    val books: List<CompanionBook>,
    val guides: List<Guide>,
    val modernQuotes: List<ModernQuote>,
)

/**
 * The website's Bible companion, on the device: an overview of every book,
 * the reading guides, and the modern wording of well known verses. Parsed once.
 * Verse words are never stored here; they come from [OfflineBible].
 */
object BibleCompanion {

    @Volatile private var cached: BibleCompanionData? = null

    fun load(context: PlatformContext): BibleCompanionData =
        cached ?: read(context).also { if (it.books.isNotEmpty()) cached = it }

    fun book(context: PlatformContext, name: String): CompanionBook? =
        load(context).books.firstOrNull { it.name == name }

    fun bookBySlug(context: PlatformContext, slug: String): CompanionBook? =
        load(context).books.firstOrNull { it.slug == slug }

    /** "1-corinthians-13-4" to 1 Corinthians 13:4. */
    fun placeFromSlug(context: PlatformContext, slug: String): VersePlace? {
        val m = Regex("^(.+)-(\\d+)-(\\d+)$").matchEntire(slug.trim().lowercase()) ?: return null
        val name = bookBySlug(context, m.groupValues[1])?.name ?: slugName(m.groupValues[1]) ?: return null
        return VersePlace(name, m.groupValues[2].toInt(), m.groupValues[3].toInt())
    }

    private fun slugName(slug: String): String? =
        BibleCanon.books.firstOrNull { it.name.lowercase().replace(' ', '-') == slug }?.name

    /**
     * Verses whose modern wording matches [query]. Both are cut down to
     * lowercase letters and spaces; a phrase matches when it holds the query
     * or the query holds it. Fewer than three words never matches.
     */
    fun modernMatches(context: PlatformContext, query: String): List<VersePlace> {
        val q = normalise(query)
        if (q.split(' ').count { it.isNotEmpty() } < 3) return emptyList()
        return load(context).modernQuotes
            .filter { quote -> quote.phrases.any { p -> val n = normalise(p); n.isNotEmpty() && (n.contains(q) || q.contains(n)) } }
            .map { it.place }
            .distinct()
    }

    fun normalise(text: String): String =
        text.lowercase().replace(Regex("[^a-z ]"), " ").replace(Regex("\\s+"), " ").trim()

    private fun read(context: PlatformContext): BibleCompanionData = runCatching {
        val raw = context.readAsset("bible-companion.json") ?: return empty()
        val root = Json.parseToJsonElement(raw).jsonObject
        BibleCompanionData(
            books = root.objects("books").mapNotNull { runCatching { book(it) }.getOrNull() },
            guides = root.objects("guides").mapNotNull { runCatching { guide(it) }.getOrNull() },
            modernQuotes = root.objects("modernQuotes").mapNotNull { runCatching { quote(it) }.getOrNull() },
        )
    }.getOrDefault(empty())

    private fun empty() = BibleCompanionData(emptyList(), emptyList(), emptyList())

    private fun book(item: JsonObject): CompanionBook {
        val name = item.getString("name")
        return CompanionBook(
            slug = item.getString("slug"),
            name = name,
            overview = item.optString("overview"),
            themes = item.strings("themes"),
            keyVerses = item.objectsOf("keyVerses").mapNotNull { kv ->
                val m = Regex("-(\\d+)-(\\d+)$").find(kv.optString("ref")) ?: return@mapNotNull null
                CompanionKeyVerse(VersePlace(name, m.groupValues[1].toInt(), m.groupValues[2].toInt()), kv.optString("note"))
            },
            relatedPrayers = item.strings("relatedPrayers"),
        )
    }

    private fun guide(item: JsonObject) = Guide(
        slug = item.getString("slug"),
        title = item.getString("title"),
        metaDesc = item.optString("metaDesc"),
        readMinutes = item.optInt("readMinutes", 5),
        intro = item.optString("intro"),
        sections = item.objectsOf("sections").map { s ->
            GuideSection(
                heading = s.optString("heading"),
                paragraphs = s.optString("body").split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() },
                links = s.objectsOf("links").map { GuideLink(it.optString("href"), it.optString("label")) },
            )
        },
        faqs = item.objectsOf("faqs").map { it.optString("q") to it.optString("a") },
    )

    private fun quote(item: JsonObject): ModernQuote? {
        val m = Regex("^(.+?)\\s+(\\d+):(\\d+)").find(item.getString("ref").trim()) ?: return null
        val book = canonName(m.groupValues[1]) ?: return null
        return ModernQuote(VersePlace(book, m.groupValues[2].toInt(), m.groupValues[3].toInt()), item.strings("phrases"))
    }

    /** "Psalm" to "Psalms", and any other name as BibleCanon spells it. */
    private fun canonName(raw: String): String? {
        val r = raw.trim()
        BibleCanon.books.firstOrNull { it.name.equals(r, true) }?.let { return it.name }
        if (r.equals("Psalm", true)) return "Psalms"
        if (r.equals("Song of Songs", true)) return "Song of Solomon"
        return null
    }

    private fun JsonObject.objects(key: String): List<JsonObject> = objectsOf(key)

    private fun JsonObject.objectsOf(key: String): List<JsonObject> =
        (optArray(key) ?: JsonArray(emptyList())).mapNotNull { it as? JsonObject }

    private fun JsonObject.strings(key: String): List<String> =
        (optArray(key) ?: JsonArray(emptyList())).mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
}

/**
 * Reads a typed or spoken Bible reference: "john 3:16", "Psalm 23",
 * "1 cor 13 4", "first john 4 8", "song of songs 2". Books may be shortened
 * to their first letters as long as only one book fits.
 */
object ReferenceQuery {

    private val numberWords = mapOf(
        "1" to "1", "i" to "1", "first" to "1", "one" to "1", "1st" to "1",
        "2" to "2", "ii" to "2", "second" to "2", "two" to "2", "2nd" to "2",
        "3" to "3", "iii" to "3", "third" to "3", "three" to "3", "3rd" to "3",
    )

    private val aliases = mapOf(
        "psalm" to "Psalms", "ps" to "Psalms", "psa" to "Psalms",
        "song of songs" to "Song of Solomon", "songs" to "Song of Solomon", "song" to "Song of Solomon",
        "revelations" to "Revelation", "rev" to "Revelation",
        "jn" to "John", "mt" to "Matthew", "mk" to "Mark", "lk" to "Luke",
        "gen" to "Genesis", "ex" to "Exodus", "prov" to "Proverbs", "phil" to "Philippians",
        "judg" to "Judges", "jud" to "Jude",
    )

    fun parse(query: String): VersePlace? {
        val cleaned = query.lowercase()
            .replace(Regex("[:.,]"), " ")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ").trim()
        if (cleaned.isEmpty()) return null
        val words = cleaned.split(' ')
        val numbersAt = words.indexOfFirst { it.all(Char::isDigit) }.let { first ->
            // a leading "1" in "1 cor" is part of the book
            if (first == 0 && words.size > 1 && !words[1].all(Char::isDigit)) {
                words.drop(1).indexOfFirst { it.all(Char::isDigit) }.let { if (it < 0) -1 else it + 1 }
            } else first
        }
        if (numbersAt <= 0) return null
        val nums = words.drop(numbersAt).takeWhile { it.all(Char::isDigit) }.map { it.toInt() }
        if (nums.isEmpty() || words.size > numbersAt + nums.size || nums.size > 3) return null
        val book = book(words.take(numbersAt)) ?: return null
        val chapter = nums[0]
        if (chapter !in 1..BibleCanon.chapters(book)) return null
        val oneChapter = BibleCanon.chapters(book) == 1
        // "Jude 3" means verse 3 in a book of one chapter
        if (oneChapter && nums.size == 1 && chapter > 1) return VersePlace(book, 1, chapter)
        return VersePlace(book, chapter, nums.getOrNull(1))
    }

    private fun book(parts: List<String>): String? {
        if (parts.isEmpty()) return null
        var number: String? = null
        var rest = parts
        if (parts.size > 1) numberWords[parts[0]]?.let { number = it; rest = parts.drop(1) }
        val name = rest.joinToString(" ")
        if (name.isEmpty()) return null
        aliases[name]?.let { if (number == null) return it }
        val candidates = BibleCanon.books.map { it.name }.filter { full ->
            val pieces = full.split(' ')
            val hasNumber = pieces[0].all(Char::isDigit)
            if (hasNumber != (number != null)) return@filter false
            if (hasNumber && pieces[0] != number) return@filter false
            val bare = (if (hasNumber) pieces.drop(1) else pieces).joinToString(" ").lowercase()
            bare == name || (name.length >= 2 && bare.startsWith(name))
        }
        candidates.firstOrNull { full -> full.lowercase().endsWith(name) }?.let { return it }
        return candidates.singleOrNull()
            // "jo" fits Job, Joel, John, Jonah, Joshua; a short prefix picks the most read
            ?: candidates.firstOrNull { it in Preferred }
    }

    private val Preferred = setOf("John", "Philippians", "Matthew", "Judges", "Exodus", "Psalms", "1 John", "2 John", "1 Corinthians", "2 Corinthians")
}
