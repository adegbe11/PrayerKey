package com.prayerkey.manna.ui.church

import android.annotation.SuppressLint
import android.content.Context
import android.media.*
import org.json.JSONObject
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/** One AudioRecord, two consumers: Vosk live captions and AAC durable master. */
class SermonCaptureEngine(
    context: Context,
    private val onSegment: (SermonSegment) -> Unit,
    private val onPartial: (String) -> Unit,
    private val onStatus: (String) -> Unit,
) {
    private val app = context.applicationContext
    private val running = AtomicBoolean(false)
    private var audioRecord: AudioRecord? = null
    private var codec: MediaCodec? = null
    /* The recording is written as a raw AAC stream (ADTS), one framed packet
       at a time, rather than through MediaMuxer into an MP4. An MP4 is only
       playable once stop() writes its index at the end, so a phone that died
       mid-sermon left an hour of audio nobody could open. Every ADTS frame
       stands on its own: whatever reached the disk plays. */
    private var out: java.io.FileOutputStream? = null
    private var capture: Thread? = null
    private var samples = 0L
    private var segmentStart = 0L
    /* Set from the loader thread once the model is open, read by the capture
       thread on every buffer. */
    @Volatile private var speech: SpeechEngine? = null
    private var loader: Thread? = null
    lateinit var audioFile: File
        private set
    val segments = mutableListOf<SermonSegment>()

    @SuppressLint("MissingPermission")
    fun start(startedAt: Long) {
        if (!running.compareAndSet(false, true)) return
        val dir = SermonSessionStore.directory(app)
        audioFile = File(dir, "sermon_${startedAt}.aac")
        prepareEncoder()
        val min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        audioRecord = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(min, 32_000))
        if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) { running.set(false); onStatus("Microphone could not be opened"); return }
        SermonSessionStore.write(audioFile, startedAt, "recording", segments)
        audioRecord?.startRecording()
        onStatus("Recording")
        capture = thread(name = "sermon-capture", isDaemon = true) { captureLoop(startedAt) }
        /* The model is 70 MB and took seconds to open. Opened here on the
           main thread it froze the app - Android showed "isn't responding"
           before a word was heard. It loads beside the recording instead; the
           recording has started, and the words begin once it is ready. */
        loader = thread(name = "sermon-speech", isDaemon = true) {
            prepareSpeech()
            if (speech != null && running.get()) onStatus("Listening")
        }
    }

    fun stop(startedAt: Long) {
        if (!running.compareAndSet(true, false)) return

        /* Wait for the capture thread before touching the encoder.
           Without this it kept calling queueInputBuffer while stop() was
           already tearing the MediaCodec down, and the thread died with
           "queueInputBuffer() is valid only at Executing states; currently
           during stop()". Clearing `running` is not enough on its own — the
           thread can be blocked inside a 3200-byte read at that moment and
           feeds one more buffer after it returns. Stopping the microphone
           first unblocks that read, and the join makes the ordering certain. */
        runCatching { audioRecord?.stop() }
        runCatching { capture?.join(1_500) }
        // a model still opening must finish before it is finished and released
        runCatching { loader?.join(10_000) }
        loader = null
        capture = null
        runCatching { audioRecord?.release() }; audioRecord = null
        drainEncoder(endOfStream = true)
        runCatching { codec?.stop() }; runCatching { codec?.release() }; codec = null
        runCatching { out?.flush(); out?.fd?.sync() }
        runCatching { out?.close() }; out = null
        /* Whatever was still being spoken when End was pressed. Without this
           the last sentence of every sermon was lost. */
        speech?.finish()?.let { tail ->
            synchronized(segments) { segments += SermonSegment(segmentStart, samples * 1000L / RATE, tail) }
        }
        runCatching { speech?.release() }; speech = null
        SermonSessionStore.write(audioFile, startedAt, "complete", segments)
        onStatus("Recording saved")
    }

    private fun captureLoop(startedAt: Long) {
        val pcm = ByteArray(3200)
        while (running.get()) {
            val count = audioRecord?.read(pcm, 0, pcm.size, AudioRecord.READ_BLOCKING) ?: break
            if (count <= 0) continue
            feedEncoder(pcm, count)
            val now = samples * 1000L / RATE
            speech?.let { engine ->
                engine.accept(pcm, count, onPartial)?.let { text ->
                    val segment = SermonSegment(segmentStart, now, text)
                    synchronized(segments) {
                        segments += segment
                        SermonSessionStore.write(audioFile, startedAt, "recording", segments)
                    }
                    segmentStart = now
                    onSegment(segment)
                }
            }
            samples += count / 2
            // every ~10 s, push what's written to the disk itself
            if (samples % (RATE * 10) < count / 2) runCatching { out?.flush(); out?.fd?.sync() }
        }
    }

    /**
     * Opens the offline recogniser, if the model has been installed.
     *
     * This used to test `exists() && list() not empty`, which passes for a
     * directory left behind by an interrupted unzip — and `Model()` on a
     * partial model dies in native code. [VoskModel.isInstalled] checks for the
     * subfolders Vosk actually reads.
     */
    private fun prepareSpeech() {
        if (!SpeechModel.isInstalled(app, SpeechModel.Kind.Speech)) return
        speech = runCatching { SpeechEngine.open(SpeechModel.directory(app, SpeechModel.Kind.Speech)) }.getOrNull()
    }

    private fun prepareEncoder() {
        codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
            configure(MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, RATE, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 64_000); setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
            }, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE); start()
        }
        out = java.io.FileOutputStream(audioFile)
    }

    private fun feedEncoder(bytes: ByteArray, count: Int) {
        // the encoder is gone the moment stop() runs; never queue into it after
        if (!running.get()) return
        var offset = 0
        while (offset < count) {
            val index = codec?.dequeueInputBuffer(10_000) ?: -1
            if (index < 0) { drainEncoder(false); continue }
            val input = codec!!.getInputBuffer(index) ?: continue
            input.clear(); val amount = minOf(input.remaining(), count - offset); input.put(bytes, offset, amount)
            codec!!.queueInputBuffer(index, 0, amount, samples * 1_000_000L / RATE, 0); offset += amount
            drainEncoder(false)
        }
    }

    private fun drainEncoder(endOfStream: Boolean) {
        if (endOfStream) codec?.let { c -> c.dequeueInputBuffer(10_000).takeIf { it >= 0 }?.let { c.queueInputBuffer(it, 0, 0, samples * 1_000_000L / RATE, MediaCodec.BUFFER_FLAG_END_OF_STREAM) } }
        val info = MediaCodec.BufferInfo()
        while (true) {
            val index = codec?.dequeueOutputBuffer(info, if (endOfStream) 10_000 else 0) ?: break
            when {
                index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> Unit
                index >= 0 -> {
                    val config = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
                    if (info.size > 0 && !config) codec!!.getOutputBuffer(index)?.let { buffer ->
                        val frame = ByteArray(info.size)
                        buffer.position(info.offset); buffer.get(frame, 0, info.size)
                        runCatching { out?.write(adtsHeader(info.size)); out?.write(frame) }
                    }
                    codec!!.releaseOutputBuffer(index, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                }
                else -> break
            }
        }
    }

    /** Seven bytes before each AAC frame: AAC-LC, 16 kHz (index 8), mono. */
    private fun adtsHeader(payload: Int): ByteArray {
        val length = payload + 7
        val profile = 2; val rateIndex = 8; val channels = 1
        return byteArrayOf(
            0xFF.toByte(), 0xF1.toByte(),
            (((profile - 1) shl 6) or (rateIndex shl 2) or (channels shr 2)).toByte(),
            (((channels and 3) shl 6) or (length shr 11)).toByte(),
            ((length and 0x7FF) shr 3).toByte(),
            (((length and 7) shl 5) or 0x1F).toByte(),
            0xFC.toByte(),
        )
    }

    companion object { private const val RATE = 16_000 }
}
