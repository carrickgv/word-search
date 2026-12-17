# Word Safari

A polished, offline word search game for Android, built with Kotlin and Jetpack Compose.

<p>
  <img src="docs/home.png" width="180"> <img src="docs/game.png" width="180"> <img src="docs/complete.png" width="180">
  <img src="docs/themes.png" width="180"> <img src="docs/daily.png" width="180"> <img src="docs/dark.png" width="180">
</p>

## Install

**Download link (always the newest version):**
https://github.com/carrickgv/word-search/releases/latest/download/WordSafari.apk

1. Open the link on an Android phone. The app downloads.
2. Tap the downloaded file. If Android asks, allow your browser to "install unknown apps", then tap **Install**.
3. Every new build is signed with the same key, so it installs as an update over the old one and keeps your progress.

Requires Android 8.0 (API 26) or newer.

## Features

- **Smooth swipe selection** in all 8 directions, with snapping so a wobbly diagonal still lands; or tap the first and last letter.
- **Highlighter capsules** in a rotating palette, animated as each word is found, plus a live letter preview while dragging.
- **24 themed word packs** (Animals, Space, Myths & Legends, Gems, Careers, Tech and more), roughly 900 words in total.
- **4 difficulties**: Easy 8×8 (across and down), Medium 10×10 (adds diagonals), Hard 12×12 (backwards words), Expert 15×15 (decoy fragments).
- **Daily challenge** that gets harder through the week, with streaks and a calendar archive for catching up on missed days.
- **Create your own** puzzles from any word list (spelling lists, party names, and so on), saved for replay.
- **Hints** that circle a word's first letter. You earn them by solving puzzles, with bonuses for 3 stars and the daily.
- **Star ratings, best times and stats** per difficulty, favourite themes, time played.
- **Auto-save and resume**, pause screen that hides the grid, and the timer stops in the background.
- **6 colour palettes plus Material You**, light, dark or system theme, haptics, keep-screen-on, landscape and tablet layouts.
- **Easier reading**: Standard / Large / Extra large text (grid letters up to 3× bigger, and all app text scaled), plus bold high-contrast letters. Offered on the welcome screen too.
- No ads, no tracking, no network access needed.

## Build locally

```bash
./gradlew testReleaseUnitTest assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

`./gradlew testDebugUnitTest` also runs Robolectric screenshot tests that play through the real UI
with swipe and tap gestures and save each screen to `app/build/screenshots/`.

Needs JDK 17+ and the Android SDK (platform 35). To sign with your own key, set
`KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. Without them, the bundled
`app/sideload.keystore` is used. That key is meant only for sideloading, not for Play Store publishing.
