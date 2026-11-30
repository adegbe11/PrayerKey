package com.prayerkey.manna.ui.discover

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.discover.LearnRef
import com.prayerkey.manna.data.discover.LordsPrayerLines
import com.prayerkey.manna.ui.platform.Haptic
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberHaptics
import com.prayerkey.manna.ui.platform.shareText
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.UtilitySans

@Composable
internal fun LordsPrayerFlow(onClose: () -> Unit) {
    val context = platformContext()
    val haptics = rememberHaptics()
    val lines = LordsPrayerLines.lines
    // step 0 is the opening, 1..lines.size the lines, then the whole prayer
    var step by remember { mutableIntStateOf(0) }
    val verses = remember { mutableStateMapOf<Int, String>() }
    val written = remember { mutableStateListOf<String>().apply { repeat(lines.size) { add("") } } }

    LaunchedEffect(Unit) {
        (9..13).forEach { v ->
            verses[v] = LearnVerses.text(context, LearnRef(LordsPrayerLines.BOOK, LordsPrayerLines.CHAPTER, v))
        }
    }
    fun words(i: Int): String {
        val line = lines[i]
        return verses[line.verse]?.let { LordsPrayerLines.words(line, it) }.orEmpty()
    }

    androidx.compose.ui.backhandler.BackHandler(onBack = { if (step == 0) onClose() else step -= 1 })

    Box(Modifier.fillMaxSize().background(LearnInk.night)) {
        AnimatedContent(
            step,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (fadeIn(tween(320)) + slideInHorizontally(tween(320)) { it / 8 * dir }) togetherWith fadeOut(tween(160))
            },
            label = "line",
        ) { s ->
            when {
                s == 0 -> Opening(
                    intro = verses[9]?.let { LordsPrayerLines.phrases(it).firstOrNull() },
                    onClose = onClose,
                    onBegin = { step = 1 },
                )
                s <= lines.size -> {
                    val i = s - 1
                    LinePage(
                        index = i,
                        count = lines.size,
                        words = words(i),
                        ref = "${LordsPrayerLines.BOOK} ${LordsPrayerLines.CHAPTER}:${lines[i].verse}",
                        meaning = lines[i].meaning,
                        prompt = lines[i].prompt,
                        text = written[i],
                        onText = { written[i] = it },
                        onBack = { step = s - 1 },
                        onNext = { haptics.perform(Haptic.Tick); step = s + 1 },
                    )
                }
                else -> WholePrayer(
                    prayer = lines.indices.map(::words),
                    written = written.toList(),
                    onBack = { step = s - 1 },
                    onShare = {
                        shareText(context, shareBody(lines.indices.map(::words), written.toList()), "The Lord's Prayer")
                    },
                    onDone = onClose,
                )
            }
        }
    }
}

private fun shareBody(prayer: List<String>, written: List<String>): String = buildString {
    append(prayer.joinToString("\n"))
    append("\n\n").append(LordsPrayerLines.ref.label).append(" KJV")
    val mine = written.map { it.trim() }.filter { it.isNotEmpty() }
    if (mine.isNotEmpty()) {
        append("\n\nMy prayer\n\n")
        append(mine.joinToString("\n\n"))
    }
}

@Composable
private fun Opening(intro: String?, onClose: () -> Unit, onBegin: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp)) {
        LearnCloseButton(onClose, Modifier.padding(top = 12.dp))
        Spacer(Modifier.weight(1f))
        LearnEyebrow(LordsPrayerLines.ref.label)
        LearnTitle("The Lord's Prayer", Modifier.padding(top = 10.dp))
        Text(
            intro ?: " ", Modifier.padding(top = 18.dp),
            fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontSize = 21.sp, lineHeight = 30.sp, color = LearnInk.Gold,
        )
        Spacer(Modifier.weight(1.2f))
        LearnPrimaryButton("Begin", onBegin, Modifier.fillMaxWidth().padding(bottom = 28.dp))
    }
}

@Composable
private fun LinePage(
    index: Int,
    count: Int,
    words: String,
    ref: String,
    meaning: String,
    prompt: String,
    text: String,
    onText: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.padding(horizontal = 24.dp).padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            LearnBackButton(onBack)
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(count) { i ->
                    Box(
                        Modifier.size(width = if (i == index) 18.dp else 6.dp, height = 6.dp).clip(RoundedCornerShape(99.dp))
                            .background(if (i <= index) LearnInk.Gold else Color.White.copy(alpha = .18f)),
                    )
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(48.dp))
            Text(
                words.ifEmpty { " " },
                fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 43.sp, color = Color.White,
            )
            LearnEyebrow(ref, Modifier.padding(top = 14.dp))
            Text(
                meaning, Modifier.padding(top = 30.dp),
                fontFamily = UtilitySans, fontSize = 17.sp, lineHeight = 26.sp, color = LearnInk.Soft,
            )
            Box(Modifier.padding(top = 34.dp).width(28.dp).height(1.dp).background(LearnInk.Gold.copy(alpha = .6f)))
            LearnEyebrow("Pray it in your words", Modifier.padding(top = 22.dp))
            Text(
                prompt, Modifier.padding(top = 8.dp),
                fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontSize = 19.sp, lineHeight = 27.sp, color = Color.White,
            )
            Box(
                Modifier.padding(top = 16.dp).fillMaxWidth().heightIn(min = 110.dp).clip(RoundedCornerShape(18.dp))
                    .background(LearnInk.Tile).padding(16.dp),
            ) {
                if (text.isEmpty()) {
                    Text("Your words", fontFamily = UtilitySans, fontSize = 16.sp, color = LearnInk.Faint)
                }
                BasicTextField(
                    value = text, onValueChange = onText,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontFamily = UtilitySans, fontSize = 16.sp, lineHeight = 24.sp, color = Color.White),
                    cursorBrush = SolidColor(LearnInk.Gold),
                )
            }
            Spacer(Modifier.height(32.dp))
        }
        LearnPrimaryButton(
            if (index == count - 1) "See the whole prayer" else "Next line", onNext,
            Modifier.padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 20.dp).fillMaxWidth(),
        )
    }
}

@Composable
private fun WholePrayer(
    prayer: List<String>,
    written: List<String>,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onDone: () -> Unit,
) {
    val mine = written.map { it.trim() }.filter { it.isNotEmpty() }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        LearnBackButton(onBack, Modifier.padding(start = 24.dp, top = 12.dp))
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        ) {
            LearnEyebrow(LordsPrayerLines.ref.label, Modifier.padding(top = 30.dp))
            Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                prayer.forEach { line ->
                    Text(
                        line, fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontSize = 22.sp, lineHeight = 31.sp, color = Color.White,
                    )
                }
            }
            if (mine.isNotEmpty()) {
                LearnEyebrow("Your prayer", Modifier.padding(top = 40.dp, bottom = 14.dp))
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(LearnInk.Tile).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    mine.forEach {
                        Text(it, fontFamily = UtilitySans, fontSize = 16.sp, lineHeight = 24.sp, color = LearnInk.Soft)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
        Row(
            Modifier.padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LearnQuietButton("Share", onShare, Modifier.weight(1f))
            LearnPrimaryButton("Done", onDone, Modifier.weight(1f))
        }
    }
}
