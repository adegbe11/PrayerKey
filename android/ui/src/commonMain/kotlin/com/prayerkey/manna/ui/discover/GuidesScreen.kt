package com.prayerkey.manna.ui.discover

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.prayerkey.manna.data.BibleCompanion
import com.prayerkey.manna.data.Guide
import com.prayerkey.manna.data.GuideLink
import com.prayerkey.manna.data.LocalPrayerTopics
import com.prayerkey.manna.data.PrayerTopic
import com.prayerkey.manna.data.VersePlace
import com.prayerkey.manna.data.discover.HeartVerse
import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.ui.bible.MarkSheet
import com.prayerkey.manna.ui.platform.fullScreenDialog
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.screens.PrayerTopicPage
import com.prayerkey.manna.ui.theme.BookSerif
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable

/** The reading guides from the website: how to pray, morning prayers, and the rest. */
@Composable
fun GuidesScreen(onClose: () -> Unit) {
    val context = platformContext()
    val guides = remember { BibleCompanion.load(context).guides }
    var open by remember { mutableStateOf<Guide?>(null) }
    BackHandler(enabled = open == null, onBack = onClose)
    BackHandler(enabled = open != null) { open = null }

    Box(Modifier.fillMaxSize().background(Pk.Cream)) {
        AnimatedContent(
            targetState = open,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
            label = "guide",
        ) { guide ->
            if (guide == null) GuideList(guides, onClose) { open = it }
            else GuidePage(guide) { open = null }
        }
    }
}

@Composable
private fun GuideList(guides: List<Guide>, onClose: () -> Unit, onOpen: (Guide) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(start = Pk.Gutter, end = Pk.Gutter, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column {
                CompanionRoundButton(Icons.AutoMirrored.Outlined.ArrowBack, "Close", onClose, Modifier.padding(top = 12.dp))
                CompanionTitle("Guides", Modifier.padding(top = 18.dp, bottom = 10.dp))
            }
        }
        items(guides, key = { it.slug }) { g ->
            CompanionRow(onClick = { onOpen(g) }) {
                Column(Modifier.weight(1f)) {
                    Text(g.title, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 25.sp, color = Pk.Charcoal)
                    Text(
                        "${g.readMinutes} min read", Modifier.padding(top = 4.dp),
                        fontFamily = UtilitySans, fontSize = 13.sp, color = Pk.Muted,
                    )
                }
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Pk.Muted, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun GuidePage(guide: Guide, onBack: () -> Unit) {
    val context = platformContext()
    val topics = remember { LocalPrayerTopics.load(context) }
    var target by remember { mutableStateOf<CompanionTarget?>(null) }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 56.dp),
    ) {
        item {
            CompanionRoundButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onBack, Modifier.padding(top = 12.dp))
            CompanionEyebrow("${guide.readMinutes} min read", Modifier.padding(top = 22.dp))
            Text(
                guide.title, Modifier.padding(top = 8.dp),
                fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp, color = Pk.Charcoal,
            )
            if (guide.intro.isNotBlank()) CompanionParagraph(guide.intro, Modifier.padding(top = 16.dp))
        }
        items(guide.sections) { s ->
            Column(Modifier.padding(top = 28.dp)) {
                Text(s.heading, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, color = Pk.Charcoal)
                s.paragraphs.forEach { CompanionParagraph(it, Modifier.padding(top = 10.dp)) }
                val links = s.links.mapNotNull { l -> companionTarget(context, l.href, topics)?.let { l to it } }
                if (links.isNotEmpty()) {
                    Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        links.forEach { (link, t) -> GuideLinkRow(link) { target = t } }
                    }
                }
            }
        }
        if (guide.faqs.isNotEmpty()) {
            item {
                Text(
                    "Questions", Modifier.padding(top = 34.dp, bottom = 8.dp),
                    fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = Pk.Charcoal,
                )
            }
            items(guide.faqs) { (q, a) -> FaqItem(q, a) }
        }
    }
    target?.let { CompanionTargetDialog(it, topics) { target = null } }
}

@Composable
private fun GuideLinkRow(link: GuideLink, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().pressable(scaleTo = .98f).clip(RoundedCornerShape(16.dp)).background(Color.White)
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            link.label, Modifier.weight(1f),
            fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Pk.VioletDeep,
        )
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Pk.VioletDeep, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun FaqItem(q: String, a: String) {
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().animateContentSize()) {
        Row(
            Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                q, Modifier.weight(1f),
                fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, color = Pk.Charcoal,
            )
            Icon(if (open) Icons.Outlined.Remove else Icons.Outlined.Add, null, tint = Pk.Muted, modifier = Modifier.padding(start = 12.dp).size(18.dp))
        }
        if (open) CompanionParagraph(a, Modifier.padding(bottom = 14.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Pk.Hair))
    }
}

/* ---------- shared by the guides, About this book and Bible search ---------- */

/** Where a website link leads inside the app. */
internal sealed interface CompanionTarget {
    data class Prayer(val slug: String) : CompanionTarget
    data class Book(val name: String) : CompanionTarget
    data class Verse(val place: VersePlace) : CompanionTarget
}

/** Maps a website link to a place in the app, or null when the app has nothing for it. */
internal fun companionTarget(context: PlatformContext, href: String, topics: List<PrayerTopic>): CompanionTarget? {
    val path = href.trim().trimEnd('/')
    return when {
        path.startsWith("/prayer/") -> path.removePrefix("/prayer/")
            .takeIf { slug -> topics.any { it.slug == slug } }?.let { CompanionTarget.Prayer(it) }
        path.startsWith("/bible/verse/") -> BibleCompanion.placeFromSlug(context, path.removePrefix("/bible/verse/"))
            ?.let { CompanionTarget.Verse(it) }
        path.startsWith("/bible/") -> BibleCompanion.bookBySlug(context, path.removePrefix("/bible/"))
            ?.let { CompanionTarget.Book(it.name) }
        else -> null
    }
}

@Composable
internal fun CompanionTargetDialog(target: CompanionTarget, topics: List<PrayerTopic>, onClose: () -> Unit) {
    when (target) {
        is CompanionTarget.Prayer -> PrayerTopicDialog(target.slug, topics, onClose)
        is CompanionTarget.Book -> Dialog(onDismissRequest = onClose, properties = fullScreenDialog()) {
            AboutBookScreen(target.name, onStartReading = null, onClose = onClose)
        }
        is CompanionTarget.Verse -> VerseMarkSheet(target.place, onClose)
    }
}

/** A prayer from the deck, full screen. Shows nothing if the slug is not in the deck. */
@Composable
internal fun PrayerTopicDialog(slug: String, topics: List<PrayerTopic>, onClose: () -> Unit) {
    val first = topics.firstOrNull { it.slug == slug }
    if (first == null) {
        LaunchedEffect(slug) { onClose() }
        return
    }
    Dialog(onDismissRequest = onClose, properties = fullScreenDialog()) {
        PrayerTopicPage(first, topics, onKeep = null, onClose = onClose)
    }
}

/** The verse sheet for one KJV verse, opened once its words have loaded. */
@Composable
internal fun VerseMarkSheet(place: VersePlace, onDismiss: () -> Unit) {
    val context = platformContext()
    var text by remember(place) { mutableStateOf<String?>(null) }
    LaunchedEffect(place) { text = kjvText(context, place) }
    text?.let { words ->
        if (words.isBlank()) LaunchedEffect(Unit) { onDismiss() }
        else MarkSheet(place.label, words, onDismiss)
    }
}

/** The KJV words of one verse, read from the bundled Bible. */
internal suspend fun kjvText(context: PlatformContext, place: VersePlace): String =
    heartVerseText(context, HeartVerse(place.book, place.chapter, place.verse ?: 1))

@Composable
internal fun CompanionRoundButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(38.dp).clip(CircleShape).background(Pk.Charcoal.copy(alpha = .06f)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Pk.Charcoal, modifier = Modifier.size(18.dp)) }
}

@Composable
internal fun CompanionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 40.sp, color = Pk.Charcoal)
}

@Composable
internal fun CompanionEyebrow(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(), modifier,
        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = Pk.Gold,
    )
}

@Composable
internal fun CompanionParagraph(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 27.sp, color = Pk.Charcoal.copy(alpha = .86f))
}

@Composable
internal fun CompanionRow(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier.fillMaxWidth().pressable(scaleTo = .98f).clip(RoundedCornerShape(20.dp)).background(Color.White)
            .clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

@Composable
internal fun CompanionSectionTitle(text: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Spacer(Modifier.height(4.dp))
        Text(text, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = Pk.Charcoal)
    }
}
