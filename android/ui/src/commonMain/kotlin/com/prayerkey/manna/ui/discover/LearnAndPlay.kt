package com.prayerkey.manna.ui.discover

import androidx.compose.runtime.Composable

/** Bible quiz: rounds of ten by category, a question of the day, best scores kept. */
@Composable
fun BibleQuizScreen(onClose: () -> Unit) { QuizFlow(onClose) }

/** The Lord's Prayer, one line at a time, with room to pray each line in your own words. */
@Composable
fun LordsPrayerWalk(onClose: () -> Unit) { LordsPrayerFlow(onClose) }

/** Short lessons on the Christian life, and a page for each of the 66 books. */
@Composable
fun LearnScreen(onClose: () -> Unit) { LearnFlow(onClose) }

/** The church year: where we are today, and every season and holy day this year and next. */
@Composable
fun ChurchYearScreen(onClose: () -> Unit) { ChurchYearFlow(onClose) }
