package com.prayerkey.manna.ui.discover

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.DiscoverSave
import com.prayerkey.manna.data.DiscoverSaves
import com.prayerkey.manna.data.discover.QuizBank
import com.prayerkey.manna.data.discover.QuizCategory
import com.prayerkey.manna.data.discover.QuizQuestion
import com.prayerkey.manna.platform.keyValues
import com.prayerkey.manna.platform.today
import com.prayerkey.manna.ui.platform.Haptic
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.platform.rememberHaptics
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.UtilitySans

private const val ROUND = 10
private const val SECONDS = 30

private sealed interface QuizStage {
    data object Home : QuizStage
    data class Playing(val category: QuizCategory, val questions: List<QuizQuestion>) : QuizStage
    data class Done(val category: QuizCategory, val score: Int, val newBest: Boolean) : QuizStage
}

@Composable
internal fun QuizFlow(onClose: () -> Unit) {
    val context = platformContext()
    var stage by remember { mutableStateOf<QuizStage>(QuizStage.Home) }
    var timed by remember { mutableStateOf(context.keyValues("discover_quiz").getBoolean("timer", false)) }
    var bests by remember { mutableStateOf(QuizCategory.entries.associateWith { QuizBank.best(context, it) }) }
    LaunchedEffect(Unit) { DiscoverSaves.load(context) }

    fun start(category: QuizCategory) {
        stage = QuizStage.Playing(category, QuizBank.of(category).shuffled().take(ROUND))
    }

    androidx.compose.ui.backhandler.BackHandler(onBack = {
        if (stage is QuizStage.Home) onClose() else stage = QuizStage.Home
    })

    Box(Modifier.fillMaxSize().background(LearnInk.night)) {
        AnimatedContent(stage, transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) }, label = "quiz") { s ->
            when (s) {
                QuizStage.Home -> QuizHome(
                    bests = bests,
                    timed = timed,
                    onTimed = {
                        timed = it
                        context.keyValues("discover_quiz").edit().putBoolean("timer", it).apply()
                    },
                    onStart = ::start,
                    onClose = onClose,
                )
                is QuizStage.Playing -> QuizRound(s.category, s.questions, timed, onQuit = { stage = QuizStage.Home }) { score ->
                    val newBest = QuizBank.recordScore(context, s.category, score)
                    bests = QuizCategory.entries.associateWith { QuizBank.best(context, it) }
                    stage = QuizStage.Done(s.category, score, newBest)
                }
                is QuizStage.Done -> QuizResult(s, onAgain = { start(s.category) }, onDone = { stage = QuizStage.Home })
            }
        }
    }
}

@Composable
private fun QuizHome(
    bests: Map<QuizCategory, Int>,
    timed: Boolean,
    onTimed: (Boolean) -> Unit,
    onStart: (QuizCategory) -> Unit,
    onClose: () -> Unit,
) {
    val daily = remember { QuizBank.questionOfTheDay(today().toEpochDays().toLong()) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 20.dp).padding(bottom = 40.dp),
    ) {
        LearnCloseButton(onClose, Modifier.padding(top = 12.dp))
        LearnTitle("Bible quiz", Modifier.padding(top = 14.dp))

        LearnEyebrow("Question of the day", Modifier.padding(top = 28.dp, bottom = 12.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(LearnInk.Tile).padding(20.dp)) {
            QuestionBody(daily, timed = false, onAnswered = {})
        }

        LearnEyebrow("Play a round of $ROUND", Modifier.padding(top = 34.dp, bottom = 12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            QuizCategory.entries.forEach { c ->
                val best = bests[c] ?: -1
                LearnRow(onClick = { onStart(c) }) {
                    Column(Modifier.weight(1f)) {
                        Text(c.title, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = Color.White)
                        Text(
                            if (best < 0) "Not played yet" else "Best $best of $ROUND",
                            Modifier.padding(top = 2.dp), fontFamily = UtilitySans, fontSize = 13.sp,
                            color = if (best == ROUND) LearnInk.Gold else LearnInk.Faint,
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = LearnInk.Faint)
                }
            }
        }

        Row(
            Modifier.padding(top = 22.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(LearnInk.Tile)
                .padding(start = 18.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Gentle timer, $SECONDS seconds", Modifier.weight(1f),
                fontFamily = UtilitySans, fontSize = 15.sp, color = Color.White,
            )
            Switch(
                checked = timed, onCheckedChange = onTimed,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = LearnInk.DeepViolet, checkedTrackColor = LearnInk.Gold,
                    uncheckedThumbColor = Color.White.copy(alpha = .8f), uncheckedTrackColor = Color.White.copy(alpha = .15f),
                    uncheckedBorderColor = Color.Transparent,
                ),
            )
        }
    }
}

/**
 * A question with its four choices. After a choice (or when the timer runs
 * out) the right answer shows in gold and the verse that settles it appears.
 */
@Composable
private fun QuestionBody(
    q: QuizQuestion,
    timed: Boolean,
    onAnswered: (Boolean) -> Unit,
    footer: @Composable () -> Unit = {},
) {
    val context = platformContext()
    val haptics = rememberHaptics()
    var picked by remember(q.id) { mutableStateOf<String?>(null) }
    var revealed by remember(q.id) { mutableStateOf(false) }
    val clock = remember(q.id) { Animatable(1f) }

    fun answer(choice: String?) {
        if (revealed) return
        picked = choice
        revealed = true
        val right = choice == q.answer
        haptics.perform(if (right) Haptic.Confirm else Haptic.Reject)
        onAnswered(right)
    }

    if (timed) {
        LaunchedEffect(q.id) {
            clock.animateTo(0f, tween(SECONDS * 1000, easing = LinearEasing))
            answer(null)
        }
        LaunchedEffect(revealed) { if (revealed) clock.stop() }
        Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(99.dp)).background(Color.White.copy(alpha = .1f))) {
            Box(
                Modifier.fillMaxWidth(clock.value).height(3.dp).clip(RoundedCornerShape(99.dp))
                    .background(LearnInk.Gold.copy(alpha = if (revealed) .3f else .85f)),
            )
        }
        Spacer(Modifier.height(20.dp))
    }

    Text(q.question, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 30.sp, color = Color.White)
    Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        q.options.forEach { option ->
            val isAnswer = option == q.answer
            val isPicked = option == picked
            val fill = when {
                revealed && isAnswer -> LearnInk.Gold
                revealed && isPicked -> LearnInk.Wrong.copy(alpha = .22f)
                else -> Color.White.copy(alpha = .08f)
            }
            val ink = if (revealed && isAnswer) LearnInk.DeepViolet else Color.White
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(fill)
                    .then(if (revealed && isPicked && !isAnswer) Modifier.border(1.dp, LearnInk.Wrong.copy(alpha = .6f), RoundedCornerShape(16.dp)) else Modifier)
                    .clickable(enabled = !revealed) { answer(option) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(option, Modifier.weight(1f), fontFamily = UtilitySans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 21.sp, color = ink)
                if (revealed && isAnswer) Icon(Icons.Outlined.Check, "Right answer", tint = LearnInk.DeepViolet, modifier = Modifier.size(18.dp))
            }
        }
    }

    AnimatedVisibility(revealed, enter = fadeIn(tween(300)) + expandVertically(tween(300))) {
        Column(Modifier.padding(top = 20.dp)) {
            Text(
                when {
                    picked == q.answer -> "That's right."
                    picked == null -> "Time is up."
                    else -> "Not quite."
                },
                fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontSize = 18.sp,
                color = if (picked == q.answer) LearnInk.Gold else Color.White.copy(alpha = .8f),
            )
            Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.Top) {
                LearnVerse(q.ref, Modifier.weight(1f), size = 17)
                val saves by DiscoverSaves.all.collectAsState()
                val id = "quiz:${q.id}"
                val saved = saves.any { it.id == id }
                val verse = rememberVerseText(q.ref)
                Icon(
                    if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    if (saved) "Saved" else "Save",
                    tint = if (saved) LearnInk.Gold else LearnInk.Faint,
                    modifier = Modifier.padding(start = 10.dp).size(40.dp).clip(CircleShape).clickable {
                        DiscoverSaves.toggle(
                            context,
                            DiscoverSave(
                                id = id, kind = "quiz", title = q.question, body = verse.orEmpty(),
                                reference = q.ref.label, at = kotlinx.datetime.Clock.System.now().toEpochMilliseconds(),
                            ),
                        )
                        haptics.perform(Haptic.Tap)
                    }.padding(10.dp),
                )
            }
            footer()
        }
    }
}

@Composable
private fun QuizRound(
    category: QuizCategory,
    questions: List<QuizQuestion>,
    timed: Boolean,
    onQuit: () -> Unit,
    onFinish: (Int) -> Unit,
) {
    var index by remember { mutableIntStateOf(0) }
    val results = remember { mutableStateListOf<Boolean>() }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(horizontal = 20.dp).padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            LearnCloseButton(onQuit)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                LearnEyebrow(category.title)
                Text("${index + 1} of ${questions.size}", fontFamily = UtilitySans, fontSize = 13.sp, color = LearnInk.Faint)
            }
            Text(
                "${results.count { it }}", fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, color = LearnInk.Gold,
            )
        }
        // progress, one mark per question
        Row(Modifier.padding(horizontal = 20.dp).padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            questions.indices.forEach { i ->
                val c = when {
                    i < results.size && results[i] -> LearnInk.Gold
                    i < results.size -> Color.White.copy(alpha = .35f)
                    i == index -> Color.White.copy(alpha = .6f)
                    else -> Color.White.copy(alpha = .12f)
                }
                Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(99.dp)).background(c))
            }
        }
        AnimatedContent(index, transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(160)) }, label = "question") { i ->
            val question = questions[i]
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 30.dp, bottom = 40.dp),
            ) {
                QuestionBody(
                    question, timed,
                    onAnswered = { right -> if (results.size == i) results.add(right) },
                    footer = {
                        LearnPrimaryButton(
                            if (i == questions.lastIndex) "See my score" else "Next question",
                            onClick = {
                                if (i == questions.lastIndex) onFinish(results.count { it }) else index = i + 1
                            },
                            modifier = Modifier.padding(top = 28.dp).fillMaxWidth(),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun QuizResult(done: QuizStage.Done, onAgain: () -> Unit, onDone: () -> Unit) {
    val line = when {
        done.score == ROUND -> "Every one right. Well done."
        done.score >= 8 -> "You know your Bible well."
        done.score >= 5 -> "Good going. Keep reading."
        else -> "Every round is a chance to learn."
    }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        LearnEyebrow(done.category.title)
        Text(
            "${done.score}", Modifier.padding(top = 18.dp),
            fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 96.sp, lineHeight = 100.sp, color = Color.White,
        )
        Text("out of $ROUND", fontFamily = UtilitySans, fontSize = 15.sp, color = LearnInk.Soft)
        Text(
            line, Modifier.padding(top = 26.dp),
            fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontSize = 21.sp, color = Color.White, textAlign = TextAlign.Center,
        )
        if (done.newBest) {
            Text(
                "New best", Modifier.padding(top = 16.dp).clip(RoundedCornerShape(99.dp)).background(LearnInk.Gold.copy(alpha = .16f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = LearnInk.Gold,
            )
        }
        Spacer(Modifier.height(44.dp))
        LearnPrimaryButton("Play again", onAgain, Modifier.fillMaxWidth())
        LearnQuietButton("Done", onDone, Modifier.padding(top = 12.dp).fillMaxWidth())
    }
}
