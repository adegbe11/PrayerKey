package com.prayerkey.manna.data

import com.prayerkey.manna.platform.encodeUrlComponent
import com.prayerkey.manna.platform.httpRequest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

data class DetectedVerse(val detected: Boolean, val reference: String, val text: String, val confidence: Double)

object PrayerKeyApi {
    // www is canonical — the bare domain 301s, and Android's HttpURLConnection
    // drops POST bodies on cross-host redirects (broke prayer/generate).
    private const val BASE_URL = "https://www.prayerkey.com"

    suspend fun createDonationCheckout(amount: Int, monthly: Boolean): String {
        val body = buildJsonObject {
            put("amount", amount)
            put("frequency", if (monthly) "monthly" else "once")
        }
        return request("/api/give/checkout", "POST", body).getString("url")
    }

    suspend fun generatePrayer(request: String, moods: List<String>): GeneratedPrayer {
        val body = buildJsonObject {
            put("userInput", request)
            putJsonArray("moods") { moods.forEach { add(JsonPrimitive(it)) } }
        }
        val json = request("/api/prayer/generate", "POST", body)
        val verses = json.optArray("verses")?.mapNotNull { it as? JsonObject }.orEmpty()
        return GeneratedPrayer(
            id = json.getString("id"), title = json.getString("title"), prayer = json.getString("prayer"),
            encouragement = json.optString("encouragement"),
            verses = verses.map { it.optString("ref") to it.optString("text") },
        )
    }

    /**
     * The prayer experience must never become a dead button because a phone is
     * offline or the API is briefly unavailable. Prefer the server's richer
     * response, then create a complete Scripture-shaped prayer locally.
     */
    suspend fun generatePrayerReliable(userRequest: String, moods: List<String>): GeneratedPrayer =
        runCatching { generatePrayer(userRequest, moods) }.getOrElse {
            localPrayer(userRequest, moods)
        }

    private fun localPrayer(userRequest: String, moods: List<String>): GeneratedPrayer {
        val need = userRequest.trim().replace(Regex("\\s+"), " ")
            .replace(Regex("^(please\\s+)?(help\\s+me\\s+)?pray\\s+(for|about|over)\\s+", RegexOption.IGNORE_CASE), "")
            .trimEnd('.', '!', '?', ',')
            .ifBlank { "the need I carry today" }
        val lower = (need + " " + moods.joinToString(" ")).lowercase()
        val who = whoFor(need)
        fun has(vararg words: String) = words.any { Regex("\\b$it").containsMatchIn(lower) }

        // Whole verses, King James Version, word for word.
        data class Need(val theme: String, val ref: String, val text: String, val ask: String)
        val n = when {
            has("thank", "grateful", "praise", "testimony") -> Need("thanksgiving", "Psalm 107:1",
                "O give thanks unto the LORD, for he is good: for his mercy endureth for ever.",
                "Before anything else, thank You. Thank You for mercy none of us earned and for prayers You have already answered. Keep this heart grateful in every season.")
            has("heal", "sick", "pain", "hospital", "surgery", "cancer", "ill") -> Need("healing", "Psalm 103:2-3",
                "Bless the LORD, O my soul, and forget not all his benefits: Who forgiveth all thine iniquities; who healeth all thy diseases;",
                "Breathe Your life into ${who.obj} body. Where there is pain, bring relief; where there is weakness, bring strength; and guide every hand that gives care.")
            has("job", "work", "money", "debt", "rent", "provision", "business", "finance") -> Need("provision", "Philippians 4:19",
                "But my God shall supply all your need according to his riches in glory by Christ Jesus.",
                "You are the God who provides. Open the right door at the right time, give ${who.obj} favour with those who decide, and supply every need from Your riches.")
            has("travel", "journey", "flight", "trip") -> Need("journey mercies", "Psalm 121:8",
                "The LORD shall preserve thy going out and thy coming in from this time forth, and even for evermore.",
                "Go before ${who.obj}, stand behind ${who.obj}, and be beside ${who.obj} on the way. Bring ${who.obj} to the destination safely and in peace.")
            has("wisdom", "decision", "direction", "confused", "choose", "exam", "study") -> Need("wisdom", "James 1:5",
                "If any of you lack wisdom, let him ask of God, that giveth to all men liberally, and upbraideth not; and it shall be given him.",
                "Give ${who.obj} wisdom for the next step. Make the right path plain, close every door that would lead away from Your will, and settle ${who.pos} heart with peace.")
            has("fear", "afraid", "anxious", "anxiety", "worry", "worried", "scared", "stress", "sleep") -> Need("peace of mind", "Philippians 4:6-7",
                "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God. And the peace of God, which passeth all understanding, shall keep your hearts and minds through Christ Jesus.",
                "Quiet the storm inside ${who.obj}. Take the worries that are too heavy to carry, replace fear with faith, and let Your peace keep ${who.pos} heart and mind.")
            has("family", "marriage", "husband", "wife", "home", "child", "children") -> Need("my family", "Acts 16:31",
                "And they said, Believe on the Lord Jesus Christ, and thou shalt be saved, and thy house.",
                "Cover this home with Your protection. Where there is distance, bring closeness; where there is conflict, bring peace; and let love lead every conversation.")
            else -> Need("this need", "Psalm 37:5",
                "Commit thy way unto the LORD; trust also in him; and he shall bring it to pass.",
                "Give wisdom for what must be done, courage for what must be faced, and peace about what must be left in Your hands.")
        }
        val feeling = moods.firstOrNull()?.lowercase()?.let { " You see that I feel $it, and I do not have to hide it from You." }.orEmpty()
        val gap = if (who.self) "" else "\n\nI stand in the gap for ${who.name}. You love ${who.obj} even more than I do, and You see every part of this."
        return GeneratedPrayer(
            id = "local-${nowMillis()}",
            title = when {
                !who.self -> "A prayer for ${who.name}"
                n.theme == "thanksgiving" -> "A prayer of thanksgiving"
                else -> "A prayer for ${n.theme}"
            },
            prayer = "Father, I come to You honestly and without pretending.$feeling\n\n" +
                "I lay this at Your feet: $need. You know it fully, even better than I can put it into words.$gap\n\n" +
                "Lord, ${n.ask.replaceFirstChar { it.lowercase() }}\n\n" +
                "I leave this in Your faithful hands, and I choose to walk in peace. In the name of Jesus Christ I pray.",
            encouragement = "",
            verses = listOf(n.ref to n.text),
        )
    }

    private class Who(val self: Boolean, val name: String, val obj: String, val pos: String)

    /** "my brother lost his job" is a prayer for my brother, in his words. */
    private fun whoFor(text: String): Who {
        val he = listOf("brother", "father", "dad", "daddy", "son", "husband", "uncle", "grandfather", "grandpa", "boyfriend", "nephew", "pastor")
        val she = listOf("sister", "mother", "mum", "mom", "mummy", "daughter", "wife", "aunt", "aunty", "grandmother", "grandma", "girlfriend", "niece")
        val they = listOf("best friend", "friend", "parents", "children", "kids", "family", "baby", "colleague", "neighbour", "neighbor", "cousin")
        val m = Regex("\\b(my|our)\\s+(${(they + he + she).joinToString("|")})\\b", RegexOption.IGNORE_CASE).find(text)
        if (m != null) {
            val word = m.groupValues[2].lowercase()
            val name = "${m.groupValues[1].lowercase()} $word"
            val lower = text.lowercase()
            return when {
                word in he || (word in they && Regex("\\b(he|him|his)\\b").containsMatchIn(lower) && word.endsWith("friend")) -> Who(false, name, "him", "his")
                word in she || (word in they && Regex("\\b(she|her)\\b").containsMatchIn(lower) && word.endsWith("friend")) -> Who(false, name, "her", "her")
                else -> Who(false, name, "them", "their")
            }
        }
        return Who(true, "me", "me", "my")
    }

    suspend fun prayerTopics(): List<PrayerTopic> {
        val topics = request("/api/prayer/topics", "GET").getArray("topics")
        return topics.map { element ->
            val item = element.jsonObject
            val scripture = item.optArray("scripture")?.mapNotNull { it as? JsonObject }.orEmpty()
            val points = item.optArray("prayerPoints").orEmpty()
            PrayerTopic(
                slug = item.getString("slug"), title = item.getString("title"),
                category = item.getString("category"), prayer = item.getString("prayer"),
                scripture = scripture.map { it.optString("ref") to it.optString("text") },
                prayerPoints = points.map { (it as JsonPrimitive).content },
            )
        }
    }

    suspend fun searchBible(query: String, translation: String): List<RemoteVerse> {
        val q = encodeUrlComponent(query)
        val json = request("/api/bible/search?q=$q&translation=$translation", "GET")
        val results = json.optArray("results")?.mapNotNull { it as? JsonObject }.orEmpty()
        return results.map { RemoteVerse(it.optString("ref"), it.optString("text"), it.optString("translation", translation)) }
    }

    /**
     * Public-domain translations served straight from bible-api.com —
     * no key, no cost, always available. Used for WEB/ASV/BBE/DARBY/YLT.
     * Reference lookups only; keyword search happens on the offline KJV
     * first, then the found references are re-fetched in this version.
     */
    suspend fun freeVerse(reference: String, apiId: String): RemoteVerse? = runCatching {
        val encoded = encodeUrlComponent(reference)
        val result = httpRequest("https://bible-api.com/$encoded?translation=$apiId", "GET", null, mapOf("Accept" to "application/json"))
        check(result.code in 200..299)
        val json = Json.parseToJsonElement(result.text).jsonObject
        val verseText = json.optString("text").trim().replace(Regex("\\s+"), " ")
        if (verseText.isBlank()) null
        else RemoteVerse(json.optString("reference", reference), verseText, json.optString("translation_id", apiId).uppercase())
    }.getOrNull()

    private suspend fun request(path: String, method: String, body: JsonObject? = null): JsonObject {
        val result = httpRequest(
            BASE_URL + path, method, body?.toString(),
            mapOf("Accept" to "application/json", "Content-Type" to "application/json"),
        )
        if (result.code !in 200..299) {
            val error = runCatching { Json.parseToJsonElement(result.text.ifBlank { "{}" }).jsonObject.optString("error", "") }.getOrDefault("")
            throw IllegalStateException(error.ifBlank { "PrayerKey request failed" })
        }
        return Json.parseToJsonElement(result.text).jsonObject
    }
}
