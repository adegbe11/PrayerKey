package com.prayerkey.manna.ui.discover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.DiscoverSave
import com.prayerkey.manna.data.DiscoverSaves
import com.prayerkey.manna.data.OfflineBible
import com.prayerkey.manna.data.discover.Deck
import com.prayerkey.manna.data.discover.DeckCard
import com.prayerkey.manna.data.discover.DeckRef
import com.prayerkey.manna.data.discover.Decks
import com.prayerkey.manna.platform.today
import com.prayerkey.manna.resources.Res
import com.prayerkey.manna.resources.closing_verse_violet
import com.prayerkey.manna.resources.discovery_cover_2
import com.prayerkey.manna.resources.verse_card_botanical
import com.prayerkey.manna.resources.verse_card_dawn
import com.prayerkey.manna.ui.platform.Haptic
import com.prayerkey.manna.ui.platform.Speaker
import com.prayerkey.manna.ui.platform.UtteranceListener
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberHaptics
import com.prayerkey.manna.ui.theme.BookSerif
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private val DeckGold = Color(0xFFF0D49C)
private val DeckViolet = Color(0xFF2E0078)

/** How each deck looks: its picture, its deep colour and the word above each card. */
private class DeckLook(val art: DrawableResource, val deep: Color, val night: Color, val eyebrow: String)

private fun lookOf(deck: Deck): DeckLook = when (deck.id) {
    "names" -> DeckLook(Res.drawable.discovery_cover_2, Color(0xFF2A1152), Color(0xFF12052A), "Name of God")
    "in-christ" -> DeckLook(Res.drawable.verse_card_dawn, Color(0xFF3B1F2E), Color(0xFF1A0B16), "In Christ")
    "promises" -> DeckLook(Res.drawable.verse_card_botanical, Color(0xFF173A30), Color(0xFF081A15), "Promise")
    else -> DeckLook(Res.drawable.closing_verse_violet, Color(0xFF2B1247), Color(0xFF13062A), "Blessing")
}

private fun nowMs() = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()

/** The words of one reference, from the offline KJV, without psalm titles or end notes. */
private suspend fun OfflineBible.words(ref: String): String {
    val r = DeckRef.parse(ref) ?: return ""
    return chapter(r.book, r.chapter).filter { it.verse in r.first..r.last }.joinToString(" ") { it.text }
        .replace(Regex("""^\s*\[[^\]]*]\s*"""), "")
        .replace(Regex("""«[^»]*»"""), "")
        .replace(Regex("\\s+"), " ").trim()
}

/** "Genesis 22:14-15" read aloud as "Genesis 22, verses 14 to 15". */
private fun spoken(ref: String): String = ref.replace(Regex("""(\d+):(\d+)-(\d+)"""), "$1, verses $2 to $3")
    .replace(Regex("""(\d+):(\d+)"""), "$1, verse $2")

@Composable
internal fun CardDeckReader(onClose: () -> Unit, initialDeck: String?) {
    BackHandler(onBack = onClose)
    val context = platformContext()
    val scope = rememberCoroutineScope()
    val bible = remember(context) { OfflineBible(context) }
    val words = remember { mutableStateMapOf<String, String>() }
    LaunchedEffect(Unit) { DiscoverSaves.load(context) }
    val saves by DiscoverSaves.all.collectAsState()

    var deckId by remember { mutableStateOf(Decks.byId(initialDeck).id) }
    val deck = Decks.byId(deckId)
    val look = lookOf(deck)
    var studio by remember { mutableStateOf<Pair<String, String>?>(null) }

    // the reading voice
    var speechReady by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf<String?>(null) }
    val speaker = remember { Speaker(context) { speechReady = it == Speaker.SUCCESS } }
    DisposableEffect(speaker) {
        speaker.setOnUtteranceProgressListener(object : UtteranceListener() {
            override fun onDone(utteranceId: String?) { if (speaking == utteranceId) speaking = null }
            override fun onError(utteranceId: String?) { if (speaking == utteranceId) speaking = null }
        })
        onDispose { speaker.stop(); speaker.shutdown() }
    }
    LaunchedEffect(speechReady) { if (speechReady) { speaker.language = null; speaker.setSpeechRate(.86f) } }

    suspend fun load(card: DeckCard) {
        card.refs.forEach { ref -> if (words[ref] == null) words[ref] = runCatching { bible.words(ref) }.getOrDefault("") }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(look.deep, look.night)))) {
        key(deck.id) {
            DeckBody(
                deck = deck,
                look = look,
                words = words,
                saved = { id -> saves.any { it.id == id } },
                speaking = speaking,
                onLoad = { load(it) },
                onDeck = { id ->
                    if (id != deckId) { speaker.stop(); speaking = null; deckId = id }
                },
                onClose = onClose,
                onHeart = { card ->
                    DiscoverSaves.toggle(
                        context,
                        DiscoverSave(
                            id = "${deck.id}:${card.id}", kind = deck.id, title = card.title, body = card.meaning,
                            reference = card.refs.joinToString("; "), at = nowMs(),
                        ),
                    )
                },
                onShare = { card ->
                    scope.launch {
                        load(card)
                        val text = card.refs.mapNotNull { words[it]?.takeIf(String::isNotBlank) }.joinToString(" ")
                        studio = card.refs.joinToString(" · ") to text.ifBlank { card.title }
                    }
                },
                onListen = { card ->
                    val id = "${deck.id}:${card.id}"
                    if (speaking == id) {
                        speaker.stop(); speaking = null
                    } else if (speechReady) {
                        val verses = card.refs.joinToString(" ") { ref -> "${words[ref].orEmpty()} ${spoken(ref)}." }
                        val script = listOf(card.title, card.subtitle, verses, card.meaning, card.pray)
                            .filter { it.isNotBlank() }.joinToString(". ") { it.trimEnd('.') } + "."
                        speaking = id
                        speaker.speak(script, Speaker.QUEUE_FLUSH, null, id)
                    }
                },
                onPageChange = { if (speaking != null) { speaker.stop(); speaking = null } },
            )
        }

        // keeps the last card on screen while the studio slides away
        val shown = remember { mutableStateOf<Pair<String, String>?>(null) }
        studio?.let { shown.value = it }
        AnimatedVisibility(
            studio != null,
            enter = fadeIn() + slideInVertically { it / 8 },
            exit = fadeOut() + slideOutVertically { it / 8 },
        ) {
            val s = shown.value
            if (s != null) ShareStudioScreen(reference = s.first, text = s.second, onClose = { studio = null })
        }
    }
}

@Composable
private fun DeckBody(
    deck: Deck,
    look: DeckLook,
    words: Map<String, String>,
    saved: (String) -> Boolean,
    speaking: String?,
    onLoad: suspend (DeckCard) -> Unit,
    onDeck: (String) -> Unit,
    onClose: () -> Unit,
    onHeart: (DeckCard) -> Unit,
    onShare: (DeckCard) -> Unit,
    onListen: (DeckCard) -> Unit,
    onPageChange: () -> Unit,
) {
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val todayIndex = remember(deck.id) { Decks.cardOfTheDay(deck, today().toEpochDays().toLong()) }
    val pager = rememberPagerState(initialPage = todayIndex) { deck.cards.size }
    var grid by remember { mutableStateOf(false) }

    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.distinctUntilChanged().collect { page ->
            (page - 1..page + 1).filter { it in deck.cards.indices }.forEach { onLoad(deck.cards[it]) }
        }
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.distinctUntilChanged().drop(1).collect {
            haptics.perform(Haptic.Tick)
            onPageChange()
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        // top: close, the deck name, all cards
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(Icons.Outlined.Close, "Close", onClick = onClose)
            Text(
                deck.title, Modifier.weight(1f).padding(horizontal = 10.dp), textAlign = TextAlign.Center,
                fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = Color.White, maxLines = 1,
            )
            RoundButton(Icons.Outlined.GridView, "All cards") { grid = true }
        }

        // the deck picker
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Decks.all.forEach { d ->
                val on = d.id == deck.id
                Text(
                    d.title,
                    Modifier.clip(RoundedCornerShape(99.dp))
                        .background(if (on) DeckGold else Color.White.copy(alpha = .10f))
                        .clickable { onDeck(d.id) }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    color = if (on) DeckViolet else Color.White.copy(alpha = .85f),
                )
            }
        }

        // where you are in the deck
        Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 14.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${pager.currentPage + 1} of ${deck.cards.size}", Modifier.weight(1f),
                fontFamily = UtilitySans, fontSize = 13.sp, color = Color.White.copy(alpha = .6f),
            )
            if (pager.currentPage != todayIndex) {
                Row(
                    Modifier.clip(RoundedCornerShape(99.dp)).background(Color.White.copy(alpha = .10f))
                        .clickable { scope.launch { pager.animateScrollToPage(todayIndex) } }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.WbSunny, null, tint = DeckGold, modifier = Modifier.size(14.dp))
                    Text("Card of the day", Modifier.padding(start = 6.dp), fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.White)
                }
            }
        }

        HorizontalPager(
            state = pager,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 22.dp),
            pageSpacing = 12.dp,
            beyondViewportPageCount = 1,
        ) { index ->
            val card = deck.cards[index]
            CardFace(deck, look, card, words, isToday = index == todayIndex)
        }

        // actions
        val card = deck.cards[pager.currentPage.coerceIn(deck.cards.indices)]
        val isSaved = saved("${deck.id}:${card.id}")
        val isSpeaking = speaking == "${deck.id}:${card.id}"
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundButton(Icons.Outlined.ChevronLeft, "Previous card", enabled = pager.currentPage > 0) {
                scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center) {
                ActionButton(
                    if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    if (isSaved) "Saved" else "Save",
                    tint = if (isSaved) Color(0xFFFF8FA3) else Color.White,
                ) { haptics.perform(if (isSaved) Haptic.Tick else Haptic.Confirm); onHeart(card) }
                ActionButton(Icons.Outlined.Share, "Share") { onShare(card) }
                ActionButton(if (isSpeaking) Icons.Outlined.Stop else Icons.Outlined.VolumeUp, if (isSpeaking) "Stop" else "Listen") { onListen(card) }
            }
            RoundButton(Icons.Outlined.ChevronRight, "Next card", enabled = pager.currentPage < deck.cards.lastIndex) {
                scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            }
        }
    }

    AnimatedVisibility(
        grid,
        enter = fadeIn() + slideInVertically { it / 10 },
        exit = fadeOut() + slideOutVertically { it / 10 },
    ) {
        AllCards(deck, look, pager, todayIndex, saved, onClose = { grid = false }) { index ->
            grid = false
            scope.launch { pager.scrollToPage(index) }
        }
    }
}

@Composable
private fun CardFace(deck: Deck, look: DeckLook, card: DeckCard, words: Map<String, String>, isToday: Boolean) {
    val shape = RoundedCornerShape(30.dp)
    Box(
        Modifier.fillMaxSize().clip(shape).background(look.deep)
            .border(1.dp, Color.White.copy(alpha = .16f), shape),
    ) {
        Image(
            painterResource(look.art), null,
            Modifier.fillMaxWidth().height(300.dp), contentScale = ContentScale.Crop,
        )
        Box(
            Modifier.fillMaxWidth().height(301.dp).background(
                Brush.verticalGradient(
                    0f to look.deep.copy(alpha = .10f), .55f to look.deep.copy(alpha = .72f), 1f to look.deep,
                ),
            ),
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 26.dp).padding(top = 22.dp, bottom = 28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val eyebrow = buildString {
                    append(card.group.ifBlank { look.eyebrow })
                    if (card.tongue.isNotBlank()) append("  ·  ").append(card.tongue)
                }
                Text(
                    eyebrow.uppercase(), Modifier.weight(1f),
                    fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp,
                    color = Color.White.copy(alpha = .85f),
                )
                if (isToday) {
                    Text(
                        "CARD OF THE DAY",
                        Modifier.clip(RoundedCornerShape(99.dp)).background(DeckGold).padding(horizontal = 10.dp, vertical = 4.dp),
                        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.2.sp, color = DeckViolet,
                    )
                }
            }
            Spacer(Modifier.height(150.dp))
            Text(
                card.title,
                fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold,
                fontSize = if (card.title.length > 26) 30.sp else 36.sp,
                lineHeight = if (card.title.length > 26) 36.sp else 42.sp, color = Color.White,
            )
            if (card.subtitle.isNotBlank()) {
                Text(
                    card.subtitle, Modifier.padding(top = 6.dp),
                    fontFamily = BookSerif, fontStyle = FontStyle.Italic, fontSize = 19.sp, lineHeight = 25.sp, color = DeckGold,
                )
            }
            Box(Modifier.padding(top = 22.dp, bottom = 20.dp).width(44.dp).height(2.dp).background(DeckGold.copy(alpha = .8f)))

            card.refs.forEach { ref ->
                val text = words[ref]
                Text(
                    when {
                        text == null -> " "
                        text.isBlank() -> ref
                        else -> text
                    },
                    fontFamily = BookSerif, fontSize = 20.sp, lineHeight = 31.sp, color = Color.White.copy(alpha = .96f),
                )
                Text(
                    ref.uppercase(), Modifier.padding(top = 10.dp, bottom = 18.dp),
                    fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = DeckGold,
                )
            }

            Text(
                card.meaning, Modifier.padding(top = 4.dp),
                fontFamily = UtilitySans, fontSize = 15.sp, lineHeight = 23.sp, color = Color.White.copy(alpha = .78f),
            )
            Column(
                Modifier.padding(top = 22.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = .09f)).padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Text(
                    deck.prayLabel.uppercase(),
                    fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.6.sp, color = DeckGold,
                )
                Text(
                    card.pray, Modifier.padding(top = 6.dp),
                    fontFamily = DisplaySerif, fontSize = 19.sp, lineHeight = 27.sp, color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun AllCards(
    deck: Deck,
    look: DeckLook,
    pager: PagerState,
    todayIndex: Int,
    saved: (String) -> Boolean,
    onClose: () -> Unit,
    onPick: (Int) -> Unit,
) {
    BackHandler(onBack = onClose)
    val state = rememberLazyGridState()
    LaunchedEffect(Unit) {
        // headers come before cards in the promises deck, so look the item up
        val target = buildList {
            var group = ""
            deck.cards.forEachIndexed { i, c ->
                if (c.group.isNotBlank() && c.group != group) { group = c.group; add(-1) }
                add(i)
            }
        }.indexOf(pager.currentPage)
        if (target > 2) state.scrollToItem(target - 2)
    }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(look.deep, look.night)))) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton(Icons.Outlined.Close, "Close", onClick = onClose)
                Text(
                    "All cards", Modifier.weight(1f).padding(end = 38.dp), textAlign = TextAlign.Center,
                    fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = Color.White,
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = state,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                var group = ""
                deck.cards.forEachIndexed { index, card ->
                    if (card.group.isNotBlank() && card.group != group) {
                        group = card.group
                        val g = group
                        item(key = "g:$g", span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                g.uppercase(), Modifier.padding(top = 14.dp, bottom = 2.dp, start = 4.dp),
                                fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = DeckGold,
                            )
                        }
                    }
                    item(key = card.id) {
                        val current = index == pager.currentPage
                        val today = index == todayIndex
                        Column(
                            Modifier.fillMaxWidth().height(112.dp).pressable().clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = if (current) .16f else .07f))
                                .border(
                                    if (today) 1.5.dp else 1.dp,
                                    if (today) DeckGold else Color.White.copy(alpha = if (current) .5f else .08f),
                                    RoundedCornerShape(18.dp),
                                )
                                .clickable { onPick(index) }.padding(14.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${index + 1}", Modifier.weight(1f),
                                    fontFamily = UtilitySans, fontSize = 11.sp, color = Color.White.copy(alpha = .5f),
                                )
                                if (today) Icon(Icons.Outlined.WbSunny, "Card of the day", tint = DeckGold, modifier = Modifier.size(14.dp))
                                if (saved("${deck.id}:${card.id}")) {
                                    Icon(Icons.Filled.Favorite, "Saved", tint = Color(0xFFFF8FA3), modifier = Modifier.padding(start = 4.dp).size(14.dp))
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                card.title, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp,
                                color = Color.White, maxLines = 2,
                            )
                            if (card.subtitle.isNotBlank()) {
                                Text(
                                    card.subtitle, Modifier.padding(top = 2.dp), fontFamily = BookSerif, fontStyle = FontStyle.Italic,
                                    fontSize = 12.sp, color = DeckGold, maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundButton(icon: ImageVector, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = if (enabled) .12f else .05f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Color.White.copy(alpha = if (enabled) 1f else .3f), modifier = Modifier.size(20.dp)) }
}

@Composable
private fun ActionButton(icon: ImageVector, label: String, tint: Color = Color.White, onClick: () -> Unit) {
    Column(
        Modifier.width(76.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(46.dp).pressable().clip(CircleShape).background(Color.White.copy(alpha = .12f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp)) }
        Text(label, Modifier.padding(top = 5.dp), fontFamily = UtilitySans, fontSize = 11.sp, color = Color.White.copy(alpha = .75f))
    }
}
