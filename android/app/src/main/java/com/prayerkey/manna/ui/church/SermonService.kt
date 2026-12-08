package com.prayerkey.manna.ui.church

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import com.prayerkey.manna.MainActivity
import com.prayerkey.manna.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Keeps listening with the screen off and the phone in a pocket.
 *
 * A plain composable cannot do this — Android throttles the mic and kills
 * background work the moment the activity stops. A foreground service with
 * a microphone type and a wake lock is the only way the promise holds for a
 * whole service.
 *
 * State lives in the companion object so the UI can come and go (rotate,
 * background, return) while the sermon keeps recording underneath.
 */
class SermonService : Service() {

    private var recognizer: SermonRecognizer? = null
    private var capture: SermonCaptureEngine? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        /* A null intent is the system restarting us on its own, with nobody
           on the screen. From Android 15 a microphone service started that way
           is not allowed to start at all, so there is nothing to do but stop.
           Listening is a thing a person begins, in Church, by tapping Start. */
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        when (intent.action) {
            ACTION_STOP -> { stopListening(); return START_NOT_STICKY }
            else -> startListening()
        }
        /* Not sticky: if the system kills this, the sermon is over. Asking to
           be restarted would mean starting a microphone service unattended. */
        return START_NOT_STICKY
    }

    private fun startListening() {
        if (_listening.value) return

        /* Even from the foreground this can be refused - a race with the app
           going to background, a device policy, a manufacturer rule. Refused
           is not a crash: the service stops and Church shows its Start button
           again. */
        try {
            startForeground(NOTIFICATION_ID, buildNotification(0))
        } catch (e: Exception) {
            android.util.Log.w("SermonService", "foreground start refused", e)
            _listening.value = false
            stopSelf()
            return
        }

        wakeLock = (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "manna:sermon")
            .apply { runCatching { acquire(4 * 60 * 60 * 1000L) } }   // hard ceiling, never leaks

        _startedAt.value = System.currentTimeMillis()
        /* A fresh sermon starts from nothing. Segments were never cleared
           here, so a note left without Save or Discard carried its whole
           transcript into the next Sunday's. */
        _segments.value = emptyList()
        _audioPath.value = ""
        _chunks.value = emptyList()
        _references.value = emptyList()
        _partial.value = ""
        _listening.value = true

        /* Which ear listens.

           The phone's own offline model, whenever it can: it records the whole
           service while it writes, so nothing falls between sentences, the
           screen can be off in a pocket, there is no signal needed, nothing
           leaves the phone, and the recording can be read again later. It is
           English only, and needs its one-time download.

           Otherwise the phone's speech service (Google's on most phones), which
           covers every other language. It stops and restarts at each sentence
           and usually works online, so it is the fallback, not the default. */
        val language = _language.value
        val english = language.isBlank() || language.lowercase().startsWith("en")
        val offline = english && SpeechModel.isInstalled(this, SpeechModel.Kind.Speech)
        if (offline) { startCapture(); return }

        val systemRecognizer = SermonRecognizer(
            context = this,
            language = _language.value,
            onChunk = { text ->
                val end = System.currentTimeMillis() - _startedAt.value
                val segment = SermonSegment(
                    startMs = _segments.value.lastOrNull()?.endMs ?: 0L,
                    endMs = end.coerceAtLeast(0L),
                    text = text,
                )
                _segments.value = _segments.value + segment
                _chunks.value = _chunks.value + segment.text
                _partial.value = ""
                harvestReferences(segment.text)
                // written down as it goes, so a crash keeps what was heard
                SermonSessionStore.save(SermonSessionStore.fileFor(this, _startedAt.value), "", _startedAt.value, "recording", _segments.value)
            },
            onPartial = { _partial.value = it },
            onStatus = { _status.value = it },
        )
        if (systemRecognizer.available) {
            recognizer = systemRecognizer.also { it.start() }
        } else {
            // no speech service at all: record, so the sermon can be read later
            systemRecognizer.destroy()
            startCapture()
        }
    }

    private fun startCapture() {
            capture = SermonCaptureEngine(
                context = this,
                onSegment = { segment ->
                    _segments.value = _segments.value + segment
                    _chunks.value = _chunks.value + segment.text
                    _partial.value = ""
                    harvestReferences(segment.text)
                },
                onPartial = { _partial.value = it },
                onStatus = { _status.value = it },
            ).also { it.start(_startedAt.value) }
            /* Known from the first second, not only after stop. Church reads
               it as End is pressed, before the stop has been delivered, so
               set only in stop() every note was saved without its recording
               and "Improve this transcript" had nothing to work from. */
            capture?.let { c -> runCatching { _audioPath.value = c.audioFile.absolutePath } }
    }

    /**
     * Reference scanning runs per finished chunk — not per partial result.
     * Partials fire many times a second; scanning those would burn battery
     * for nothing and re-report the same verse over and over.
     */
    private fun harvestReferences(chunk: String) {
        val hits = ReferenceDetector.scan(chunk)
        if (hits.isEmpty()) return
        val existing = _references.value
        val fresh = hits.map { it.reference }.filter { ref -> existing.none { it.reference == ref } }
        if (fresh.isEmpty()) return
        val now = System.currentTimeMillis()
        _references.value = existing + fresh.map { Caught(it, now) }
        notifyManager().notify(NOTIFICATION_ID, buildNotification(_references.value.size))
    }

    private fun stopListening() {
        if (recognizer != null) SermonSessionStore.complete(this, _startedAt.value)
        recognizer?.destroy()
        recognizer = null
        capture?.stop(_startedAt.value)
        _audioPath.value = capture?.audioFile?.absolutePath.orEmpty()
        capture = null
        runCatching { wakeLock?.takeIf { it.isHeld }?.release() }
        wakeLock = null
        _listening.value = false
        _partial.value = ""
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(STOP_FOREGROUND_REMOVE)
        else @Suppress("DEPRECATION") stopForeground(true)
        stopSelf()
    }

    override fun onDestroy() {
        recognizer?.destroy()
        recognizer = null
        capture?.stop(_startedAt.value)
        _audioPath.value = capture?.audioFile?.absolutePath.orEmpty()
        capture = null
        runCatching { wakeLock?.takeIf { it.isHeld }?.release() }
        _listening.value = false
        super.onDestroy()
    }

    private fun notifyManager() = getSystemService(NotificationManager::class.java)

    private fun buildNotification(caught: Int): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notifyManager().createNotificationChannel(
                NotificationChannel(CHANNEL, "Church listening", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Sermon notes in progress"
                    setShowBadge(false)
                },
            )
        }
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, SermonService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL)
            .setContentTitle("Taking your notes")
            .setContentText(if (caught == 0) "Listening for scripture" else "$caught scriptures caught")
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF6200ED.toInt())
            .setContentIntent(open)
            .setOngoing(true)
            .setUsesChronometer(true)
            .setWhen(_startedAt.value.takeIf { it > 0 } ?: System.currentTimeMillis())
            .addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "End service", stop).build())
            .build()
    }

    /* Caught is shared (SermonEngine.kt), so the shared Church screen reads it directly. */

    companion object {
        private const val CHANNEL = "manna.church"
        private const val NOTIFICATION_ID = 4201
        const val ACTION_STOP = "com.prayerkey.manna.STOP_SERMON"

        private val _listening = MutableStateFlow(false)
        val listening = _listening.asStateFlow()
        private val _chunks = MutableStateFlow<List<String>>(emptyList())
        val chunks = _chunks.asStateFlow()
        private val _segments = MutableStateFlow<List<SermonSegment>>(emptyList())
        val segments = _segments.asStateFlow()
        private val _references = MutableStateFlow<List<Caught>>(emptyList())
        val references = _references.asStateFlow()
        private val _partial = MutableStateFlow("")
        val partial = _partial.asStateFlow()
        private val _status = MutableStateFlow("Ready")
        val status = _status.asStateFlow()
        private val _audioPath = MutableStateFlow("")
        val audioPath = _audioPath.asStateFlow()
        private val _startedAt = MutableStateFlow(0L)
        val startedAt = _startedAt.asStateFlow()
        private val _language = MutableStateFlow("")
        val language = _language.asStateFlow()

        /** Set before start(); the recogniser reads it when it spins up. */
        fun setLanguage(tag: String) { _language.value = tag }

        /** Chunks joined with a separator the arranger treats as a full stop. */
        fun transcript(context: Context): String {
            /* The sentence still being spoken when End is pressed has not
               become a segment yet; without it every note lost its last line. */
            val tail = _partial.value.trim()
            val all = if (tail.isEmpty()) _segments.value else _segments.value + SermonSegment(
                startMs = _segments.value.lastOrNull()?.endMs ?: 0L,
                endMs = (System.currentTimeMillis() - _startedAt.value).coerceAtLeast(0L),
                text = tail,
            )
            return SermonCleanup.clean(context, all)
        }

        fun elapsedMinutes(): Int {
            val started = _startedAt.value
            if (started == 0L) return 0
            return (((System.currentTimeMillis() - started) / 60_000L).toInt()).coerceAtLeast(1)
        }

        fun start(context: Context) {
            val intent = Intent(context, SermonService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        }

        fun stop(context: Context) {
            // marked done now: the note is being saved this moment, so it must
            // never come back as "unfinished" if the service dies before it stops
            _startedAt.value.takeIf { it > 0 }?.let { SermonSessionStore.complete(context, it) }
            context.startService(Intent(context, SermonService::class.java).setAction(ACTION_STOP))
        }

        /** Sermons the app was still recording when it was stopped, newest first. */
        fun unfinished(context: Context): List<SermonSessionStore.Unfinished> =
            if (_listening.value) emptyList() else SermonSessionStore.unfinished(context)

        /** Clears the finished session once its note has been saved. */
        fun reset() {
            _chunks.value = emptyList()
            _segments.value = emptyList()
            _references.value = emptyList()
            _partial.value = ""
            _startedAt.value = 0L
            _audioPath.value = ""
        }
    }
}
