package com.prayerkey.manna.ui.discover

import androidx.compose.runtime.Composable

/**
 * The card decks: Names of God, Who I am in Christ, Promises of God and
 * Blessings. One card at a time, with its verse from the KJV, a heart to
 * keep it, Share Studio and a reading voice. Opens on [initialDeck]
 * ("names", "in-christ", "promises" or "blessings") at the card of the day.
 */
@Composable
fun CardDecksScreen(onClose: () -> Unit, initialDeck: String? = null) = CardDeckReader(onClose, initialDeck)

/**
 * Share Studio: makes a picture of [text] and its [reference] to share or
 * save, with a choice of background, type, size, alignment and shape.
 * Long passages shrink to fit.
 */
@Composable
fun ShareStudio(reference: String, text: String, onClose: () -> Unit) = ShareStudioScreen(reference, text, onClose)
