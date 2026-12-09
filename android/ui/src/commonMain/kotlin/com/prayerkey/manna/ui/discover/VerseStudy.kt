package com.prayerkey.manna.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.BibleVerse
import com.prayerkey.manna.data.OfflineBible
import com.prayerkey.manna.data.VerseMarks
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.shareText
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable

private val StudyViolet = Color(0xFF6200ED)
private val StudyWash = Color(0xFFF1E9FF)

/** "1 John 4:8" split into its book, chapter and verse. */
internal data class VerseStudyRef(val book: String, val chapter: Int, val verse: Int, val lastVerse: Int = verse) {
    val label: String get() = if (lastVerse > verse) "$book $chapter:$verse-$lastVerse" else "$book $chapter:$verse"

    companion object {
        fun parse(ref: String): VerseStudyRef? {
            val trimmed = ref.trim()
            val book = trimmed.substringBeforeLast(' ', "").ifBlank { return null }
            val cv = trimmed.substringAfterLast(' ')
            val chapter = cv.substringBefore(':').toIntOrNull() ?: return null
            val verses = cv.substringAfter(':', "")
            val first = verses.substringBefore('-').toIntOrNull() ?: return null
            val last = verses.substringAfter('-', "").toIntOrNull() ?: first
            // the Bible tab sometimes says "Psalm" for one psalm
            val canon = if (book == "Psalm") "Psalms" else book
            return VerseStudyRef(canon, chapter, first, maxOf(first, last))
        }
    }
}

/** The words of a reference, from the bundled KJV. Empty when it cannot be found. */
internal suspend fun loadVerseStudyText(bible: OfflineBible, ref: String): String {
    val r = VerseStudyRef.parse(ref) ?: return ""
    return bible.chapter(r.book, r.chapter).filter { it.verse in r.verse..r.lastVerse }.joinToString(" ") { it.text }
}

/**
 * One verse, studied: the words large, the verses around it, the verses that
 * speak to it, and the reader's own note. A cross reference opens in place,
 * and Back walks back down the trail.
 */
@Composable
fun VerseStudyScreen(ref: String, text: String, onClose: () -> Unit) {
    var trail by remember(ref) { mutableStateOf(listOf(ref to text)) }
    val (here, hereText) = trail.last()
    val back: () -> Unit = {
        if (trail.size > 1) { trail = trail.dropLast(1) } else { onClose() }
    }
    BackHandler(onBack = back)
    val context = platformContext()
    val bible = remember { OfflineBible(context) }
    val parsed = remember(here) { VerseStudyRef.parse(here) }
    var around by remember(here) { mutableStateOf<List<BibleVerse>>(emptyList()) }
    var related by remember(here) { mutableStateOf<List<BibleVerse>?>(null) }
    var whole by remember(here) { mutableStateOf(false) }
    LaunchedEffect(here) {
        VerseMarks.load(context)
        val r = parsed ?: run { related = emptyList(); return@LaunchedEffect }
        val chapter = bible.chapter(r.book, r.chapter)
        around = chapter
        val self = chapter.firstOrNull { it.verse == r.verse } ?: BibleVerse(r.book, r.chapter, r.verse, hereText)
        related = runCatching { bible.related(self, 6) }.getOrDefault(emptyList())
    }
    val marks by VerseMarks.all.collectAsState()
    val mark = marks.firstOrNull { it.ref == here }
    var draft by remember(here) { mutableStateOf(VerseMarks.of(here)?.note.orEmpty()) }

    Box(Modifier.fillMaxSize().background(Pk.Cream)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                StudyRoundIcon(if (trail.size > 1) Icons.Outlined.ArrowBack else Icons.Outlined.Close, if (trail.size > 1) "Back" else "Close", onClick = back)
                Spacer(Modifier.weight(1f))
                Text("Study", fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Pk.Muted)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(38.dp))
            }

            Text(
                here, Modifier.padding(top = 28.dp), fontFamily = UtilitySans, fontWeight = FontWeight.Bold,
                fontSize = 13.sp, color = StudyViolet, letterSpacing = 1.sp,
            )
            Text(
                hereText, Modifier.padding(top = 10.dp), fontFamily = DisplaySerif, fontSize = 27.sp, lineHeight = 38.sp, color = Pk.Charcoal,
            )

            // the chapter around it
            if (parsed != null && around.isNotEmpty()) {
                StudyHeading(com.prayerkey.manna.data.readableRef("${parsed.book} ${parsed.chapter}"))
                val shown = if (whole) around else around.filter { it.verse in (parsed.verse - 3)..(parsed.lastVerse + 3) }
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(Pk.CardRadius)).background(Color.White).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    shown.forEach { v ->
                        val self = v.verse in parsed.verse..parsed.lastVerse
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(if (self) StudyWash else Color.Transparent)
                                .padding(horizontal = if (self) 10.dp else 0.dp, vertical = if (self) 8.dp else 0.dp),
                        ) {
                            Text(
                                "${v.verse}", Modifier.width(28.dp).padding(top = 3.dp), fontFamily = UtilitySans,
                                fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (self) StudyViolet else Pk.Muted,
                            )
                            Text(
                                v.text, fontFamily = DisplaySerif, fontSize = 17.sp, lineHeight = 25.sp,
                                color = if (self) Pk.Charcoal else Pk.Charcoal.copy(alpha = .72f),
                                fontWeight = if (self) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                    if (around.size > shown.size || whole) {
                        Text(
                            if (whole) "Show less" else "Read the whole chapter",
                            Modifier.padding(top = 4.dp).clip(RoundedCornerShape(99.dp)).clickable { whole = !whole }
                                .padding(vertical = 6.dp),
                            fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudyViolet,
                        )
                    }
                }
            }

            // verses that speak to it
            StudyHeading("Related verses")
            val list = related
            when {
                list == null -> Text("Finding verses", fontFamily = UtilitySans, fontSize = 14.sp, color = Pk.Muted)
                list.isEmpty() -> Text("None found for this verse.", fontFamily = UtilitySans, fontSize = 14.sp, color = Pk.Muted)
                else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    list.forEach { v ->
                        Column(
                            Modifier.fillMaxWidth().pressable().clip(RoundedCornerShape(20.dp)).background(Color.White)
                                .clickable { trail = trail + (v.reference to v.text) }.padding(16.dp),
                        ) {
                            Text(com.prayerkey.manna.data.readableRef(v.reference), fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudyViolet)
                            Text(
                                v.text, Modifier.padding(top = 6.dp), fontFamily = DisplaySerif, fontSize = 16.sp, lineHeight = 23.sp,
                                color = Pk.Charcoal, maxLines = 4,
                            )
                        }
                    }
                }
            }

            // the reader's own note
            StudyHeading("My note")
            OutlinedTextField(
                value = draft,
                onValueChange = {
                    draft = it
                    VerseMarks.update(context, here, hereText, studyNowMs()) { m -> m.copy(note = it) }
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("What is God saying to you here?", color = Pk.Muted) },
                minLines = 3, shape = RoundedCornerShape(18.dp),
                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontSize = 17.sp, lineHeight = 24.sp, color = Pk.Charcoal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudyViolet, unfocusedBorderColor = if (mark?.note.isNullOrBlank()) Pk.Hair else StudyWash,
                    focusedTextColor = androidx.compose.ui.graphics.Color(0xFF1D1D1F), unfocusedTextColor = androidx.compose.ui.graphics.Color(0xFF1D1D1F), focusedPlaceholderColor = androidx.compose.ui.graphics.Color(0xFF6E6E73), unfocusedPlaceholderColor = androidx.compose.ui.graphics.Color(0xFF6E6E73), cursorColor = androidx.compose.ui.graphics.Color(0xFF6200ED), focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                ),
            )
            Spacer(Modifier.height(48.dp))
        }
    }
}

/* A few plain ways to turn a verse into a prayer. Each weaves in the
   reference and the verse itself, so the words stay Scripture's own. */
private val prayerTemplates: List<(String, String) -> String> = listOf(
    { ref, v -> "Father, your word says, \"$v\" ($ref)\n\nHelp me believe this today and live like it is true. Where I doubt, remind me of what you have said.\n\nIn Jesus' name, amen." },
    { ref, v -> "Lord, thank you for $ref.\n\n\"$v\"\n\nLet these words sink deep into my heart. Show me where I need them most today, and help me hold on to them.\n\nIn Jesus' name, amen." },
    { ref, v -> "Jesus, I come to you with $ref.\n\n\"$v\"\n\nWhere I am weak, be my strength. Where I am afraid, be my peace. Make this true in my life, one day at a time.\n\nAmen." },
    { ref, v -> "Holy Spirit, open my eyes to $ref.\n\n\"$v\"\n\nTeach me what this means for me today, and give me the grace to obey it in the small things.\n\nIn Jesus' name, amen." },
    { ref, v -> "God, I read in $ref, \"$v\"\n\nI want to live by this. Change what needs to change in me, and let the people around me see you in how I live.\n\nIn Jesus' name, amen." },
)

private fun prayerFor(ref: String, verse: String, which: Int): String {
    val v = verse.trim().trimEnd(',', ';', ':').let { if (it.lastOrNull() in listOf('.', '?', '!')) it else "$it." }
    val i = ((which % prayerTemplates.size) + prayerTemplates.size) % prayerTemplates.size
    return prayerTemplates[i](ref, v)
}

/** A verse turned into a short personal prayer, ready to change and share. */
@Composable
fun VerseStudyPrayScreen(ref: String, text: String, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = platformContext()
    val clipboard = LocalClipboardManager.current
    var which by remember(ref) { mutableIntStateOf(ref.hashCode()) }
    var prayer by remember(ref, which) { mutableStateOf(prayerFor(ref, text, which)) }
    var copied by remember(prayer) { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(Pk.Cream)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                StudyRoundIcon(Icons.Outlined.Close, "Close", onClick = onClose)
                Spacer(Modifier.weight(1f))
                StudyRoundIcon(Icons.Outlined.Refresh, "Another prayer") { which++ }
            }
            Text(
                "Pray this verse", Modifier.padding(top = 22.dp), fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp, color = Pk.Charcoal,
            )
            Text(
                ref, Modifier.padding(top = 4.dp), fontFamily = UtilitySans, fontWeight = FontWeight.Bold,
                fontSize = 13.sp, color = StudyViolet, letterSpacing = 1.sp,
            )
            OutlinedTextField(
                value = prayer, onValueChange = { prayer = it },
                modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                minLines = 8, shape = RoundedCornerShape(Pk.CardRadius),
                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = DisplaySerif, fontSize = 19.sp, lineHeight = 29.sp, color = Pk.Charcoal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudyViolet, unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = androidx.compose.ui.graphics.Color(0xFF1D1D1F), unfocusedTextColor = androidx.compose.ui.graphics.Color(0xFF1D1D1F), focusedPlaceholderColor = androidx.compose.ui.graphics.Color(0xFF6E6E73), unfocusedPlaceholderColor = androidx.compose.ui.graphics.Color(0xFF6E6E73), cursorColor = androidx.compose.ui.graphics.Color(0xFF6200ED), focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                ),
            )
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StudyPillButton(if (copied) "Copied" else "Copy", Icons.Outlined.ContentCopy, filled = false, modifier = Modifier.weight(1f)) {
                    clipboard.setText(AnnotatedString(prayer.trim()))
                    copied = true
                }
                StudyPillButton("Share", Icons.Outlined.Share, filled = true, modifier = Modifier.weight(1f)) {
                    shareText(context, prayer.trim(), "Share prayer")
                }
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun StudyHeading(title: String) {
    Text(
        title.uppercase(), Modifier.padding(top = 34.dp, bottom = 12.dp), fontFamily = UtilitySans,
        fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, color = Pk.Muted,
    )
}

@Composable
internal fun StudyRoundIcon(icon: ImageVector, label: String, dark: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape)
            .background(if (dark) Color.White.copy(alpha = .14f) else Color.White)
            .then(if (dark) Modifier else Modifier.border(1.dp, Pk.Hair, CircleShape))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = if (dark) Color.White else Pk.Charcoal, modifier = Modifier.size(18.dp)) }
}

@Composable
internal fun StudyPillButton(label: String, icon: ImageVector, filled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.pressable().clip(RoundedCornerShape(99.dp))
            .background(if (filled) StudyViolet else Color.White)
            .then(if (filled) Modifier else Modifier.border(1.dp, Pk.Hair, RoundedCornerShape(99.dp)))
            .clickable(onClick = onClick).padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (filled) Color.White else StudyViolet, modifier = Modifier.size(18.dp))
        Text(
            label, Modifier.padding(start = 8.dp), fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            color = if (filled) Color.White else Pk.Charcoal,
        )
    }
}

internal fun studyNowMs(): Long = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
