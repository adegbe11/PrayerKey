package com.prayerkey.manna.ui.discover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.discover.ChurchColour
import com.prayerkey.manna.data.discover.ChurchDay
import com.prayerkey.manna.data.discover.ChurchYearCalendar
import com.prayerkey.manna.platform.today
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.UtilitySans
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

private fun ChurchColour.swatch(): Color = when (this) {
    ChurchColour.PURPLE -> Color(0xFF8E5CC8)
    ChurchColour.WHITE -> Color(0xFFF6EFDF)
    ChurchColour.RED -> Color(0xFFD2483B)
    ChurchColour.GREEN -> Color(0xFF3E9A62)
}

private val weekdays = mapOf(
    DayOfWeek.MONDAY to "Mon", DayOfWeek.TUESDAY to "Tue", DayOfWeek.WEDNESDAY to "Wed", DayOfWeek.THURSDAY to "Thu",
    DayOfWeek.FRIDAY to "Fri", DayOfWeek.SATURDAY to "Sat", DayOfWeek.SUNDAY to "Sun",
)
private val weekdaysLong = mapOf(
    DayOfWeek.MONDAY to "Monday", DayOfWeek.TUESDAY to "Tuesday", DayOfWeek.WEDNESDAY to "Wednesday", DayOfWeek.THURSDAY to "Thursday",
    DayOfWeek.FRIDAY to "Friday", DayOfWeek.SATURDAY to "Saturday", DayOfWeek.SUNDAY to "Sunday",
)

private fun LocalDate.dayMonth() = "$dayOfMonth ${LearnMonths[monthNumber - 1]}"

private sealed interface YearRow {
    data class Month(val year: Int, val month: Int) : YearRow
    data class Entry(val day: ChurchDay) : YearRow
}

@Composable
private fun ColourDot(colour: ChurchColour, size: Int = 12) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(colour.swatch())
            .then(if (colour == ChurchColour.WHITE) Modifier.border(1.dp, LearnInk.Gold.copy(alpha = .7f), CircleShape) else Modifier),
    )
}

@Composable
internal fun ChurchYearFlow(onClose: () -> Unit) {
    androidx.compose.ui.backhandler.BackHandler(onBack = onClose)
    val now = remember { today() }
    val here = remember(now) { ChurchYearCalendar.today(now) }
    val rows = remember(now) {
        val days = ChurchYearCalendar.days(now.year) + ChurchYearCalendar.days(now.year + 1)
        buildList<YearRow> {
            // from this month to the end of next year
            days.filter { it.date.year > now.year || it.date.monthNumber >= now.monthNumber }.groupBy { it.date.year to it.date.monthNumber }.forEach { (key, list) ->
                add(YearRow.Month(key.first, key.second))
                list.forEach { add(YearRow.Entry(it)) }
            }
        }
    }
    var open by remember { mutableStateOf<ChurchDay?>(null) }

    LazyColumn(
        Modifier.fillMaxSize().background(LearnInk.night).statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 48.dp),
    ) {
        item(key = "top") {
            Column {
                LearnCloseButton(onClose, Modifier.padding(top = 12.dp))
                LearnTitle("The church year", Modifier.padding(top = 14.dp))
                TodayCard(now, here)
                Spacer(Modifier.height(18.dp))
            }
        }
        items(rows, key = {
            when (it) {
                is YearRow.Month -> "m-${it.year}-${it.month}"
                is YearRow.Entry -> "d-${it.day.date}-${it.day.time.name}"
            }
        }) { row ->
            when (row) {
                is YearRow.Month -> Text(
                    "${LearnMonths[row.month - 1]} ${row.year}",
                    Modifier.padding(top = 26.dp, bottom = 8.dp),
                    fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = Color.White,
                )
                is YearRow.Entry -> DayRow(
                    row.day, past = row.day.date < now, isToday = row.day.date == now,
                    expanded = open == row.day,
                    onClick = { open = if (open == row.day) null else row.day },
                )
            }
        }
    }
}

@Composable
private fun TodayCard(now: LocalDate, here: com.prayerkey.manna.data.discover.ChurchToday) {
    val time = here.day ?: here.season
    val colour = time.colour
    Column(
        Modifier.padding(top = 24.dp).fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(LearnInk.Tile),
    ) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(colour.swatch()))
        Column(Modifier.padding(22.dp)) {
            LearnEyebrow("Today · ${weekdaysLong[now.dayOfWeek]} ${now.dayMonth()}")
            Text(
                time.name, Modifier.padding(top = 10.dp),
                fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp, color = Color.White,
            )
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                ColourDot(colour)
                Text(
                    if (here.day?.name.let { it != null && it != here.season.name }) "${colour.label} · Season of ${here.season.name}" else colour.label,
                    Modifier.padding(start = 8.dp), fontFamily = UtilitySans, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = LearnInk.Soft,
                )
            }
            Text(
                time.meaning, Modifier.padding(top = 18.dp),
                fontFamily = UtilitySans, fontSize = 16.sp, lineHeight = 25.sp, color = Color.White.copy(alpha = .86f),
            )
            Box(Modifier.padding(top = 20.dp, bottom = 18.dp).width(28.dp).height(1.dp).background(LearnInk.Gold.copy(alpha = .6f)))
            LearnVerse(time.reading, size = 18)
            here.next?.let { next ->
                Text(
                    "Next · ${next.time.name}, ${weekdaysLong[next.date.dayOfWeek]} ${next.date.dayMonth()}",
                    Modifier.padding(top = 22.dp), fontFamily = UtilitySans, fontSize = 14.sp, color = LearnInk.Faint,
                )
            }
        }
    }
}

@Composable
private fun DayRow(day: ChurchDay, past: Boolean, isToday: Boolean, expanded: Boolean, onClick: () -> Unit) {
    val alpha = if (past && !isToday) .45f else 1f
    Column(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(18.dp))
            .background(if (isToday) LearnInk.TileOn else if (expanded) LearnInk.Tile else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    weekdays[day.date.dayOfWeek].orEmpty().uppercase(),
                    fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp,
                    color = LearnInk.Faint.copy(alpha = LearnInk.Faint.alpha * alpha),
                )
                Text(
                    "${day.date.dayOfMonth}",
                    fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = Color.White.copy(alpha = alpha),
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.padding(end = 12.dp)) { ColourDot(day.time.colour, 10) }
            Text(
                day.time.name, Modifier.weight(1f),
                fontFamily = DisplaySerif, fontSize = 18.sp, color = Color.White.copy(alpha = alpha),
            )
            if (isToday) LearnEyebrow("Today")
        }
        AnimatedVisibility(expanded, enter = fadeIn(tween(220)) + expandVertically(tween(220)), exit = fadeOut(tween(150)) + shrinkVertically(tween(150))) {
            Column(Modifier.padding(start = 56.dp, top = 10.dp, bottom = 6.dp, end = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    day.time.meaning, fontFamily = UtilitySans, fontSize = 15.sp, lineHeight = 23.sp, color = LearnInk.Soft,
                )
                LearnVerse(day.time.reading, size = 16)
            }
        }
    }
}
