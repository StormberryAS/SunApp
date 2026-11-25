# Changelog

Every released version of SunApp for Android, newest first. Each release's store note
(`fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`) names the main updates and links
here. The APKs, their `.sha256` files and their build provenance attestations are on the
[releases page](https://github.com/StormberryAS/SunApp/releases).

## 2.0.0 (versionCode 11)

This is the last update of SunApp for Android. Twinlit puts sun and moon times and alarms in one app, and
it is available on Zapstore and Google Play: [twinlit.stormberry.as](https://twinlit.stormberry.as).
This release also brings home screen widgets, and the alarms on Google Play. It was planned as 1.1.9 and is
numbered 2.0.0; its versionCode is the next one, 11 (1011 on Google Play).

- **The footer has one new line:** "This is the last update of SunApp. Twinlit puts sun and moon times and
  alarms in one app: twinlit.stormberry.as". The address is a link to https://twinlit.stormberry.as.

- **The Google Play edition now has the alarms too,** so both editions are the same app: the same
  screens, the same nine permissions and the same code. They differ only in the package name
  (`no.stormberry.sunapp.play` on Play), the signing key and the versionCode (1011 on Play). Versions
  1.1.7 and 1.1.8 on Play had no alarms and no permission.
- **The alarm runs as an alarm service, not a media service,** in both editions. Android lists one
  permission under a new name, `FOREGROUND_SERVICE_SYSTEM_EXEMPTED` instead of
  `FOREGROUND_SERVICE_MEDIA_PLAYBACK`; the app still asks for nine permissions, and the alarm sounds as
  before.
- **Home screen widgets, in three sizes, in both editions:** "Next sun event" (2x1), "Sun times" (3x1)
  and "Sun times and twilight" (4x2). They need no permission and no internet access, show only the
  city name of the saved place on a see-through panel, count down to the next sunrise or sunset, and
  open SunApp on the city's today when tapped. On Android 9 to 11 they never tick: they show the time
  of the next sunrise or sunset instead of a countdown, so a stalled widget cannot show a wrong
  countdown. A place you typed as coordinates is shown as "Your coordinates", never as numbers.
  Nothing from the widgets is backed up.
- **The notice at first start opens once more after this update,** because Google Play users have not
  yet read its point on alarms. Zapstore users see it once more too.
- **Alarms never show a place you typed as coordinates as numbers:** it is called "Your coordinates" in
  the alarm list, the editor, the alarm notification, the ring screen and the alarm's name, as on the
  widgets; a catalogue city keeps its name. This also holds for alarms saved by earlier versions.
- **A place typed as coordinates can now have its own name,** shown in the app, the widgets and the alarms.
- **A name SunApp made for an alarm now follows its event in the editor:** change the event, the timing or
  the place of an alarm named "At sunrise, Oslo" and its name changes with it, as for a new alarm. A name
  you typed never changes. Version 1.1.8 kept the old name.
- **Sun times:** a missing time is shown as an en dash. The Sun times screen starts on the city's today.

Tests and build
- The Play edition's alarm switch is gone: the manifest overlay `src/edition-play/AndroidManifest.xml`,
  `Edition.ALARMS` and every branch on it, and the two Play footer lines. `-PplayBuild=true` now changes
  only the application ID, the signing, the versionCode, the release guards and the archive name, and the
  lint check for notification permission is no longer switched off for Play.
- `EditionTest` is now `ManifestTest`: it fails if an overlay, an edition source set, a BuildConfig field
  or a product flavour comes back, or if any app source reads an edition switch, and it pins the nine
  alarm permissions, `SCHEDULE_EXACT_ALARM` up to Android 12L, the systemExempted ring service, the five
  alarm components and the widget rules. `ForegroundServiceTypeTest` pins the new service type in the
  manifest, the code, the permission list and the README. `FirstRunNoticeTest` pins notice version 2. The
  Play footer test is gone.
- `LastUpdateNoticeTest` pins the new footer line and its link: it names Twinlit, gives no date and
  promises nothing beyond sun and moon times and alarms in one app.
- `android/tools/check-play-bundle.sh` is inverted: a Play bundle must declare the permissions of
  `expected-permissions.txt`, carry the five alarm components, the four widget receivers and the alarm and
  widget classes, run `AlarmService` as systemExempted, and have one signer that is not the release key
  (the upload certificate by default). Its `--manifest` mode checks a merged manifest and needs no upload
  key; the release workflow runs it on the Play edition's merged manifest for every release.

## 1.1.8 (versionCode 10), 31 October 2026

The Sun times screen now ends as the website does, with the Stormberry Labs carousel above the
footer. How SunApp works does not change: still nine install-time permissions for the alarm, none
new, no location permission and no internet access.

- **Labs carousel:** "Explore the Stormberry Ecosystem", the row of Stormberry Labs apps the website
  shows above its footer, now sits above the app's footer, in the same order as on the websites:
  Stormberry Labs first, SunApp last. A card opens that app's website in your browser; the app itself
  still cannot reach the network. The row slides slowly, and a visible "Pause the animation" box stops
  it. With "Remove animations" on, or while TalkBack explores by touch, the row stands still and the
  box is not shown. TalkBack offers each card as "open the website" and reads SunApp's own card as
  "This app". The icons are drawn in the app from the website's own icon files, so nothing is
  downloaded.
- **Google Play edition:** 1.1.8 (code 1010) gets the same carousel. It still has no alarms and
  declares no permission.
- **Store text:** the description now spells Tromsø, Göteborg, Köln and Askøy with their own letters,
  and gives the gap between a December sunrise and a June one at Askøy as five and a half hours, which
  is what the app works out (5 h 36 min on the clock between 21 December and 21 June); it said nine and
  a half. The store screenshots are taken again from the 1.1.8 build, and a fourth one shows the
  carousel.
- **Website:** the Android app section now reads "Android app: the same sun times on your phone. The
  Zapstore version also has alarms set by the sun rather than the clock.", with one button for
  Zapstore and one for Google Play; a screen reader hears that each opens in a new tab. The page
  description for link previews says the alarms come with the Android app from Zapstore.
- **Fixed in the log:** the 1.1.7 heading below now carries the date of its tag, 25 October 2026.
- **Development only, not shipped:** four JVM tests for the carousel (the order and the addresses, the
  motion rules, parity with the carousel in this repository's `index.html`, and the icons). The READMEs
  list the carousel. `android/tools/check-play-bundle.sh` now reads the dex files itself: its old pipe
  passed the alarm-class check even when an alarm class was there, and it now also requires exactly
  one signer.

## 1.1.7 (versionCode 9), 25 October 2026

Nothing you use in this app changes: the same alarms, the same nine install-time permissions for them,
none new, no location permission and no internet access. What changes is how SunApp is built.

- **A Google Play edition, from the same source:** a build switch (`-PplayBuild=true`) now makes
  `no.stormberry.sunapp.play`, SunApp without alarms. It declares no permission at all and contains no
  alarm receiver, service or screen, and it has no Alarms tab. Its footer says "No permissions. No
  internet. No tracking." It is a separate app with its own package name and a signing key that
  Google holds: it installs beside this one and neither can update the other. This app's APK is built
  as before, signed with the same key, and its manifest is unchanged.
- **Fixed in the log:** the 1.1.6 heading below now carries the date of its tag, 25 October 2026.
- **Development only, not shipped:** `EditionTest` compares the Play edition's manifest overlay with
  `expected-permissions.txt` and with the main manifest, so a permission or an alarm component added to
  one and not the other fails the tests; `FooterTest` pins the Play edition's lines;
  `android/tools/check-play-bundle.sh` checks a built Play bundle (package, version, no permission, no
  alarm component, upload certificate).

## 1.1.6 (versionCode 8), 25 October 2026

The footer credits less, and only what matters. Nothing about how SunApp works changes: still nine
install-time permissions for the alarm, none new, no location permission and no internet access.

- **Credits:** the footer now names only the projects and data SunApp's function is built on: SunCalc's
  formulae (BSD 2-Clause) and the city data from GeoNames and Kartverket (CC BY 4.0), each linked to its
  source and its licence. The icons (Lucide), the programming language and libraries (Kotlin, Jetpack,
  Material, the Java time backport) and the Inter typeface are no longer listed there; they are credited
  in NOTICE and the README, with their licences. Each licence label now stays on one line.
- **Website:** the footer now carries the same lines as the app's footer, bar two: the credit sentence
  ("Runs entirely on your device: our own code, SunCalc's formulae (BSD 2-Clause) and city data from
  GeoNames and Kartverket (CC BY 4.0). Nothing is sent."), each credit linked and each licence label linked
  to its text, and the city list date, which the page did not carry. Two lines are the page's own, because
  an app and a page differ in what is true of them: the page says "Your places never leave this browser."
  and "No cookies. No tracking. Every calculation runs in your browser." where the app says "Your places and
  alarms never leave this device. Disconnect and try it." and "Alarm permissions only. No internet. No
  tracking." The page's old "Powered by ..." wording is gone. It had named neither the SunCalc licence nor
  Kartverket before, and no longer lists the browser's Intl API.
- **Development only, not shipped:** the footer test now checks the shorter list and that NOTICE and
  the README still document everything left out.
  A website test compares the page footer with the app's `Footer.kt` sentence by sentence, with the two
  web lines pinned as approved, so the two cannot drift apart again; `FooterTest` gained the same
  web-parity check from the Android side (test sources only).

## 1.1.5 (versionCode 7), 24 October 2026

A new top and bottom for the Sun times screen, laid out like CheckLink's. How SunApp works does not
change: still nine install-time permissions for the alarm, none new, no location permission and no
internet access.

- **Top:** the SunApp mark with its glow and the name now sit centred, one under the other, above the
  search card, with the website's own tagline under the name (SUNRISE · SOLAR NOON · SUNSET, then
  "anywhere on Earth" on a second line). The mark and name were beside each other, on the left.
- **Bottom:** the footer is rebuilt in CheckLink's style: the Stormberry name and tagline, a sentence
  crediting what SunApp is made from, an icon row (LinkedIn, GitHub, Nostr and the Tor onion site),
  the privacy line and "Alarm permissions only. No internet. No tracking.", the company line with the
  organisation number linking to the Brønnøysund register, Privacy and Disclaimer, and the date of the
  city list. The footer runs the full width of the screen and ends the page.
- **Credits:** the footer names SunCalc (BSD 2-Clause), the Inter typeface (OFL 1.1), the Jetpack and
  Kotlin libraries (Apache 2.0), the Java time backport that the app ships for Android 7 (GPL 2.0 with
  Classpath Exception), the Lucide LinkedIn and GitHub icons (ISC) and the city data from GeoNames and
  Kartverket (CC BY 4.0), each linked to its source and its licence. The full notices, and where the
  Nostr and Tor marks came from, are in NOTICE.
- **Links:** every footer link is handed to your browser, or for Nostr to a Nostr app, as before.
  With no app that can open one, a short message appears instead of an error.
- **Permissions:** the list has not changed and is in the README.
- **Development only, not shipped:** a test pins every footer address, the icon outlines and the
  tagline against the website. The old Stormberry logo drawable and its generator script are removed,
  as nothing uses them.

## 1.1.4 (versionCode 6), 22 October 2026

Alarms that are harder to lose.

- With notifications off or turned down, the alarm still rings; open SunApp to stop it.
- On Android 12 with exact alarms off, alarms ring through a notification instead of staying silent.
- Deleting or switching off an alarm cancels its snooze, and snoozes survive a restart.
- A second alarm reports the first as missed.

## 1.1.3 (versionCode 5), 17 October 2026

Fixes the alarm screen. On a locked phone, a ringing alarm showed only as a notification: the screen
stayed dark and the alarm screen with Snooze and Dismiss did not open. It now wakes the screen and
opens over the lock screen, for a snoozed alarm too. The tone and the vibration are unchanged.

## 1.1.2 (versionCode 4), 10 October 2026

- The whole app is set in the Inter typeface, the one the website uses. The fonts are bundled, so
  nothing is downloaded.
- On narrow phones, the example in the empty city search field no longer wraps onto a second line.

## 1.1.1 (versionCode 3), 5 September 2026

- The footer claimed "No permissions", which was not true: the APK declares nine, all for the alarm.
  It was corrected to "Alarm permissions only. No internet. No tracking."
- Privacy and Disclaimer became links in the footer, and the Stormberry logo opened stormberry.as.

## 1.1.0 (versionCode 2), 22 August 2026

Sunrise, solar noon and sunset for any city or coordinates, calculated on the device, and solar
alarms with the nine install-time permissions listed in the README.
