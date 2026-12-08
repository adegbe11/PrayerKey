package com.prayerkey.manna.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.PrayerTopic
import com.prayerkey.manna.data.PrayingFor
import com.prayerkey.manna.platform.today
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.worlds.VerseWorld
import com.prayerkey.manna.ui.worlds.WorldScene

private val Violet = Pk.Oxblood
private val Ink = Pk.Charcoal
private val Muted = Pk.Muted
private val Hairline = Color(0x14000000)
private val Lilac = Color(0xFFF1E9FF)

/**
 * Under the question on the Pray tab: the people you carry, then two painted
 * doors, one into every prayer and one into the night.
 */
@Composable
fun PrayHub(
    topics: List<PrayerTopic>,
    onCategory: (String) -> Unit,
    onAll: () -> Unit,
    onPrayingFor: () -> Unit,
    onBedtime: () -> Unit,
) {
    val context = platformContext()
    LaunchedEffect(Unit) { PrayingFor.load(context) }
    val people by PrayingFor.people.collectAsState()
    val day = today().toEpochDays().toLong()
    val waiting = people.filter { it.answered == 0L }
    val due = waiting.count { !it.prayedOn(day) }
    val answered = people.count { it.answered != 0L }

    Column(Modifier.padding(top = 26.dp).fillMaxWidth()) {
        // the people you carry
        val shape = RoundedCornerShape(24.dp)
        Row(
            Modifier.fillMaxWidth().shadow(6.dp, shape, ambientColor = Violet.copy(.18f), spotColor = Violet.copy(.18f))
                .clip(shape).background(Color.White).border(1.dp, Hairline, shape)
                .clickable(onClick = onPrayingFor).padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (waiting.isEmpty()) {
                Box(Modifier.size(46.dp).clip(CircleShape).background(Lilac), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.People, null, tint = Violet, modifier = Modifier.size(22.dp))
                }
            } else {
                Box(Modifier.size(width = (46 + 18 * (minOf(waiting.size, 3) - 1)).dp, height = 46.dp)) {
                    waiting.take(3).forEachIndexed { i, p ->
                        val done = p.prayedOn(day)
                        Box(
                            Modifier.offset(x = (18 * i).dp).size(46.dp).clip(CircleShape)
                                .then(
                                    if (done) Modifier.background(Lilac)
                                    else Modifier.background(Brush.linearGradient(listOf(Pk.VioletLit, Pk.VioletDeep)))
                                )
                                .border(2.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                p.name.take(1).uppercase(), fontFamily = DisplaySerif, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                                color = if (done) Violet else Color.White,
                            )
                        }
                    }
                }
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text("Praying for", fontFamily = DisplaySerif, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Ink)
                Text(
                    when {
                        waiting.isEmpty() && answered > 0 -> "$answered answered"
                        waiting.isEmpty() -> "Carry someone by name"
                        due == 0 -> "Everyone prayed for today"
                        due == 1 -> "1 waiting today"
                        else -> "$due waiting today"
                    },
                    Modifier.padding(top = 2.dp), fontFamily = UtilitySans, fontSize = 13.sp,
                    color = if (due > 0) Violet else Muted, fontWeight = if (due > 0) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = Color(0xFFB8B8BD), modifier = Modifier.size(22.dp))
        }

        // two painted doors
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SceneTile(
                VerseWorld.PASTURE, Icons.Outlined.AutoStories, "Prayers for every need",
                if (topics.isEmpty()) "Open the library" else "${topics.size} prayers",
                onAll, Modifier.weight(1f),
            )
            SceneTile(
                VerseWorld.STARFIELD, Icons.Outlined.Bedtime, "Bedtime",
                "Sleep with Scripture", onBedtime, Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SceneTile(
    world: VerseWorld,
    icon: ImageVector,
    title: String,
    detail: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier.height(176.dp).shadow(8.dp, shape, ambientColor = Violet.copy(.22f), spotColor = Violet.copy(.22f))
            .clip(shape).clickable(onClick = onClick),
    ) {
        WorldScene(world, animate = false, modifier = Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(.05f), .45f to Color.Black.copy(.10f), 1f to Color(0xFF12001F).copy(.86f),
                ),
            ),
        )
        Box(
            Modifier.padding(14.dp).size(36.dp).clip(CircleShape).background(Color.White.copy(.22f))
                .border(1.dp, Color.White.copy(.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text(title, fontFamily = DisplaySerif, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 22.sp, color = Color.White)
            Text(detail, Modifier.padding(top = 4.dp), fontFamily = UtilitySans, fontSize = 12.sp, color = Pk.GoldLight, fontWeight = FontWeight.SemiBold)
        }
    }
}
