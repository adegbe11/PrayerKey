package com.prayerkey.manna.data.discover

/**
 * A Bible reference for the Learn and Play features: a book named exactly as
 * in BibleCanon, a chapter and a verse, or a short run of verses.
 * Only the reference is stored; the words are read from the offline KJV.
 */
data class LearnRef(val book: String, val chapter: Int, val verse: Int, val end: Int = verse) {
    val label: String get() = if (end > verse) "$book $chapter:$verse-$end" else "$book $chapter:$verse"
}

/** Short form used by the data tables. */
internal fun r(book: String, chapter: Int, verse: Int, end: Int = verse) = LearnRef(book, chapter, verse, end)
