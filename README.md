<p align="center">
  <img src="assets/icon-rounded.png" width="104" alt="Fogwave icon">
</p>

<h1 align="center">Fogwave: Lithuanian Radio</h1>

<p align="center">
  <b>A calm, open-source internet radio app for Android</b><br>
  <sub>Lithuania's favorite stations in one tap — no ads, no tracking, no accounts.</sub>
</p>

<p align="center">
  <a href="https://github.com/kalarina-bit/Fogwave/releases/latest"><img src="https://img.shields.io/github/v/release/kalarina-bit/Fogwave?style=flat-square&label=release&labelColor=0a0a0b&color=2a2a2e" alt="Latest release"></a>
  <a href="https://f-droid.org/packages/cc.skysparkle.fogwave/"><img src="https://img.shields.io/f-droid/v/cc.skysparkle.fogwave?style=flat-square&label=f-droid&labelColor=0a0a0b&color=2a2a2e" alt="F-Droid version"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-2a2a2e?style=flat-square&labelColor=0a0a0b" alt="License: GPL-3.0"></a>
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=cc.skysparkle.fogwave"><img src="assets/badge_google_play.png" height="52" alt="Get it on Google Play"></a>
  <a href="https://f-droid.org/packages/cc.skysparkle.fogwave/"><img src="assets/badge_fdroid.png" height="52" alt="Get it on F-Droid"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/kalarina-bit/Fogwave"><img src="assets/badge_obtainium.png" height="52" alt="Get it on Obtainium"></a>
  <a href="https://github.com/kalarina-bit/Fogwave/releases/latest"><img src="assets/badge_github.png" height="52" alt="Get it on GitHub"></a>
</p>

<p align="center">
  <img src="assets/screenshots/1-lithuanian-radio-left.png" width="160" alt="Lithuanian radio, live"><img src="assets/screenshots/2-lithuanian-radio-right.png" width="160" alt="Station list">
  <img src="assets/screenshots/3-favorites.png" width="160" alt="Save your favorites">
  <img src="assets/screenshots/4-listen-live.png" width="160" alt="Listen live">
</p>

## Features

- **14 stations from Lithuania and Latvia** — ZIP FM, Power Hit Radio, Rock FM, LRT Radijas, Žinių radijas, Latvijas Radio 1 & 2 and more.
- **Background playback** — lock screen, notification, headphone and Bluetooth controls, plus Android Auto.
- **Auto-reconnect** when the stream drops or the network comes back.
- **Equalizer** — presets, loudness boost and dynamics processing.
- **Favorites, recently played and similar stations**, matched by genre.
- **Search, dark colour styles and six languages** (EN, RU, DE, JA, LT, ZH).
- **Private by design** — no ads, no tracking, no accounts.

## Verify the APK

Every official APK is signed with the same key:

```sh
apksigner verify --print-certs Fogwave-v<version>.apk
```

```
1A:85:AF:5A:08:23:DE:D1:76:7C:07:55:41:FA:15:87:7F:6E:3B:99:9E:5E:52:CF:2B:C8:03:55:F6:63:12:7F
```

On Android, use [AppVerifier](https://github.com/soupslurpr/AppVerifier) with app ID `cc.skysparkle.fogwave`.

## Build

JDK 17+ and Android SDK 37:

```sh
./gradlew assembleDebug
```

Release builds are signed only when `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` are set; otherwise they are unsigned, as F-Droid expects. Never commit keystores.

<details>
<summary>Releasing</summary>

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Add `fastlane/metadata/android/<locale>/changelogs/<versionCode>.txt`.
3. Tag the commit as `v<versionName>`.

</details>

## Contributing

Bug reports, station suggestions, translation fixes and pull requests are welcome in the [issue tracker](https://github.com/kalarina-bit/Fogwave/issues). Please read [CONTRIBUTING.md](CONTRIBUTING.md) first. Ideas and feedback can also go to [cuken107@proton.me](mailto:cuken107@proton.me).

## Support

Fogwave is free and ad-free. If you'd like to, you can [support the project](https://buy.stripe.com/00wcN48ak8ZHgdIghof7i00).

## License

[GPL-3.0-only](LICENSE)
