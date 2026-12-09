package com.prayerkey.manna.ui.discover

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.discover.CounterPrayer
import com.prayerkey.manna.data.discover.CounterPrayers
import com.prayerkey.manna.data.discover.CounterState
import com.prayerkey.manna.data.discover.CounterStore
import com.prayerkey.manna.ui.platform.Haptic
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberHaptics
import com.prayerkey.manna.ui.theme.BookSerif
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

private val CounterTop = Color(0xFF2A0B57)
private val CounterBottom = Color(0xFF0F0124)
private val CounterGold = Color(0xFFF2D49A)
private val CounterSheet = Color(0xFF1B0640)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CounterRoom(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = platformContext()
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()

    var state by remember { mutableStateOf(CounterStore.load(context)) }
    fun update(next: CounterState) { state = next; CounterStore.save(context, next) }

    val prayer: CounterPrayer = remember(state.prayerId, state.custom) {
        if (state.prayerId == "custom" && state.custom.isNotBlank()) CounterPrayers.custom(state.custom)
        else CounterPrayers.all.firstOrNull { it.id == state.prayerId } ?: CounterPrayers.main.first()
    }
    var count by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var choosing by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(false) }
    val todayTotal = state.days[CounterStore.todayKey()] ?: 0
    val target = state.target
    val pace = state.pace && prayer.breath

    val bump = remember { Animatable(1f) }
    val progress by animateFloatAsState(
        if (target > 0) (count.toFloat() / target).coerceAtMost(1f) else 0f,
        spring(dampingRatio = .9f, stiffness = 120f), label = "ring",
    )

    // the slow breathing pace: four seconds in, six out
    val breath = remember { Animatable(0f) }
    var inhaling by remember { mutableStateOf(true) }
    LaunchedEffect(pace) {
        if (!pace) { breath.snapTo(0f); return@LaunchedEffect }
        while (true) {
            inhaling = true
            breath.animateTo(1f, tween(4000, easing = FastOutSlowInEasing))
            inhaling = false
            breath.animateTo(0f, tween(6000, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(finished) {
        if (finished) { kotlinx.coroutines.delay(3200); finished = false }
    }

    fun tap() {
        count += 1
        val key = CounterStore.todayKey()
        update(state.copy(days = state.days + (key to ((state.days[key] ?: 0) + 1))))
        if (target > 0 && count == target) {
            haptics.perform(Haptic.Confirm)
            finished = true
        } else haptics.perform(Haptic.Tick)
        scope.launch { bump.snapTo(1.06f); bump.animateTo(1f, spring(dampingRatio = .5f, stiffness = 400f)) }
    }

    fun undo() {
        if (count == 0) return
        count -= 1
        val key = CounterStore.todayKey()
        val now = (state.days[key] ?: 0) - 1
        update(state.copy(days = if (now > 0) state.days + (key to now) else state.days - key))
        haptics.perform(Haptic.Click)
    }

    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(CounterTop, CounterBottom)))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = ::tap),
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = Pk.Gutter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // top bar
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                HeartCloseButton(onClose, tint = Color.White, fill = Color.White.copy(alpha = .12f))
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier.clip(RoundedCornerShape(99.dp)).background(Color.White.copy(alpha = .08f))
                        .clickable { history = true }.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.BarChart, null, tint = CounterGold, modifier = Modifier.size(16.dp))
                    Text(
                        "Today $todayTotal", Modifier.padding(start = 6.dp),
                        fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White,
                    )
                }
            }

            // which prayer
            Row(
                Modifier.padding(top = 22.dp).clip(RoundedCornerShape(99.dp)).border(1.dp, Color.White.copy(alpha = .16f), RoundedCornerShape(99.dp))
                    .clickable { choosing = true }.padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(prayer.title, fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
                Icon(Icons.Outlined.KeyboardArrowDown, "Choose a prayer", tint = Color.White.copy(alpha = .7f), modifier = Modifier.padding(start = 4.dp).size(18.dp))
            }

            Spacer(Modifier.weight(1f))

            // the ring
            Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                CounterRing(progress = progress, hasTarget = target > 0, breath = breath.value, pace = pace, finished = finished)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$count", Modifier.scale(bump.value),
                        fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 76.sp, color = Color.White,
                    )
                    Text(
                        when {
                            finished -> "Amen"
                            pace -> if (inhaling) "Breathe in" else "Breathe out"
                            target > 0 -> "of $target"
                            else -> " "
                        },
                        fontFamily = UtilitySans, fontSize = 14.sp, color = CounterGold.copy(alpha = .85f),
                    )
                }
            }

            // the words
            Column(Modifier.padding(top = 30.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                val firstAlpha = if (pace && !inhaling) .45f else 1f
                val secondAlpha = if (pace && inhaling) .45f else 1f
                Text(
                    prayer.line, color = Color.White.copy(alpha = firstAlpha), textAlign = TextAlign.Center,
                    fontFamily = BookSerif, fontSize = 23.sp, lineHeight = 31.sp,
                )
                if (prayer.second.isNotEmpty()) {
                    Text(
                        prayer.second, color = Color.White.copy(alpha = secondAlpha), textAlign = TextAlign.Center,
                        fontFamily = BookSerif, fontStyle = FontStyle.Italic, fontSize = 23.sp, lineHeight = 31.sp,
                    )
                }
                prayer.verse?.let { verse ->
                    val words = rememberHeartVerse(verse)
                    val also = if (prayer.id == "holy") rememberHeartVerse(CounterPrayers.holyAlso) else ""
                    if (words.isNotEmpty()) {
                        Text(
                            words, Modifier.padding(top = 18.dp), color = Color.White.copy(alpha = .62f), textAlign = TextAlign.Center,
                            fontFamily = BookSerif, fontStyle = FontStyle.Italic, fontSize = 14.sp, lineHeight = 20.sp, maxLines = 4,
                        )
                    }
                    Text(
                        if (also.isNotEmpty()) "${verse.reference}  ·  ${CounterPrayers.holyAlso.reference}" else verse.reference,
                        Modifier.padding(top = 6.dp),
                        fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 1.2.sp, color = CounterGold,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // target
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CounterPrayers.targets.forEach { t ->
                    val on = t == target
                    Box(
                        Modifier.size(width = 46.dp, height = 34.dp).clip(RoundedCornerShape(99.dp))
                            .background(if (on) CounterGold else Color.White.copy(alpha = .08f))
                            .clickable { update(state.copy(target = t)); haptics.perform(Haptic.Click) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (t == 0) "∞" else "$t",
                            fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                            color = if (on) CounterBottom else Color.White.copy(alpha = .8f),
                        )
                    }
                }
            }

            // controls
            Row(
                Modifier.padding(top = 18.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CounterControl(Icons.AutoMirrored.Outlined.Undo, "Undo", enabled = count > 0, onClick = ::undo)
                if (prayer.breath) {
                    CounterControl(Icons.Outlined.SelfImprovement, if (state.pace) "Pace on" else "Pace", on = state.pace) {
                        update(state.copy(pace = !state.pace))
                    }
                }
                CounterControl(Icons.Outlined.Refresh, "Reset", enabled = count > 0) {
                    count = 0; finished = false; haptics.perform(Haptic.Click)
                }
            }
        }

    }

    if (choosing) {
        ModalBottomSheet(
            onDismissRequest = { choosing = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CounterSheet,
        ) {
            CounterChooser(
                state = state,
                onPick = { id -> update(state.copy(prayerId = id)); count = 0; finished = false; choosing = false },
                onCustom = { text -> update(state.copy(prayerId = "custom", custom = text.trim())); count = 0; finished = false; choosing = false },
            )
        }
    }
    if (history) {
        ModalBottomSheet(
            onDismissRequest = { history = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CounterSheet,
        ) { CounterHistory(state) }
    }
}

@Composable
private fun CounterRing(progress: Float, hasTarget: Boolean, breath: Float, pace: Boolean, finished: Boolean) {
    val glow by animateFloatAsState(if (finished) 1f else 0f, tween(900, easing = LinearEasing), label = "glow")
    Canvas(Modifier.fillMaxSize()) {
        val stroke = 7.dp.toPx()
        val r = size.minDimension / 2f - stroke
        val c = Offset(size.width / 2f, size.height / 2f)
        // breathing light inside the ring
        if (pace || glow > 0f) {
            val lift = if (pace) .55f + .45f * breath else 1f
            drawCircle(
                Brush.radialGradient(
                    listOf(CounterGold.copy(alpha = .20f * maxOf(lift, glow)), Color.Transparent),
                    center = c, radius = r * (if (pace) lift else 1f),
                ),
                radius = r * (if (pace) lift else 1f), center = c,
            )
        }
        drawCircle(Color.White.copy(alpha = .10f), radius = r, center = c, style = Stroke(stroke))
        if (hasTarget && progress > 0f) {
            val sweep = 360f * progress
            drawArc(
                color = CounterGold,
                startAngle = -90f, sweepAngle = sweep, useCenter = false,
                topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            val a = ((-90f + sweep) * kotlin.math.PI / 180f).toFloat()
            drawCircle(Color.White, radius = stroke * .55f, center = Offset(c.x + r * cos(a), c.y + r * sin(a)))
        }
    }
}

@Composable
private fun CounterControl(icon: ImageVector, label: String, enabled: Boolean = true, on: Boolean = false, onClick: () -> Unit) {
    val alpha = if (enabled) 1f else .35f
    Column(
        Modifier.clip(RoundedCornerShape(16.dp)).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(46.dp).clip(CircleShape).background(if (on) CounterGold else Color.White.copy(alpha = .10f * alpha)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = if (on) CounterBottom else Color.White.copy(alpha = alpha), modifier = Modifier.size(20.dp)) }
        Text(label, Modifier.padding(top = 6.dp), fontFamily = UtilitySans, fontSize = 12.sp, color = Color.White.copy(alpha = .7f * alpha))
    }
}

@Composable
private fun CounterChooser(state: CounterState, onPick: (String) -> Unit, onCustom: (String) -> Unit) {
    var own by remember { mutableStateOf(state.custom) }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 36.dp),
    ) {
        CounterGroupLabel("PRAYERS")
        CounterPrayers.main.forEach { p -> CounterChoiceRow(p, p.id == state.prayerId) { onPick(p.id) } }
        CounterGroupLabel("BREATH PRAYERS")
        CounterPrayers.breath.forEach { p -> CounterChoiceRow(p, p.id == state.prayerId) { onPick(p.id) } }
        CounterGroupLabel("MY OWN PRAYER")
        OutlinedTextField(
            value = own, onValueChange = { if (it.length <= 140) own = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Lord, ...", color = Color.White.copy(alpha = .4f)) },
            textStyle = androidx.compose.ui.text.TextStyle(fontFamily = BookSerif, fontSize = 17.sp, color = Color.White),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CounterGold, unfocusedBorderColor = Color.White.copy(alpha = .2f),
                cursorColor = CounterGold,
            ),
        )
        val ready = own.isNotBlank()
        Box(
            Modifier.padding(top = 12.dp).fillMaxWidth().height(48.dp).clip(RoundedCornerShape(99.dp))
                .background(if (ready) CounterGold else Color.White.copy(alpha = .08f))
                .clickable(enabled = ready) { onCustom(own) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Use my prayer", fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                color = if (ready) CounterBottom else Color.White.copy(alpha = .4f),
            )
        }
    }
}

@Composable
private fun CounterGroupLabel(text: String) {
    Text(
        text, Modifier.padding(top = 22.dp, bottom = 8.dp),
        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = CounterGold,
    )
}

@Composable
private fun CounterChoiceRow(p: CounterPrayer, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color.White.copy(alpha = .08f) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                if (p.second.isNotEmpty()) "${p.line} ${p.second}" else p.line,
                fontFamily = BookSerif, fontSize = 16.sp, lineHeight = 22.sp, color = Color.White,
            )
            p.verse?.let {
                Text(com.prayerkey.manna.data.readableRef(it.reference), Modifier.padding(top = 2.dp), fontFamily = UtilitySans, fontSize = 12.sp, color = Color.White.copy(alpha = .55f))
            }
        }
        if (selected) Icon(Icons.Outlined.Check, null, tint = CounterGold, modifier = Modifier.padding(start = 8.dp).size(18.dp))
    }
}

@Composable
private fun CounterHistory(state: CounterState) {
    val days = CounterStore.lastDays(state, 14)
    val max = (days.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    val total = days.sumOf { it.second }
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 40.dp)) {
        Text(
            "${days.last().second}", fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 44.sp, color = Color.White,
        )
        Text("prayers today", fontFamily = UtilitySans, fontSize = 14.sp, color = Color.White.copy(alpha = .65f))
        Row(
            Modifier.padding(top = 28.dp).fillMaxWidth().height(140.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEachIndexed { i, (date, n) ->
                val isToday = i == days.lastIndex
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                    if (n > 0) {
                        Text("$n", fontFamily = UtilitySans, fontSize = 9.sp, color = Color.White.copy(alpha = .6f), maxLines = 1)
                    }
                    Box(
                        Modifier.padding(top = 3.dp).width(14.dp)
                            .height((4 + 96f * n / max).dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                when {
                                    n == 0 -> Color.White.copy(alpha = .08f)
                                    isToday -> CounterGold
                                    else -> CounterGold.copy(alpha = .55f)
                                },
                            ),
                    )
                    Text(
                        date.dayOfWeek.name.take(1), Modifier.padding(top = 6.dp),
                        fontFamily = UtilitySans, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 11.sp, color = if (isToday) Color.White else Color.White.copy(alpha = .5f),
                    )
                }
            }
        }
        Text(
            "$total in the last 14 days", Modifier.padding(top = 18.dp),
            fontFamily = UtilitySans, fontSize = 13.sp, color = Color.White.copy(alpha = .65f),
        )
    }
}
