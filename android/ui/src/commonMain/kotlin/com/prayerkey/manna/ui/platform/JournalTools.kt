package com.prayerkey.manna.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.ImageBitmap
import com.prayerkey.manna.platform.PlatformContext

/**
 * The journal's studio: what a page can hold beyond typed words.
 *
 * Voice notes kept as recordings, drawings, text read out of a photo, the
 * place a page was written and the map those places make. Android installs
 * the real tools at launch (see MainActivity); a platform that has not yet
 * built them keeps [NoJournalTools], and the buttons that need them hide.
 */
interface JournalTools {
    /** False hides the tools on a platform that has none yet. */
    val available: Boolean

    fun recorder(context: PlatformContext): VoiceRecorder?
    fun player(context: PlatformContext, address: String): ClipPlayer?

    /** Keeps a drawing (PNG) with the journal; returns its address. */
    fun keepImage(context: PlatformContext, png: ByteArray): String?

    /** The words printed in a photo, read on the phone. Null when none were found. */
    suspend fun readText(context: PlatformContext, address: String): String?

    /** Where the phone is now, as a short place name and its coordinates. */
    suspend fun here(context: PlatformContext): Pair<String, Spot>?

    /** Coordinates for a place name a person typed; remembered after the first look-up. */
    suspend fun locate(context: PlatformContext, place: String): Spot?

    /** One square of the map at zoom [z]. */
    suspend fun tile(context: PlatformContext, z: Int, x: Int, y: Int): ImageBitmap?

    @Composable fun rememberLocationAsk(onResult: (Boolean) -> Unit): PermissionRequest

    /** Opens the camera; hands back the photo's address, or null if cancelled. */
    @Composable fun rememberCamera(onShot: (String?) -> Unit): Launcher
}

data class Spot(val lat: Double, val lng: Double)

/** A voice note being recorded. [level] is the loudness right now, 0 to 1. */
interface VoiceRecorder {
    fun start(): Boolean
    fun level(): Float
    /** Ends the recording and returns its address, or null if nothing was kept. */
    fun stop(): String?
    fun cancel()
}

/** Plays a voice note kept on a page. Times are milliseconds. */
interface ClipPlayer {
    val duration: Int
    val position: Int
    val playing: Boolean
    fun play()
    fun pause()
    fun seek(ms: Int)
    fun onDone(block: () -> Unit)
    fun release()
}

object NoJournalTools : JournalTools {
    override val available = false
    override fun recorder(context: PlatformContext): VoiceRecorder? = null
    override fun player(context: PlatformContext, address: String): ClipPlayer? = null
    override fun keepImage(context: PlatformContext, png: ByteArray): String? = null
    override suspend fun readText(context: PlatformContext, address: String): String? = null
    override suspend fun here(context: PlatformContext): Pair<String, Spot>? = null
    override suspend fun locate(context: PlatformContext, place: String): Spot? = null
    override suspend fun tile(context: PlatformContext, z: Int, x: Int, y: Int): ImageBitmap? = null
    @Composable override fun rememberLocationAsk(onResult: (Boolean) -> Unit): PermissionRequest =
        object : PermissionRequest { override fun granted() = false; override fun request() = onResult(false) }
    @Composable override fun rememberCamera(onShot: (String?) -> Unit): Launcher = Launcher { onShot(null) }
}

/** Something another app shared into PrayerKey, waiting to become a page. */
data class SharedIn(val text: String, val media: List<String>)

object Journals {
    var tools: JournalTools = NoJournalTools
    /** Set when another app shares into the journal; the Journal opens a page with it. */
    val incoming = mutableStateOf<SharedIn?>(null)

    /** Voice notes are kept as .m4a; everything else on a page is a photo or a file. */
    fun isVoiceNote(address: String) = address.endsWith(".m4a") || address.contains("/journal_audio/")
}
