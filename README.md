<p align="center">
  <img src="assets/icon-rounded.png" width="112" alt="Fogwave icon">
</p>

<h1 align="center">Fogwave</h1>

<p align="center">
  <b>A calm, open-source internet radio app for Android.</b><br>
  Listen to Lithuania's favorite stations in one tap.
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=cc.skysparkle.fogwave"><img src="assets/get-it-on-google-play.png" height="56" alt="Get it on Google Play"></a>
  <a href="https://f-droid.org/packages/cc.skysparkle.fogwave/"><img src="assets/get-it-on%20(1).png" height="56" alt="Get it on F-Droid"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/kalarina-bit/Fogwave"><img src="assets/badge_obtainium.png" height="56" alt="Get it on Obtainium"></a>
  <a href="https://github.com/kalarina-bit/Fogwave/releases/latest"><img src="assets/get-it-on-github.png" height="56" alt="Get it on GitHub"></a>
</p>

<p align="center">
  <a href="https://github.com/kalarina-bit/Fogwave/releases/latest"><img src="https://img.shields.io/github/v/release/kalarina-bit/Fogwave?label=release&labelColor=1b1b1b&color=2e7d32" alt="Latest release"></a>
</p>

<p align="center">
  <img src="assets/screenshots/1-lithuanian-radio-left.png" width="160" alt="Lithuanian radio, live"><img src="assets/screenshots/2-lithuanian-radio-right.png" width="160" alt="Station list">
  <img src="assets/screenshots/3-favorites.png" width="160" alt="Save your favorites">
  <img src="assets/screenshots/4-listen-live.png" width="160" alt="Listen live">
</p>

## ✨ Features

- 📻 **14 stations from Lithuania and Latvia** — ZIP FM, Power Hit Radio, Rock FM, LRT Radijas, Žinių radijas, Latvijas Radio 1 & 2 and more
- 🎧 **Background playback** with lock-screen, notification, headphone and Bluetooth controls
- 🚗 **Android Auto** support
- 🔄 **Auto-reconnect** when the stream drops or the network comes back
- 🎚️ **Equalizer** with presets, loudness boost and dynamics processing
- ❤️ **Favorites, recently played and similar stations** matched by genre
- 🔍 **Search**, 🌙 **dark theme**, 🌍 **six languages** (EN, RU, DE, JA, LT, ZH)
- 🔓 **No ads, no tracking, no accounts**

## <img src="assets/icon-install.png" width="32" alt=""> Installation

Install from **Google Play** or **F-Droid**, or use **Obtainium** to get updates straight from GitHub releases. To install manually, download the APK from [Releases](https://github.com/kalarina-bit/Fogwave/releases/latest) and allow installs from unknown sources for the app you open it with.

## <img src="assets/icon-verify.png" width="32" alt=""> Verifying a download

Every official APK is signed with the same key. `apksigner verify --print-certs Fogwave-v<version>.apk` must show this SHA-256 fingerprint (or check it on Android with [AppVerifier](https://github.com/soupslurpr/AppVerifier), app ID `cc.skysparkle.fogwave`):

```
1A:85:AF:5A:08:23:DE:D1:76:7C:07:55:41:FA:15:87:7F:6E:3B:99:9E:5E:52:CF:2B:C8:03:55:F6:63:12:7F
```

## <img src="assets/icon-structure.png" width="32" alt=""> Building from source

Requires JDK 17+ and Android SDK 37.

```sh
./gradlew assembleDebug
```

Release builds are signed only when `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` are set; otherwise they are unsigned, as F-Droid expects. Never commit keystores.

**Releasing:** bump `versionCode` and `versionName` in `app/build.gradle.kts`, add `fastlane/metadata/android/<locale>/changelogs/<versionCode>.txt`, then tag the commit as `v<versionName>`.

## 🤝 Contributing

Bug reports, station suggestions, translation fixes and pull requests are welcome in the [issue tracker](https://github.com/kalarina-bit/Fogwave/issues) — please read [CONTRIBUTING.md](CONTRIBUTING.md) first. Ideas and feedback can also go to [cuken107@proton.me](mailto:cuken107@proton.me). Volunteer designers (icons, animations, store graphics, UI) are very welcome too. If you like Fogwave, a ⭐ helps others find it.

## 📄 License

[GNU General Public License v3.0 only](LICENSE). Fogwave is free and ad-free; if you'd like to, you can [support the project](https://buy.stripe.com/00wcN48ak8ZHgdIghof7i00).

<sub>Google Play and the Google Play logo are trademarks of Google LLC.</sub>
