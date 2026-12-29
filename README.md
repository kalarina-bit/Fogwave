<p align="center">
  <img src="assets/icon-rounded.png" width="104" alt="Fogwave icon">
</p>

<h1 align="center">Fogwave: Lithuanian Radio</h1>

<p align="center">
  <b>A calm, open-source internet radio app for Android</b><br>
  <sub>Lithuania's favorite stations in one tap — no ads, no tracking, no accounts.</sub>
</p>

<p align="center">
  <a href="https://alata.skysparkle.cc/g/fogwave-lithuanian-radio"><img src="https://alata.skysparkle.cc/badge/fogwave-lithuanian-radio.svg?type=version" alt="Version on Alata"></a>
  <a href="https://alata.skysparkle.cc/g/fogwave-lithuanian-radio"><img src="https://alata.skysparkle.cc/badge/fogwave-lithuanian-radio.svg?type=downloads" alt="Downloads on Alata"></a>
  <a href="https://alata.skysparkle.cc/g/fogwave-lithuanian-radio"><img src="https://alata.skysparkle.cc/badge/fogwave-lithuanian-radio.svg?type=rating" alt="Rating on Alata"></a>
</p>

<p align="center">
  <a href="https://alata.skysparkle.cc/g/fogwave-lithuanian-radio"><img src="assets/badge_alata.png" height="60" alt="Get it on Alata"></a>
</p>

<p align="center">
  <img src="assets/screenshots/1-receiver.png" width="160" alt="Fogwave, a receiver in the fog">
  <img src="assets/screenshots/2-tuning-dial.png" width="160" alt="Tuning dial with the stations of Vilnius">
  <img src="assets/screenshots/3-player.png" width="160" alt="Player with the songs you heard">
  <img src="assets/screenshots/4-timer-and-alarm.png" width="160" alt="Sleep timer and alarm clock">
</p>

## Install

Get Fogwave from [Alata](https://alata.skysparkle.cc/g/fogwave-lithuanian-radio), [F-Droid](https://f-droid.org/packages/cc.skysparkle.fogwave) or [GitHub releases](https://github.com/kalarina-bit/Fogwave/releases/latest).

## Features

- **42 stations from Lithuania and Latvia** — ZIP FM, Power Hit Radio, Rock FM, all three LRT stations, Radio 3, Jazz FM, Easy FM, Laluna, Znad Wilii, Latvijas Radio 1 & 2 and more.
- **Tuning dial** — every station stands at its own FM frequency in Vilnius, Kaunas, Klaipėda or Riga; drag the needle to tune.
- **Sleep timer** with a fade-out and an **alarm clock** that wakes you with your station.
- **Songs you heard** — keep the ones you like and find them later.
- **Background playback** — lock screen, notification, headphone and Bluetooth controls, plus Android Auto.
- **Auto-reconnect** when the stream drops or the network comes back.
- **Tablet layout** — the dial and the station list side by side, the player in two halves.
- **Equalizer** — presets, loudness boost and dynamics processing.
- **Favorites, recently played and similar stations**, matched by genre.
- **Search, dark colour styles and six languages** (EN, RU, DE, JA, LT, ZH).
- **Private by design** — no ads, no tracking, no accounts.

## Build

JDK 17+ and Android SDK 37:

```sh
./gradlew assembleDebug
```

Release builds are signed only when `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` are set; otherwise they are unsigned. Never commit keystores.

<details>
<summary>Releasing</summary>

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Add `fastlane/metadata/android/<locale>/changelogs/<versionCode>.txt`.
3. Tag the commit as `v<versionName>`.

</details>

<details>
<summary>Verify the APK</summary>

Every official APK is signed with the same key:

```sh
apksigner verify --print-certs Fogwave-v<version>.apk
```

```
1A:85:AF:5A:08:23:DE:D1:76:7C:07:55:41:FA:15:87:7F:6E:3B:99:9E:5E:52:CF:2B:C8:03:55:F6:63:12:7F
```

On Android, use [AppVerifier](https://github.com/soupslurpr/AppVerifier) with app ID `cc.skysparkle.fogwave`.

</details>

## Contributing

Bug reports, station suggestions, translation fixes and pull requests are welcome in the [issue tracker](https://github.com/kalarina-bit/Fogwave/issues). Please read [CONTRIBUTING.md](CONTRIBUTING.md) first. Ideas and feedback can also go to [cuken107@proton.me](mailto:cuken107@proton.me).

## Support

Fogwave is free and ad-free. If you'd like to, you can [support the project](https://buy.stripe.com/00wcN48ak8ZHgdIghof7i00).

## License

[GPL-3.0-only](LICENSE)
