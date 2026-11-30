package com.prayerkey.manna.ui.discover

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FormatAlignCenter
import androidx.compose.material.icons.outlined.FormatAlignLeft
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.resources.Res
import com.prayerkey.manna.ui.platform.Haptic
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberHaptics
import com.prayerkey.manna.ui.platform.saveImageToPhotos
import com.prayerkey.manna.ui.platform.shareImage
import com.prayerkey.manna.ui.platform.showToast
import com.prayerkey.manna.ui.share.CardPainter
import com.prayerkey.manna.ui.share.cardFontResolver
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource

private val StudioBg = Color(0xFF0E0B14)
private val StudioGold = Color(0xFFF0D49C)
private val StudioViolet = Color(0xFF2E0078)

private enum class StudioTab(val label: String) { Background("Background"), Text("Text"), Shape("Shape") }

/** Share Studio: design a verse card, see it as it will be, then share it or save it. */
@Composable
internal fun ShareStudioScreen(reference: String, text: String, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = platformContext()
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val measurer = remember(context) { TextMeasurer(cardFontResolver(context), Density(1f), LayoutDirection.Ltr) }
    val photos = remember { mutableStateMapOf<String, ImageBitmap>() }

    var spec by remember {
        mutableStateOf(StudioSpec(shape = if (text.length > 320) StudioShape.Story else StudioShape.Portrait))
    }
    var tab by remember { mutableStateOf(StudioTab.Background) }
    var busy by remember { mutableStateOf(false) }

    val backdrop = spec.backdrop
    LaunchedEffect(backdrop) {
        if (backdrop is StudioPhoto && photos[backdrop.path] == null) {
            runCatching { Res.readBytes(backdrop.path).decodeToImageBitmap() }.getOrNull()?.let { photos[backdrop.path] = it }
        }
    }
    val photo = (backdrop as? StudioPhoto)?.let { photos[it.path] }

    fun render(): ByteArray {
        val painter = CardPainter(spec.shape.w, spec.shape.h, measurer)
        val s = spec
        painter.draw { paintStudioCard(s, text, reference, photo, measurer) }
        return painter.png()
    }

    fun change(update: (StudioSpec) -> StudioSpec) {
        haptics.perform(Haptic.Tick)
        spec = update(spec)
    }

    Box(Modifier.fillMaxSize().background(StudioBg)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = .12f)).clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Close, "Close", tint = Color.White, modifier = Modifier.size(18.dp)) }
                Text(
                    "Share Studio", Modifier.weight(1f), textAlign = TextAlign.Center,
                    fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = Color.White,
                )
                Spacer(Modifier.size(38.dp))
            }

            // the live card
            BoxWithConstraints(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                val ratio = spec.shape.w.toFloat() / spec.shape.h
                val width = if (maxWidth / maxHeight > ratio) maxHeight * ratio else maxWidth
                val height = width / ratio
                Canvas(
                    Modifier.width(width).height(height)
                        .shadow(24.dp, RoundedCornerShape(3.dp))
                        .clip(RoundedCornerShape(3.dp)),
                ) {
                    val s = size.width / spec.shape.w
                    scale(s, s, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                        paintStudioCard(spec, text, reference, photo, measurer)
                    }
                }
            }

            // the choices
            Row(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = .08f)).padding(4.dp),
            ) {
                StudioTab.entries.forEach { t ->
                    val on = t == tab
                    Text(
                        t.label,
                        Modifier.weight(1f).clip(RoundedCornerShape(99.dp))
                            .background(if (on) Color.White else Color.Transparent)
                            .clickable { tab = t }.padding(vertical = 9.dp),
                        textAlign = TextAlign.Center, fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                        color = if (on) Pk.Charcoal else Color.White.copy(alpha = .75f),
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(132.dp), contentAlignment = Alignment.Center) {
                when (tab) {
                    StudioTab.Background -> BackdropChoices(spec.backdrop) { b ->
                        change {
                            val toBold = b is StudioBold && it.backdrop !is StudioBold
                            it.copy(backdrop = b, lightText = b.lightText, font = if (toBold) StudioFont.Sans else it.font)
                        }
                    }
                    StudioTab.Text -> TextChoices(spec, ::change)
                    StudioTab.Shape -> ShapeChoices(spec.shape) { sh -> change { it.copy(shape = sh) } }
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    Modifier.weight(1f).pressable().clip(RoundedCornerShape(99.dp)).background(Color.White.copy(alpha = .12f))
                        .clickable(enabled = !busy) {
                            busy = true
                            scope.launch {
                                val ok = runCatching { saveImageToPhotos(context, render(), "PrayerKey $reference") }.getOrDefault(false)
                                haptics.perform(if (ok) Haptic.Confirm else Haptic.Reject)
                                showToast(context, if (ok) "Saved to your photos" else "Could not save the picture")
                                busy = false
                            }
                        }
                        .padding(vertical = 15.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.FileDownload, null, tint = Color.White, modifier = Modifier.size(19.dp))
                    Text("Save to photos", Modifier.padding(start = 8.dp), fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                }
                Row(
                    Modifier.weight(1f).pressable().clip(RoundedCornerShape(99.dp)).background(StudioGold)
                        .clickable(enabled = !busy) {
                            busy = true
                            scope.launch {
                                runCatching { shareImage(context, render(), "$text\n$reference", "Share verse") }
                                busy = false
                            }
                        }
                        .padding(vertical = 15.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Share, null, tint = StudioViolet, modifier = Modifier.size(19.dp))
                    Text("Share", Modifier.padding(start = 8.dp), fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioViolet)
                }
            }
        }
    }
}

@Composable
private fun BackdropChoices(selected: StudioBackdrop, onPick: (StudioBackdrop) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(StudioBolds, key = { "b" + it.name }) { b ->
            val on = selected == b
            Box(
                Modifier.size(width = 58.dp, height = 74.dp).clip(RoundedCornerShape(12.dp)).background(b.bg)
                    .border(if (on) 2.5.dp else 1.dp, if (on) Color.White else Color.White.copy(alpha = .15f), RoundedCornerShape(12.dp))
                    .clickable { onPick(b) },
            ) {
                Box(
                    Modifier.padding(start = 12.dp, top = 15.dp).size(width = 36.dp, height = 46.dp)
                        .clip(RoundedCornerShape(7.dp)).background(Color(0xFF16121A)),
                )
                Box(
                    Modifier.padding(start = 9.dp, top = 12.dp).size(width = 36.dp, height = 46.dp)
                        .clip(RoundedCornerShape(7.dp)).background(b.card)
                        .border(2.dp, Color(0xFF16121A), RoundedCornerShape(7.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Aa", fontFamily = UtilitySans, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF16121A))
                }
            }
        }
        items(StudioPhotos, key = { "p" + it.path }) { p ->
            val on = selected == p
            Box(
                Modifier.size(width = 58.dp, height = 74.dp).clip(RoundedCornerShape(12.dp))
                    .border(if (on) 2.5.dp else 1.dp, if (on) Color.White else Color.White.copy(alpha = .15f), RoundedCornerShape(12.dp))
                    .clickable { onPick(p) },
            ) {
                Image(painterResource(p.res), p.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        items(StudioThemes, key = { "t" + it.name }) { t ->
            val on = selected == t
            Box(
                Modifier.size(width = 58.dp, height = 74.dp).clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(t.colors))
                    .border(if (on) 2.5.dp else 1.dp, if (on) Color.White else Color.White.copy(alpha = .15f), RoundedCornerShape(12.dp))
                    .clickable { onPick(t) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Aa", fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp,
                    color = if (t.lightText) Color.White else Pk.Charcoal,
                )
            }
        }
    }
}

@Composable
private fun TextChoices(spec: StudioSpec, change: ((StudioSpec) -> StudioSpec) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioFont.entries.forEach { f ->
                val on = spec.font == f
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(if (on) Color.White else Color.White.copy(alpha = .08f))
                        .clickable { change { it.copy(font = f) } }.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Aa", fontFamily = f.family, fontWeight = f.weight, fontSize = 20.sp,
                        fontStyle = if (f == StudioFont.Book) FontStyle.Italic else FontStyle.Normal,
                        color = if (on) Pk.Charcoal else Color.White,
                    )
                    Text(f.label, fontFamily = UtilitySans, fontSize = 11.sp, color = if (on) Pk.Charcoal.copy(alpha = .7f) else Color.White.copy(alpha = .6f))
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioSize.entries.forEach { s ->
                Pill(s.label, spec.size == s, Modifier.width(44.dp)) { change { it.copy(size = s) } }
            }
            Spacer(Modifier.weight(1f))
            IconPill(spec.centred.not(), { Icon(Icons.Outlined.FormatAlignLeft, "Align left", Modifier.size(18.dp), tint = it) }) { change { it.copy(centred = false) } }
            IconPill(spec.centred, { Icon(Icons.Outlined.FormatAlignCenter, "Centre", Modifier.size(18.dp), tint = it) }) { change { it.copy(centred = true) } }
            Spacer(Modifier.width(4.dp))
            InkDot(Color.White, spec.lightText, "Light text") { change { it.copy(lightText = true) } }
            InkDot(Pk.Charcoal, !spec.lightText, "Dark text") { change { it.copy(lightText = false) } }
        }
    }
}

@Composable
private fun Pill(label: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(
        label,
        modifier.clip(RoundedCornerShape(99.dp)).background(if (on) Color.White else Color.White.copy(alpha = .08f))
            .clickable(onClick = onClick).padding(vertical = 9.dp),
        textAlign = TextAlign.Center, fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp,
        color = if (on) Pk.Charcoal else Color.White,
    )
}

@Composable
private fun IconPill(on: Boolean, icon: @Composable (Color) -> Unit, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(if (on) Color.White else Color.White.copy(alpha = .08f)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { icon(if (on) Pk.Charcoal else Color.White) }
}

@Composable
private fun InkDot(color: Color, on: Boolean, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).border(2.dp, if (on) StudioGold else Color.Transparent, CircleShape)
            .clickable(onClick = onClick).semantics { contentDescription = label }.padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.fillMaxSize().clip(CircleShape).background(color).border(1.dp, Color.White.copy(alpha = .3f), CircleShape))
        Text("A", fontFamily = DisplaySerif, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (color == Color.White) Pk.Charcoal else Color.White)
    }
}

@Composable
private fun ShapeChoices(selected: StudioShape, onPick: (StudioShape) -> Unit) {
    Row(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioShape.entries.forEach { sh ->
            val on = sh == selected
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                    .background(if (on) Color.White else Color.White.copy(alpha = .08f))
                    .clickable { onPick(sh) }.padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val h = 44.dp
                Box(
                    Modifier.size(width = h * sh.w / sh.h, height = h).clip(RoundedCornerShape(4.dp))
                        .border(2.dp, if (on) Pk.Charcoal else Color.White.copy(alpha = .8f), RoundedCornerShape(4.dp)),
                )
                Text(
                    sh.label, Modifier.padding(top = 8.dp), fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    color = if (on) Pk.Charcoal else Color.White,
                )
            }
        }
    }
}
