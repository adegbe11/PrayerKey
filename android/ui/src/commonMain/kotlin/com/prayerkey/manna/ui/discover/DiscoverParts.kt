package com.prayerkey.manna.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.prayerkey.manna.ui.theme.Pk

/** Shown while a Discover screen is being built. Tap to close. */
@Composable
internal fun DiscoverPlaceholder(onClose: () -> Unit) {
    androidx.compose.ui.backhandler.BackHandler(onBack = onClose)
    Box(Modifier.fillMaxSize().background(Pk.Cream).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
        Text("Coming soon", color = Pk.Charcoal)
    }
}
