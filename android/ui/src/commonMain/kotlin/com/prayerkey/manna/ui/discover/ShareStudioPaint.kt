package com.prayerkey.manna.ui.discover

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.resources.Res
import com.prayerkey.manna.resources.closing_verse_violet
import com.prayerkey.manna.resources.discovery_cover_1
import com.prayerkey.manna.resources.discovery_cover_2
import com.prayerkey.manna.resources.discovery_cover_3
import com.prayerkey.manna.resources.discovery_cover_4
import com.prayerkey.manna.resources.discovery_cover_5
import com.prayerkey.manna.resources.discovery_cover_6
import com.prayerkey.manna.resources.prayerkey_hero_dawn
import com.prayerkey.manna.resources.rhythm_evening
import com.prayerkey.manna.resources.rhythm_morning
import com.prayerkey.manna.resources.rhythm_reflection
import com.prayerkey.manna.resources.today_prayer_violet
import com.prayerkey.manna.resources.verse_card_botanical
import com.prayerkey.manna.resources.verse_card_dawn
import com.prayerkey.manna.resources.verse_card_oxblood
import com.prayerkey.manna.resources.welcome_prayer_dawn
import com.prayerkey.manna.ui.theme.PkFonts
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.max

/* Everything Share Studio draws lives here, in the card's own pixels
 * (1080 wide). The preview scales this same drawing down to the screen and
 * the PNG draws it at full size, with the same text measurer, so what you
 * see is exactly what is shared. */

internal enum class StudioShape(val label: String, val w: Int, val h: Int) {
    Square("Square", 1080, 1080),
    Portrait("Portrait", 1080, 1350),
    Story("Story", 1080, 1920),
}

internal enum class StudioFont(val label: String) {
    Display("Display"), Book("Book"), Sans("Sans");

    val family: FontFamily
        get() = when (this) {
            Display -> PkFonts.display
            Book -> PkFonts.book
            Sans -> PkFonts.utility
        }
    val weight: FontWeight
        get() = when (this) {
            Display -> FontWeight.SemiBold
            Book -> FontWeight.Normal
            Sans -> FontWeight.Medium
        }
}

internal enum class StudioSize(val label: String, val scale: Float) { Small("S", .82f), Medium("M", 1f), Large("L", 1.18f) }

/** A background: a bundled picture or a colour theme. */
internal sealed interface StudioBackdrop {
    val name: String
    /** Whether light text reads best on it. */
    val lightText: Boolean
}

internal data class StudioTheme(override val name: String, val colors: List<Color>, override val lightText: Boolean) : StudioBackdrop

/** The three paper cards are light, so they take dark words; the rest are photographs that take light ones. */
internal data class StudioPhoto(
    override val name: String, val res: DrawableResource, val path: String, override val lightText: Boolean = true,
) : StudioBackdrop

internal val StudioThemes = listOf(
    StudioTheme("Violet", listOf(Color(0xFF7A1FFF), Color(0xFF4A00B8), Color(0xFF1A0436)), true),
    StudioTheme("Night", listOf(Color(0xFF1B2347), Color(0xFF0B1026)), true),
    StudioTheme("Dawn", listOf(Color(0xFFFFE3C4), Color(0xFFF6B9A8), Color(0xFFD99AB4)), false),
    StudioTheme("Paper", listOf(Color(0xFFFBF6EA), Color(0xFFF1E6CF)), false),
    StudioTheme("Sage", listOf(Color(0xFFE6EEDD), Color(0xFFB8CDAA)), false),
    StudioTheme("Ocean", listOf(Color(0xFF1F7A8C), Color(0xFF0F3D5E), Color(0xFF0A2740)), true),
    StudioTheme("Gold", listOf(Color(0xFFF8E7BE), Color(0xFFE2BC72), Color(0xFFB98A3A)), false),
    StudioTheme("Ink", listOf(Color(0xFF2A2A2E), Color(0xFF111113)), true),
)

internal val StudioPhotos = listOf(
    StudioPhoto("Dawn", Res.drawable.verse_card_dawn, "drawable/verse_card_dawn.webp", lightText = false),
    StudioPhoto("Garden", Res.drawable.verse_card_botanical, "drawable/verse_card_botanical.webp", lightText = false),
    StudioPhoto("Wine", Res.drawable.verse_card_oxblood, "drawable/verse_card_oxblood.webp", lightText = false),
    StudioPhoto("Evening", Res.drawable.closing_verse_violet, "drawable/closing_verse_violet.webp"),
    StudioPhoto("Prayer", Res.drawable.today_prayer_violet, "drawable/today_prayer_violet.webp"),
    StudioPhoto("Morning", Res.drawable.rhythm_morning, "drawable/rhythm_morning.webp"),
    StudioPhoto("Dusk", Res.drawable.rhythm_evening, "drawable/rhythm_evening.webp"),
    StudioPhoto("Still", Res.drawable.rhythm_reflection, "drawable/rhythm_reflection.webp"),
    StudioPhoto("Light", Res.drawable.welcome_prayer_dawn, "drawable/welcome_prayer_dawn.webp"),
    StudioPhoto("Hills", Res.drawable.prayerkey_hero_dawn, "drawable/prayerkey_hero_dawn.webp"),
    StudioPhoto("Field", Res.drawable.discovery_cover_1, "drawable/discovery_cover_1.webp"),
    StudioPhoto("Sky", Res.drawable.discovery_cover_2, "drawable/discovery_cover_2.webp"),
    StudioPhoto("Path", Res.drawable.discovery_cover_3, "drawable/discovery_cover_3.webp"),
    StudioPhoto("Water", Res.drawable.discovery_cover_4, "drawable/discovery_cover_4.webp"),
    StudioPhoto("Glow", Res.drawable.discovery_cover_5, "drawable/discovery_cover_5.webp"),
    StudioPhoto("Quiet", Res.drawable.discovery_cover_6, "drawable/discovery_cover_6.webp"),
)

internal data class StudioSpec(
    val backdrop: StudioBackdrop = StudioBolds.first(),
    val font: StudioFont = StudioFont.Sans,
    val size: StudioSize = StudioSize.Medium,
    val centred: Boolean = true,
    val lightText: Boolean = true,
    val shape: StudioShape = StudioShape.Portrait,
)

private val InkDark = Color(0xFF1D1D1F)

/**
 * Paints the whole card at [StudioShape.w] x [StudioShape.h]. [photo] is the
 * decoded picture when the backdrop is a [StudioPhoto]; without it a soft
 * violet stands in until it loads.
 */
internal fun DrawScope.paintStudioCard(
    spec: StudioSpec,
    verse: String,
    reference: String,
    photo: ImageBitmap?,
    measurer: TextMeasurer,
) {
    (spec.backdrop as? StudioBold)?.let { return paintBoldCard(spec, it, verse, reference, measurer) }
    val w = spec.shape.w.toFloat()
    val h = spec.shape.h.toFloat()
    val ink = if (spec.lightText) Color.White else InkDark
    val accent = if (spec.lightText) Color(0xFFF0D49C) else Color(0xFF8A5F14)

    // the backdrop
    when (val b = spec.backdrop) {
        is StudioTheme -> drawRect(
            Brush.linearGradient(b.colors, start = Offset(0f, 0f), end = Offset(w * .55f, h)),
            size = Size(w, h),
        )
        is StudioPhoto -> {
            if (photo != null) {
                val scale = max(w / photo.width, h / photo.height)
                val sw = (w / scale).toInt().coerceAtMost(photo.width)
                val sh = (h / scale).toInt().coerceAtMost(photo.height)
                drawImage(
                    photo,
                    srcOffset = IntOffset((photo.width - sw) / 2, (photo.height - sh) / 2),
                    srcSize = IntSize(sw, sh),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(w.toInt(), h.toInt()),
                )
            } else {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF3B1A6E), Color(0xFF140326)), 0f, h), size = Size(w, h))
            }
            // a veil so the words always read
            val veil = if (spec.lightText) Color.Black else Color.White
            val (a1, a2) = if (spec.lightText) .30f to .55f else .55f to .72f
            drawRect(
                Brush.verticalGradient(
                    0f to veil.copy(alpha = a1), .5f to veil.copy(alpha = a2), 1f to veil.copy(alpha = a1 + .08f),
                    startY = 0f, endY = h,
                ),
                size = Size(w, h),
            )
        }
        is StudioBold -> Unit
    }

    // the words
    val side = 112f
    val textWidth = (w - side * 2).toInt()
    val top = h * (if (spec.shape == StudioShape.Story) .17f else .13f)
    val bottom = h - h * (if (spec.shape == StudioShape.Story) .19f else .15f)
    val refSize = 30f
    val refGap = 58f
    val ornament = 70f
    val room = bottom - top - ornament - refGap - refSize * 1.3f

    val base = when (spec.shape) {
        StudioShape.Square -> 60f
        StudioShape.Portrait -> 64f
        StudioShape.Story -> 70f
    } * spec.size.scale
    val align = if (spec.centred) TextAlign.Center else TextAlign.Start
    val clean = verse.replace(Regex("\\s+"), " ").trim()

    fun style(px: Float) = TextStyle(
        color = ink, fontFamily = spec.font.family, fontWeight = spec.font.weight,
        fontStyle = if (spec.font == StudioFont.Book) FontStyle.Italic else FontStyle.Normal,
        fontSize = px.sp, lineHeight = (px * 1.36f).sp, textAlign = align,
        letterSpacing = if (spec.font == StudioFont.Sans) (-.01f).em else 0.em,
    )

    val fixed = Constraints(minWidth = textWidth, maxWidth = textWidth)
    var px = base
    var body: TextLayoutResult = measurer.measure(clean, style(px), constraints = fixed)
    val minPx = 24f
    while (body.size.height > room && px > minPx) {
        px = max(minPx, px - 2f)
        body = measurer.measure(clean, style(px), constraints = fixed)
    }
    if (body.size.height > room) {
        // the very longest passages: keep every line that fits, end with an ellipsis
        val lineHeight = px * 1.36f
        val lines = max(1, (room / lineHeight).toInt())
        body = measurer.measure(clean, style(px), overflow = TextOverflow.Ellipsis, maxLines = lines, constraints = fixed)
    }

    val refStyle = TextStyle(
        color = accent, fontFamily = PkFonts.utility, fontWeight = FontWeight.Bold,
        fontSize = refSize.sp, letterSpacing = .16.em, textAlign = align,
    )
    val ref = measurer.measure(com.prayerkey.manna.data.readableRef(reference).uppercase(), refStyle, constraints = fixed, maxLines = 2)

    val block = ornament + body.size.height + refGap + ref.size.height
    var y = top + ((bottom - top) - block) / 2f

    // a short gold rule above the verse
    val ruleWidth = 84f
    val ruleX = if (spec.centred) (w - ruleWidth) / 2f else side
    drawLine(accent, Offset(ruleX, y + 10f), Offset(ruleX + ruleWidth, y + 10f), strokeWidth = 4f)
    y += ornament

    drawText(body, topLeft = Offset(side, y))
    y += body.size.height + refGap
    drawText(ref, topLeft = Offset(side, y))

    // the mark
    val markStyle = TextStyle(
        color = ink.copy(alpha = .72f), fontFamily = PkFonts.utility, fontWeight = FontWeight.Bold,
        fontSize = 23.sp, letterSpacing = .32.em, textAlign = TextAlign.Center,
    )
    val mark = measurer.measure("PRAYERKEY", markStyle, constraints = Constraints(minWidth = w.toInt(), maxWidth = w.toInt()))
    drawText(mark, topLeft = Offset(0f, h - (if (spec.shape == StudioShape.Story) 150f else 92f) - mark.size.height / 2f))
}
