# Discover features: shared brief for every builder

PrayerKey is a Christian daily prayer app (KJV Bible offline, Prayer of the Day, journal, church sermon notes).
App code: `C:\Users\Collins Asein\prayerkeydesk\android` (Kotlin Multiplatform + Compose Multiplatform).
New features live in package `com.prayerkey.manna.ui.discover`, folder
`ui/src/commonMain/kotlin/com/prayerkey/manna/ui/discover/`. Home lists them (see `Discover.kt`, `DiscoverId`, `DiscoverHost`).
Each screen opens full screen inside a Dialog, so it must draw its own background edge to edge, use
`statusBarsPadding()` / `navigationBarsPadding()`, and register `androidx.compose.ui.backhandler.BackHandler(onBack = onClose)`.

## Hard rules
- **commonMain only.** Targets are Android, iOS and wasmJs. Do not add `expect`/`actual` declarations or touch
  androidMain/iosMain/wasmJsMain. No java.* or android.* imports. Use kotlinx-datetime and kotlinx-serialization.
- **Only edit the files you own** (listed in your task). Never edit Discover.kt, DiscoverParts.kt, other builders' files,
  or any existing PrayerKey file unless your task says so. Do not run git commands that change anything (no commit, add, checkout, stash).
- **Copy:** plain, warm, layman English. Never use the em dash or en dash characters anywhere (UI text, comments, data). Use commas,
  periods or a middle dot. No subtitles or hint lines that explain what is already visible; titles and controls only.
  Never say "AI". Do not invent quotations from people.
- **Scripture:** the app is KJV. Never type verse text from memory. Store only references and load the words at runtime with
  `com.prayerkey.manna.data.OfflineBible(context).chapter(book, chapter)` (suspend; returns `List<BibleVerse>` with `.verse` and `.text`),
  then pick the verse numbers. Book names must match `BibleCanon` exactly (e.g. "Psalms", "Song of Solomon", "1 John").
  Verify every reference you use exists by running a Python check against `app/src/main/assets/kjv.json`
  (a JSON list of 66 books in BibleCanon order, each `{"abbrev":..., "chapters": [[verse text, ...], ...]}`), run with `python -I`.
  Also check the verse actually says what your card claims (print the text and read it).
- **Style:** calm and Apple-like, few cards, generous space. Reuse `com.prayerkey.manna.ui.theme`: `Pk` colours and spacing
  (`Pk.Cream`, `Pk.Charcoal`, `Pk.Gold`, `Pk.GoldLight`, `Pk.VioletDeep`, `Pk.DeepDark`, `Pk.Muted`, `Pk.Hair`, `Pk.CardRadius`, `Pk.Gutter`),
  fonts `DisplaySerif`, `BookSerif`, `UtilitySans`, and `Modifier.pressable()`. Look at
  `ui/bible/VerseMarkUi.kt` (MyBibleScreen, MarkSheet) and `ui/others/PrayingForScreen.kt` for the house style before writing.
  Images available: `com.prayerkey.manna.resources.Res.drawable.*` (discovery_cover_1..6, verse_card_dawn, verse_card_botanical,
  verse_card_oxblood, rhythm_morning, rhythm_evening, rhythm_reflection, today_prayer_violet, welcome_prayer_dawn, prayerkey_hero_dawn,
  closing_verse_violet, mono_cross) via `org.jetbrains.compose.resources.painterResource`.
- **Platform helpers** (package `com.prayerkey.manna.ui.platform`): `platformContext()`, `rememberHaptics()`,
  `shareText(context, text, title)`, `shareImage(context, png, caption, title)`, `saveImageToPhotos(context, png, name)`,
  `showToast(context, message)`, `voiceEngine(...)` (text to speech, see `Speaker.kt` and how `ui/book/AudioBibleScreen.kt` uses it).
  PNG drawing for share images: `com.prayerkey.manna.ui.share.CardPainter` (see `ComposeCards.kt` for examples, `cardFontResolver`).
- **Storage:** `com.prayerkey.manna.platform.keyValues(name)` on the context: `getString/getInt/getLong`, `edit().putString(...).apply()`.
  Store JSON with kotlinx-serialization. For "save this" hearts use `com.prayerkey.manna.data.DiscoverSaves`
  (`load`, `toggle(context, DiscoverSave(id, kind, title, body, reference, at))`, `isSaved`, `all` StateFlow).
  Shared data classes may go in `shared/src/commonMain/kotlin/com/prayerkey/manna/data/discover/` in files you create.
- **Build check:** `cd "C:\Users\Collins Asein\prayerkeydesk\android" && ./gradlew -q :ui:compileDebugKotlinAndroid`
  (about 1 to 3 minutes). Other builders compile the same project at the same time: if errors appear only in files you do not own,
  ignore them and re-run later. Your files must compile with zero errors before you finish.
- **Report back:** files written, what each screen does, the reference check output summary, and anything left undone.
