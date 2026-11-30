package com.prayerkey.manna.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.data.OfflineBible
import com.prayerkey.manna.data.discover.LearnRef
import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.ui.platform.platformContext
import com.prayerkey.manna.ui.theme.DisplaySerif
import com.prayerkey.manna.ui.theme.UtilitySans
import com.prayerkey.manna.ui.theme.pressable

/** Colours shared by the Learn and Play screens: the app's night violet with gold. */
internal object LearnInk {
    val Top = Color(0xFF2C0A5C)
    val Bottom = Color(0xFF12002A)
    val Gold = Color(0xFFFFD68C)
    val DeepViolet = Color(0xFF2E0078)
    val Soft = Color.White.copy(alpha = .72f)
    val Faint = Color.White.copy(alpha = .5f)
    val Tile = Color.White.copy(alpha = .07f)
    val TileOn = Color.White.copy(alpha = .13f)
    val Wrong = Color(0xFFE98B8B)
    val night: Brush get() = Brush.verticalGradient(listOf(Top, Bottom, Bottom))
}

/** Verse words read from the offline KJV, kept for the session so a page never loads twice. */
internal object LearnVerses {
    private val cache = mutableMapOf<String, String>()

    suspend fun text(context: PlatformContext, ref: LearnRef): String {
        cache[ref.label]?.let { return it }
        val words = runCatching {
            OfflineBible(context).chapter(ref.book, ref.chapter)
                .filter { it.verse in ref.verse..ref.end }
                .joinToString(" ") { it.text.trim() }
        }.getOrDefault("")
        if (words.isNotBlank()) cache[ref.label] = words
        return words
    }
}

/** The words of [ref], or null while they load. */
@Composable
internal fun rememberVerseText(ref: LearnRef): String? {
    val context = platformContext()
    var text by remember(ref.label) { mutableStateOf<String?>(null) }
    LaunchedEffect(ref.label) { text = LearnVerses.text(context, ref) }
    return text
}

/** A round glass button at the top of a page. */
@Composable
internal fun LearnRoundButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = .14f)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(18.dp)) }
}

@Composable
internal fun LearnCloseButton(onClose: () -> Unit, modifier: Modifier = Modifier) =
    LearnRoundButton(Icons.Outlined.Close, "Close", onClose, modifier)

@Composable
internal fun LearnBackButton(onBack: () -> Unit, modifier: Modifier = Modifier) =
    LearnRoundButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onBack, modifier)

@Composable
internal fun LearnTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontFamily = DisplaySerif, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 40.sp, color = Color.White)
}

@Composable
internal fun LearnEyebrow(text: String, modifier: Modifier = Modifier, color: Color = LearnInk.Gold) {
    Text(
        text.uppercase(), modifier,
        fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, color = color,
    )
}

/** A verse set in italic with its reference under it. The words load from the offline Bible. */
@Composable
internal fun LearnVerse(ref: LearnRef, modifier: Modifier = Modifier, size: Int = 18) {
    val text = rememberVerseText(ref)
    Column(modifier) {
        Text(
            text ?: " ",
            fontFamily = DisplaySerif, fontStyle = FontStyle.Italic, fontSize = size.sp, lineHeight = (size * 1.45f).sp,
            color = Color.White.copy(alpha = if (text == null) 0f else .94f),
        )
        Text(
            ref.label, Modifier.padding(top = 8.dp),
            fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, color = LearnInk.Gold,
        )
    }
}

/** The gold pill used for the one main action on a page. */
@Composable
internal fun LearnPrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier.pressable().clip(RoundedCornerShape(99.dp))
            .background(if (enabled) LearnInk.Gold else LearnInk.Gold.copy(alpha = .35f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 15.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = LearnInk.DeepViolet)
    }
}

/** The quiet glass pill for a second action. */
@Composable
internal fun LearnQuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.pressable().clip(RoundedCornerShape(99.dp)).background(LearnInk.TileOn).clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 15.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontFamily = UtilitySans, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
    }
}

/** A tappable row on the night background. */
@Composable
internal fun LearnRow(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.fillMaxWidth().pressable(scaleTo = .98f).clip(RoundedCornerShape(20.dp)).background(LearnInk.Tile)
            .clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

internal val LearnMonths = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)
