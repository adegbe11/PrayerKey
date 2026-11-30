package com.prayerkey.manna.data.discover

/**
 * The Lord's Prayer, Matthew 6:9-13, taken a line at a time.
 *
 * The words themselves are read from the offline KJV. Each line names its
 * verse and which phrase of that verse it is: a verse is cut into phrases
 * after a comma, colon or full stop that is followed by a capital letter.
 */
data class LordsPrayerLine(
    val verse: Int,
    val part: Int,
    /** The last phrase included; [Int.MAX_VALUE] runs to the end of the verse. */
    val through: Int,
    val meaning: String,
    val prompt: String,
)

object LordsPrayerLines {

    const val BOOK = "Matthew"
    const val CHAPTER = 6
    val ref = LearnRef(BOOK, CHAPTER, 9, 13)

    val lines: List<LordsPrayerLine> = listOf(
        LordsPrayerLine(
            9, 1, 1,
            "We come to God as our Father. Not a distant ruler, but a Father who loves us, who is above all things and still close enough to hear.",
            "Talk to Him as your Father. What do you want to say to Him first?",
        ),
        LordsPrayerLine(
            9, 2, 2,
            "To hallow means to treat as holy. We start by honouring who God is before we ask for anything.",
            "Praise Him for one thing about who He is.",
        ),
        LordsPrayerLine(
            10, 0, 0,
            "We ask for God's good rule to grow, in the world and in our own lives.",
            "Where do you long to see God's kingdom come? Your home, your work, your city?",
        ),
        LordsPrayerLine(
            10, 1, 1,
            "We hand our plans over to Him and ask for His will to be done here, the way it is in heaven.",
            "What plan or worry do you need to hand over to Him today?",
        ),
        LordsPrayerLine(
            11, 0, Int.MAX_VALUE,
            "We trust God for what we need today. Food, strength, money for the bills, one day at a time.",
            "What do you need from Him today?",
        ),
        LordsPrayerLine(
            12, 0, Int.MAX_VALUE,
            "We ask God to forgive us, and we choose to forgive the people who have wronged us.",
            "Is there something to confess, or someone you need to forgive?",
        ),
        LordsPrayerLine(
            13, 0, 0,
            "We ask God to guide us away from what would pull us down, and to keep us safe from the evil one.",
            "Where do you feel weak or tempted right now? Ask Him for help.",
        ),
        LordsPrayerLine(
            13, 1, Int.MAX_VALUE,
            "We end where we began, with God. Everything belongs to Him, the power is His, and the glory is His, for ever.",
            "Finish by giving Him thanks in your own words.",
        ),
    )

    /** The phrases of one verse. */
    fun phrases(text: String): List<String> =
        text.split(Regex("(?<=[,.:;])\\s+(?=[A-Z])")).map { it.trim() }.filter { it.isNotEmpty() }

    /** The words of [line], given the text of its verse, or the whole verse if it does not split as expected. */
    fun words(line: LordsPrayerLine, verseText: String): String {
        val p = phrases(verseText)
        if (line.part >= p.size) return verseText
        val last = minOf(line.through, p.size - 1)
        return p.subList(line.part, last + 1).joinToString(" ")
    }
}
