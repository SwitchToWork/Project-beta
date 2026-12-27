<div align="center">

<br/>

<img src="Logo.png" alt="PebbleMusic app icon" width="160" />

# PebbleMusic

### A YouTube Music client for Android, in the Pebble design language

<br/>

[![License](https://img.shields.io/github/license/SwitchToWork/Project-beta?style=for-the-badge&labelColor=0d1117)](https://github.com/SwitchToWork/Project-beta/blob/main/License)

<br/>

[**About**](#about) · [**Features**](#features) · [**Install**](#install) · [**Build**](#build) · [**Credits**](#credits)

---

</div>

## About

**PebbleMusic** is a free, open-source YouTube Music client for Android, forked from
[PebbleTube](https://github.com/SwitchToWork/PebbleTube) and dressed in the same
[Pebble](https://github.com/SwitchToWork/Auris) design language. No ads, no tracking of its own.

Sign in with your Google account the same way PebbleTube does — through the YouTube cookies held by
the InnerTube session — and your YouTube Music library, liked songs, playlists, artists and albums
come with you. Every YouTube Music request goes through the same signed InnerTube client PebbleTube
uses.

- **Fork of** — [PebbleTube](https://github.com/SwitchToWork/PebbleTube), by BonkerUnkil (Bonki), owned by MockUpToAlive
- **Original client** — Flow | A-EDev · [Flow-Tube/Flow](https://github.com/Flow-Tube/Flow)
- **Design language** — Convx Project · [SwitchToWork/Auris](https://github.com/SwitchToWork/Auris)
- **Licence** — GPL-3.0 · [License](License) and [NOTICE](NOTICE)

## Features

- **Music home** — Listen again and quick picks, straight from YouTube Music.
- **Explore** — charts, moods & genres, new releases.
- **Library** — liked songs, playlists, artists, albums, from your signed-in account.
- **Search and now playing** — YouTube Music search, lyrics that follow playback, queue, radio,
  and a full-screen player in the Pebble design.
- **Your account** — cookie sign-in through the same InnerTube session PebbleTube uses.
- **The Pebble look** — the same palette, type scale, radii, icon set and motion as PebbleTube.

## Install

Download the APK from the [releases page](https://github.com/SwitchToWork/Project-beta/releases) and
open it. Android will ask you to allow installs from this source the first time.

## Build

JDK 21 and the Android SDK, then:

```sh
./gradlew :app:assembleGithubRelease
```

## Credits

**PebbleMusic** — a fork of **PebbleTube** by **BonkerUnkil (Bonki)**, owned by **MockUpToAlive**.
Telegram: [@WorkFluentlySupport](https://t.me/WorkFluentlySupport).

**Flow** — the client PebbleTube is forked from, by **Flow | A-EDev**
([Flow-Tube/Flow](https://github.com/Flow-Tube/Flow)). Every feature under the design is theirs; the
app would not exist without it.

**YTXTube** — by **Koustubh** ([Koustubh12345/YTXTube](https://github.com/Koustubh12345/YTXTube)).
The reference for the account work: how a session is held, how a request is signed, and how a
subscription reaches YouTube.

**Auris** — the Pebble design language, by **Convx Project**
([SwitchToWork/Auris](https://github.com/SwitchToWork/Auris)).

**Material Symbols** — the icon set, by **Google LLC**
([material-design-icons](https://github.com/google/material-design-icons)).

All of it is free software; this is too. See [License](License) and [NOTICE](NOTICE).
