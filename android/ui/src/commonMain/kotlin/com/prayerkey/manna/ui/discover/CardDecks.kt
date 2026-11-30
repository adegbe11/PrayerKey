package com.prayerkey.manna.ui.discover

import androidx.compose.runtime.Composable

@Composable
fun CardDecksScreen(onClose: () -> Unit, initialDeck: String? = null) { DiscoverPlaceholder(onClose) }

@Composable
fun ShareStudio(reference: String, text: String, onClose: () -> Unit) { DiscoverPlaceholder(onClose) }

