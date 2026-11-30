package com.prayerkey.manna.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.prayerkey.manna.data.OfflineBible
import com.prayerkey.manna.data.discover.HeartVerse
import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.ui.platform.platformContext

/** A counter for saying one prayer many times, with a ring, a breathing pace and a small history. */
@Composable
fun PrayerCounterScreen(onClose: () -> Unit) { CounterRoom(onClose) }

/** "How do you feel?": a grid of feelings, each opening verses and a prayer. */
@Composable
fun FeelingsScreen(onClose: () -> Unit) { FeelingsRoom(onClose) }

/** A jar of thank-yous to God, three a day. */
@Composable
fun GratitudeScreen(onClose: () -> Unit) { GratitudeRoom(onClose) }

/* ── shared by the three heart tools ─────────────────────────────────── */

private val verseCache = mutableMapOf<String, String>()

/** Bible headings that sit at the start of a verse in this KJV: "[A Psalm of David.]" and Psalm 119's "NUN." */
private val Heading = Regex("^\\s*(\\[[^\\]]*\\]\\s*)?([A-Z]{2,}\\.\\s+)?")

/** The KJV words of [verse], read from the bundled Bible. Blank if it cannot be read. */
internal suspend fun heartVerseText(context: PlatformContext, verse: HeartVerse): String {
    verseCache[verse.reference]?.let { return it }
    val chapter = runCatching { OfflineBible(context).chapter(verse.book, verse.chapter) }.getOrDefault(emptyList())
    val text = chapter.filter { it.verse in verse.verse..verse.to }
        .joinToString(" ") { it.text.replaceFirst(Heading, "").trim() }
        .trim()
    if (text.isNotEmpty()) verseCache[verse.reference] = text
    return text
}

/** Loads the words of [verse] once and returns them, blank while loading. */
@Composable
internal fun rememberHeartVerse(verse: HeartVerse?): String {
    val context = platformContext()
    var text by remember(verse) { mutableStateOf(verse?.let { verseCache[it.reference] }.orEmpty()) }
    LaunchedEffect(verse) { if (verse != null && text.isEmpty()) text = heartVerseText(context, verse) }
    return text
}

@Composable
internal fun HeartCloseButton(onClose: () -> Unit, tint: Color, fill: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.size(38.dp).clip(CircleShape).background(fill).clickable(onClick = onClose),
        contentAlignment = Alignment.Center,
    ) { Icon(Icons.Outlined.Close, "Close", tint = tint, modifier = Modifier.size(18.dp)) }
}
