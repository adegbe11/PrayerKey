package com.prayerkey.manna.ui.bible

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.BibleCanon
import com.prayerkey.manna.data.BibleVerse
import com.prayerkey.manna.data.OfflineBible
import com.prayerkey.manna.data.VerseMarks
import com.prayerkey.manna.platform.keyValues
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.theme.BookSerif
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import kotlinx.coroutines.launch

/*
 * The Bible as a bookshelf: search or type a verse, carry on where you were,
 * the ways to read, then the 66 books in their own groups, each a little
 * cloth-bound spine. A chapter opens as one verse to a line.
 */

private val Paper = Color(0xFFFAF7F2)
private val Card = Color(0xFFFFFDF9)
private val Sunken = Color(0xFFF1ECE4)
private val Line = Color(0xFFE7DFD3)
private val Violet = Pk.Oxblood
private val Ink = Pk.Charcoal
private val Soft = Color(0xFF7A7470)
private val LilacWash = Color(0xFFF1E9FF)
private val GoldWash = Color(0xFFF8EEDB)

/** Where the reader last was, so the shelf can offer to carry on. */
object BiblePlace {
    private const val FILE = "bible_shelf"
    /** A chapter another screen asked the Bible tab to open on arrival. */
    val jump = kotlinx.coroutines.flow.MutableStateFlow<Pair<String, Int>?>(null)
    fun get(context: com.prayerkey.manna.platform.PlatformContext): Pair<String, Int>? {
        val raw = context.keyValues(FILE).getString("last", null) ?: return null
        val book = raw.substringBefore('|')
        val ch = raw.substringAfter('|').toIntOrNull() ?: return null
        return if (BibleCanon.chapterCounts.containsKey(book)) book to ch else null
    }
    fun set(context: com.prayerkey.manna.platform.PlatformContext, book: String, chapter: Int) {
        context.keyValues(FILE).edit().putString("last", "$book|$chapter").apply()
    }
}

/** "Psalm 23", "john 3:16", "1 cor 13" → book, chapter, verse. */
fun parseReference(input: String): Triple<String, Int, Int?>? {
    val m = Regex("""^\s*([1-3]?\s*[A-Za-z][A-Za-z ]*?)\.?\s+(\d+)(?:\s*:\s*(\d+))?\s*$""").find(input) ?: return null
    val typed = m.groupValues[1].replace(Regex("\\s+"), " ").trim().lowercase()
    val names = BibleCanon.books.map { it.name }
    val book = names.firstOrNull { it.lowercase() == typed }
        ?: names.firstOrNull { it.lowercase() == typed + "s" } // Psalm → Psalms
        ?: names.firstOrNull { typed.length >= 3 && it.lowercase().startsWith(typed) }
        ?: (if (typed == "song of songs") "Song of Solomon" else null)
        ?: return null
    val chapter = m.groupValues[2].toInt().coerceIn(1, BibleCanon.chapters(book))
    return Triple(book, chapter, m.groupValues[3].toIntOrNull())
}

/** How a chapter is named: one psalm is a Psalm. */
fun chapterLabel(book: String, chapter: Int) = "${if (book == "Psalms") "Psalm" else book} $chapter"

private class Shelf(val name: String, val old: Boolean, val books: IntRange, val cloth: Color, val wash: Color)

private val Shelves = listOf(
    Shelf("The Law", true, 0..4, Pk.Oxblood, LilacWash),
    Shelf("History", true, 5..16, Pk.Gold, GoldWash),
    Shelf("Poetry and Wisdom", true, 17..21, Pk.VioletDeep, LilacWash),
    Shelf("The Prophets", true, 22..38, Color(0xFF9B7FD1), LilacWash),
    Shelf("The Gospels", false, 39..42, Pk.Oxblood, LilacWash),
    Shelf("The Early Church", false, 43..43, Pk.Gold, GoldWash),
    Shelf("Paul's Letters", false, 44..56, Pk.VioletDeep, LilacWash),
    Shelf("Letters to All", false, 57..64, Color(0xFF9B7FD1), LilacWash),
    Shelf("Revelation", false, 65..65, Pk.Gold, GoldWash),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BibleShelfHome(
    bible: OfflineBible,
    onRead: (book: String, chapter: Int, verse: Int?) -> Unit,
    onBook: (String) -> Unit,
    onVersion: () -> Unit,
    onLikeABook: () -> Unit,
    onVerseCards: () -> Unit,
    onListen: (String, Int) -> Unit,
    onMyBible: () -> Unit,
    onMemorize: () -> Unit,
) {
    val context = platformContext()
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<BibleVerse>?>(null) }
    var searching by remember { mutableStateOf(false) }
    var searchedFor by remember { mutableStateOf("") }
    val last = remember { BiblePlace.get(context) }
    LaunchedEffect(Unit) { VerseMarks.load(context) }
    val marks by VerseMarks.all.collectAsState()

    fun go() {
        val q = query.trim()
        if (q.isEmpty()) return
        focus.clearFocus()
        parseReference(q)?.let { (b, c, v) -> onRead(b, c, v); return }
        searching = true
        searchedFor = q
        scope.launch {
            results = runCatching { bible.search(q, 200) }.getOrDefault(emptyList())
            searching = false
        }
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Paper).statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "head") {
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Bible", Modifier.weight(1f), color = Ink, fontFamily = DisplaySerif, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(99.dp), color = Card, border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                    Text("KJV", Modifier.padding(horizontal = 16.dp, vertical = 9.dp), color = Violet, fontFamily = DisplaySerif, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
        item(key = "search") {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(20.dp)).background(Sunken).padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Search, null, tint = Soft, modifier = Modifier.size(20.dp))
                BasicTextField(
                    query, { query = it; if (it.isBlank()) results = null },
                    Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 16.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontFamily = BookSerif, fontSize = 17.sp),
                    cursorBrush = SolidColor(Violet), singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { go() }),
                    decorationBox = { inner -> Box { if (query.isEmpty()) Text("Psalm 23, or a word like peace", color = Soft.copy(.7f), fontFamily = BookSerif, fontSize = 17.sp); inner() } },
                )
                if (query.isNotEmpty()) Icon(
                    Icons.Outlined.Close, "Clear", tint = Soft,
                    modifier = Modifier.clip(CircleShape).clickable { query = ""; results = null }.padding(10.dp).size(18.dp),
                )
            }
        }

        val found = results
        when {
            searching -> item(key = "searching") {
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(16.dp), color = Violet, strokeWidth = 2.dp)
                    Text("  Searching the King James Bible…", color = Soft, fontFamily = BookSerif, fontSize = 15.sp)
                }
            }
            found != null -> {
                item(key = "count") {
                    Text(
                        when (found.size) { 0 -> "No verses with “$searchedFor”"; 1 -> "1 verse"; 200 -> "The first 200 verses"; else -> "${found.size} verses" },
                        color = Soft, fontFamily = BookSerif, fontSize = 15.sp, modifier = Modifier.padding(top = 4.dp),
                    )
                }
                found.forEach { v ->
                    item(key = "r-${v.reference}") {
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card).border(1.dp, Line, RoundedCornerShape(20.dp))
                                .clickable { onRead(v.book, v.chapter, v.verse) }.padding(16.dp),
                        ) {
                            Eyebrow(com.prayerkey.manna.data.readableRef(v.reference))
                            Text(v.text, Modifier.padding(top = 6.dp), color = Ink, fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 26.sp)
                        }
                    }
                }
            }
            else -> {
                if (last != null) item(key = "continue") {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(LilacWash)
                            .border(1.dp, Violet.copy(.10f), RoundedCornerShape(24.dp))
                            .clickable { onRead(last.first, last.second, null) }.padding(horizontal = 22.dp, vertical = 22.dp),
                    ) {
                        Eyebrow("Continue reading")
                        Text(chapterLabel(last.first, last.second), Modifier.padding(top = 4.dp), color = Violet, fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, fontSize = 34.sp)
                    }
                }
                item(key = "ways") {
                    val highlights = marks.count { it.color > 0 }
                    val place = last ?: ("John" to 1)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            WayTile("Read like a book", "Turn the pages", Icons.Outlined.AutoStories, GoldWash, onLikeABook, Modifier.weight(1f))
                            WayTile("Verse cards", "One verse at a time", Icons.Outlined.Style, LilacWash, onVerseCards, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            WayTile("Listen", chapterLabel(place.first, place.second), Icons.Outlined.Headphones, LilacWash, { onListen(place.first, place.second) }, Modifier.weight(1f))
                            WayTile("Highlights", if (highlights == 1) "1 verse" else "$highlights verses", Icons.Outlined.BorderColor, GoldWash, onMyBible, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            WayTile("By heart", "Verses to memorize", Icons.Outlined.FavoriteBorder, GoldWash, onMemorize, Modifier.weight(1f))
                            WayTile("Notes", "${marks.count { it.note.isNotBlank() }} written", Icons.Outlined.EditNote, LilacWash, onMyBible, Modifier.weight(1f))
                        }
                    }
                }
                listOf(true, false).forEach { old ->
                    val title = if (old) "Old Testament" else "New Testament"
                    item(key = title) {
                        Text(title, Modifier.padding(top = 18.dp), color = Violet, fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                    }
                    Shelves.filter { it.old == old }.forEach { shelf ->
                        item(key = "shelf-${shelf.name}") { BookShelf(shelf, last?.first, onBook) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Eyebrow(text: String) = Text(
    text.uppercase(), color = Violet, fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, letterSpacing = 1.8.sp,
)

@Composable
private fun WayTile(title: String, detail: String, icon: ImageVector, wash: Color, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier.height(104.dp).clip(RoundedCornerShape(24.dp)).background(wash)
            .border(1.dp, Line.copy(.7f), RoundedCornerShape(24.dp)).clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, null, tint = Violet, modifier = Modifier.size(20.dp))
        Column {
            Text(title, color = Ink, fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, fontSize = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, color = Soft, fontFamily = BookSerif, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** One group of books, like a row on a shelf; the book you are in carries a ribbon. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookShelf(shelf: Shelf, reading: String?, onBook: (String) -> Unit) {
    val books = BibleCanon.books.slice(shelf.books)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(shelf.name.uppercase(), Modifier.padding(start = 2.dp, top = 4.dp), color = Soft, fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 1.6.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), maxItemsInEachRow = 2) {
            books.forEach { b ->
                val here = b.name == reading
                val shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 14.dp, bottomEnd = 14.dp)
                Row(
                    Modifier.weight(1f).height(62.dp).clip(shape)
                        .background(if (here) shelf.wash else Card).border(1.dp, Line, shape)
                        .clickable { onBook(b.name) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // the cloth spine, stitched down the middle
                    Box(Modifier.width(9.dp).fillMaxHeight().background(shelf.cloth)) {
                        Box(Modifier.align(Alignment.Center).width(1.dp).fillMaxHeight().padding(vertical = 6.dp).background(Color.White.copy(.35f)))
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(b.name, color = Ink, fontFamily = BookSerif, fontWeight = FontWeight.Medium, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (b.chapters == 1) "1 chapter" else "${b.chapters} chapters", color = Soft, fontFamily = BookSerif, fontSize = 13.sp)
                    }
                    if (here) Box(Modifier.padding(end = 12.dp).width(8.dp).height(26.dp).clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp)).background(Pk.Gold))
                }
            }
            if (books.size % 2 == 1) Spacer(Modifier.weight(1f))
        }
    }
}

/** A book's chapters, as a grid of numbers. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BibleChapterGrid(book: String, reading: Pair<String, Int>?, onChapter: (Int) -> Unit, onBack: () -> Unit) {
    val count = BibleCanon.chapters(book)
    LazyColumn(
        Modifier.fillMaxSize().background(Paper).statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 140.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundIcon(Icons.Outlined.ArrowBack, "Back", onBack)
            }
            Text(book, Modifier.padding(top = 4.dp, bottom = 18.dp), color = Violet, fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, fontSize = 38.sp)
            // five to a row, edge to edge
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val cell = (maxWidth - 41.dp) / 5 // a hair of slack, or rounding drops the fifth to a new row
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp), maxItemsInEachRow = 5) {
                    (1..count).forEach { c ->
                        val here = reading?.first == book && reading.second == c
                        Box(
                            Modifier.size(cell).clip(RoundedCornerShape(16.dp))
                                .background(if (here) Violet else Card).border(1.dp, if (here) Violet else Line, RoundedCornerShape(16.dp))
                                .clickable { onChapter(c) },
                            contentAlignment = Alignment.Center,
                        ) { Text("$c", color = if (here) Color.White else Ink, fontFamily = BookSerif, fontWeight = FontWeight.Medium, fontSize = 19.sp) }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundIcon(icon: ImageVector, label: String, onClick: () -> Unit, tint: Color = Violet) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = tint, modifier = Modifier.size(24.dp)) }
}

/** One chapter to read, a verse to a line. Tap a verse to highlight, share, pray or keep it. */
@Composable
fun BibleChapterReader(
    bible: OfflineBible,
    book: String,
    chapter: Int,
    verse: Int?,
    onBack: () -> Unit,
    onGo: (String, Int) -> Unit,
    onListen: () -> Unit,
    onLikeABook: () -> Unit,
) {
    val context = platformContext()
    var verses by remember(book, chapter) { mutableStateOf<List<BibleVerse>>(emptyList()) }
    LaunchedEffect(book, chapter) {
        BiblePlace.set(context, book, chapter)
        verses = runCatching { bible.chapter(book, chapter) }.getOrDefault(emptyList())
    }
    // a chapter sat with for half a minute is a day's reading; the words show at once
    LaunchedEffect(book, chapter) {
        kotlinx.coroutines.delay(30_000)
        com.prayerkey.manna.data.DayRhythm.mark(context, com.prayerkey.manna.data.Rhythm.READ)
    }
    LaunchedEffect(Unit) { VerseMarks.load(context) }
    val marks by VerseMarks.all.collectAsState()
    val list = rememberLazyListState()
    LaunchedEffect(verses, verse) {
        if (verses.isNotEmpty() && verse != null) list.scrollToItem((verse - 1).coerceIn(0, verses.size))
    }
    var chosen by remember { mutableStateOf<BibleVerse?>(null) }

    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(Icons.Outlined.ArrowBack, "Back", onBack)
            Spacer(Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(99.dp), color = Card, border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                Text("KJV", Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = Violet, fontFamily = DisplaySerif, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            RoundIcon(Icons.Outlined.Headphones, "Listen to this chapter", onListen)
            RoundIcon(Icons.Outlined.AutoStories, "Read like a book", onLikeABook)
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), state = list,
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "title") {
                Text(chapterLabel(book, chapter), Modifier.padding(start = 6.dp, top = 4.dp, bottom = 10.dp), color = Violet, fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, fontSize = 36.sp)
            }
            if (verses.isEmpty()) item(key = "wait") {
                Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Violet) }
            }
            verses.forEach { v ->
                item(key = "v${v.verse}") {
                    val mark = marks.firstOrNull { it.ref == v.reference }
                    val tint = markColor(mark)?.copy(alpha = .38f)
                    val asked = verse == v.verse
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(tint ?: if (asked) LilacWash else Color.Transparent)
                            .clickable { chosen = v }.padding(horizontal = 6.dp, vertical = 6.dp),
                    ) {
                        Text("${v.verse}", Modifier.width(30.dp).padding(top = 6.dp), color = Violet, fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Column(Modifier.weight(1f)) {
                            Text(v.text, color = Ink, fontFamily = BookSerif, fontSize = 20.sp, lineHeight = 32.sp)
                            if (mark != null && mark.note.isNotBlank()) Text(mark.note, Modifier.padding(top = 4.dp), color = Soft, fontFamily = BookSerif, fontStyle = FontStyle.Italic, fontSize = 15.sp)
                        }
                        if (mark?.bookmark == true) Icon(Icons.Outlined.Bookmark, null, Modifier.padding(start = 4.dp, top = 6.dp).size(16.dp), tint = Pk.Gold)
                    }
                }
            }
            item(key = "turn") {
                val at = BibleCanon.indexOf(book, chapter)
                val prev = BibleCanon.chapters.getOrNull(at - 1)
                val next = BibleCanon.chapters.getOrNull(at + 1)
                Row(Modifier.fillMaxWidth().padding(top = 26.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (prev != null) TurnButton(chapterLabel(prev.book.name, prev.chapter), Icons.Outlined.ChevronLeft, false) { onGo(prev.book.name, prev.chapter) } else Spacer(Modifier)
                    if (next != null) TurnButton(chapterLabel(next.book.name, next.chapter), Icons.Outlined.ChevronRight, true) { onGo(next.book.name, next.chapter) }
                }
            }
        }
    }
    chosen?.let { v -> MarkSheet(v.reference, v.text) { chosen = null } }
}

@Composable
private fun TurnButton(label: String, icon: ImageVector, after: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(99.dp), color = Card, border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!after) Icon(icon, null, tint = Violet, modifier = Modifier.size(20.dp))
            Text(label, Modifier.padding(horizontal = 4.dp), color = Violet, fontFamily = BookSerif, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            if (after) Icon(icon, null, tint = Violet, modifier = Modifier.size(20.dp))
        }
    }
}
