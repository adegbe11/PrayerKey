package com.prayerkey.manna.ui.discover

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.BibleCanon
import com.prayerkey.manna.data.DiscoverSave
import com.prayerkey.manna.data.DiscoverSaves
import com.prayerkey.manna.data.discover.LearnBook
import com.prayerkey.manna.data.discover.LearnBooks
import com.prayerkey.manna.data.discover.LearnLesson
import com.prayerkey.manna.data.discover.LearnLessons
import com.prayerkey.manna.ui.platform.Haptic
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberHaptics
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.UtilitySans

private sealed interface LearnPage {
    data object Home : LearnPage
    data class Lesson(val lesson: LearnLesson) : LearnPage
    data class Book(val book: LearnBook) : LearnPage
}

@Composable
internal fun LearnFlow(onClose: () -> Unit) {
    val context = platformContext()
    var page by remember { mutableStateOf<LearnPage>(LearnPage.Home) }
    var tab by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(LearnLessons.finished(context)) }
    LaunchedEffect(Unit) { DiscoverSaves.load(context) }

    androidx.compose.ui.backhandler.BackHandler(onBack = {
        if (page is LearnPage.Home) onClose() else page = LearnPage.Home
    })

    Box(Modifier.fillMaxSize().background(LearnInk.night)) {
        AnimatedContent(page, transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) }, label = "learn") { p ->
            when (p) {
                LearnPage.Home -> LearnHome(tab, { tab = it }, done, onClose, { page = LearnPage.Lesson(it) }, { page = LearnPage.Book(it) })
                is LearnPage.Lesson -> LessonPage(
                    p.lesson, finished = p.lesson.id in done,
                    onFinished = { now ->
                        LearnLessons.setFinished(context, p.lesson.id, now)
                        done = LearnLessons.finished(context)
                        if (now) page = LearnPage.Home
                    },
                    onBack = { page = LearnPage.Home },
                )
                is LearnPage.Book -> BookPage(p.book, onBack = { page = LearnPage.Home })
            }
        }
    }
}

@Composable
private fun LearnHome(
    tab: Int,
    onTab: (Int) -> Unit,
    done: Set<String>,
    onClose: () -> Unit,
    openLesson: (LearnLesson) -> Unit,
    openBook: (LearnBook) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column {
                LearnCloseButton(onClose, Modifier.padding(top = 12.dp))
                LearnTitle("Learn", Modifier.padding(top = 14.dp))
                Row(Modifier.padding(top = 20.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Lessons", "The 66 books").forEachIndexed { i, name ->
                        val on = i == tab
                        Text(
                            name,
                            Modifier.clip(RoundedCornerShape(99.dp)).background(if (on) LearnInk.Gold else Color.White.copy(alpha = .1f))
                                .clickable { onTab(i) }.padding(horizontal = 16.dp, vertical = 9.dp),
                            fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                            color = if (on) LearnInk.DeepViolet else Color.White.copy(alpha = .8f),
                        )
                    }
                }
            }
        }
        if (tab == 0) {
            item {
                Text(
                    "${LearnLessons.all.count { it.id in done }} of ${LearnLessons.all.size} finished",
                    Modifier.padding(bottom = 4.dp), fontFamily = UtilitySans, fontSize = 13.sp, color = LearnInk.Faint,
                )
            }
            items(LearnLessons.all, key = { it.id }) { lesson ->
                val finished = lesson.id in done
                LearnRow(onClick = { openLesson(lesson) }) {
                    Box(
                        Modifier.size(30.dp).clip(CircleShape)
                            .then(if (finished) Modifier.background(LearnInk.Gold) else Modifier.border(1.5.dp, Color.White.copy(alpha = .25f), CircleShape)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (finished) Icon(Icons.Outlined.Check, "Finished", tint = LearnInk.DeepViolet, modifier = Modifier.size(16.dp))
                    }
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(lesson.title, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = Color.White)
                        Text("${lesson.sections.size} short parts", fontFamily = UtilitySans, fontSize = 13.sp, color = LearnInk.Faint)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = LearnInk.Faint)
                }
            }
        } else {
            LearnBooks.groups.forEach { group ->
                val books = LearnBooks.all.filter { it.group == group }
                item(key = "g-$group") {
                    LearnEyebrow(group, Modifier.padding(top = 18.dp, bottom = 2.dp))
                }
                items(books, key = { it.name }) { book ->
                    LearnRow(onClick = { openBook(book) }) {
                        Column(Modifier.weight(1f)) {
                            Text(book.name, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = Color.White)
                            Text(
                                book.about, Modifier.padding(top = 2.dp), maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                fontFamily = UtilitySans, fontSize = 13.sp, color = LearnInk.Faint,
                            )
                        }
                        Icon(Icons.Outlined.ChevronRight, null, tint = LearnInk.Faint)
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonPage(lesson: LearnLesson, finished: Boolean, onFinished: (Boolean) -> Unit, onBack: () -> Unit) {
    val context = platformContext()
    val haptics = rememberHaptics()
    val saves by DiscoverSaves.all.collectAsState()
    val saveId = "lesson:${lesson.id}"
    val saved = saves.any { it.id == saveId }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 22.dp).padding(bottom = 48.dp),
    ) {
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            LearnBackButton(onBack)
            Spacer(Modifier.weight(1f))
            LearnRoundButton(
                if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                if (saved) "Saved" else "Save",
                onClick = {
                    DiscoverSaves.toggle(
                        context,
                        DiscoverSave(
                            id = saveId, kind = "lesson", title = lesson.title,
                            body = lesson.sections.joinToString("\n") { it.heading },
                            reference = lesson.sections.first().verses.firstOrNull()?.label.orEmpty(),
                            at = kotlinx.datetime.Clock.System.now().toEpochMilliseconds(),
                        ),
                    )
                    haptics.perform(Haptic.Tap)
                },
            )
        }
        LearnTitle(lesson.title, Modifier.padding(top = 18.dp))
        lesson.sections.forEachIndexed { i, section ->
            Row(Modifier.padding(top = if (i == 0) 30.dp else 40.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${i + 1}", fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = LearnInk.Gold,
                )
                Spacer(Modifier.width(12.dp))
                Text(section.heading, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, color = Color.White)
            }
            Text(
                section.body, Modifier.padding(top = 10.dp),
                fontFamily = UtilitySans, fontSize = 16.sp, lineHeight = 25.sp, color = LearnInk.Soft,
            )
            section.verses.forEach { ref ->
                Row(Modifier.padding(top = 16.dp)) {
                    Box(Modifier.width(2.dp).height(18.dp).background(LearnInk.Gold.copy(alpha = .6f)))
                    LearnVerse(ref, Modifier.padding(start = 14.dp), size = 17)
                }
            }
        }
        Spacer(Modifier.height(48.dp))
        if (finished) {
            LearnQuietButton("Finished · read again later", onClick = { onFinished(false) }, modifier = Modifier.fillMaxWidth())
        } else {
            LearnPrimaryButton("Mark as finished", onClick = { haptics.perform(Haptic.Confirm); onFinished(true) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun BookPage(book: LearnBook, onBack: () -> Unit) {
    val chapters = remember(book.name) { BibleCanon.books.firstOrNull { it.name == book.name }?.chapters }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 22.dp).padding(bottom = 48.dp),
    ) {
        LearnBackButton(onBack, Modifier.padding(top = 12.dp))
        LearnEyebrow(book.group, Modifier.padding(top = 28.dp))
        LearnTitle(book.name, Modifier.padding(top = 6.dp))
        Text(
            book.about, Modifier.padding(top = 16.dp),
            fontFamily = DisplaySerif, fontSize = 20.sp, lineHeight = 29.sp, color = Color.White.copy(alpha = .92f),
        )
        Column(
            Modifier.padding(top = 30.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(LearnInk.Tile).padding(horizontal = 18.dp, vertical = 4.dp),
        ) {
            BookFact("Written by", book.author)
            if (chapters != null) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .08f)))
                BookFact("Chapters", "$chapters")
            }
        }
        LearnEyebrow("Key verse", Modifier.padding(top = 34.dp, bottom = 12.dp))
        LearnVerse(book.key, size = 20)
    }
}

@Composable
private fun BookFact(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.Top) {
        Text(label, Modifier.width(110.dp), fontFamily = UtilitySans, fontSize = 14.sp, color = LearnInk.Faint)
        Text(value, Modifier.weight(1f), fontFamily = UtilitySans, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp, color = Color.White)
    }
}
