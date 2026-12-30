<div align="center">

# PebbleTG

### A Telegram file downloader for Android, in the Pebble design language

[![License](https://img.shields.io/github/license/SwitchToWork/Project-beta?style=for-the-badge&labelColor=0d1117)](https://github.com/SwitchToWork/Project-beta/blob/main/License)

</div>

## About

**PebbleTG** signs in to your own Telegram account (phone number, code, two-step password) with
[tdlib](https://github.com/tdlib/td), the official Telegram library, and lists the documents of
every chat so you can download the ones you want — in the background.

- **Sign in** — API ID and API hash from my.telegram.org, then phone, code and password.
- **Chats** — your chat list; open one to see its documents.
- **Files** — every document in a chat, with size and date; tap one to download, or **Download all**.
- **Downloads** — live progress, cancel, and Open when a file is saved to `Download/PebbleTG`.
- **Background** — a foreground service keeps the downloads going while you are in another app.
- **Design** — the Pebble design language: a sage wash for the page, flat card slabs with wide
  radii, a pill tab bar at the bottom, and the accent used only as a fill.

## Build

JDK 21 and the Android SDK, then:

```sh
./gradlew :app:assembleRelease
```

## Credits

**TDLib** — Telegram's database library (Boost Software License 1.0), via the prebuilt
`io.github.tdlib-android:core` / `:ktx` artifacts on Maven Central.

**Pebble design language** — Convx Project ([SwitchToWork/Auris](https://github.com/SwitchToWork/Auris)).

**Material Symbols** — the icons, by Google LLC.

All of it is free software; this is too. See [License](License) and [NOTICE](NOTICE).
