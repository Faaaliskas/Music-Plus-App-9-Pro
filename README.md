# Music+ for Xiaomi Smart Band 9 Pro

An unofficial music player controller, volume & Xiaomi/Redmi earbuds manager for **Xiaomi Smart Band 9 Pro** (VelaOS, `336×480`), consisting of a lightweight VelaOS Quick App and a zero-dependency Android Companion app with an embedded LSPosed hook for Xiaomi Earbuds.

## Features

### Watch App (VelaOS)
- **Media Player Controls**: Album cover art, track title, artist, interactive seek bar, Play/Pause, Next/Previous, and Like/Dislike buttons (reflecting active and unavailable states).
- **Volume & Earbuds ANC**: Vertical HyperOS-style volume capsule with `+/-` buttons, connected Xiaomi/Redmi earbuds name, and ANC mode switching (*Transparency / ANC / Off*).
- **Earbuds Battery Screen**: Left, Right, and Case battery rings with charging indicators.
- **Settings & QR**: Bilingual UI (**EN** default / **RU**) synced two-way with the phone companion, live companion connection indicator, and a **QR** modal linking to the releases page (auto-shown on first launch).

### Android Companion App
- **Material You UI**: Built without Gradle or AndroidX dependencies using `aapt2`, `javac`, `r8/d8`, and `uber-apk-signer`. Supports dynamic Android 12+ colors, Auto/Light/Dark themes, and expressive ripple + spring button animations.
- **Watch Bridge (`127.0.0.1:18765`)**: Local HTTP proxy bridge (`LocalWatchServer`) + `KeepAliveService` toggle for instant communication with Mi Fitness (`@system.fetch`) and `@system.interconnect` fallback.
- **Per-App Like/Dislike Detection**: Automatic or per-player manual button binding and 5 state detection modes (*Value / Match / Image / Manual / Reset*).
- **LSPosed Xiaomi Earbuds Hook**: Intercepts and switches ANC modes and earbuds/case battery levels through the official *Xiaomi Earbuds* app (`com.mi.earphone` / `com.mi.earbuds`).
- **Auto Watch Model Detection**: Detects connected watch models via `@system.device` and Bluetooth.

## Architecture

```text
┌────────────────────────┐       Mi Fitness         ┌──────────────────────────┐
│  Mi Band 9 Pro (Vela)  │ ◄──────────────────────► │  Android Companion App   │
│  watch/ (.ux pages)    │   HTTP :18765 (local)    │  KeepAliveService        │
└────────────────────────┘   + @system.interconnect │  LocalWatchServer        │
                                                    │  MediaListenerService    │
                                                    └────────────┬─────────────┘
                                                                 │
                                     LSPosed Bridge (:18766)     ▼
                          ┌───────────────────────┐ ┌──────────────────────────┐
                          │ Xiaomi Earbuds        │ │ Android MediaSession     │
                          │ (com.mi.earphone)     │ │ & Notification Actions   │
                          └───────────────────────┘ └──────────────────────────┘
```

## Requirements

- **Watch**: Xiaomi Smart Band 9 Pro (VelaOS, `minPlatformVersion: 1200`).
- **Phone**: Android 11+ (API 30+).
- **Permissions**: Notification Access + Unrestricted Battery / Autostart for both **Music+ Companion** and **Mi Fitness**.
- **Root / LSPosed (Optional, for Earbuds ANC & Battery)**: Enable **Music+ Companion** in LSPosed Manager with `com.falisk.musicplus` and `com.mi.earphone` (`Xiaomi Earbuds`) in scope.

## Setup & Installation

1. **Install `MusicPlus-companion.apk`** on your Android phone.
2. **Grant Notification Access** and **Disable Battery Optimization** for both **Music+ Companion** and **Mi Fitness**.
3. *(Optional)* **Enable the LSPosed Module** for `com.falisk.musicplus` and `com.mi.earphone` (`Xiaomi Earbuds`), then force-stop and reopen Xiaomi Earbuds once.
4. **Install `MusicPlus-watch.rpk`** onto your Xiaomi Smart Band 9 Pro.

## Building from Source

### Watch App (`watch/`)
Requires Node.js and `aiot-toolkit` (`2.0.5+`):

```bash
cd watch
npm install
npx aiot build
```

The compiled `.rpk` will be generated in `watch/dist/`.

### Android Companion (`companion/`)
Requires JDK 17, Android SDK `android.jar` (API 30+), `aapt2`, `r8.jar`, and `uber-apk-signer.jar`:

```bash
cd companion
aapt2 compile --dir app/src/main/res -o build/res/
aapt2 link -I /path/to/android.jar --manifest app/src/main/AndroidManifest.xml \
  --java build/gen -A app/src/main/assets -o build/unaligned.apk build/res/*.flat
find app/src/main/java build/gen -name "*.java" > build/sources.txt
javac -source 8 -target 8 -cp /path/to/android.jar:xposed-stubs.jar -d build/classes @build/sources.txt
java -cp /path/to/r8.jar com.android.tools.r8.D8 --min-api 30 --lib /path/to/android.jar --output build/dex $(find build/classes -name "*.class")
```

## Project Structure

```text
.
├── watch/                  # VelaOS Quick App source (Smart Band 9 Pro)
│   ├── src/
│   │   ├── app.ux
│   │   ├── manifest.json
│   │   ├── common/         # Icons, logo, QR code
│   │   └── pages/index/    # Main 4-slide watch UI
│   └── package.json
├── companion/              # Zero-dependency Android Companion + LSPosed module
│   ├── app/src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── assets/xposed_init
│   │   ├── java/           # Services, LocalWatchServer, EarbudsHook, Material You UI
│   │   └── res/
│   └── xposed-stubs.jar
├── .gitignore
└── README.md
```

## Credits & Disclaimer

- Created by **visEXE** ([Faaaliskas](https://github.com/Faaaliskas)).
- This is an **unofficial** project and is not affiliated with Xiaomi. Use at your own risk.
