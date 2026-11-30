package com.prayerkey.manna.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.BibleCanon
import com.prayerkey.manna.data.BibleCompanion
import com.prayerkey.manna.data.LocalPrayerTopics
import com.prayerkey.manna.data.VersePlace
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable

/** One book of the Bible: what it is about, its most loved verses, and prayers that go with it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutBookScreen(bookName: String, onStartReading: (() -> Unit)?, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = platformContext()
    val book = remember(bookName) { BibleCompanion.book(context, bookName) }
    val canon = remember(bookName) { BibleCanon.books.firstOrNull { it.name == bookName } }
    val topics = remember { LocalPrayerTopics.load(context) }
    val prayers = remember(book) { book?.relatedPrayers.orEmpty().mapNotNull { slug -> topics.firstOrNull { it.slug == slug } } }
    val texts = remember(bookName) { mutableStateMapOf<VersePlace, String>() }
    LaunchedEffect(bookName) {
        book?.keyVerses?.forEach { kv -> texts[kv.place] = kjvText(context, kv.place) }
    }
    var verse by remember { mutableStateOf<VersePlace?>(null) }
    var prayer by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(Pk.Cream).verticalScroll(rememberScrollState())
            .statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 56.dp),
    ) {
        CompanionRoundButton(Icons.Outlined.Close, "Close", onClose, Modifier.padding(top = 12.dp))
        val chapters = canon?.chapters ?: BibleCanon.chapters(bookName)
        CompanionEyebrow(
            buildString {
                append(if (canon?.oldTestament != false) "Old Testament" else "New Testament")
                append(" · ")
                append(if (chapters == 1) "1 chapter" else "$chapters chapters")
            },
            Modifier.padding(top = 22.dp),
        )
        CompanionTitle(bookName, Modifier.padding(top = 8.dp))
        if (book != null) {
            CompanionParagraph(book.overview, Modifier.padding(top = 14.dp))
            if (book.themes.isNotEmpty()) {
                FlowRow(
                    Modifier.padding(top = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    book.themes.forEach { theme ->
                        Text(
                            theme,
                            Modifier.clip(RoundedCornerShape(99.dp)).background(Pk.GoldWash).padding(horizontal = 14.dp, vertical = 8.dp),
                            fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Pk.Charcoal,
                        )
                    }
                }
            }
        }
        if (onStartReading != null) {
            Box(
                Modifier.padding(top = 24.dp).pressable().clip(RoundedCornerShape(99.dp)).background(Pk.VioletDeep)
                    .clickable(onClick = onStartReading).padding(horizontal = 26.dp, vertical = 14.dp),
            ) {
                Text("Start reading", fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }
        if (book != null && book.keyVerses.isNotEmpty()) {
            CompanionSectionTitle("Most loved verses", Modifier.padding(top = 34.dp, bottom = 12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                book.keyVerses.forEach { kv ->
                    Column(
                        Modifier.fillMaxWidth().pressable(scaleTo = .98f).clip(RoundedCornerShape(20.dp)).background(Color.White)
                            .clickable { verse = kv.place }.padding(18.dp),
                    ) {
                        Text(
                            kv.place.label,
                            fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp, color = Pk.VioletDeep,
                        )
                        Text(
                            texts[kv.place] ?: " ", Modifier.padding(top = 8.dp),
                            fontFamily = DisplaySerif, fontSize = 18.sp, lineHeight = 26.sp, color = Pk.Charcoal,
                        )
                        if (kv.note.isNotBlank()) {
                            Text(
                                kv.note, Modifier.padding(top = 10.dp),
                                fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontSize = 15.sp, lineHeight = 21.sp, color = Pk.Muted,
                            )
                        }
                    }
                }
            }
        }
        if (prayers.isNotEmpty()) {
            CompanionSectionTitle("Pray about it", Modifier.padding(top = 34.dp, bottom = 12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                prayers.forEach { p ->
                    CompanionRow(onClick = { prayer = p.slug }) {
                        Text(
                            p.title, Modifier.weight(1f),
                            fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Pk.Charcoal,
                        )
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Pk.Muted, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
    verse?.let { VerseMarkSheet(it) { verse = null } }
    prayer?.let { PrayerTopicDialog(it, topics) { prayer = null } }
}
