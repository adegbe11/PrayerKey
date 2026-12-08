package com.prayerkey.manna.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prayerkey.manna.data.MannaRepository
import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.platform.ioDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import com.prayerkey.manna.data.SavedWord
import com.prayerkey.manna.data.MemoryVerse
import com.prayerkey.manna.data.UserPrefs
import com.prayerkey.manna.data.SermonSession
import com.prayerkey.manna.data.JournalPrayer
import com.prayerkey.manna.data.JournalEntry
import com.prayerkey.manna.data.GeneratedPrayer
import com.prayerkey.manna.model.VerseCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val PRAYING_MOOD = "\uD83D\uDE4F"

/**
 * The app's state, shared by Android and iPhone. [store] is Android's SQLite
 * MannaStore or the iPhone's JsonMannaStore; this never knows which.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(private val context: PlatformContext, private val store: MannaRepository) : ViewModel() {
    /* Every store call runs on this one lane, in order. SQLite would cope
       with more, but the iPhone's file store must never see two at once, and
       one lane is what made "saved, then listed" reliable on both. */
    private val lane = ioDispatcher.limitedParallelism(1)
    private val _storageError = MutableStateFlow<String?>(null)
    val storageError = _storageError.asStateFlow()

    /** The app must NEVER die on a cold start because of a storage
     *  problem — every read falls back to an empty default. */
    private fun <T> safe(default: T, read: () -> T): T = runCatching(read).getOrDefault(default)

    private val _saved = MutableStateFlow(emptyList<SavedWord>())
    val saved = _saved.asStateFlow()
    private val _streak = MutableStateFlow(0)
    val streak = _streak.asStateFlow()
    private val _memory = MutableStateFlow(emptyList<MemoryVerse>())
    val memory = _memory.asStateFlow()
    private val _preferences = MutableStateFlow(UserPrefs())
    val preferences = _preferences.asStateFlow()
    private val _sermons = MutableStateFlow(emptyList<SermonSession>())
    val sermons = _sermons.asStateFlow()
    private val _journal = MutableStateFlow(emptyList<JournalPrayer>())
    val journal = _journal.asStateFlow()
    private val _entries = MutableStateFlow(emptyList<JournalEntry>())
    val entries = _entries.asStateFlow()
    private val _journalStreak = MutableStateFlow(0)
    val journalStreak = _journalStreak.asStateFlow()
    private val _sermonNotes = MutableStateFlow(emptyList<com.prayerkey.manna.data.SermonNote>())
    val sermonNotes = _sermonNotes.asStateFlow()
    private val _formation = MutableStateFlow(com.prayerkey.manna.data.FormationState())
    val formation = _formation.asStateFlow()

    /** False until the first disk read lands. The UI shows a branded hold
     *  instead of guessing — otherwise a returning user would flash the
     *  onboarding screen before their saved name arrives. */
    private val _hydrated = MutableStateFlow(false)
    val hydrated = _hydrated.asStateFlow()

    init {
        // PERF: the constructor touches no disk. Opening the database and
        // running eight queries on the main thread was costing >15s on a
        // cold start and tripping "failed to complete startup" ANRs.
        viewModelScope.launch(lane) {
            try {
                store.open()
            } catch (_: Exception) {
                _storageError.value = "Your saved history could not be opened. It has not been erased. Update PrayerKey to the latest version and try again. Do not clear app storage."
                return@launch
            }
            val saved = safe(emptyList<SavedWord>()) { store.all() }
            val streak = safe(0) { store.streak() }
            safe(Unit) { com.prayerkey.manna.data.Walk.load(context, legacyStreak = streak) }
            val memory = safe(emptyList<MemoryVerse>()) { store.memoryVerses() }
            val prefs = safe(UserPrefs()) { store.preferences() }
            val sermons = safe(emptyList<SermonSession>()) { store.sermons() }
            val journal = safe(emptyList<JournalPrayer>()) { store.prayerJournal() }
            val entries = safe(emptyList<JournalEntry>()) { store.journalEntries() }
            val jStreak = safe(0) { store.journalStreak() }
            val notes = safe(emptyList<com.prayerkey.manna.data.SermonNote>()) { store.sermonNotes() }
            val formation = safe(com.prayerkey.manna.data.FormationState()) { store.formation() }
            withContext(Dispatchers.Main) {
                _sermonNotes.value = notes
                _formation.value = formation
                _saved.value = saved
                _streak.value = streak
                _memory.value = memory
                _preferences.value = prefs
                _sermons.value = sermons
                _journal.value = journal
                _entries.value = entries
                _journalStreak.value = jStreak
                _hydrated.value = true
            }
        }
    }
    // 544 prayer decks — fetched once, cached for the whole session so
    // the Prayers tab opens instantly every time
    private val _topics = MutableStateFlow<List<com.prayerkey.manna.data.PrayerTopic>>(emptyList())
    val topics = _topics.asStateFlow()
    private var topicsRequested = false

    /* The deck is on the device, so it opens with no signal. The network is
       only ever a refresh on top of what already loaded — it used to be the
       only source, which meant no signal was an endless spinner. */
    private val _topicsReady = MutableStateFlow(false)
    val topicsReady = _topicsReady.asStateFlow()

    fun loadTopics() {
        if (topicsRequested) return
        topicsRequested = true
        viewModelScope.launch(ioDispatcher) {
            val local = com.prayerkey.manna.data.LocalPrayerTopics.load(context)
            if (local.isNotEmpty()) withContext(Dispatchers.Main) {
                _topics.value = local
                _topicsReady.value = true
            }

            // a newer catalogue if the phone happens to be online; a failure
            // here costs nothing, because the deck is already up
            runCatching { com.prayerkey.manna.data.PrayerKeyApi.prayerTopics() }
                .onSuccess { remote ->
                    /* The bundled prayers win: they carry the full King James
                       verses and the whole page for each prayer, where the
                       site's catalogue is shorter. The site only adds prayers
                       written after this version of the app. */
                    val known = local.mapTo(HashSet()) { it.slug }
                    val added = remote.filter { it.slug !in known }
                    if (local.isEmpty() || added.isNotEmpty()) withContext(Dispatchers.Main) {
                        _topics.value = local + added
                        _topicsReady.value = true
                    }
                }
                .onFailure {
                    // mark the attempt over either way, so the screen can
                    // stop waiting and say something honest
                    if (local.isEmpty()) {
                        topicsRequested = false
                        withContext(Dispatchers.Main) { _topicsReady.value = true }
                    }
                }
        }
    }

    /* Challenge ticks, held in memory as a map so the dashboard recomposes
       the moment one is marked rather than after a round trip to disk. */
    private val _challengeDays = MutableStateFlow<Map<String, Set<Int>>>(emptyMap())
    val challengeDays = _challengeDays.asStateFlow()

    fun loadChallenge(id: String) {
        if (_challengeDays.value.containsKey(id)) return
        viewModelScope.launch(lane) {
            val days = safe(emptySet<Int>()) { store.challengeDays(id) }
            withContext(Dispatchers.Main) {
                _challengeDays.value = _challengeDays.value + (id to days)
            }
        }
    }

    fun markChallengeDay(id: String, day: Int, done: Boolean) {
        val current = _challengeDays.value[id].orEmpty().toMutableSet()
        val next = (0..day).firstOrNull { it !in current } ?: (day + 1)
        // Lessons unlock in order. A completed history can only be rolled
        // back from its most recent lesson, never punched full of holes.
        if (done && day == next) current.add(day)
        else if (!done && day == current.maxOrNull()) current.remove(day)
        else return
        _challengeDays.value = _challengeDays.value + (id to current)
        io { store.setChallengeDay(id, day, done); if (done) walked() }
    }

    /** Every mutation writes on the IO dispatcher and publishes on Main,
     *  so a card swipe is never blocked by a disk write. */
    private fun io(block: () -> Unit) = viewModelScope.launch(lane) { runCatching(block) }

    fun save(card: VerseCard) = io { store.save(card); val r = store.all(); _saved.value = r }
    fun markAnswered(id: Long, testimony: String) = io { store.markAnswered(id, testimony); _saved.value = store.all() }
    fun recordDailyPull() { io { val s = store.recordDailyPull(); _streak.value = s; walked() } }
    /** Any real moment with God keeps the walk going. */
    private fun walked() { runCatching { com.prayerkey.manna.data.Walk.mark(context) } }
    private fun did(kind: com.prayerkey.manna.data.Rhythm) { runCatching { com.prayerkey.manna.data.DayRhythm.mark(context, kind) } }
    fun memorize(card: VerseCard) = io { store.memorize(card); _memory.value = store.memoryVerses(); walked() }
    fun reviewMemory(reference: String, correct: Boolean) = io { store.reviewMemory(reference, correct); _memory.value = store.memoryVerses(); walked() }
    fun updatePreferences(prefs: UserPrefs) {
        // publish immediately so the UI reacts on this frame; persist behind it
        _preferences.value = prefs
        io { store.savePreferences(prefs) }
    }

    /** Church mode: the arranged Sunday note, saved for good. */
    fun saveSermonNote(
        note: com.prayerkey.manna.ui.church.SermonArranger.Note,
        minutes: Int,
        audioPath: String = "",
    ) = io {
        store.saveSermonNote(
            title = note.title, scriptures = note.scriptures, points = note.points,
            quotes = note.quotes, takeaway = note.takeaway, transcript = note.transcript,
            minutes = minutes, audioPath = audioPath,
        )
        _sermonNotes.value = store.sermonNotes()
        walked()

        /* Sunday also becomes a journal page, so the whole walk lives in one
           place instead of the sermon sitting in its own silo. */
        store.addJournalEntry(
            mood = PRAYING_MOOD,
            body = buildString {
                append(note.title)
                if (note.takeaway.isNotBlank()) { append("\n\n"); append(note.takeaway) }
            },
            gratitude = "",
            verseRef = note.scriptures.firstOrNull(),
            verseText = null,
            source = "sermon",
        )
        refreshEntries()
    }

    /**
     * Replaces a note with one built from the better transcript.
     *
     * Re-arranging rather than only swapping the text: the points, quotes and
     * scriptures were all derived from the rough transcript, so leaving them
     * untouched would attach a better transcript to a worse summary of it.
     */
    fun refineSermonNote(id: Long, transcript: String, language: String) = io {
        val note = com.prayerkey.manna.ui.church.SermonArranger.arrange(
            transcript,
            com.prayerkey.manna.ui.church.ReferenceDetector.scan(transcript).map { it.reference },
            language,
        )
        store.refineSermonNote(
            id = id, title = note.title, scriptures = note.scriptures, points = note.points,
            quotes = note.quotes, takeaway = note.takeaway, transcript = note.transcript,
        )
        _sermonNotes.value = store.sermonNotes()
    }

    fun deleteSermonNote(id: Long) = io {
        store.deleteSermonNote(id); _sermonNotes.value = store.sermonNotes()
    }
    private fun refreshEntries() {
        _entries.value = store.journalEntries()
        _journalStreak.value = store.journalStreak()
    }
    /**
     * Keeps what a devotional invited you to bring.
     *
     * The reader says "it goes to your prayer list, dated today", so it has to
     * actually go there — a confirmation that only changes a button's colour is
     * worse than no button.
     */
    /** A prayer prayed through the guided prayer, kept with what was brought. */
    fun keepGuidedPrayer(request: String, title: String, prayer: String, scriptureRef: String?) = io { did(com.prayerkey.manna.data.Rhythm.PRAY);
        store.savePrayer(title, request, prayer, scriptureRef)
        _journal.value = store.prayerJournal()
        walked()
    }

    fun keepDevotionalPrayer(title: String, bringing: String) = io { did(com.prayerkey.manna.data.Rhythm.PRAY);
        store.savePrayer(title, bringing, "", null)
        _journal.value = store.prayerJournal()
        walked()
    }

    fun addEntry(mood: String, body: String, gratitude: String, verseRef: String?, verseText: String?) = io { did(com.prayerkey.manna.data.Rhythm.WRITE);
        store.addJournalEntry(mood, body, gratitude, verseRef, verseText); refreshEntries(); walked()
    }

    /** The richer write flow: carries the entry's origin and prayer flag. */
    fun addWrite(r: com.prayerkey.manna.ui.journal.WriteResult) = io { did(com.prayerkey.manna.data.Rhythm.WRITE);
        store.addJournalEntry(r.mood, r.body, r.gratitude, r.verseRef, r.verseText, r.source, r.isPrayer, r.title, r.tags, r.journal, r.favorite, r.location, r.weather, r.media, r.entryAt)
        refreshEntries()
        walked()
    }

    fun updateWrite(id: Long, r: com.prayerkey.manna.ui.journal.WriteResult) = io {
        store.updateJournalEntry(id, r.mood, r.body, r.gratitude, r.isPrayer, r.title, r.tags, r.journal, r.favorite, r.location, r.weather, r.media, r.entryAt); refreshEntries()
    }

    fun answerEntry(id: Long, testimony: String) = io {
        store.answerJournalEntry(id, testimony); refreshEntries()
    }
    fun updateFormation(value: com.prayerkey.manna.data.FormationState) {
        _formation.value = value
        io { store.saveFormation(value) }
    }
    fun restoreArchive(raw: String) = io {
        store.restoreArchive(raw)
        _saved.value = store.all(); _memory.value = store.memoryVerses(); _journal.value = store.prayerJournal()
        _entries.value = store.journalEntries(); _journalStreak.value = store.journalStreak(); _sermonNotes.value = store.sermonNotes(); _formation.value = store.formation()
    }
    fun updatePrayerJourney(id: Long, stage: com.prayerkey.manna.data.PrayerStage, nextAction: String, testimony: String) = io {
        store.updatePrayerJourney(id, stage, nextAction, testimony); refreshEntries()
    }
    fun updateEntry(id: Long, mood: String, body: String, gratitude: String) = io {
        store.updateJournalEntry(id, mood, body, gratitude); refreshEntries()
    }
    fun deleteEntry(id: Long) = io { store.deleteJournalEntry(id); refreshEntries() }

    fun savePrayer(request: String, prayer: GeneratedPrayer) = io { did(com.prayerkey.manna.data.Rhythm.PRAY);
        store.savePrayer(prayer.title, request, prayer.prayer, prayer.verses.firstOrNull()?.first)
        store.save(VerseCard(prayer.verses.firstOrNull()?.first ?: prayer.title, "PRAYER", prayer.prayer, ""))
        _journal.value = store.prayerJournal()
        _saved.value = store.all()
        walked()
    }
}
