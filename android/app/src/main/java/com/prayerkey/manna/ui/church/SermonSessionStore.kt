package com.prayerkey.manna.ui.church

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * A sermon in progress, written down as it goes.
 *
 * Every finished sentence rewrites this file, so if the phone dies, the app is
 * killed or the battery runs out halfway through, what was heard is still on
 * the phone. Church offers it back the next time it opens (see
 * [unfinished]); a session that ended normally is marked "complete".
 */
object SermonSessionStore {
    fun directory(context: Context) = File(context.filesDir, "sermons").apply { mkdirs() }
    fun metadataFor(audio: File) = File(audio.parentFile, audio.nameWithoutExtension + ".json")
    fun fileFor(context: Context, startedAt: Long) = File(directory(context), "sermon_$startedAt.json")

    fun write(audio: File, startedAt: Long, status: String, segments: List<SermonSegment>) =
        save(metadataFor(audio), audio.absolutePath, startedAt, status, segments)

    @Synchronized
    fun save(target: File, audioPath: String, startedAt: Long, status: String, segments: List<SermonSegment>) {
        val body = JSONObject().put("audio", audioPath).put("started_at", startedAt).put("status", status)
            .put("segments", JSONArray().apply { segments.forEach { put(JSONObject().put("start_ms", it.startMs).put("end_ms", it.endMs).put("text", it.text)) } })
        // written beside and swapped in, so a crash mid-write never leaves half a file
        val temp = File(target.parentFile, target.name + ".tmp")
        runCatching {
            temp.writeText(body.toString())
            if (!temp.renameTo(target)) { target.delete(); temp.renameTo(target) }
        }
    }

    /** Marks a session finished, keeping what was in it. */
    @Synchronized
    fun complete(context: Context, startedAt: Long) {
        val file = fileFor(context, startedAt)
        val json = runCatching { JSONObject(file.readText()) }.getOrNull() ?: return
        runCatching { file.writeText(json.put("status", "complete").toString()) }
    }

    data class Unfinished(val startedAt: Long, val audioPath: String, val segments: List<SermonSegment>)

    /** Sessions that were still recording when the app stopped, newest first. */
    fun unfinished(context: Context): List<Unfinished> =
        directory(context).listFiles { f -> f.extension == "json" }.orEmpty().mapNotNull { f ->
            runCatching {
                val json = JSONObject(f.readText())
                if (json.optString("status") != "recording") return@runCatching null
                val list = json.optJSONArray("segments") ?: JSONArray()
                val segments = (0 until list.length()).map { i ->
                    list.getJSONObject(i).let { SermonSegment(it.optLong("start_ms"), it.optLong("end_ms"), it.optString("text")) }
                }
                val audio = json.optString("audio").takeIf { File(it).let { a -> a.isFile && a.length() > 1024 } }.orEmpty()
                // nothing heard and nothing recorded: not worth offering back
                if (segments.isEmpty() && audio.isEmpty()) { f.delete(); return@runCatching null }
                Unfinished(json.optLong("started_at"), audio, segments)
            }.getOrNull()
        }.sortedByDescending { it.startedAt }
}
