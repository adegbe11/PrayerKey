package com.prayerkey.manna.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.BibleCompanion
import com.prayerkey.manna.data.OfflineBible
import com.prayerkey.manna.data.ReferenceQuery
import com.prayerkey.manna.data.VersePlace
import com.prayerkey.manna.data.discover.Feeling
import com.prayerkey.manna.data.discover.Feelings
import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable
import kotlinx.coroutines.delay

private data class SearchHit(val place: VersePlace, val label: String, val text: String)
private data class SearchGroup(val title: String, val hits: List<SearchHit>)

/**
 * One box for the whole Bible. Results come in groups: the reference typed,
 * the verse someone means when they quote a modern translation, verses for a
 * feeling, then every verse with the words. Always the KJV words.
 */
@Composable
fun BibleSearchScreen(onOpenVerse: ((book: String, chapter: Int, verse: Int) -> Unit)?, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = platformContext()
    var query by remember { mutableStateOf("") }
    var groups by remember { mutableStateOf<List<SearchGroup>>(emptyList()) }
    var searched by remember { mutableStateOf("") }
    var sheet by remember { mutableStateOf<VersePlace?>(null) }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    LaunchedEffect(query) {
        val q = query.trim()
        if (q.length < 2) { groups = emptyList(); searched = ""; return@LaunchedEffect }
        delay(280)
        groups = searchBible(context, q)
        searched = q
    }

    Column(Modifier.fillMaxSize().background(Pk.Cream).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = Pk.Gutter, end = Pk.Gutter, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Search, null, tint = Pk.Muted, modifier = Modifier.size(20.dp))
                Box(Modifier.weight(1f).padding(start = 10.dp)) {
                    if (query.isEmpty()) {
                        Text("Search the Bible", fontFamily = UtilitySans, fontSize = 17.sp, color = Pk.Muted)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = UtilitySans, fontSize = 17.sp, color = Pk.Charcoal),
                        cursorBrush = SolidColor(Pk.VioletDeep),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Outlined.Close, "Clear", tint = Pk.Muted,
                        modifier = Modifier.size(18.dp).clip(RoundedCornerShape(99.dp)).clickable { query = "" },
                    )
                }
            }
            Text(
                "Done", Modifier.padding(start = 12.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClose).padding(6.dp),
                fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Pk.VioletDeep,
            )
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = Pk.Gutter, end = Pk.Gutter, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (query.isBlank()) {
                item {
                    Column(Modifier.fillMaxWidth().padding(top = 24.dp)) {
                        Text(
                            "Search by a word, or go straight to a chapter.",
                            fontFamily = UtilitySans, fontSize = 15.sp, color = Pk.Muted,
                        )
                        Text(
                            "TRY", Modifier.padding(top = 22.dp, bottom = 10.dp),
                            fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                            letterSpacing = 1.4.sp, color = Pk.Oxblood,
                        )
                        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf("peace", "fear not", "strength", "love", "forgive", "rest", "John 3:16", "Psalm 23").forEach { word ->
                                Text(
                                    word,
                                    Modifier.clip(RoundedCornerShape(99.dp)).background(Color.White)
                                        .clickable { query = word }.padding(horizontal = 16.dp, vertical = 10.dp),
                                    fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Pk.Charcoal,
                                )
                            }
                        }
                    }
                }
            }
            if (searched.isNotEmpty() && groups.isEmpty()) {
                item {
                    Text(
                        "Nothing found", Modifier.fillMaxWidth().padding(top = 40.dp),
                        fontFamily = DisplaySerif, fontSize = 20.sp, color = Pk.Muted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
            groups.forEach { group ->
                item(key = "g-${group.title}") {
                    Text(
                        com.prayerkey.manna.data.readableRef(group.title).uppercase(), Modifier.padding(top = 18.dp, bottom = 2.dp),
                        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = Pk.Muted,
                    )
                }
                items(group.hits, key = { "${group.title}-${it.label}" }) { hit ->
                    Column(
                        Modifier.fillMaxWidth().pressable(scaleTo = .98f).clip(RoundedCornerShape(18.dp)).background(Color.White)
                            .clickable {
                                val open = onOpenVerse
                                if (open != null) open(hit.place.book, hit.place.chapter, hit.place.verse ?: 1)
                                else sheet = hit.place
                            }
                            .padding(16.dp),
                    ) {
                        Text(com.prayerkey.manna.data.readableRef(hit.label), fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp, color = Pk.VioletDeep)
                        Text(
                            hit.text, Modifier.padding(top = 6.dp),
                            fontFamily = DisplaySerif, fontSize = 17.sp, lineHeight = 25.sp, color = Pk.Charcoal,
                        )
                    }
                }
            }
        }
    }
    sheet?.let { VerseMarkSheet(it) { sheet = null } }
}

private suspend fun searchBible(context: PlatformContext, query: String): List<SearchGroup> {
    val bible = OfflineBible(context)
    val groups = mutableListOf<SearchGroup>()
    val shown = mutableSetOf<String>()
    fun keep(hits: List<SearchHit>) = hits.filter { it.text.isNotBlank() && shown.add(it.label) }

    // (a) a reference
    val reference = ReferenceQuery.parse(query)
    reference?.let { place ->
        val chapter = runCatching { bible.chapter(place.book, place.chapter) }.getOrDefault(emptyList())
        val verses = if (place.verse != null) chapter.filter { it.verse == place.verse } else chapter
        val hits = keep(
            verses.map(::hit),
        )
        if (hits.isNotEmpty()) groups += SearchGroup(place.label, hits)
    }

    // (b) modern wording
    val modern = keep(BibleCompanion.modernMatches(context, query).map { SearchHit(it, it.label, kjvText(context, it)) })
    if (modern.isNotEmpty()) groups += SearchGroup("Did you mean", modern)

    // (c) a feeling
    feelingFor(query)?.let { feeling ->
        val hits = keep(
            feeling.verses.map { hv ->
                SearchHit(VersePlace(hv.book, hv.chapter, hv.verse), hv.reference, heartVerseText(context, hv))
            },
        )
        if (hits.isNotEmpty()) groups += SearchGroup(feeling.name, hits)
    }

    // (d) words
    if (reference == null && query.length >= 3) {
        val found = runCatching { bible.search(query, limit = 50) }.getOrDefault(emptyList())
        val hits = keep(
            found.map(::hit),
        )
        if (hits.isNotEmpty()) groups += SearchGroup("Verses with these words", hits)
    }
    return groups
}

/** Other words people use for each feeling. */
private val FeelingWords: Map<String, List<String>> = mapOf(
    "anxious" to listOf("anxious", "anxiety", "worry", "worried", "worrying", "stress", "stressed", "nervous", "panic"),
    "afraid" to listOf("afraid", "fear", "scared", "frightened", "terrified", "fearful"),
    "lonely" to listOf("lonely", "alone", "loneliness", "isolated"),
    "grieving" to listOf("grieving", "grief", "mourning", "loss", "bereaved", "died", "death"),
    "angry" to listOf("angry", "anger", "mad", "furious", "rage"),
    "tired" to listOf("tired", "weary", "exhausted", "burnout", "burned out", "worn out"),
    "ashamed" to listOf("ashamed", "shame", "guilt", "guilty"),
    "tempted" to listOf("tempted", "temptation"),
    "sick" to listOf("sick", "ill", "illness", "healing", "pain", "unwell"),
    "waiting" to listOf("waiting", "patience", "impatient"),
    "confused" to listOf("confused", "lost", "unsure"),
    "rejected" to listOf("rejected", "rejection", "unwanted", "left out"),
    "overwhelmed" to listOf("overwhelmed", "too much"),
    "discouraged" to listOf("discouraged", "hopeless", "giving up", "depressed", "sad", "down"),
    "money" to listOf("money", "debt", "bills", "finances", "broke", "job"),
    "family" to listOf("family", "children", "kids", "parents", "marriage"),
    "sleep" to listOf("sleep", "cannot sleep", "insomnia", "awake", "sleepless"),
    "forgiveness" to listOf("forgiveness", "forgive me", "sinned", "repent"),
    "guidance" to listOf("guidance", "direction", "decision", "what to do"),
    "hurt" to listOf("hurt", "betrayed", "wounded", "offended"),
    "doubting" to listOf("doubting", "doubt", "doubts"),
    "far" to listOf("far from god", "distant", "far away"),
    "joyful" to listOf("joyful", "joy", "happy"),
    "thankful" to listOf("thankful", "grateful", "thanks", "gratitude"),
    "hopeful" to listOf("hopeful", "hope"),
    "love" to listOf("in love", "romance", "dating"),
    "peaceful" to listOf("peaceful", "calm", "at peace"),
    "loved" to listOf("loved"),
    "blessed" to listOf("blessed"),
    "new" to listOf("new start", "new job", "starting something new", "fresh start", "new beginning"),
)

/** The feeling [query] names, if it names one. Whole words only, so "hope" does not catch "shopkeeper". */
private fun feelingFor(query: String): Feeling? {
    val q = " " + BibleCompanion.normalise(query) + " "
    if (q.isBlank()) return null
    return Feelings.all.firstOrNull { f ->
        val words = FeelingWords[f.id].orEmpty() + f.name.lowercase()
        words.any { q.contains(" $it ") }
    }
}

/** Bible headings at the start of a verse, "[A Psalm of David.]" and Psalm 119's "NUN.", as the verse sheet drops them. */
private val VerseHeading = Regex("^\\s*(\\[[^\\]]*\\]\\s*)?([A-Z]{2,}\\.\\s+)?")

private fun hit(v: com.prayerkey.manna.data.BibleVerse): SearchHit {
    val p = VersePlace(v.book, v.chapter, v.verse)
    return SearchHit(p, p.label, v.text.replaceFirst(VerseHeading, "").trim())
}
