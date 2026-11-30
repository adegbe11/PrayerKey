package com.prayerkey.manna.ui.discover

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.prayerkey.manna.resources.*
import com.prayerkey.manna.ui.home.HomeItem
import com.prayerkey.manna.ui.platform.fullScreenDialog
import org.jetbrains.compose.resources.DrawableResource

/**
 * The Discover features: card decks, the prayer counter, how-do-you-feel,
 * the gratitude jar, the quiz, the church year, lessons, the Lord's Prayer
 * walk, Share Studio and everything saved. Home lists them; each opens full
 * screen over Home through [DiscoverHost].
 */
enum class DiscoverId(val eyebrow: String, val title: String, val art: DrawableResource) {
    NAMES("Card deck", "Names of God", Res.drawable.discovery_cover_2),
    IN_CHRIST("Card deck", "Who I am in Christ", Res.drawable.verse_card_dawn),
    PROMISES("Card deck", "Promises of God", Res.drawable.verse_card_botanical),
    COUNTER("Pray", "Prayer counter", Res.drawable.rhythm_reflection),
    FEELINGS("Scripture", "How do you feel?", Res.drawable.welcome_prayer_dawn),
    GRATITUDE("Give thanks", "Gratitude jar", Res.drawable.rhythm_morning),
    LORDS_PRAYER("Learn to pray", "The Lord's Prayer, line by line", Res.drawable.today_prayer_violet),
    QUIZ("Play", "Bible quiz", Res.drawable.discovery_cover_5),
    LEARN("Learn", "Lessons and the 66 books", Res.drawable.today_manuscript_hero),
    GUIDES("Learn", "Guides", Res.drawable.onboarding_read_v3),
    BIBLE_SEARCH("Scripture", "Search the Bible", Res.drawable.bible_cover_red),
    CHURCH_YEAR("Calendar", "The church year", Res.drawable.discovery_cover_1),
    SAVED("Yours", "Saved", Res.drawable.onboarding_journal_v3),
}

/** Home's Discover rows, in the order they are listed. */
fun discoverItems(open: (DiscoverId) -> Unit): List<HomeItem> =
    DiscoverId.entries.map { id -> HomeItem(id.eyebrow, id.title, id.art) { open(id) } }

/** Opens one Discover feature full screen. */
@Composable
fun DiscoverHost(id: DiscoverId, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = fullScreenDialog()) {
        when (id) {
            DiscoverId.NAMES -> CardDecksScreen(onClose, initialDeck = "names")
            DiscoverId.IN_CHRIST -> CardDecksScreen(onClose, initialDeck = "in-christ")
            DiscoverId.PROMISES -> CardDecksScreen(onClose, initialDeck = "promises")
            DiscoverId.COUNTER -> PrayerCounterScreen(onClose)
            DiscoverId.FEELINGS -> FeelingsScreen(onClose)
            DiscoverId.GRATITUDE -> GratitudeScreen(onClose)
            DiscoverId.LORDS_PRAYER -> LordsPrayerWalk(onClose)
            DiscoverId.QUIZ -> BibleQuizScreen(onClose)
            DiscoverId.LEARN -> LearnScreen(onClose)
            DiscoverId.GUIDES -> GuidesScreen(onClose)
            DiscoverId.BIBLE_SEARCH -> BibleSearchScreen(onOpenVerse = null, onClose = onClose)
            DiscoverId.CHURCH_YEAR -> ChurchYearScreen(onClose)
            DiscoverId.SAVED -> SavedHubScreen(onClose)
        }
    }
}
