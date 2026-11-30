package com.prayerkey.manna.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.PrayerTopic
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.shareText
import com.prayerkey.manna.ui.theme.BookSerif
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable

/*
 * One prayer as a whole page, the same page prayerkey.com shows for it:
 * the prayer, the Word on it, prayer points, how to pray it, why people pray
 * it, questions, and other prayers to keep praying. Where a prayer has its
 * own written points, steps, background or questions they are used; where it
 * does not, the page says what the website says, built from the prayer's own
 * verses.
 */

/** "prayer before a first date", falling back to the lower-cased title. */
private fun PrayerTopic.sentencePhrase(): String = phrase.ifBlank { title.replaceFirstChar { it.lowercase() } }

fun PrayerTopic.pagePoints(): List<String> {
    if (prayerPoints.isNotEmpty()) return prayerPoints
    val s0 = scripture.firstOrNull() ?: return emptyList()
    val s1 = scripture.getOrNull(1) ?: s0
    return listOf(
        "Thank God that He hears every ${sentencePhrase()} and that His Word promises He will answer.",
        "Declare ${s0.first} over this situation: ${s0.second}",
        "Ask God to step into every detail of what you are bringing to Him today.",
        "Pray for perseverance, and for faith to keep believing before you see the answer.",
        "Pray for others who are bringing the same need to God right now. You are not alone.",
        "Declare ${s1.first}: ${s1.second} Receive it as a promise for today.",
        "Close by giving thanks in advance, trusting that God has already begun to move.",
    )
}

fun PrayerTopic.pageSteps(): List<String> = guide.ifEmpty {
    listOf(
        "Find a quiet place. Even two minutes of stillness before God is enough to begin your ${sentencePhrase()}.",
        "Open with gratitude. Acknowledge who God is before you bring your request.",
        "Pray the prayer above aloud or from your heart, with the names and details of your own situation.",
        "Speak the scriptures out. Faith comes by hearing, and hearing by the word of God (Romans 10:17).",
        "Close with an act of faith. Give the outcome to God, thank Him in advance, and choose trust over worry.",
    )
}

fun PrayerTopic.pageWhy(): List<String> =
    if (context.isNotBlank()) listOf(context) else listOf(
        "People have prayed a ${sentencePhrase()} in every culture and every season of life. They bring it to God not because they have nowhere else to go, but because they have learned that He hears.",
        "The Bible is full of people who prayed this kind of prayer and found God faithful. From the Psalms of David to the letters of Paul, Scripture says it again and again: God hears, God cares, and God acts.",
    )

fun PrayerTopic.pageQuestions(): List<Pair<String, String>> {
    if (faqs.isNotEmpty()) return faqs
    val p = sentencePhrase()
    val s0 = scripture.firstOrNull()
    return buildList {
        if (summary.isNotBlank()) add("What is the best $p?" to "$summary The prayer above is built on Scripture and written to be prayed aloud. Make it yours with the details of your situation.")
        if (s0 != null) add("Which Bible verse goes with a $p?" to "${s0.first} is one of the strongest: ${s0.second} Praying Scripture back to God anchors your prayer in His promises rather than your feelings.")
        add("How do I pray a $p?" to "Begin in stillness, acknowledge God's power and faithfulness, then pray specifically. Use the prayer above as your guide, speak the verses with it, and close by giving the outcome to God with thanksgiving.")
        add("How often should I pray a $p?" to "Scripture says to pray without ceasing (1 Thessalonians 5:17). Pray this daily, or whenever the need comes back. Many people choose a set time, morning or night, and keep praying until they see the answer.")
        add("Can God really answer a $p?" to "Yes. Jesus said, ask, and ye shall receive (John 16:24). He may answer differently than you expect, but He always hears. No $p is too small or too big for Him.")
    }
}

/** The prayer as text for sharing or copying. */
fun PrayerTopic.shareable(): String = buildString {
    append(title).append("\n\n").append(prayer)
    scripture.take(2).forEach { (ref, text) -> append("\n\n").append(text).append(" ").append(ref).append(" (KJV)") }
    append("\n\nPrayerKey")
}

/**
 * The full page for [first]. Tapping a prayer under "Keep praying" opens it
 * here, and back steps back through what was opened.
 */
@Composable
fun PrayerTopicPage(
    first: PrayerTopic,
    all: List<PrayerTopic>,
    onKeep: ((PrayerTopic) -> Unit)? = null,
    onClose: () -> Unit,
) {
    val trail = remember(first.slug) { mutableStateListOf(first) }
    val topic = trail.last()
    androidx.compose.ui.backhandler.BackHandler { if (trail.size > 1) trail.removeAt(trail.lastIndex) else onClose() }
    val context = platformContext()
    val clipboard = LocalClipboardManager.current
    val scroll = rememberScrollState()
    LaunchedEffect(topic.slug) { scroll.scrollTo(0) }
    var copied by remember(topic.slug) { mutableStateOf(false) }
    var kept by remember(topic.slug) { mutableStateOf(false) }
    val bySlug = remember(all) { all.associateBy { it.slug } }

    Column(Modifier.fillMaxSize().background(Pk.Cream)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color.White).clickable {
                    if (trail.size > 1) trail.removeAt(trail.lastIndex) else onClose()
                },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.Close, "Close", tint = Pk.Charcoal, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.weight(1f))
            RoundTool(Icons.Outlined.ContentCopy, if (copied) "Copied" else "Copy") {
                clipboard.setText(AnnotatedString(topic.shareable())); copied = true
            }
            Spacer(Modifier.width(8.dp))
            RoundTool(Icons.Outlined.Share, "Share") { shareText(context, topic.shareable(), "Share this prayer") }
        }

        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(scroll)
                .padding(horizontal = 24.dp).padding(bottom = 40.dp).navigationBarsPadding(),
        ) {
            Text(
                topic.category.uppercase(), Modifier.padding(top = 10.dp),
                fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.8.sp, color = Pk.Gold,
            )
            Text(
                topic.title, Modifier.padding(top = 8.dp),
                fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 38.sp, color = Pk.Charcoal,
            )
            Box(Modifier.padding(top = 18.dp, bottom = 20.dp).width(44.dp).height(2.dp).background(Pk.Gold.copy(alpha = .6f)))

            prayerParagraphs(topic.prayer).forEachIndexed { i, para ->
                Text(
                    para, Modifier.padding(top = if (i == 0) 0.dp else 14.dp),
                    fontFamily = BookSerif, fontSize = 19.sp, lineHeight = 30.sp, color = Pk.Charcoal,
                )
            }
            if (onKeep != null) {
                Box(
                    Modifier.padding(top = 24.dp).fillMaxWidth().pressable().clip(RoundedCornerShape(18.dp))
                        .background(if (kept) Pk.Charcoal.copy(alpha = .08f) else Pk.VioletDeep)
                        .clickable(enabled = !kept) { onKeep(topic); kept = true }.padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (kept) "Kept in your journal" else "Keep this prayer",
                        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        color = if (kept) Pk.Charcoal else Color.White,
                    )
                }
            }

            if (topic.scripture.isNotEmpty()) {
                Heading("The Word on it")
                topic.scripture.forEach { (ref, text) ->
                    Column(
                        Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(18.dp))
                            .background(Color.White).padding(18.dp),
                    ) {
                        Text(text, fontFamily = BookSerif, fontStyle = FontStyle.Italic, fontSize = 17.sp, lineHeight = 26.sp, color = Pk.Charcoal)
                        Text(
                            ref.uppercase(), Modifier.padding(top = 8.dp),
                            fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.2.sp, color = Pk.GoldDeep,
                        )
                    }
                }
            }

            val points = topic.pagePoints()
            if (points.isNotEmpty()) {
                Heading("Prayer points")
                points.forEachIndexed { i, point -> Numbered(i + 1, point) }
            }

            Heading("How to pray it")
            topic.pageSteps().forEachIndexed { i, step -> Numbered(i + 1, step) }

            Heading("Why people pray this")
            topic.pageWhy().forEach { para ->
                Text(para, Modifier.padding(bottom = 12.dp), fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 27.sp, color = Pk.Charcoal)
            }

            val questions = topic.pageQuestions()
            if (questions.isNotEmpty()) {
                Heading("Questions")
                questions.forEach { (q, a) -> Question(q, a) }
            }

            val related = topic.related.mapNotNull { bySlug[it] }.take(4)
            if (related.isNotEmpty()) {
                Heading("Keep praying")
                related.forEach { r ->
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 10.dp).pressable().clip(RoundedCornerShape(18.dp))
                            .background(Color.White).clickable { trail.add(r) }.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(r.title, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = Pk.Charcoal)
                            Text(r.category, Modifier.padding(top = 2.dp), fontFamily = UtilitySans, fontSize = 12.sp, color = Pk.Muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundTool(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(99.dp)).background(Color.White).clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Pk.VioletDeep, modifier = Modifier.size(16.dp))
        Text(label, Modifier.padding(start = 6.dp), fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Pk.Charcoal)
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text, Modifier.padding(top = 34.dp, bottom = 14.dp),
        fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 23.sp, color = Pk.Charcoal,
    )
}

@Composable
private fun Numbered(n: Int, text: String) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.Top) {
        Text(
            "$n", Modifier.width(26.dp).padding(top = 3.dp),
            fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Pk.Gold,
        )
        Text(text, fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 26.sp, color = Pk.Charcoal)
    }
}

@Composable
private fun Question(q: String, a: String) {
    var open by remember(q) { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(18.dp)).background(Color.White)
            .clickable { open = !open }.padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(q, Modifier.weight(1f), fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp, color = Pk.Charcoal)
            Icon(Icons.Outlined.ExpandMore, null, tint = Pk.Muted, modifier = Modifier.size(20.dp))
        }
        if (open) Text(a, fontFamily = BookSerif, fontSize = 16.sp, lineHeight = 25.sp, color = Pk.Charcoal)
    }
}
