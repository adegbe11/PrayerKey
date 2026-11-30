package com.prayerkey.manna.data.discover

import com.prayerkey.manna.data.ChallengeSeason
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** The four colours most Western churches use through the year. */
enum class ChurchColour(val label: String) { PURPLE("Purple"), WHITE("White"), RED("Red"), GREEN("Green") }

/** A season, or a single holy day within one. */
data class ChurchTime(
    val name: String,
    val colour: ChurchColour,
    val meaning: String,
    val reading: LearnRef,
)

/** A dated entry in the calendar. */
data class ChurchDay(val date: LocalDate, val time: ChurchTime)

/** Where today falls: the season, and the holy day if today is one. */
data class ChurchToday(val season: ChurchTime, val day: ChurchTime?, val next: ChurchDay?)

/**
 * The Western church year, worked out from the date of Easter.
 * Easter uses the anonymous Gregorian computus already in [ChallengeSeason.easter].
 */
object ChurchYearCalendar {

    val ADVENT = ChurchTime("Advent", ChurchColour.PURPLE,
        "Four weeks of waiting and getting ready. We remember how God's people waited for the Saviour, and we look forward to His coming again.",
        r("Isaiah", 9, 6))
    val CHRISTMAS = ChurchTime("Christmas", ChurchColour.WHITE,
        "Twelve days to celebrate that God came to us as a baby. Jesus was born in Bethlehem.",
        r("Luke", 2, 11))
    val EPIPHANY = ChurchTime("Epiphany", ChurchColour.WHITE,
        "The wise men find Jesus. Epiphany means showing: Jesus is shown to all the nations, not one people only.",
        r("Matthew", 2, 11))
    val ORDINARY = ChurchTime("Ordinary Time", ChurchColour.GREEN,
        "The longest season. Green for growing. Week by week we learn to walk with Jesus in everyday life.",
        r("Colossians", 2, 6, 7))
    val ASH_WEDNESDAY = ChurchTime("Ash Wednesday", ChurchColour.PURPLE,
        "The first day of Lent. A day to be honest about our sin and turn back to God with all our heart.",
        r("Joel", 2, 13))
    val LENT = ChurchTime("Lent", ChurchColour.PURPLE,
        "Forty days, not counting Sundays, of prayer, fasting and giving, getting ready for Easter. Jesus fasted forty days in the wilderness.",
        r("Psalms", 51, 10))
    val PALM_SUNDAY = ChurchTime("Palm Sunday", ChurchColour.RED,
        "Jesus rides into Jerusalem and the crowds cry Hosanna. Holy Week begins.",
        r("Matthew", 21, 9))
    val HOLY_THURSDAY = ChurchTime("Holy Thursday", ChurchColour.WHITE,
        "The Last Supper. Jesus breaks bread with His friends and asks them to remember Him.",
        r("Luke", 22, 19))
    val GOOD_FRIDAY = ChurchTime("Good Friday", ChurchColour.RED,
        "Jesus dies on the cross for our sins. We call it good because of what His death won for us.",
        r("John", 19, 30))
    val EASTER_DAY = ChurchTime("Easter Sunday", ChurchColour.WHITE,
        "He is risen. The greatest day of the Christian year. Death could not hold Him.",
        r("Matthew", 28, 6))
    val EASTER = ChurchTime("Easter", ChurchColour.WHITE,
        "Fifty days of joy, from Easter Sunday to Pentecost, celebrating the risen Lord.",
        r("1 Peter", 1, 3))
    val ASCENSION = ChurchTime("Ascension Day", ChurchColour.WHITE,
        "Forty days after Easter, Jesus is taken up into heaven, where He reigns and prays for us.",
        r("Acts", 1, 9))
    val PENTECOST = ChurchTime("Pentecost", ChurchColour.RED,
        "The Holy Spirit comes on the believers like wind and fire. The birthday of the church.",
        r("Acts", 2, 4))
    val TRINITY = ChurchTime("Trinity Sunday", ChurchColour.WHITE,
        "One God in three persons: Father, Son and Holy Spirit.",
        r("Matthew", 28, 19))

    private val adventNames = listOf("First Sunday of Advent", "Second Sunday of Advent", "Third Sunday of Advent", "Fourth Sunday of Advent")

    fun easter(year: Int): LocalDate = ChallengeSeason.easter(year)

    /** The first Sunday of Advent: the fourth Sunday before Christmas Day. */
    fun adventStart(year: Int): LocalDate {
        val christmas = LocalDate(year, 12, 25)
        // days back to the Sunday before Christmas (a Christmas Sunday counts back a full week)
        val back = christmas.dayOfWeek.isoDayNumber % 7
        val fourth = christmas.minus(if (back == 0) 7 else back, DateTimeUnit.DAY)
        return fourth.minus(21, DateTimeUnit.DAY)
    }

    /** Every dated entry in a calendar year, in order. */
    fun days(year: Int): List<ChurchDay> {
        val e = easter(year)
        val adv = adventStart(year)
        fun d(x: LocalDate, t: ChurchTime) = ChurchDay(x, t)
        return listOf(
            d(LocalDate(year, 1, 6), EPIPHANY),
            d(LocalDate(year, 1, 7), ORDINARY),
            d(e.minus(46, DateTimeUnit.DAY), ASH_WEDNESDAY),
            d(e.minus(7, DateTimeUnit.DAY), PALM_SUNDAY),
            d(e.minus(3, DateTimeUnit.DAY), HOLY_THURSDAY),
            d(e.minus(2, DateTimeUnit.DAY), GOOD_FRIDAY),
            d(e, EASTER_DAY),
            d(e.plus(39, DateTimeUnit.DAY), ASCENSION),
            d(e.plus(49, DateTimeUnit.DAY), PENTECOST),
            d(e.plus(50, DateTimeUnit.DAY), ORDINARY),
            d(e.plus(56, DateTimeUnit.DAY), TRINITY),
        ) + adventNames.mapIndexed { i, name ->
            d(adv.plus(7 * i, DateTimeUnit.DAY), ADVENT.copy(name = name))
        } + d(LocalDate(year, 12, 25), CHRISTMAS.copy(name = "Christmas Day"))
    }

    /** The season a date falls in. */
    fun seasonOf(date: LocalDate): ChurchTime {
        val y = date.year
        val e = easter(y)
        val ash = e.minus(46, DateTimeUnit.DAY)
        val pentecost = e.plus(49, DateTimeUnit.DAY)
        val adv = adventStart(y)
        return when {
            date < LocalDate(y, 1, 6) -> CHRISTMAS
            date == LocalDate(y, 1, 6) -> EPIPHANY
            date < ash -> ORDINARY
            date < e -> LENT
            date <= pentecost -> EASTER
            date < adv -> ORDINARY
            date < LocalDate(y, 12, 25) -> ADVENT
            else -> CHRISTMAS
        }
    }

    /** Today's season, today's holy day if it is one, and the next dated entry after today. */
    fun today(date: LocalDate): ChurchToday {
        val all = days(date.year) + days(date.year + 1)
        val day = all.firstOrNull { it.date == date }?.time?.takeIf { it.name != ORDINARY.name }
        val next = all.firstOrNull { it.date > date }
        return ChurchToday(seasonOf(date), day, next)
    }
}
