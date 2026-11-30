package com.prayerkey.manna.data

import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.platform.keyValues
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * Things kept from the Discover features, in one list: a Name of God, a
 * promise, an "in Christ" card, a feelings prayer, a quiz verse. The Saved
 * screen shows them by [kind]. Stored on the phone only.
 */
@Serializable
data class DiscoverSave(
    /** Stable id, unique per kind, e.g. "names:jehovah-jireh". */
    val id: String,
    /** "names", "in-christ", "promises", "feelings", "lesson", "quiz" ... */
    val kind: String,
    val title: String,
    val body: String = "",
    /** A Bible reference such as "Genesis 22:14", or blank. */
    val reference: String = "",
    val at: Long = 0,
)

object DiscoverSaves {
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(DiscoverSave.serializer())
    private val _all = MutableStateFlow<List<DiscoverSave>>(emptyList())
    /** Newest first. */
    val all: StateFlow<List<DiscoverSave>> = _all.asStateFlow()
    private var loaded = false

    fun load(context: PlatformContext): List<DiscoverSave> {
        if (loaded) return _all.value
        val raw = context.keyValues("discover_saves").getString("all", "").orEmpty()
        _all.value = runCatching { json.decodeFromString(serializer, raw) }.getOrDefault(emptyList())
        loaded = true
        return _all.value
    }

    fun isSaved(id: String): Boolean = _all.value.any { it.id == id }

    /** Saves it, or removes it if it was already saved. Returns true when it is now saved. */
    fun toggle(context: PlatformContext, item: DiscoverSave): Boolean {
        load(context)
        val saved = !isSaved(item.id)
        _all.value = if (saved) listOf(item) + _all.value else _all.value.filterNot { it.id == item.id }
        persist(context)
        return saved
    }

    fun remove(context: PlatformContext, id: String) {
        load(context)
        _all.value = _all.value.filterNot { it.id == id }
        persist(context)
    }

    private fun persist(context: PlatformContext) {
        context.keyValues("discover_saves").edit().putString("all", json.encodeToString(serializer, _all.value)).apply()
    }
}
