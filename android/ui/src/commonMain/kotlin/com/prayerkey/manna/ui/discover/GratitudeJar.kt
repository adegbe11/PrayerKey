package com.prayerkey.manna.ui.discover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.discover.GratitudeDay
import com.prayerkey.manna.data.discover.GratitudeStore
import com.prayerkey.manna.platform.today
import com.prayerkey.manna.ui.platform.Haptic
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberHaptics
import com.prayerkey.manna.ui.theme.BookSerif
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import kotlin.random.Random
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

private val JarPage = Color(0xFFF7F2EA)
private val JarGlass = Color(0xFFBFD3DE)
private val JarLid = Color(0xFFC9A15A)
private val JarNotes = listOf(
    Color(0xFFF3C9A8), Color(0xFFF6E3A1), Color(0xFFC8DDB8), Color(0xFFBFD7EE),
    Color(0xFFDCCBEF), Color(0xFFF2C4CC), Color(0xFFF8D9B0),
)

@Composable
internal fun GratitudeRoom(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = platformContext()
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()

    var days by remember { mutableStateOf(GratitudeStore.load(context)) }
    var draft by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf<Pair<String, String>?>(null) }
    val drop = remember { Animatable(1f) }
    val tilt = remember { Animatable(0f) }

    val todayKey = GratitudeStore.todayKey()
    val todayItems = days.firstOrNull { it.date == todayKey }?.items.orEmpty()
    val past = days.filter { it.date != todayKey }
    val total = days.sumOf { it.items.size }
    val streak = GratitudeStore.streak(days)
    val verse = rememberHeartVerse(GratitudeStore.verse)

    fun add() {
        if (draft.isBlank() || todayItems.size >= GratitudeStore.PerDay) return
        days = GratitudeStore.add(context, days, draft)
        draft = ""
        haptics.perform(Haptic.Confirm)
        scope.launch {
            drop.snapTo(0f)
            drop.animateTo(1f, spring(dampingRatio = .5f, stiffness = 90f))
            haptics.perform(Haptic.Tick)
        }
    }

    fun shake() {
        val all = days.flatMap { d -> d.items.map { d.date to it } }
        if (all.isEmpty()) return
        scope.launch {
            picked = null
            listOf(-7f, 7f, -6f, 6f, -4f, 4f, -2f, 0f).forEach {
                haptics.perform(Haptic.Tick)
                tilt.animateTo(it, tween(85))
            }
            picked = all[Random.nextInt(all.size)]
        }
    }

    Box(Modifier.fillMaxSize().background(JarPage)) {
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().imePadding(),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, bottom = 60.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeartCloseButton(onClose, tint = Pk.Charcoal, fill = Pk.Charcoal.copy(alpha = .06f))
                    Spacer(Modifier.weight(1f))
                    if (streak > 0) {
                        Row(
                            Modifier.clip(RoundedCornerShape(99.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.LocalFireDepartment, null, tint = Pk.Gold, modifier = Modifier.size(16.dp))
                            Text(
                                if (streak == 1) "1 day" else "$streak days", Modifier.padding(start = 5.dp),
                                fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Pk.Charcoal,
                            )
                        }
                    }
                }
                Text(
                    "Gratitude jar", Modifier.padding(top = 18.dp),
                    fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, color = Pk.Charcoal,
                )
                if (verse.isNotEmpty()) {
                    Text(
                        verse, Modifier.padding(top = 6.dp),
                        fontFamily = BookSerif, fontStyle = FontStyle.Italic, fontSize = 15.sp, lineHeight = 22.sp, color = Pk.Muted,
                    )
                    Text(
                        GratitudeStore.verse.reference.uppercase(), Modifier.padding(top = 4.dp),
                        fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 1.3.sp, color = Pk.GoldDeep,
                    )
                }
            }

            // the jar
            item {
                Box(Modifier.fillMaxWidth().padding(top = 18.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(width = 210.dp, height = 250.dp)
                            .graphicsLayer {
                                rotationZ = tilt.value
                                transformOrigin = TransformOrigin(.5f, 1f)
                            }
                            .clip(RoundedCornerShape(30.dp))
                            .clickable(enabled = total > 0, onClick = ::shake),
                    ) { JarDrawing(total, drop.value) }
                }
                Text(
                    when (total) {
                        0 -> " "
                        1 -> "1 thank-you"
                        else -> "$total thank-yous"
                    },
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    fontFamily = UtilitySans, fontSize = 13.sp, color = Pk.Muted, textAlign = TextAlign.Center,
                )
                if (total > 0) {
                    Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Shake the jar",
                            Modifier.clip(RoundedCornerShape(99.dp)).background(Color.White).clickable(onClick = ::shake)
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Pk.VioletDeep,
                        )
                    }
                }
                AnimatedVisibility(picked != null, enter = fadeIn(tween(400)) + scaleIn(tween(400), initialScale = .92f), exit = fadeOut(tween(200))) {
                    picked?.let { (date, text) -> JarPicked(date, text) { picked = null } }
                }
            }

            // today
            item {
                Text(
                    "TODAY", Modifier.padding(top = 30.dp, bottom = 10.dp),
                    fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = Pk.Muted,
                )
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(Pk.CardRadius)).background(Color.White).padding(18.dp),
                ) {
                    todayItems.forEachIndexed { i, item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier.padding(top = 3.dp).size(10.dp).clip(CircleShape).background(JarNotes[i % JarNotes.size]),
                            )
                            Text(
                                item, Modifier.weight(1f).padding(start = 12.dp),
                                fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 24.sp, color = Pk.Charcoal,
                            )
                            Icon(
                                Icons.Outlined.Close, "Remove", tint = Pk.Muted.copy(alpha = .6f),
                                modifier = Modifier.padding(start = 8.dp).size(18.dp).clickable {
                                    days = GratitudeStore.remove(context, days, todayKey, i)
                                },
                            )
                        }
                    }
                    if (todayItems.size < GratitudeStore.PerDay) {
                        Row(
                            Modifier.fillMaxWidth().padding(top = if (todayItems.isEmpty()) 0.dp else 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = draft, onValueChange = { if (it.length <= 160) draft = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Thank you, God, for ...", fontFamily = BookSerif, color = Pk.Muted.copy(alpha = .7f)) },
                                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = BookSerif, fontSize = 17.sp, color = Pk.Charcoal),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = false, maxLines = 3,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { add() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Pk.Gold, unfocusedBorderColor = Pk.Hair, cursorColor = Pk.Gold,
                                ),
                            )
                            val ready = draft.isNotBlank()
                            Box(
                                Modifier.padding(start = 10.dp).size(48.dp).clip(CircleShape)
                                    .background(if (ready) Pk.VioletDeep else Pk.Charcoal.copy(alpha = .08f))
                                    .clickable(enabled = ready, onClick = ::add),
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Outlined.Add, "Add", tint = if (ready) Color.White else Pk.Muted, modifier = Modifier.size(22.dp)) }
                        }
                    }
                    if (todayItems.size >= GratitudeStore.PerDay) {
                        Text(
                            "Three today. Thank you, Lord.", Modifier.padding(top = 8.dp),
                            fontFamily = BookSerif, fontStyle = FontStyle.Italic, fontSize = 15.sp, color = Pk.GoldDeep,
                        )
                    }
                }
            }

            // past days
            if (past.isNotEmpty()) {
                item {
                    Text(
                        "BEFORE", Modifier.padding(top = 30.dp, bottom = 4.dp),
                        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = Pk.Muted,
                    )
                }
                items(past, key = { it.date }) { day -> JarPastDay(day) }
            }
        }
    }
}

@Composable
private fun JarDrawing(count: Int, drop: Float) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val neckW = w * .58f
        val bodyTop = h * .2f
        val left = w * .08f
        val right = w * .92f
        val bottom = h * .97f
        val r = w * .16f

        // glass body: shoulders curve in to the neck
        val body = Path().apply {
            moveTo((w - neckW) / 2f, h * .1f)
            lineTo((w - neckW) / 2f, bodyTop - h * .02f)
            quadraticTo(left, bodyTop, left, bodyTop + r)
            lineTo(left, bottom - r)
            quadraticTo(left, bottom, left + r, bottom)
            lineTo(right - r, bottom)
            quadraticTo(right, bottom, right, bottom - r)
            lineTo(right, bodyTop + r)
            quadraticTo(right, bodyTop, (w + neckW) / 2f, bodyTop - h * .02f)
            lineTo((w + neckW) / 2f, h * .1f)
            close()
        }
        drawPath(body, Brush.verticalGradient(listOf(Color.White.copy(alpha = .75f), JarGlass.copy(alpha = .35f))))

        // the notes, settled from the bottom up
        val shown = count.coerceAtMost(60)
        val perRow = 5
        val innerL = left + w * .05f
        val innerW = (right - left) - w * .1f
        val cell = innerW / perRow
        val rowH = cell * .52f
        val noteW = cell * .86f
        val noteH = cell * .48f
        for (i in 0 until shown) {
            val rnd = Random(i * 7919 + 13)
            val row = i / perRow
            val col = if (row % 2 == 0) i % perRow else perRow - 1 - i % perRow
            val cx = innerL + cell * (col + .5f) + (rnd.nextFloat() - .5f) * cell * .25f
            val restY = bottom - h * .04f - rowH * (row + .5f)
            val isNew = i == count - 1 && drop < 1f
            val cy = if (isNew) h * .08f + (restY - h * .08f) * drop else restY
            val angle = (rnd.nextFloat() - .5f) * 50f
            val color = JarNotes[i % JarNotes.size]
            rotate(angle, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color, topLeft = Offset(cx - noteW / 2f, cy - noteH / 2f), size = Size(noteW, noteH),
                    cornerRadius = CornerRadius(noteH * .35f),
                )
                drawLine(Color.Black.copy(alpha = .06f), Offset(cx - noteW * .3f, cy), Offset(cx + noteW * .3f, cy), strokeWidth = 1.2f)
            }
        }

        // glass edge and shine
        drawPath(body, JarGlass.copy(alpha = .9f), style = Stroke(width = 2.2.dp.toPx()))
        drawRoundRect(
            Color.White.copy(alpha = .55f),
            topLeft = Offset(left + w * .05f, bodyTop + r * .6f), size = Size(w * .035f, (bottom - bodyTop) * .55f),
            cornerRadius = CornerRadius(w * .02f),
        )

        // lid
        val lidH = h * .075f
        drawRoundRect(
            Brush.verticalGradient(listOf(JarLid.copy(alpha = .85f), JarLid)),
            topLeft = Offset((w - neckW) / 2f - w * .03f, h * .03f), size = Size(neckW + w * .06f, lidH),
            cornerRadius = CornerRadius(lidH * .3f),
        )
        for (k in 1..3) {
            val y = h * .03f + lidH * k / 4f
            drawLine(Color.Black.copy(alpha = .08f), Offset((w - neckW) / 2f, y), Offset((w + neckW) / 2f, y), strokeWidth = 1f)
        }
    }
}

@Composable
private fun JarPicked(date: String, text: String, onClose: () -> Unit) {
    Column(
        Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(Pk.CardRadius)).background(Color.White)
            .clickable(onClick = onClose).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            jarDateLabel(date).uppercase(), fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 10.sp,
            letterSpacing = 1.5.sp, color = Pk.GoldDeep,
        )
        Text(
            text, Modifier.padding(top = 10.dp), fontFamily = BookSerif, fontStyle = FontStyle.Italic,
            fontSize = 21.sp, lineHeight = 30.sp, color = Pk.Charcoal, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun JarPastDay(day: GratitudeDay) {
    Column(Modifier.fillMaxWidth().padding(top = 14.dp)) {
        Text(
            jarDateLabel(day.date), fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Pk.Charcoal,
        )
        day.items.forEachIndexed { i, item ->
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.padding(top = 7.dp).size(7.dp).clip(CircleShape).background(JarNotes[i % JarNotes.size]))
                Text(
                    item, Modifier.padding(start = 10.dp),
                    fontFamily = BookSerif, fontSize = 16.sp, lineHeight = 22.sp, color = Pk.Charcoal.copy(alpha = .85f),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.padding(top = 10.dp).fillMaxWidth().height(1.dp).background(Pk.Hair))
    }
}

private fun jarDateLabel(key: String): String {
    val d = runCatching { LocalDate.parse(key) }.getOrNull() ?: return key
    val now = today()
    if (d == now) return "Today"
    if (d == now.minus(DatePeriod(days = 1))) return "Yesterday"
    val dayName = d.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
    val month = d.month.name.lowercase().replaceFirstChar { it.uppercase() }
    return if (d.year == now.year) "$dayName, ${d.dayOfMonth} $month" else "$dayName, ${d.dayOfMonth} $month ${d.year}"
}
