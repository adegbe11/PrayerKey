package com.prayerkey.manna.ui.discover

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.DiscoverSave
import com.prayerkey.manna.data.DiscoverSaves
import com.prayerkey.manna.data.discover.Feeling
import com.prayerkey.manna.data.discover.Feelings
import com.prayerkey.manna.ui.platform.Haptic
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberHaptics
import com.prayerkey.manna.ui.platform.shareText
import com.prayerkey.manna.ui.theme.BookSerif
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.Pk
import com.prayerkey.manna.ui.theme.UtilitySans

private val FeelPrayTop = Color(0xFF2A0B57)
private val FeelPrayBottom = Color(0xFF0F0124)
private val FeelGold = Color(0xFFF2D49A)

@Composable
internal fun FeelingsRoom(onClose: () -> Unit) {
    val context = platformContext()
    LaunchedEffect(Unit) { DiscoverSaves.load(context) }
    var selected by remember { mutableStateOf<Feeling?>(null) }
    var praying by remember { mutableStateOf(false) }

    BackHandler(enabled = selected == null, onBack = onClose)
    BackHandler(enabled = selected != null && !praying) { selected = null }
    BackHandler(enabled = praying) { praying = false }

    Box(Modifier.fillMaxSize().background(Pk.Cream)) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(220)) },
            label = "feeling",
        ) { feeling ->
            if (feeling == null) FeelingsGrid(onClose) { selected = it }
            else FeelingPage(feeling, onBack = { selected = null }, onPray = { praying = true })
        }
        AnimatedVisibility(
            visible = praying && selected != null,
            enter = fadeIn(tween(450)), exit = fadeOut(tween(300)),
        ) {
            selected?.let { FeelingPrayLarge(it) { praying = false } }
        }
    }
}

@Composable
private fun FeelingsGrid(onClose: () -> Unit, onPick: (Feeling) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = Pk.Gutter, end = Pk.Gutter, bottom = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                HeartCloseButton(onClose, tint = Pk.Charcoal, fill = Pk.Charcoal.copy(alpha = .06f), modifier = Modifier.padding(top = 12.dp))
                Text(
                    "How do you feel?", Modifier.padding(top = 18.dp, bottom = 6.dp),
                    fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, color = Pk.Charcoal,
                )
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { FeelingsLabel("HARD DAYS") }
        items(Feelings.hard, key = { it.id }) { FeelingTile(it) { onPick(it) } }
        item(span = { GridItemSpan(maxLineSpan) }) { FeelingsLabel("GOOD DAYS") }
        items(Feelings.goodDays, key = { it.id }) { FeelingTile(it) { onPick(it) } }
    }
}

@Composable
private fun FeelingsLabel(text: String) {
    Text(
        text, Modifier.padding(top = 18.dp, bottom = 2.dp),
        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = Pk.Muted,
    )
}

@Composable
private fun FeelingTile(f: Feeling, onClick: () -> Unit) {
    val tint = Color(f.tint)
    Box(
        Modifier.fillMaxWidth().height(86.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(tint, tint.copy(alpha = .55f))))
            .clickable(onClick = onClick).padding(12.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            // a long single word such as "Overwhelmed" gets a smaller size so it never breaks mid word
            f.name, fontFamily = BookSerif, fontWeight = FontWeight.Medium,
            fontSize = if (f.name.split(' ').any { it.length > 9 }) 13.sp else 15.sp, lineHeight = 19.sp,
            color = Pk.Charcoal, maxLines = 3, softWrap = true,
        )
    }
}

@Composable
private fun FeelingPage(f: Feeling, onBack: () -> Unit, onPray: () -> Unit) {
    val context = platformContext()
    val haptics = rememberHaptics()
    val saves by DiscoverSaves.all.collectAsState()
    val saveId = "feelings:${f.id}"
    val saved = saves.any { it.id == saveId }
    var texts by remember(f.id) { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(f.id) { texts = f.verses.map { heartVerseText(context, it) } }
    val tint = Color(f.tint)

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to tint, .45f to Pk.Cream))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 24.dp).padding(bottom = 40.dp),
        ) {
            Box(
                Modifier.padding(top = 12.dp).size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = .6f)).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = Pk.Charcoal, modifier = Modifier.size(18.dp)) }

            Text(
                f.name, Modifier.padding(top = 26.dp),
                fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, lineHeight = 42.sp, color = Pk.Charcoal,
            )

            Column(Modifier.padding(top = 26.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                f.verses.forEachIndexed { i, v ->
                    Column {
                        Text(
                            texts.getOrNull(i).orEmpty().ifEmpty { " " },
                            fontFamily = BookSerif, fontSize = 18.sp, lineHeight = 27.sp, color = Pk.Charcoal,
                        )
                        Text(
                            v.reference.uppercase(), Modifier.padding(top = 6.dp),
                            fontFamily = UtilitySans, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 1.3.sp, color = Pk.GoldDeep,
                        )
                    }
                }
            }

            Box(Modifier.padding(vertical = 30.dp).fillMaxWidth().height(1.dp).background(Pk.Hair))

            Text(
                "A PRAYER", fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = Pk.Muted,
            )
            Text(
                f.prayer, Modifier.padding(top = 12.dp),
                fontFamily = BookSerif, fontStyle = FontStyle.Italic, fontSize = 19.sp, lineHeight = 29.sp, color = Pk.Charcoal,
            )

            Row(
                Modifier.padding(top = 30.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(99.dp)).background(Pk.VioletDeep).clickable(onClick = onPray),
                    contentAlignment = Alignment.Center,
                ) { Text("Pray this", fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White) }
                FeelingRound(if (saved) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, if (saved) "Saved" else "Save", if (saved) Pk.Oxblood else Pk.Charcoal) {
                    DiscoverSaves.toggle(
                        context,
                        DiscoverSave(
                            id = saveId, kind = "feelings", title = f.name, body = f.prayer,
                            reference = f.verses.joinToString(", ") { it.reference },
                            at = kotlinx.datetime.Clock.System.now().toEpochMilliseconds(),
                        ),
                    )
                    haptics.perform(Haptic.Confirm)
                }
                FeelingRound(Icons.Outlined.Share, "Share", Pk.Charcoal) {
                    shareText(context, feelingShareText(f, texts), f.name)
                }
            }
        }
    }
}

private fun feelingShareText(f: Feeling, texts: List<String>): String = buildString {
    append(f.name).append("\n\n")
    f.verses.forEachIndexed { i, v ->
        val t = texts.getOrNull(i).orEmpty()
        if (t.isNotEmpty()) append(t).append('\n')
        append(v.reference).append(" KJV\n\n")
    }
    append(f.prayer)
}

@Composable
private fun FeelingRound(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(52.dp).clip(CircleShape).background(Color.White).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = tint, modifier = Modifier.size(21.dp)) }
}

@Composable
private fun FeelingPrayLarge(f: Feeling, onDone: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(FeelPrayTop, FeelPrayBottom)))
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {},
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                HeartCloseButton(onDone, tint = Color.White, fill = Color.White.copy(alpha = .12f))
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Spacer(Modifier.height(40.dp))
                Text(
                    f.name.uppercase(), fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                    letterSpacing = 1.8.sp, color = FeelGold,
                )
                Text(
                    f.prayer, Modifier.padding(top = 22.dp),
                    fontFamily = BookSerif, fontSize = 27.sp, lineHeight = 40.sp, color = Color.White, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(40.dp))
            }
            Box(
                Modifier.padding(bottom = 22.dp).fillMaxWidth().height(52.dp).clip(RoundedCornerShape(99.dp)).background(FeelGold).clickable(onClick = onDone),
                contentAlignment = Alignment.Center,
            ) { Text("Amen", fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FeelPrayBottom) }
        }
    }
}
