package com.prayerkey.manna.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntSize
import com.prayerkey.manna.platform.ioDispatcher
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.rememberResourceEnvironment
import kotlin.math.roundToInt

/**
 * The last few pictures decoded, so coming back to Home is instant. Small on
 * purpose: each full picture is several megabytes once decoded.
 */
private object SoftImages {
    private const val KEEP = 14
    private val kept = LinkedHashMap<DrawableResource, ImageBitmap>()
    fun get(res: DrawableResource): ImageBitmap? = kept.remove(res)?.also { kept[res] = it }
    fun put(res: DrawableResource, image: ImageBitmap) {
        kept.remove(res)
        kept[res] = image
        while (kept.size > KEEP) kept.remove(kept.keys.first())
    }
}

/**
 * Like painterResource, but the picture is decoded away from the main
 * thread and fades in when ready, so a long page of pictures does not
 * hold the first frame back.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun softPainter(res: DrawableResource): Painter {
    val environment = rememberResourceEnvironment()
    val already = remember(res) { SoftImages.get(res) }
    val image by produceState(already, res) {
        if (value == null) {
            value = withContext(ioDispatcher) {
                runCatching { getDrawableResourceBytes(environment, res).decodeToImageBitmap() }.getOrNull()
            }?.also { SoftImages.put(res, it) }
        }
    }
    val alpha by animateFloatAsState(
        if (image != null) 1f else 0f,
        if (already != null) snap() else tween(320),
    )
    return remember(image, alpha) { image?.let { FadingPainter(it, alpha) } ?: NothingYet }
}

private object NothingYet : Painter() {
    override val intrinsicSize: Size = Size.Unspecified
    override fun DrawScope.onDraw() = Unit
}

private class FadingPainter(private val image: ImageBitmap, private val fade: Float) : Painter() {
    override val intrinsicSize: Size = Size(image.width.toFloat(), image.height.toFloat())
    override fun DrawScope.onDraw() {
        drawImage(
            image,
            srcSize = IntSize(image.width, image.height),
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            alpha = fade,
        )
    }
}
