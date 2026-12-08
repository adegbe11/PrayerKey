package com.prayerkey.manna.ui.journal

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.prayerkey.manna.data.JournalEntry
import com.prayerkey.manna.ui.platform.ClipPlayer
import com.prayerkey.manna.ui.platform.Journals
import com.prayerkey.manna.ui.platform.Permission
import com.prayerkey.manna.ui.platform.Spot
import com.prayerkey.manna.ui.platform.fullScreenDialog
import com.prayerkey.manna.ui.platform.loadThumbnail
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberPermissionRequest
import com.prayerkey.manna.ui.share.encodePng
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sinh
import kotlin.math.tan

private val Violet = Color(0xFF6200ED)
private val DeepViolet = Color(0xFF2A0866)
private val Gold = Color(0xFFE2B04A)
private val InkDark = Color(0xFF1D1D1F)

private fun clock(ms: Int): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
}

/* ------------------------------------------------------------------ */
/*  Voice notes                                                        */
/* ------------------------------------------------------------------ */

/**
 * Recording a voice note: the screen goes to night, a ring breathes with
 * your voice and the words you cannot type are kept as they were said.
 */
@Composable
fun VoiceRecorderSheet(onKeep: (String) -> Unit, onClose: () -> Unit) {
    val context = platformContext()
    val recorder = remember { Journals.tools.recorder(context) }
    var running by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    val levels = remember { mutableStateListOf<Float>() }
    var level by remember { mutableFloatStateOf(0f) }

    val mic = rememberPermissionRequest(Permission.Microphone) { ok ->
        if (ok && recorder?.start() == true) running = true else failed = true
    }
    LaunchedEffect(Unit) { mic.request() }
    LaunchedEffect(running) {
        val started = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
        while (running && isActive) {
            delay(60)
            val l = (recorder?.level() ?: 0f).coerceIn(0f, 1f)
            // a little lift so a quiet voice still moves the line
            level = level * .55f + kotlin.math.sqrt(l) * .45f
            levels.add(level); if (levels.size > 64) levels.removeAt(0)
            elapsed = (kotlinx.datetime.Clock.System.now().toEpochMilliseconds() - started).toInt()
        }
    }
    DisposableEffect(Unit) { onDispose { if (running) recorder?.cancel() } }

    val breathe = rememberInfiniteTransition(label = "rec")
    val pulse by breathe.animateFloat(1f, 1.18f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")

    Dialog(onDismissRequest = { recorder?.cancel(); onClose() }, properties = fullScreenDialog()) {
        Box(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1A0540), DeepViolet, Color(0xFF4A0BB8)))),
        ) {
            Column(
                Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = .12f))
                            .clickable { running = false; recorder?.cancel(); onClose() },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Outlined.Close, "Discard recording", tint = Color.White) }
                    Spacer(Modifier.weight(1f))
                    Row(
                        Modifier.clip(RoundedCornerShape(99.dp)).background(Color.White.copy(alpha = .12f)).padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(8.dp).scale(if (running) pulse else 1f).clip(CircleShape).background(if (running) Color(0xFFFF4D6A) else Color.White.copy(alpha = .4f)))
                        Text(if (running) "  Recording" else "  Ready", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.weight(.6f))
                Text(clock(elapsed), color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Light, letterSpacing = 2.sp)
                Text(
                    if (failed) "The microphone isn't available. Check PrayerKey's microphone permission."
                    else "Speak freely. This stays on your phone.",
                    color = Color.White.copy(alpha = .7f), fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp, start = 20.dp, end = 20.dp),
                )

                // the voice as a line of light
                Canvas(Modifier.fillMaxWidth().height(120.dp).padding(top = 34.dp)) {
                    val bars = 64
                    val gap = size.width / bars
                    val w = gap * .55f
                    for (i in 0 until bars) {
                        val v = levels.getOrNull(levels.size - bars + i) ?: 0f
                        val h = max(6f, v * size.height)
                        val alpha = .25f + .75f * (i / bars.toFloat())
                        drawRoundRect(
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = alpha), Gold.copy(alpha = alpha))),
                            topLeft = Offset(i * gap + (gap - w) / 2, (size.height - h) / 2),
                            size = Size(w, h), cornerRadius = CornerRadius(w / 2),
                        )
                    }
                }
                Spacer(Modifier.weight(1f))

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(150.dp)) {
                    // rings that swell with the voice
                    Box(Modifier.size(150.dp).scale(.72f + level * .45f).clip(CircleShape).background(Color.White.copy(alpha = .08f)))
                    Box(Modifier.size(150.dp).scale(if (running) pulse * .68f else .68f).clip(CircleShape).background(Color.White.copy(alpha = .10f)))
                    Box(
                        Modifier.size(86.dp).shadow(14.dp, CircleShape, spotColor = Color(0xFFFF4D6A))
                            .clip(CircleShape).background(Color.White)
                            .clickable(enabled = running) {
                                running = false
                                recorder?.stop()?.let(onKeep) ?: onClose()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (running) Box(Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFF2D55)))
                        else Icon(Icons.Outlined.Mic, null, tint = Violet, modifier = Modifier.size(34.dp))
                    }
                }
                Text(
                    if (running) "Tap to keep it on this page" else " ",
                    color = Color.White.copy(alpha = .75f), fontSize = 13.sp, modifier = Modifier.padding(top = 14.dp, bottom = 12.dp),
                )
            }
        }
    }
}

/** A voice note on a page: play, a waveform that fills as it plays, the time. */
@Composable
fun VoiceNoteCard(address: String, modifier: Modifier = Modifier, onRemove: (() -> Unit)? = null) {
    val context = platformContext()
    var player by remember(address) { mutableStateOf<ClipPlayer?>(null) }
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(0) }
    LaunchedEffect(address) {
        player = Journals.tools.player(context, address)?.also { p ->
            duration = p.duration
            p.onDone { playing = false; position = 0; p.seek(0) }
        }
    }
    DisposableEffect(address) { onDispose { player?.release() } }
    LaunchedEffect(playing) {
        while (playing && isActive) { position = player?.position ?: 0; delay(50) }
    }
    // the shape of this note's wave, steady for the same note
    val wave = remember(address) {
        val seed = address.hashCode()
        List(42) { i -> .25f + .75f * (((seed shr (i % 24)) xor (i * 7919)) and 0xFF) / 255f * (0.55f + 0.45f * kotlin.math.sin(i / 3.2f).let { it * it }) }
    }
    val progress = if (duration > 0) position / duration.toFloat() else 0f

    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFF1EAFE), Color(0xFFFBF6EA))))
            .border(1.dp, Violet.copy(alpha = .12f), RoundedCornerShape(20.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).shadow(4.dp, CircleShape, spotColor = Violet).clip(CircleShape).background(Violet)
                .clickable(enabled = player != null) {
                    val p = player ?: return@clickable
                    if (playing) { p.pause(); playing = false } else { p.play(); playing = true }
                },
            contentAlignment = Alignment.Center,
        ) { Icon(if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, if (playing) "Pause" else "Play voice note", tint = Color.White) }
        Canvas(
            Modifier.weight(1f).height(36.dp).padding(horizontal = 12.dp)
                .pointerInput(duration) {
                    detectTapGestures { o ->
                        val p = player ?: return@detectTapGestures
                        val ms = (o.x / size.width * duration).toInt(); p.seek(ms); position = ms
                    }
                },
        ) {
            val gap = size.width / wave.size
            val w = gap * .55f
            wave.forEachIndexed { i, v ->
                val h = max(4f, v * size.height)
                val done = (i + .5f) / wave.size <= progress
                drawRoundRect(
                    if (done) Violet else Violet.copy(alpha = .22f),
                    topLeft = Offset(i * gap + (gap - w) / 2, (size.height - h) / 2),
                    size = Size(w, h), cornerRadius = CornerRadius(w / 2),
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(clock(if (playing || position > 0) position else duration), color = InkDark, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("Voice note", color = Color(0xFF6E6E73), fontSize = 10.5.sp)
        }
        onRemove?.let {
            Box(
                Modifier.padding(start = 8.dp).size(28.dp).clip(CircleShape).background(Color.Black.copy(alpha = .06f)).clickable(onClick = it),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.Close, "Remove voice note", tint = Color(0xFF6E6E73), modifier = Modifier.size(15.dp)) }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Drawing                                                            */
/* ------------------------------------------------------------------ */

private class InkStroke(val points: List<Offset>, val color: Color, val width: Float)

private val INKS = listOf(
    Color(0xFF1D1D1F), Violet, Color(0xFFB8860B), Color(0xFFD7263D), Color(0xFF1B6FD1), Color(0xFF1E9E6A), Color(0xFFFF8A3D), Color(0xFFFFFFFF),
)
private val PAPERS = listOf(Color(0xFFFFFCF5), Color(0xFFFFFFFF), Color(0xFFF1EAFE), Color(0xFF1A1033))

private fun DrawScope.ink(stroke: InkStroke) {
    val pts = stroke.points
    if (pts.size == 1) { drawCircle(stroke.color, stroke.width / 2, pts[0]); return }
    // midpoints joined by curves, so a hand-drawn line reads smooth
    val path = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        for (i in 1 until pts.size) {
            val a = pts[i - 1]; val b = pts[i]
            quadraticTo(a.x, a.y, (a.x + b.x) / 2, (a.y + b.y) / 2)
        }
        lineTo(pts.last().x, pts.last().y)
    }
    drawPath(path, stroke.color, style = Stroke(stroke.width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** A page to draw or handwrite on. Done keeps it with the entry as a picture. */
@Composable
fun SketchPad(onKeep: (String) -> Unit, onClose: () -> Unit) {
    val context = platformContext()
    val density = LocalDensity.current
    val strokes = remember { mutableStateListOf<InkStroke>() }
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var color by remember { mutableStateOf(INKS[0]) }
    var width by remember { mutableFloatStateOf(8f) }
    var paper by remember { mutableStateOf(PAPERS[0]) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    fun keep() {
        if (strokes.isEmpty() || canvasSize == IntSize.Zero) { onClose(); return }
        val bitmap = ImageBitmap(canvasSize.width, canvasSize.height)
        CanvasDrawScope().draw(Density(density.density), LayoutDirection.Ltr, androidx.compose.ui.graphics.Canvas(bitmap), Size(canvasSize.width.toFloat(), canvasSize.height.toFloat())) {
            drawRect(paper)
            strokes.forEach { ink(it) }
        }
        Journals.tools.keepImage(context, bitmap.encodePng())?.let(onKeep) ?: onClose()
    }

    Dialog(onDismissRequest = onClose, properties = fullScreenDialog()) {
        Column(Modifier.fillMaxSize().background(Color(0xFFF4F1EA)).statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Cancel", color = Color(0xFF6E6E73), fontSize = 16.sp, modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClose).padding(10.dp))
                Text("Draw", Modifier.weight(1f), color = InkDark, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                Text("Done", color = Violet, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { keep() }.padding(10.dp))
            }
            Box(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp)
                    .shadow(10.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = .2f))
                    .clip(RoundedCornerShape(22.dp)).background(paper)
                    .onSizeChanged { canvasSize = it },
            ) {
                Canvas(
                    Modifier.fillMaxSize().pointerInput(color, width) {
                        detectDragGestures(
                            onDragStart = { current = listOf(it) },
                            onDrag = { change, _ -> change.consume(); current = current + change.position },
                            onDragEnd = { if (current.isNotEmpty()) strokes.add(InkStroke(current, color, width)); current = emptyList() },
                            onDragCancel = { current = emptyList() },
                        )
                    }.pointerInput(color, width) {
                        detectTapGestures { strokes.add(InkStroke(listOf(it), color, width)) }
                    },
                ) {
                    // faint ruled lines, like a page in a notebook
                    if (paper != PAPERS[3]) {
                        var y = 64f
                        while (y < size.height) { drawLine(Violet.copy(alpha = .06f), Offset(0f, y), Offset(size.width, y), 2f); y += 64f }
                    }
                    strokes.forEach { ink(it) }
                    if (current.isNotEmpty()) ink(InkStroke(current, color, width))
                }
                if (strokes.isEmpty() && current.isEmpty()) Text(
                    "Draw, write by hand, or sketch a prayer",
                    Modifier.align(Alignment.Center), color = (if (paper == PAPERS[3]) Color.White else InkDark).copy(alpha = .3f), fontSize = 15.sp,
                )
            }
            // tools
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    INKS.forEach { c ->
                        val on = c == color
                        Box(
                            Modifier.size(if (on) 36.dp else 30.dp).shadow(if (on) 6.dp else 1.dp, CircleShape)
                                .clip(CircleShape).background(c)
                                .border(if (on) 3.dp else 1.dp, if (on) Color.White else Color.Black.copy(alpha = .1f), CircleShape)
                                .clickable { color = c },
                        )
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(4f, 8f, 16f).forEach { w ->
                        val on = w == width
                        Box(
                            Modifier.padding(end = 8.dp).size(40.dp).clip(RoundedCornerShape(12.dp))
                                .background(if (on) Violet.copy(alpha = .14f) else Color.White).clickable { width = w },
                            contentAlignment = Alignment.Center,
                        ) { Box(Modifier.size((w * 1.1f).dp.coerceAtMost(20.dp)).clip(CircleShape).background(if (on) Violet else InkDark)) }
                    }
                    Spacer(Modifier.width(6.dp))
                    PAPERS.forEach { p ->
                        Box(
                            Modifier.padding(end = 6.dp).size(26.dp).clip(RoundedCornerShape(7.dp)).background(p)
                                .border(if (p == paper) 2.dp else 1.dp, if (p == paper) Violet else Color.Black.copy(alpha = .12f), RoundedCornerShape(7.dp))
                                .clickable { paper = p },
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(40.dp).clip(CircleShape).clickable(enabled = strokes.isNotEmpty()) { strokes.removeAt(strokes.lastIndex) }, contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Outlined.Undo, "Undo", tint = if (strokes.isEmpty()) Color(0xFFBDBDC2) else InkDark)
                    }
                    Box(Modifier.size(40.dp).clip(CircleShape).clickable(enabled = strokes.isNotEmpty()) { strokes.clear() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.DeleteOutline, "Clear page", tint = if (strokes.isEmpty()) Color(0xFFBDBDC2) else InkDark)
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  The map                                                            */
/* ------------------------------------------------------------------ */

private const val TILE = 256.0

private fun worldX(lng: Double) = (lng + 180.0) / 360.0 * TILE
private fun worldY(lat: Double): Double {
    val r = lat.coerceIn(-85.0, 85.0) * PI / 180.0
    return (1.0 - ln(tan(r) + 1.0 / cos(r)) / PI) / 2.0 * TILE
}
@Suppress("unused") private fun latOf(y: Double) = atan(sinh(PI * (1 - 2 * y / TILE))) * 180.0 / PI

private class Pin(val place: String, val spot: Spot, val entries: List<JournalEntry>)

/**
 * Day One's map: every page that knows where it was written, as a pin. Pinch
 * and drag like any map; tap a pin for the pages written there.
 */
@Composable
fun JournalMap(entries: List<JournalEntry>, onOpen: (JournalEntry) -> Unit) {
    val context = platformContext()
    val placed = remember(entries) { entries.filter { it.location.isNotBlank() }.groupBy { it.location.trim() } }
    val spots = remember { mutableStateMapOf<String, Spot>() }
    var looked by remember { mutableStateOf(false) }
    LaunchedEffect(placed.keys) {
        placed.keys.forEach { name -> if (name !in spots) Journals.tools.locate(context, name)?.let { spots[name] = it } }
        looked = true
    }
    val pins = placed.mapNotNull { (name, list) -> spots[name]?.let { Pin(name, it, list.sortedByDescending { e -> e.createdAt }) } }
    var chosen by remember { mutableStateOf<String?>(null) }

    // the view: a point in the zoom-0 world, and a zoom
    var cx by remember { mutableStateOf(worldX(10.0)) }
    var cy by remember { mutableStateOf(worldY(15.0)) }
    var zoom by remember { mutableFloatStateOf(1.4f) }
    var fitted by remember { mutableStateOf(false) }
    var box by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current.density

    LaunchedEffect(pins.size, box) {
        if (pins.isEmpty() || box == IntSize.Zero || fitted) return@LaunchedEffect
        val xs = pins.map { worldX(it.spot.lng) }; val ys = pins.map { worldY(it.spot.lat) }
        cx = (xs.min() + xs.max()) / 2; cy = (ys.min() + ys.max()) / 2
        val spanX = max(xs.max() - xs.min(), 1e-4); val spanY = max(ys.max() - ys.min(), 1e-4)
        val fit = min(box.width * .62 / (spanX * density), box.height * .62 / (spanY * density))
        zoom = (ln(fit) / ln(2.0)).toFloat().coerceIn(2f, 12f)
        fitted = true
    }

    val tiles = remember { mutableStateMapOf<String, ImageBitmap>() }
    val scale = 2.0.pow(zoom.toDouble()) * density   // screen px per world unit
    val z = floor(zoom.toDouble() + .35).toInt().coerceIn(1, 18)
    val n = 1 shl z
    val span = TILE / n
    val visible = remember(cx, cy, zoom, box) {
        if (box == IntSize.Zero) emptyList() else {
            val halfW = box.width / 2 / scale; val halfH = box.height / 2 / scale
            val x0 = floor((cx - halfW) / span).toInt(); val x1 = floor((cx + halfW) / span).toInt()
            val y0 = floor((cy - halfH) / span).toInt().coerceAtLeast(0); val y1 = floor((cy + halfH) / span).toInt().coerceAtMost(n - 1)
            buildList { for (ty in y0..y1) for (tx in x0..x1) add(Triple(z, tx, ty)) }
        }
    }
    LaunchedEffect(visible) {
        visible.forEach { (tz, tx, ty) ->
            val wx = tx.mod(1 shl tz)
            val key = "$tz/$wx/$ty"
            if (key !in tiles) Journals.tools.tile(context, tz, wx, ty)?.let { tiles[key] = it }
        }
    }

    Column {
        Box(
            Modifier.fillMaxWidth().height(430.dp).padding(top = 14.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Violet.copy(alpha = .25f))
                .clip(RoundedCornerShape(24.dp)).background(Color(0xFFE9E4DA))
                .onSizeChanged { box = it }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, gestureZoom, _ ->
                        val s0 = 2.0.pow(zoom.toDouble()) * density
                        val ax = cx + (centroid.x - size.width / 2) / s0
                        val ay = cy + (centroid.y - size.height / 2) / s0
                        val nz = (zoom + ln(gestureZoom.toDouble()).toFloat() / ln(2f)).coerceIn(1f, 17f)
                        val s1 = 2.0.pow(nz.toDouble()) * density
                        zoom = nz
                        cx = ax - (centroid.x - size.width / 2) / s1 - pan.x / s1
                        cy = (ay - (centroid.y - size.height / 2) / s1 - pan.y / s1).coerceIn(0.0, TILE)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { zoom = (zoom + 1f).coerceAtMost(17f) }, onTap = { chosen = null })
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                visible.forEach { (tz, tx, ty) ->
                    val image = tiles["$tz/${tx.mod(1 shl tz)}/$ty"] ?: return@forEach
                    val left = ((tx * span - cx) * scale + size.width / 2)
                    val top = ((ty * span - cy) * scale + size.height / 2)
                    val edge = span * scale
                    drawImage(
                        image,
                        dstOffset = IntOffset(left.toInt(), top.toInt()),
                        dstSize = IntSize((left + edge).toInt() - left.toInt() + 1, (top + edge).toInt() - top.toInt() + 1),
                    )
                }
                // a violet wash so the map belongs to the journal
                drawRect(Violet.copy(alpha = .05f))
            }
            pins.forEach { pin ->
                val px = ((worldX(pin.spot.lng) - cx) * scale + box.width / 2).toFloat()
                val py = ((worldY(pin.spot.lat) - cy) * scale + box.height / 2).toFloat()
                if (px < -60 || py < -60 || px > box.width + 60 || py > box.height + 60) return@forEach
                MapPin(pin, pin.place == chosen, Modifier.offset { IntOffset(px.toInt() - (26 * density).toInt(), py.toInt() - (60 * density).toInt()) }) {
                    chosen = pin.place
                }
            }
            Text(
                "© OpenStreetMap contributors", color = Color.Black.copy(alpha = .45f), fontSize = 9.sp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = .7f)).padding(horizontal = 5.dp, vertical = 2.dp),
            )
            Text(
                pins.sumOf { it.entries.size }.let { pages -> "${pins.size} ${if (pins.size == 1) "place" else "places"}  ·  $pages ${if (pages == 1) "page" else "pages"}" },
                color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp).clip(RoundedCornerShape(99.dp)).background(DeepViolet.copy(alpha = .82f)).padding(horizontal = 12.dp, vertical = 6.dp),
            )
            if (pins.isEmpty() && looked) Column(
                Modifier.align(Alignment.Center).padding(28.dp).shadow(12.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp)).background(Color.White).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(Violet.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Place, null, tint = Violet, modifier = Modifier.size(28.dp))
                }
                Text("Every place you've prayed", color = InkDark, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                Text(
                    "Add a place to a page and it will appear here, so you can look back on where God met you.",
                    color = Color(0xFF6E6E73), fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp),
                )
            }
        }

        // the pages for the chosen place, or every place
        val list = pins.firstOrNull { it.place == chosen }?.let { listOf(it) } ?: pins.sortedByDescending { it.entries.size }
        list.forEach { pin ->
            Text(pin.place, color = InkDark, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 20.dp, bottom = 6.dp))
            pin.entries.take(if (chosen != null) 50 else 3).forEach { e -> PlaceRow(e) { onOpen(e) } }
        }
    }
}

@Composable
private fun MapPin(pin: Pin, on: Boolean, modifier: Modifier, onTap: () -> Unit) {
    val context = platformContext()
    var thumb by remember(pin.place) { mutableStateOf<ImageBitmap?>(null) }
    val photo = remember(pin) { pin.entries.flatMap { it.media }.firstOrNull { !Journals.isVoiceNote(it) } }
    LaunchedEffect(photo) { thumb = photo?.let { loadThumbnail(context, it, 160) } }
    val bounce = rememberInfiniteTransition(label = "pin")
    val lift by bounce.animateFloat(0f, if (on) -6f else 0f, infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Reverse), label = "lift")
    Column(modifier.offset(y = lift.dp).clickable(onClick = onTap), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(52.dp).shadow(8.dp, CircleShape, spotColor = Violet).clip(CircleShape)
                .background(if (on) Gold else Color.White).padding(3.dp).clip(CircleShape).background(Violet),
            contentAlignment = Alignment.Center,
        ) {
            thumb?.let { androidx.compose.foundation.Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                ?: Text(pin.entries.size.toString(), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.size(10.dp).offset(y = (-4).dp).clip(CircleShape).background(if (on) Gold else Color.White))
        if (thumb != null && pin.entries.size > 1) Text(
            pin.entries.size.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.offset(x = 20.dp, y = (-64).dp).clip(CircleShape).background(Gold).padding(horizontal = 6.dp, vertical = 1.dp),
        )
    }
}

@Composable
private fun PlaceRow(entry: JournalEntry, onClick: () -> Unit) {
    val date = remember(entry.entryDay) { kotlinx.datetime.LocalDate.fromEpochDays(entry.entryDay.toInt()) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFEFEBF6))
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(44.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(date.month.name.take(3), color = Color(0xFF6E6E73), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
            Text(date.dayOfMonth.toString(), color = InkDark, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(entry.title.ifBlank { entry.body.lineSequence().firstOrNull().orEmpty() }, color = InkDark, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${date.year}  ·  ${entry.location}", color = Color(0xFF6E6E73), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
