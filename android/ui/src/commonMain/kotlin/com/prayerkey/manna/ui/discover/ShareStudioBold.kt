package com.prayerkey.manna.ui.discover

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.prayerkey.manna.ui.theme.PkFonts
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/* The bold cards: a bright colour, a thick card with a black outline and a
 * solid edge under it, the reference on a tilted sticker, heavy words and a
 * highlighter swipe on the last line. Drawn in the card's own pixels, like
 * the rest of Share Studio. */

internal enum class BoldArt { Rays, Dots, Blobs, Stripes }

internal data class StudioBold(
    override val name: String,
    val bg: Color,
    val card: Color,
    val pop: Color,
    val art: BoldArt,
) : StudioBackdrop {
    override val lightText: Boolean get() = false
}

internal val StudioBolds = listOf(
    StudioBold("Pop", Color(0xFFFF4FA3), Color(0xFFFFF6E5), Color(0xFFFFD23F), BoldArt.Rays),
    StudioBold("Sunny", Color(0xFFFFD23F), Color(0xFFFFFFFF), Color(0xFFFF8FC4), BoldArt.Dots),
    StudioBold("Cobalt", Color(0xFF2F5BFF), Color(0xFFFFE14D), Color(0xFFFF8FC4), BoldArt.Rays),
    StudioBold("Lime", Color(0xFFB6F24A), Color(0xFFFFFFFF), Color(0xFFC4A8FF), BoldArt.Blobs),
    StudioBold("Grape", Color(0xFF8B5CFF), Color(0xFFFFF6E5), Color(0xFF7CF0C8), BoldArt.Stripes),
    StudioBold("Citrus", Color(0xFFFF6B2C), Color(0xFFFFF4E0), Color(0xFF6FDBFF), BoldArt.Blobs),
    StudioBold("Mint", Color(0xFF3EE0B0), Color(0xFFFFFFFF), Color(0xFFFF7A7A), BoldArt.Dots),
    StudioBold("Midnight", Color(0xFF241B38), Color(0xFFFF5FAE), Color(0xFFFFD23F), BoldArt.Stripes),
)

private val Line = Color(0xFF16121A)

internal fun DrawScope.paintBoldCard(
    spec: StudioSpec,
    b: StudioBold,
    verse: String,
    reference: String,
    measurer: TextMeasurer,
) {
    val w = spec.shape.w.toFloat()
    val h = spec.shape.h.toFloat()
    val story = spec.shape == StudioShape.Story

    drawRect(b.bg, size = Size(w, h))
    boldArt(b, w, h)

    // the card, with a solid edge under it so it reads thick
    val depth = 28f
    val left = 84f
    val right = w - 84f - depth
    val top = if (story) 330f else if (spec.shape == StudioShape.Square) 140f else 160f
    val bottom = h - (if (story) 360f else 150f)
    val radius = CornerRadius(60f)
    val card = Size(right - left, bottom - top)
    var d = depth
    while (d > 0f) {
        drawRoundRect(Line, Offset(left + d, top + d), card, radius)
        d -= 2f
    }
    drawRoundRect(b.card, Offset(left, top), card, radius)
    drawRoundRect(Line, Offset(left, top), card, radius, style = Stroke(10f))

    // sparkles hanging off two corners
    sparkle(Offset(right - 20f, top - 6f), 58f, b.pop)
    sparkle(Offset(left + 12f, bottom + 10f), 40f, Color.White)

    // the words
    val pad = 78f
    val textLeft = left + pad
    val textWidth = (card.width - pad * 2).toInt()
    val fixed = Constraints(minWidth = textWidth, maxWidth = textWidth)
    val align = if (spec.centred) TextAlign.Center else TextAlign.Start

    val sticker = measurer.measure(
        reference.uppercase(),
        TextStyle(color = Line, fontFamily = PkFonts.utility, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = .06.em),
        maxLines = 1, softWrap = false,
    )
    val mark = measurer.measure(
        "PRAYERKEY",
        TextStyle(color = Line.copy(alpha = .7f), fontFamily = PkFonts.utility, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, letterSpacing = .3.em),
        maxLines = 1, softWrap = false,
    )

    val roomTop = top + 120f
    val roomBottom = bottom - 130f
    val room = roomBottom - roomTop
    val base = when (spec.shape) {
        StudioShape.Square -> 100f
        StudioShape.Portrait -> 112f
        StudioShape.Story -> 120f
    } * spec.size.scale
    val leading = when (spec.font) {
        StudioFont.Sans -> 1.14f
        StudioFont.Display -> 1.2f
        StudioFont.Book -> 1.28f
    }
    fun style(px: Float) = TextStyle(
        color = Line,
        fontFamily = spec.font.family,
        fontWeight = when (spec.font) {
            StudioFont.Sans -> FontWeight.Black
            StudioFont.Display -> FontWeight.ExtraBold
            StudioFont.Book -> FontWeight.Bold
        },
        fontStyle = if (spec.font == StudioFont.Book) FontStyle.Italic else FontStyle.Normal,
        fontSize = px.sp, lineHeight = (px * leading).sp, textAlign = align,
        letterSpacing = if (spec.font == StudioFont.Sans) (-.025f).em else 0.em,
    )
    val clean = verse.replace(Regex("\\s+"), " ").trim()
    var px = base
    var body: TextLayoutResult = measurer.measure(clean, style(px), constraints = fixed)
    while (body.size.height > room && px > 26f) {
        px = max(26f, px - 2f)
        body = measurer.measure(clean, style(px), constraints = fixed)
    }
    if (body.size.height > room) {
        val lines = max(1, (room / (px * leading)).toInt())
        body = measurer.measure(clean, style(px), overflow = TextOverflow.Ellipsis, maxLines = lines, constraints = fixed)
    }
    val y = roomTop + (room - body.size.height) / 2f

    // a highlighter swipe behind the last line
    if (body.lineCount > 0) {
        val n = body.lineCount - 1
        val l = body.getLineLeft(n)
        val r = body.getLineRight(n)
        val lt = body.getLineTop(n)
        val lb = body.getLineBottom(n)
        val lh = lb - lt
        if (r > l) {
            drawRoundRect(
                b.pop,
                Offset(textLeft + l - 14f, y + lt + lh * .5f),
                Size(r - l + 28f, lh * .42f),
                CornerRadius(12f),
            )
        }
    }
    drawText(body, topLeft = Offset(textLeft, y))

    // the reference on a tilted sticker over the card's top edge
    val sw = sticker.size.width + 68f
    val sh = sticker.size.height + 34f
    val sx = if (spec.centred) left + (card.width - sw) / 2f else left + 64f
    val sy = top - sh / 2f
    rotate(-4f, pivot = Offset(sx + sw / 2f, sy + sh / 2f)) {
        val pill = CornerRadius(sh / 2f)
        drawRoundRect(Line, Offset(sx + 8f, sy + 10f), Size(sw, sh), pill)
        drawRoundRect(b.pop, Offset(sx, sy), Size(sw, sh), pill)
        drawRoundRect(Line, Offset(sx, sy), Size(sw, sh), pill, style = Stroke(7f))
        drawText(sticker, topLeft = Offset(sx + 34f, sy + 17f))
    }

    // the mark, inside the card at the foot
    val markX = if (spec.centred) left + (card.width - mark.size.width) / 2f else textLeft
    drawText(mark, topLeft = Offset(markX, bottom - 78f - mark.size.height / 2f))
}

/** Four-pointed sparkle with a black outline. */
private fun DrawScope.sparkle(c: Offset, r: Float, fill: Color) {
    val k = r * .2f
    val p = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticTo(c.x + k, c.y - k, c.x + r, c.y)
        quadraticTo(c.x + k, c.y + k, c.x, c.y + r)
        quadraticTo(c.x - k, c.y + k, c.x - r, c.y)
        quadraticTo(c.x - k, c.y - k, c.x, c.y - r)
        close()
    }
    drawPath(p, fill)
    drawPath(p, Line, style = Stroke(6f))
}

private fun DrawScope.boldArt(b: StudioBold, w: Float, h: Float) {
    val soft = Color.White.copy(alpha = if (b.bg.luminance() < .3f) .10f else .22f)
    clipRect(0f, 0f, w, h) {
        when (b.art) {
            BoldArt.Rays -> {
                val c = Offset(w / 2f, h * .45f)
                val far = max(w, h) * 1.2f
                val count = 18
                for (i in 0 until count step 1) {
                    if (i % 2 == 1) continue
                    val a0 = 2 * PI * i / count
                    val a1 = 2 * PI * (i + 1) / count
                    val p = Path().apply {
                        moveTo(c.x, c.y)
                        lineTo(c.x + (far * cos(a0)).toFloat(), c.y + (far * sin(a0)).toFloat())
                        lineTo(c.x + (far * cos(a1)).toFloat(), c.y + (far * sin(a1)).toFloat())
                        close()
                    }
                    drawPath(p, soft)
                }
            }
            BoldArt.Dots -> {
                val step = 56f
                var y = step / 2f
                var row = 0
                while (y < h) {
                    var x = if (row % 2 == 0) step / 2f else step
                    while (x < w) {
                        drawCircle(Line.copy(alpha = .16f), 7f, Offset(x, y))
                        x += step
                    }
                    y += step; row++
                }
            }
            BoldArt.Blobs -> {
                listOf(
                    Triple(Offset(w * .94f, h * .06f), w * .34f, b.pop),
                    Triple(Offset(w * .02f, h * .9f), w * .3f, Color.White),
                    Triple(Offset(w * .86f, h * .96f), w * .12f, b.card),
                ).forEach { (o, r, col) ->
                    drawCircle(col, r, o)
                    drawCircle(Line, r, o, style = Stroke(9f))
                }
            }
            BoldArt.Stripes -> {
                rotate(-30f, pivot = Offset(w / 2f, h / 2f)) {
                    val span = max(w, h) * 1.6f
                    var x = -span / 2f
                    while (x < w + span / 2f) {
                        drawRect(soft, Offset(x, -span / 2f), Size(34f, h + span))
                        x += 96f
                    }
                }
            }
        }
    }
}

private fun Color.luminance(): Float = .2126f * red + .7152f * green + .0722f * blue
