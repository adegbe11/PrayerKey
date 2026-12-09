# PrayerKey Privacy Policy

Last updated: August 22, 2026

PrayerKey is designed for private prayer, Bible reading, journaling, fasting, and church notes.

## Information stored on the device

Prayer requests, journal entries, saved Scripture, challenge progress, reminder settings, and sermon notes are stored locally on the user's device. PrayerKey does not sell this information.

## Microphone

Microphone access is used only when the user starts sermon capture or another voice feature. PrayerKey does not activate the microphone without a user action. Android displays a foreground-service notification while long-form sermon capture is active.

## Sermon recordings and captions

Sermon capture writes an audio file and a transcript to PrayerKey's private
storage on the device. Neither is uploaded. Captions are produced by a speech
model that runs entirely on the device, so no audio is sent anywhere to be
transcribed, and capture works with no internet connection.

The speech model itself is downloaded once, on request, from the Vosk project's
public model host. That download carries no personal information — it is the
same file for every user, and the app asks before fetching it.

Recordings stay until deleted. Deleting a sermon note deletes its audio with it,
and uninstalling PrayerKey removes both.

## Location

On Android, a journal page can note the town it was written in. Only if the
user taps "Add where you are" does PrayerKey ask for approximate location, and
only after the user allows it. The phone turns it into a town name using
Android's place lookup (Geocoder), which may contact Google to do so, and the
town is saved with that page on the device. PrayerKey's servers never receive
the user's location, and location is never read in the background. The iPhone
app does not use location.

## Notifications

Notifications are optional. Users can decline them during onboarding or disable them in PrayerKey or Android settings. Notification taps may open the relevant Bible, prayer, devotional, journal, fasting, or church screen.

## What is sent to PrayerKey's servers

Most of PrayerKey works with no internet connection at all. The Bible, the
devotionals, the bundled prayers, the journal, fasting, reminders and sermon
capture are entirely on the device.

Three things are sent, and only when the user asks for them:

- **Written prayer requests.** When a prayer is generated from something the
  user has typed, that text and any moods selected are sent to PrayerKey to
  produce the prayer. This text can be personal. It is used to answer that one
  request and is not used to build a profile, and it is not sold.
- **Bible searches.** Search words are sent so results can be returned.
- **Verse lookups in translations other than the bundled King James Version.**
  These go to the third-party service bible-api.com, which receives the verse
  reference being looked up and nothing else.

Nothing is sent automatically and nothing is sent in the background. No audio,
no journal entry, no saved prayer and no sermon note ever leaves the device.
Network providers may process technical connection information under their own
policies.

## Data sharing and exports

Beyond the requests described above, PrayerKey shares content only when the user chooses an Android share or export action. Exported files leave PrayerKey's private storage and are controlled by the destination selected by the user.

## Deletion

Users can delete individual content in the app. Uninstalling PrayerKey removes locally stored app data, subject to the device's operating-system behavior.

## Children and sensitive use

PrayerKey is not an emergency, medical, legal, or financial service. Prayer content does not replace qualified professional care.

## Contact

Privacy questions: support@prayerkey.com
