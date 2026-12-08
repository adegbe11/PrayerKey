package com.prayerkey.manna.ui.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.prayerkey.manna.platform.PlatformContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.coroutines.resume

/** The journal studio on Android: MediaRecorder, ML Kit, Geocoder and map squares from OpenStreetMap. */
object AndroidJournalTools : JournalTools {
    override val available = true

    private fun folder(context: Context, name: String) = File(context.filesDir, name).apply { mkdirs() }
    private fun addressOf(context: Context, file: File): String =
        FileProvider.getUriForFile(context, "${context.packageName}.files", file).toString()

    // ---- voice notes ----

    override fun recorder(context: PlatformContext): VoiceRecorder = object : VoiceRecorder {
        private var recorder: MediaRecorder? = null
        private var file: File? = null
        private var startedAt = 0L

        override fun start(): Boolean = runCatching {
            val target = File(folder(context, "journal_audio"), "voice-${System.currentTimeMillis()}.m4a")
            val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(96_000)
            r.setAudioSamplingRate(44_100)
            r.setOutputFile(target.absolutePath)
            r.prepare(); r.start()
            recorder = r; file = target; startedAt = System.currentTimeMillis()
            true
        }.getOrElse { cancel(); false }

        override fun level(): Float = runCatching { (recorder?.maxAmplitude ?: 0) / 32767f }.getOrDefault(0f)

        override fun stop(): String? {
            val r = recorder ?: return null
            val ok = runCatching { r.stop() }.isSuccess
            runCatching { r.release() }
            recorder = null
            val f = file ?: return null
            // under a second is a stray tap, not a note
            return if (ok && System.currentTimeMillis() - startedAt > 900 && f.length() > 0) addressOf(context, f)
            else { f.delete(); null }
        }

        override fun cancel() {
            runCatching { recorder?.stop() }; runCatching { recorder?.release() }
            recorder = null; file?.delete(); file = null
        }
    }

    override fun player(context: PlatformContext, address: String): ClipPlayer? = runCatching {
        val mp = MediaPlayer().apply { setDataSource(context, Uri.parse(address)); prepare() }
        object : ClipPlayer {
            override val duration get() = runCatching { mp.duration }.getOrDefault(0)
            override val position get() = runCatching { mp.currentPosition }.getOrDefault(0)
            override val playing get() = runCatching { mp.isPlaying }.getOrDefault(false)
            override fun play() = mp.start()
            override fun pause() { if (playing) mp.pause() }
            override fun seek(ms: Int) = mp.seekTo(ms)
            override fun onDone(block: () -> Unit) = mp.setOnCompletionListener { block() }
            override fun release() = mp.release()
        }
    }.getOrNull()

    // ---- drawings and photos ----

    override fun keepImage(context: PlatformContext, png: ByteArray): String? = runCatching {
        val file = File(folder(context, "journal_media"), "drawing-${System.currentTimeMillis()}.png")
        file.writeBytes(png)
        addressOf(context, file)
    }.getOrNull()

    /** Copies something another app shared, whose permission ends when that app's task does. */
    fun keepCopy(context: Context, uri: Uri): String? = runCatching {
        val type = context.contentResolver.getType(uri).orEmpty()
        val ext = when {
            type.startsWith("image/png") -> "png"
            type.startsWith("image/") -> "jpg"
            type.startsWith("video/") -> "mp4"
            type.startsWith("audio/") -> "m4a"
            type == "application/pdf" -> "pdf"
            else -> "bin"
        }
        val file = File(folder(context, "journal_media"), "shared-${System.nanoTime()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } } ?: return null
        addressOf(context, file)
    }.getOrNull()

    override suspend fun readText(context: PlatformContext, address: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val image = InputImage.fromFilePath(context, Uri.parse(address))
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            suspendCancellableCoroutine<String?> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { cont.resume(it.text.trim().ifBlank { null }) }
                    .addOnFailureListener { cont.resume(null) }
            }.also { recognizer.close() }
        }.getOrNull()
    }

    @Composable
    override fun rememberCamera(onShot: (String?) -> Unit): Launcher {
        val context = LocalContext.current
        val callback = rememberUpdatedState(onShot)
        val pending = remember { arrayOfNulls<File>(1) }
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
            val file = pending[0]
            callback.value(if (ok && file != null && file.length() > 0) addressOf(context, file) else { file?.delete(); null })
        }
        return remember(launcher) {
            Launcher {
                val file = File(folder(context, "journal_media"), "photo-${System.currentTimeMillis()}.jpg")
                pending[0] = file
                runCatching { launcher.launch(Uri.parse(addressOf(context, file))) }.onFailure { callback.value(null) }
            }
        }
    }

    // ---- places ----

    private fun places(context: Context) = context.getSharedPreferences("journal_places", Context.MODE_PRIVATE)

    private fun keepPlace(context: Context, name: String, spot: Spot) {
        places(context).edit().putString(name.trim().lowercase(Locale.ROOT), "${spot.lat},${spot.lng}").apply()
    }

    @Composable
    override fun rememberLocationAsk(onResult: (Boolean) -> Unit): PermissionRequest {
        val context = LocalContext.current
        val callback = rememberUpdatedState(onResult)
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { callback.value(it) }
        return remember(launcher) {
            object : PermissionRequest {
                override fun granted() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                override fun request() { if (granted()) callback.value(true) else launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun here(context: PlatformContext): Pair<String, Spot>? = withContext(Dispatchers.IO) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return@withContext null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        val recent = providers.mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
            ?.takeIf { System.currentTimeMillis() - it.time < 30 * 60_000L }
        val fix: Location = recent ?: (if (Build.VERSION.SDK_INT >= 30 && providers.isNotEmpty()) withTimeoutOrNull(10_000) {
            suspendCancellableCoroutine<Location?> { cont ->
                runCatching {
                    manager.getCurrentLocation(providers.first(), null, ContextCompat.getMainExecutor(context)) { cont.resume(it) }
                }.onFailure { cont.resume(null) }
            }
        } else null) ?: providers.firstNotNullOfOrNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            ?: return@withContext null
        val spot = Spot(fix.latitude, fix.longitude)
        @Suppress("DEPRECATION")
        val name = runCatching {
            Geocoder(context, Locale.getDefault()).getFromLocation(spot.lat, spot.lng, 1)?.firstOrNull()?.let { a ->
                listOfNotNull(a.locality ?: a.subAdminArea ?: a.adminArea, a.countryName).distinct().joinToString(", ")
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: String.format(Locale.ROOT, "%.3f, %.3f", spot.lat, spot.lng)
        keepPlace(context, name, spot)
        name to spot
    }

    override suspend fun locate(context: PlatformContext, place: String): Spot? = withContext(Dispatchers.IO) {
        val key = place.trim().lowercase(Locale.ROOT)
        if (key.isEmpty()) return@withContext null
        places(context).getString(key, null)?.let { saved ->
            if (saved == "none") return@withContext null
            val (a, b) = saved.split(',').map(String::toDouble); return@withContext Spot(a, b)
        }
        // "6.524, 3.379" is already a place
        Regex("""^(-?\d+(\.\d+)?),\s*(-?\d+(\.\d+)?)$""").find(key)?.let {
            return@withContext Spot(it.groupValues[1].toDouble(), it.groupValues[3].toDouble())
        }
        if (!Geocoder.isPresent()) return@withContext null
        @Suppress("DEPRECATION")
        val found = runCatching { Geocoder(context, Locale.getDefault()).getFromLocationName(place, 1)?.firstOrNull() }.getOrNull()
        if (found == null) { places(context).edit().putString(key, "none").apply(); return@withContext null }
        Spot(found.latitude, found.longitude).also { keepPlace(context, place, it) }
    }

    // ---- the map ----

    private val tiles = LruCache<String, ImageBitmap>(96)

    override suspend fun tile(context: PlatformContext, z: Int, x: Int, y: Int): ImageBitmap? {
        val key = "$z-$x-$y"
        tiles.get(key)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                // kept on the phone, so a place is fetched once and the map opens offline after
                val file = File(File(context.cacheDir, "map_tiles_osm").apply { mkdirs() }, "$key.png")
                if (!file.exists() || file.length() == 0L) {
                    val connection = URL("https://tile.openstreetmap.org/$z/$x/$y.png").openConnection() as HttpURLConnection
                    // OpenStreetMap asks every app to name itself
                    connection.setRequestProperty("User-Agent", "PrayerKey/3.5 (Android journal map; +https://prayerkey.com)")
                    connection.connectTimeout = 8000; connection.readTimeout = 8000
                    connection.inputStream.use { input -> file.outputStream().use { input.copyTo(it) } }
                }
                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()?.also { tiles.put(key, it) }
            }.getOrNull()
        }
    }
}
