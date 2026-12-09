package com.prayerkey.manna.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.DiscoverSave
import com.prayerkey.manna.data.DiscoverSaves
import com.prayerkey.manna.data.OfflineBible
import com.prayerkey.manna.data.VerseMark
import com.prayerkey.manna.data.VerseMarks
import com.prayerkey.manna.ui.bible.MarkSheet
import com.prayerkey.manna.ui.bible.markColor
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.shareText
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable

private val SavedViolet = Color(0xFF6200ED)
private val SavedGold = Color(0xFFFFD68C)
private val SavedInk = Color(0xFF1D1D1F)

/** The order cards are grouped in, and what each group is called. */
private val savedKinds = listOf(
    "names" to "Names of God",
    "in-christ" to "In Christ",
    "promises" to "Promises",
    "blessings" to "Blessings",
    "feelings" to "Feelings",
    "memorize" to "To memorize",
)

private fun savedKindLabel(kind: String): String =
    savedKinds.firstOrNull { it.first == kind }?.second ?: "Others"

private fun VerseMark.matches(q: String) =
    ref.contains(q, true) || text.contains(q, true) || note.contains(q, true)

private fun DiscoverSave.matches(q: String) =
    title.contains(q, true) || body.contains(q, true) || reference.contains(q, true) || savedKindLabel(kind).contains(q, true)

/** Everything kept, in one place: marked verses and saved cards. */
@Composable
fun SavedHubScreen(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = platformContext()
    LaunchedEffect(Unit) { VerseMarks.load(context); DiscoverSaves.load(context) }
    val marks by VerseMarks.all.collectAsState()
    val cards by DiscoverSaves.all.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var openMark by remember { mutableStateOf<VerseMark?>(null) }
    var openCard by remember { mutableStateOf<DiscoverSave?>(null) }

    val q = query.trim()
    val searching = q.isNotEmpty()
    val tabs = listOf(
        "Highlights" to marks.count { it.color > 0 },
        "Notes" to marks.count { it.note.isNotBlank() },
        "Bookmarks" to marks.count { it.bookmark },
        "Cards" to cards.size,
    )
    val shownMarks = when {
        searching -> marks.filter { it.matches(q) }
        tab == 0 -> marks.filter { it.color > 0 }
        tab == 1 -> marks.filter { it.note.isNotBlank() }
        tab == 2 -> marks.filter { it.bookmark }
        else -> emptyList()
    }
    val shownCards = when {
        searching -> cards.filter { it.matches(q) }
        tab == 3 -> cards
        else -> emptyList()
    }
    // grouped in the set order, anything new at the end
    val groups = shownCards.groupBy { savedKindLabel(it.kind) }.toList()
        .sortedBy { (label, _) -> savedKinds.indexOfFirst { it.second == label }.let { if (it < 0) savedKinds.size else it } }

    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF2C0A5C), Color(0xFF12002A), Color(0xFF12002A)))),
    ) {
        Column(Modifier.statusBarsPadding().padding(horizontal = 20.dp)) {
            Box(Modifier.padding(top = 12.dp)) { StudyRoundIcon(Icons.Outlined.Close, "Close", dark = true, onClick = onClose) }
            Text("Saved", Modifier.padding(top = 14.dp), fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, color = Color.White)

            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(99.dp)).background(Color.White.copy(alpha = .1f))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Search, null, tint = Color.White.copy(alpha = .6f), modifier = Modifier.size(18.dp))
                Box(Modifier.weight(1f).padding(start = 10.dp)) {
                    if (query.isEmpty()) Text("Search", fontFamily = UtilitySans, fontSize = 15.sp, color = Color.White.copy(alpha = .5f))
                    BasicTextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        textStyle = TextStyle(fontFamily = UtilitySans, fontSize = 15.sp, color = Color.White),
                        cursorBrush = SolidColor(SavedGold), modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Outlined.Close, "Clear search", tint = Color.White.copy(alpha = .7f),
                        modifier = Modifier.size(22.dp).clip(RoundedCornerShape(99.dp)).clickable { query = "" }.padding(3.dp),
                    )
                }
            }

            if (!searching) {
                Row(
                    Modifier.padding(top = 14.dp, bottom = 14.dp).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tabs.forEachIndexed { i, (name, count) ->
                        val on = i == tab
                        Text(
                            "$name  $count",
                            Modifier.clip(RoundedCornerShape(99.dp)).background(if (on) SavedGold else Color.White.copy(alpha = .1f))
                                .clickable { tab = i }.padding(horizontal = 14.dp, vertical = 9.dp),
                            fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            color = if (on) Color(0xFF2E0078) else Color.White.copy(alpha = .8f),
                        )
                    }
                }
            } else {
                androidx.compose.foundation.layout.Spacer(Modifier.height(14.dp))
            }
        }

        if (shownMarks.isEmpty() && shownCards.isEmpty()) {
            Text(
                when {
                    searching -> "Nothing found"
                    tab == 0 -> "No highlights yet"
                    tab == 1 -> "No notes yet"
                    tab == 2 -> "No bookmarks yet"
                    else -> "No saved cards yet"
                },
                Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 40.dp),
                fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }

        LazyColumn(
            Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (searching && shownMarks.isNotEmpty()) item(key = "h-verses") { SavedGroupTitle("Verses") }
            items(shownMarks, key = { "m:" + it.ref }) { m -> SavedMarkRow(m) { openMark = m } }
            groups.forEach { (label, list) ->
                item(key = "h-$label") { SavedGroupTitle(label) }
                items(list, key = { "c:" + it.id }) { c -> SavedCardRow(c) { openCard = c } }
            }
        }
    }

    openMark?.let { m -> MarkSheet(m.ref, m.text) { openMark = null } }
    openCard?.let { c -> SavedCardSheet(c) { openCard = null } }
}

@Composable
private fun SavedGroupTitle(label: String) {
    Text(
        label.uppercase(), Modifier.padding(top = 10.dp, start = 4.dp, bottom = 2.dp), fontFamily = UtilitySans,
        fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, color = SavedGold.copy(alpha = .85f),
    )
}

@Composable
private fun SavedMarkRow(m: VerseMark, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).pressable()
            .clip(RoundedCornerShape(20.dp)).background(Color.White).clickable(onClick = onClick),
    ) {
        Box(Modifier.width(6.dp).fillMaxHeight().background(markColor(m) ?: SavedViolet))
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(com.prayerkey.manna.data.readableRef(m.ref), fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SavedViolet, modifier = Modifier.weight(1f))
                if (m.bookmark) Icon(Icons.Filled.Bookmark, "Bookmarked", tint = SavedViolet, modifier = Modifier.size(16.dp))
            }
            Text(
                m.text, Modifier.padding(top = 6.dp).background(markColor(m)?.copy(alpha = .55f) ?: Color.Transparent),
                fontFamily = DisplaySerif, fontSize = 17.sp, lineHeight = 25.sp, color = SavedInk, maxLines = 4,
            )
            if (m.note.isNotBlank()) {
                Text(
                    m.note, Modifier.padding(top = 8.dp), fontFamily = DisplaySerif, fontStyle = FontStyle.Italic,
                    fontSize = 15.sp, lineHeight = 21.sp, color = Pk.Muted, maxLines = 3,
                )
            }
        }
    }
}

@Composable
private fun SavedCardRow(c: DiscoverSave, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().pressable().clip(RoundedCornerShape(20.dp)).background(Color.White).clickable(onClick = onClick).padding(16.dp),
    ) {
        Text(c.title, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = SavedInk, maxLines = 2)
        if (c.body.isNotBlank()) {
            Text(c.body, Modifier.padding(top = 4.dp), fontFamily = UtilitySans, fontSize = 14.sp, lineHeight = 20.sp, color = Pk.Muted, maxLines = 2)
        }
        if (c.reference.isNotBlank()) {
            Text(com.prayerkey.manna.data.readableRef(c.reference), Modifier.padding(top = 8.dp), fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SavedViolet)
        }
    }
}

/** A saved card, opened: its words, the verse behind it, share and remove. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedCardSheet(c: DiscoverSave, onDismiss: () -> Unit) {
    val context = platformContext()
    val bible = remember { OfflineBible(context) }
    var verse by remember(c.id) { mutableStateOf("") }
    LaunchedEffect(c.id) {
        if (c.reference.isNotBlank()) verse = runCatching { loadVerseStudyText(bible, c.reference) }.getOrDefault("")
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color(0xFFF7F4FC)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 34.dp)) {
            Text(
                savedKindLabel(c.kind).uppercase(), fontFamily = UtilitySans, fontWeight = FontWeight.Bold,
                fontSize = 12.sp, letterSpacing = 1.2.sp, color = SavedViolet,
            )
            Text(c.title, Modifier.padding(top = 6.dp), fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = SavedInk)
            if (c.body.isNotBlank()) {
                Text(c.body, Modifier.padding(top = 10.dp), fontFamily = UtilitySans, fontSize = 16.sp, lineHeight = 24.sp, color = SavedInk)
            }
            if (c.reference.isNotBlank()) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 18.dp).clip(RoundedCornerShape(20.dp)).background(Color.White).padding(18.dp),
                ) {
                    if (verse.isNotBlank()) {
                        Text(verse, fontFamily = DisplaySerif, fontSize = 19.sp, lineHeight = 28.sp, color = SavedInk)
                    }
                    Text(
                        "${c.reference} (KJV)", Modifier.padding(top = if (verse.isNotBlank()) 10.dp else 0.dp),
                        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SavedViolet,
                    )
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StudyPillButton("Remove", Icons.Outlined.Delete, filled = false, modifier = Modifier.weight(1f)) {
                    DiscoverSaves.remove(context, c.id)
                    onDismiss()
                }
                StudyPillButton("Share", Icons.Outlined.Share, filled = true, modifier = Modifier.weight(1f)) {
                    val parts = buildList {
                        add(c.title)
                        if (c.body.isNotBlank()) add(c.body)
                        if (verse.isNotBlank()) add("\"$verse\"\n${c.reference} (KJV)")
                        else if (c.reference.isNotBlank()) add(c.reference)
                    }
                    shareText(context, parts.joinToString("\n\n"), "Share")
                }
            }
        }
    }
}
