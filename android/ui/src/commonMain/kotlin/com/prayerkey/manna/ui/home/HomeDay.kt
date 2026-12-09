package com.prayerkey.manna.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.Rhythm
import com.prayerkey.manna.resources.Res
import com.prayerkey.manna.resources.bible_cover_red
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable
import org.jetbrains.compose.resources.painterResource

private val Lilac = Color(0xFFF1E9FF)

/**
 * Pray, read, write: the three small steps of a day with God. Each fills
 * gold when it has been done somewhere in the app today.
 */
@Composable
fun DayWithGod(
    done: Set<Rhythm>,
    onPray: () -> Unit,
    onRead: () -> Unit,
    onWrite: () -> Unit,
) {
    val count = done.size
    Surface(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp),
        shape = RoundedCornerShape(26.dp), color = Pk.Crisp, shadowElevation = 2.dp,
        border = BorderStroke(.5.dp, Pk.Charcoal.copy(alpha = .06f)),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Your day with God", Modifier.weight(1f),
                    fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, color = Pk.Charcoal,
                )
                Text(
                    "$count of 3",
                    Modifier.clip(RoundedCornerShape(99.dp))
                        .background(if (count == 3) Pk.Gold.copy(alpha = .14f) else Lilac)
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                    fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                    color = if (count == 3) Pk.GoldDeep else Pk.Oxblood,
                )
            }
            Spacer(Modifier.height(16.dp))
            Box {
                // the thread between two steps turns gold once both are done
                val left by animateFloatAsState(if (Rhythm.PRAY in done && Rhythm.READ in done) 1f else 0f, tween(600))
                val right by animateFloatAsState(if (Rhythm.READ in done && Rhythm.WRITE in done) 1f else 0f, tween(600))
                Canvas(Modifier.fillMaxWidth().height(58.dp)) {
                    val y = size.height / 2
                    val a = size.width / 6
                    val m = size.width / 2
                    val b = size.width * 5 / 6
                    val w = 2.dp.toPx()
                    drawLine(Pk.Charcoal.copy(alpha = .08f), Offset(a, y), Offset(b, y), w, StrokeCap.Round)
                    if (left > 0f) drawLine(Pk.Gold.copy(alpha = .6f), Offset(a, y), Offset(a + (m - a) * left, y), w, StrokeCap.Round)
                    if (right > 0f) drawLine(Pk.Gold.copy(alpha = .6f), Offset(m, y), Offset(m + (b - m) * right, y), w, StrokeCap.Round)
                }
                Row(Modifier.fillMaxWidth()) {
                    Step("Pray", Icons.Outlined.VolunteerActivism, Rhythm.PRAY in done, onPray, Modifier.weight(1f))
                    Step("Read", Icons.AutoMirrored.Outlined.MenuBook, Rhythm.READ in done, onRead, Modifier.weight(1f))
                    Step("Write", Icons.Outlined.EditNote, Rhythm.WRITE in done, onWrite, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                when (count) {
                    0 -> "Three small steps. Begin with one."
                    1 -> "A good start. Two more to go."
                    2 -> "One more step to finish the day."
                    else -> "A full day with God. Well done."
                },
                Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                fontFamily = UtilitySans, fontSize = 13.sp, color = Pk.Muted,
            )
        }
    }
}

@Composable
private fun Step(label: String, icon: ImageVector, done: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val fill by animateFloatAsState(if (done) 1f else 0f, tween(500))
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(58.dp).clip(CircleShape)
                .background(
                    if (done) Brush.linearGradient(listOf(Pk.GoldLight, Pk.Gold))
                    else Brush.linearGradient(listOf(Pk.Crisp, Pk.Crisp)),
                )
                .border(1.5.dp, if (done) Color.Transparent else Pk.Oxblood.copy(alpha = .22f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (fill > .5f) Icons.Outlined.Check else icon, label,
                Modifier.size(26.dp), tint = if (done) Color.White else Pk.Oxblood,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            label, fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
            color = if (done) Pk.GoldDeep else Pk.Charcoal,
        )
    }
}

/** A heading over a row of tall picture cards that slides sideways. */
@Composable
fun HomeCarousel(title: String, items: List<HomeItem>) {
    if (items.isEmpty()) return
    Column(Modifier.fillMaxWidth()) {
        Text(
            title, Modifier.padding(start = 24.dp, top = 30.dp, bottom = 14.dp),
            fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 27.sp, color = Pk.Charcoal,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { it.title }) { item -> TallCard(item) }
        }
    }
}

@Composable
private fun TallCard(item: HomeItem) {
    Box(
        Modifier.width(156.dp).aspectRatio(.7f).pressable(.97f)
            .clip(RoundedCornerShape(22.dp)).clickable(onClick = item.open),
    ) {
        Image(com.prayerkey.manna.ui.theme.softPainter(item.art), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(0f to Color.Transparent, .45f to Color.Transparent, 1f to Color(0xE6160022)),
            ),
        )
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text(
                item.eyebrow.uppercase(), fontFamily = UtilitySans, fontWeight = FontWeight.Bold,
                fontSize = 10.sp, letterSpacing = 1.3.sp, color = Pk.GoldLight, maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                item.title, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp, lineHeight = 22.sp, color = Color.White,
                maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * The page closes on the Bible: where you left off, then the whole black
 * book and the verses gathered by topic side by side.
 */
@Composable
fun HomeBibleClose(
    place: String?,
    onContinue: () -> Unit,
    onBlackBible: () -> Unit,
    onTopics: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Text(
            "Your Bible", Modifier.padding(start = 4.dp, top = 30.dp, bottom = 14.dp),
            fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 27.sp, color = Pk.Charcoal,
        )
        Row(
            Modifier.fillMaxWidth().pressable(.98f).clip(RoundedCornerShape(24.dp)).background(Lilac)
                .clickable(onClick = onContinue).padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (place != null) "CONTINUE READING" else "BEGIN READING",
                    fontFamily = UtilitySans, fontWeight = FontWeight.Bold,
                    fontSize = 11.sp, letterSpacing = 1.4.sp, color = Pk.Oxblood,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    place ?: "Genesis 1", fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp, color = Pk.Charcoal,
                )
                Text("King James Version", fontFamily = UtilitySans, fontSize = 13.sp, color = Pk.Muted)
            }
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(Pk.Oxblood),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Outlined.MenuBook, "Open", Modifier.size(22.dp), tint = Color.White)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Box(Modifier.fillMaxWidth().aspectRatio(.74f).pressable(.97f)) {
                    com.prayerkey.manna.ui.book.MonochromeBibleCard(onOpen = onBlackBible, modifier = Modifier.fillMaxSize())
                }
                BookCaption("The whole Bible", "Read it like a book")
            }
            Column(Modifier.weight(1f)) {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(.74f).pressable(.97f)
                        .clip(RoundedCornerShape(22.dp)).clickable(onClick = onTopics),
                ) {
                    Image(com.prayerkey.manna.ui.theme.softPainter(Res.drawable.bible_cover_red), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
                BookCaption("Verses by topic", "Find a word for today")
            }
        }
    }
}

@Composable
private fun BookCaption(title: String, line: String) {
    Column(Modifier.padding(start = 4.dp, top = 10.dp)) {
        Text(title, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = Pk.Charcoal)
        Text(line, fontFamily = UtilitySans, fontSize = 13.sp, color = Pk.Muted)
    }
}
