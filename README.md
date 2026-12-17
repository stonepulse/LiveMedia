<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="LiveMedia Next Icon" />

  <h1>LiveMedia Next</h1>

  <p>
    <strong>Native-grade Android 16–18 Live Updates media controller &amp; status bar chip with Material 3 Expressive design</strong>
  </p>

  <p>
    <a href="README.ru.md">🇷🇺 <strong>Читать на русском</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/LiveMedia/releases/latest">📦 <strong>Download APK (Releases)</strong></a>
    &nbsp;•&nbsp;
    <a href="#-whats-new-vs-upstream-livemedia-v28">What's New vs Upstream</a>
    &nbsp;•&nbsp;
    <a href="#-memory--performance-benchmarks">Benchmarks</a>
    &nbsp;•&nbsp;
    <a href="#-build--install">Build &amp; Install</a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-16%20–%2018%20(API%2036–37)-3B76F6?style=flat-square&logo=android&logoColor=white" alt="Android 16-18" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-68A9FF?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Kotlin-2.3.20%20%7C%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin Compose" />
    <a href="https://github.com/stonepulse/LiveMedia/releases/latest"><img src="https://img.shields.io/badge/Release%20APK-2.3%20MB%20(R8)-1E8E3E?style=flat-square" alt="Release APK 2.3 MB" /></a>
    <img src="https://img.shields.io/badge/Fork%20of-RossSihovsk%2FLiveMedia-555?style=flat-square&logo=github" alt="Fork of RossSihovsk/LiveMedia" />
  </p>
</div>

---

> **Modernized fork of [RossSihovsk/LiveMedia](https://github.com/RossSihovsk/LiveMedia) (`v2.8`)**, engineered and tested on **Google Pixel 11 Pro XL (Android 18 Beta 1, API 37)** with full support for native Android 17/18 Live Updates APIs, trusted Media3 playback controls, zero-wakeup status bar timers, Light/Dark Material You theming, and a complete Material 3 Expressive UI redesign in **English & Russian**.

---

## ✨ Visual Preview

### Expanded Live Activity Notification (ProgressStyle & Android 17+ MetricStyle)

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/live_activity_dark.png" width="240" alt="Expanded Live Activity Notification in Dark Mode on Pixel 11 Pro XL" />
      <br />
      <sub><b>ProgressStyle — Dark Mode</b><br />Expanded Live Update card</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/live_activity_light.png" width="240" alt="Expanded Live Activity Notification in Light Mode on Pixel 11 Pro XL" />
      <br />
      <sub><b>ProgressStyle — Light Mode</b><br />Expanded Live Update card</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/live_activity_metric_dark.png" width="240" alt="Android 17+ MetricStyle with semantic artwork-colored live timer in Dark Mode" />
      <br />
      <sub><b>Android 17+ MetricStyle</b><br />Semantic artwork-colored live timer</sub>
    </td>
  </tr>
</table>

<p align="center">
  <sub>Captured on <b>Google Pixel 11 Pro XL (Android 18 Beta 1)</b>: dynamic source player <code>smallIcon</code>, HSV album-art accent (Dynamic Color), <code>ProgressStyle</code> vertical capsule playhead thumb, <code>MetricStyle</code> semantic artwork-colored primary live timer (<code>SEMANTIC_STYLE_*</code>), and API 37 <code>STYLE_ICON_ONLY</code> transport buttons with a primary Play/Pause pill.</sub>
</p>

### v3.3 Material 3 Expressive Settings & Google Sans Flex (Dark & Light)

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/settings_dark.png" width="240" alt="LiveMedia Next v3.3 Settings Dark Mode with Google Sans Flex and Real-Time Live Preview" />
      <br />
      <sub><b>Dark Mode + Live Preview</b><br />Interactive status bar chip &amp; shade card preview</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/settings_light.png" width="240" alt="LiveMedia Next v3.3 Settings Light Mode with Google Sans Flex and Real-Time Live Preview" />
      <br />
      <sub><b>Light Mode + Live Preview</b><br />Material You light surface &amp; live style switching</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/settings_more_light.png" width="240" alt="LiveMedia Next v3.3 Smart Visibility, Players and App Theme Selector" />
      <br />
      <sub><b>Smart Visibility, Players &amp; Theme</b><br />System / Light / Dark selector &amp; contextual rules</sub>
    </td>
  </tr>
</table>

<p align="center">
  <sub>Refreshed <b>v3.3 Material 3 Expressive &amp; Google Sans Flex</b> UI: unified typography, interactive status bar &amp; shade preview, and contextual settings hierarchy.</sub>
</p>

### Russian Localization & Calibrated Cyrillic Typography

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/settings_ru_dark.png" width="240" alt="LiveMedia Next v3.3 Russian UI Dark Mode with Google Sans Flex" />
      <br />
      <sub><b>Russian UI — Dark Mode</b><br />Live Preview &amp; primary controls</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/settings_ru_light.png" width="240" alt="LiveMedia Next v3.3 Russian UI Light Mode with Google Sans Flex" />
      <br />
      <sub><b>Russian UI — Light Mode</b><br />Material You light surface &amp; crisp Cyrillic</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/settings_ru_more_dark.png" width="240" alt="LiveMedia Next v3.3 Russian Smart Visibility, Players and Theme Selector" />
      <br />
      <sub><b>Smart Visibility, Players &amp; Theme</b><br />Idiomatic Russian controls in Dark Mode</sub>
    </td>
  </tr>
</table>

<p align="center">
  <sub>Full Russian (<code>ru</code>) interface rendered with <b>Google Sans Flex</b> and <code>GRAD</code>-calibrated Cyrillic bold weights matching English optical weight.</sub>
</p>

### Media Players Picker & Google Pixel-Style Adaptive Icon (4 Modes)

<table>
  <tr>
    <td align="center" width="30%">
      <img src="docs/assets/app_selection_dark.png" width="220" alt="Smart Media Players Picker in Dark Mode" />
      <br />
      <sub><b>Media Players Picker (Dark)</b><br />Auto-detected players &amp; filter chips</sub>
    </td>
    <td align="center" width="30%">
      <img src="docs/assets/app_selection_light.png" width="220" alt="Smart Media Players Picker in Light Mode" />
      <br />
      <sub><b>Media Players Picker (Light)</b><br />Lazy IO icon cache &amp; instant search</sub>
    </td>
    <td align="center" width="40%">
      <img src="docs/assets/icon_showcase.png" width="320" alt="LiveMedia Next Google Pixel-Style Adaptive Icon in 4 Modes" />
      <br />
      <sub><b>Google Pixel-Style Adaptive Icon</b><br />Light, Dark, Minimal Light &amp; Minimal Dark</sub>
    </td>
  </tr>
</table>

---

## 🚀 What's New vs Upstream (`LiveMedia v2.8`)

This fork re-architects both the notification engine and the user interface around native Android 17/18 Live Updates mechanisms instead of custom polling loops and hardcoded dark layouts.

| Capability | Upstream `LiveMedia v2.8` | **LiveMedia Next (This Fork)** |
| :--- | :--- | :--- |
| **Android 17/18 Target SDK** | `compileSdk 36` | **`compileSdk 37` / `targetSdk 37`** (Android 18 Beta 1 verified) |
| **Status Bar Live Chip** | 1-second Kotlin `delay(1000)` wakeups rewriting `shortCriticalText` | **Zero-wakeup native SystemUI `Chronometer`** + recommended **`Title (3.5s) → Native Timer`** mode + optional **Artist + Track word ticker** (with smart deduplication) |
| **Shade Card Styles** | Single fixed `ProgressStyle` | **3 native styles**: M3 Expressive **`ProgressStyle`** (with vertical capsule playhead thumb), Android 17/18 **`MetricStyle`** (structured live timers), and **`Compact`** |
| **Action Buttons** | Plain text actions; legacy `transportControls` ignored by Media3 players (e.g., Qobuz) | **API 37 `STYLE_ICON_ONLY` + `EMPHASIS_PRIMARY/SECONDARY` + `SEMANTIC_ACTION_*`** + **trusted source `PendingIntent` proxy** (fixes Qobuz & Jetpack Media3) + guarded `AudioManager` media-key fallback |
| **Dynamic Artwork & Icons** | Static fallback app icon in shade; basic color extraction | **Dynamic source player `smallIcon`** + **`EXTRA_PREFER_SMALL_ICON`** + **HSV dominant artwork accent** (safe for `FLAG_PROMOTED_ONGOING`, no `setColorized`) |
| **Audio Output Switcher** | Private SystemUI broadcast only | **Native `MediaRouter2.showSystemOutputSwitcher(token)`** with SystemUI broadcast fallback |
| **Track-Skip & Heartbeat Stability** | Flickers on rapid skips; re-notifies on 3s player heartbeats | **550 ms pause debounce** + **`MusicState.isRoutineHeartbeatOf`** suppression |
| **Theme & Design System** | Hardcoded dark `Color(0xFF121212)`, no Light mode, no `values-night` | **Material 3 Expressive** with **Google Sans Flex** typography (EN + `GRAD`-calibrated Cyrillic bold), **Light / Dark / System** + **Material You Dynamic Color** + **Edge-to-Edge** |
| **Settings UX** | Flat unsorted list of switches | **Interactive Real-Time Preview** + **ranked sections** + **contextual dependencies** (disabled/animated child controls) |
| **Media Players Picker** | Scans & decodes every installed app icon eagerly on Main thread | **Lazy scan + bounded `LruCache(48)` on `Dispatchers.IO`** + smart auto-detection (`MediaBrowserService` + `CATEGORY_AUDIO`/`VIDEO`) + **Media / All / Enabled** filter chips |
| **Build Footprint** | Bundled unused `Glide`, `material-icons-extended`, `localbroadcastmanager`, legacy `androidx.media` | **Clean Compose + Core-KTX stack**, R8 + `shrinkResources` → **2.3 MB Release APK** |
| **Localization** | Partial legacy strings (no Russian) | **Complete, idiomatic English & Russian (`en` / `ru`)** with zero hardcoded strings |

---

## ⚡ Memory & Performance Benchmarks

Measured live on **Google Pixel 11 Pro XL (Android 18 Beta 1)** using `adb shell dumpsys meminfo com.ross.livemedia.next`:

| Metric | Before Lazy Audit | After Optimization | Delta |
| :--- | ---: | ---: | ---: |
| **Allocated Bitmaps (`malloced`)** | 266 (`33.0 MB`) | 9 (`0.27 MB`) | **−99.2%** |
| **Native Heap** | `78.2 MB` | `8.8 MB` | **−88.7%** |
| **Dalvik / Java Heap** | `10.2 MB` | `4.3 MB` | **−57.8%** |
| **Mapped `.apk` Code (`mmap`)** | `188.8 MB` | `30.3 MB` | **−83.9%** |
| **Process Memory Budget** | `212.1 MB` | `64.7 MB` | **−69.5%** |
| **Loaded Assets** | `412` | `46` | **−88.8%** |

### Key Backend & Stability Improvements
- **Zero Main-Thread I/O in Notification Listener:** `AlbumArtCache.cacheSourceNotificationInfo(sbn)` runs on `Dispatchers.IO`; HTTP album-art downloads are capped at **4 MB**, transient failures are never cached permanently, and intermediate scaled bitmaps are recycled cleanly.
- **Zero-Cost Idle Accessibility Service:** `QSStateListener` dynamically strips `eventTypes` to `0` whenever the screen locks or "Hide when shade opens" is disabled, uses `WindowManager.currentWindowMetrics.bounds`, and supports **Android 17/18 Dual Shade**.
- **Exact Permission Verification:** `PermissionViewModel` initializes synchronously (eliminating the 1-frame onboarding flicker), validates enabled services via `ComponentName.unflattenFromString`, and gracefully redirects permanently denied `POST_NOTIFICATIONS` to `ACTION_APP_NOTIFICATION_SETTINGS`.
- **Clean State Reset:** Disabling an active player immediately invokes `noActiveMedia()` to stop QS monitoring and clear cached cover art; screen lock resets stale Quick Settings state.

---

## 🏗️ Architecture Overview

```mermaid
flowchart LR
    A["Media Player (Qobuz / Spotify / YT Music / Media3)"] -->|"MediaSession + MediaStyle Notification"| B["MediaNotificationListenerService"]
    B -->|"Dispatchers.IO"| C["AlbumArtCache<br/>(Trusted PendingIntents, SmallIcon, HSV Accent)"]
    B --> D["MediaStateManager<br/>(550ms Debounce, Heartbeat Filter)"]
    D --> E["NotificationViewModel<br/>(Single SettingsSnapshot)"]
    C --> E
    F["QSStateListener<br/>(Dynamic eventTypes + Dual Shade)"] --> E
    E -->|"FLAG_PROMOTED_ONGOING"| G["Android 17/18 SystemUI<br/>(Status Bar Pill + ProgressStyle / MetricStyle)"]
```

---

## 📱 Technical Notes

- **Squiggly / Wavy Progress Bar:** Android 16–18 restricts `FLAG_PROMOTED_ONGOING` Live Updates to native system templates (`ProgressStyle`, `MetricStyle`, standard style). Custom `RemoteViews` automatically disqualify promotion to the status bar chip, and the wavy `SquigglyProgress` animation exists only inside SystemUI's private `MediaStyle`. To match Material 3 Expressive as closely as Android permits, LiveMedia Next pairs `ProgressStyle.setStyledByProgress(true)` with album-art dynamic accent coloring and a custom **vertical capsule playhead thumb** (`ic_progress_thumb.xml`).
- **Status Bar Chip Coloring (Android 16–18):** Android 16–18 SystemUI enforces a neutral translucent chip background (`setColorized(true)` disqualifies `FLAG_PROMOTED_ONGOING`, and no public chip-fill API exists). Instead, LiveMedia Next uses `setColor()` + Android 17+ `SEMANTIC_STYLE_*` to tint the expanded card's icon badge, `ProgressStyle` track, and `MetricStyle` primary live timer from album artwork.

---

## 🛠️ Build & Install

### Option 1: Download Signed Release APK (Recommended)
Download the latest pre-built release directly from **[GitHub Releases](https://github.com/stonepulse/LiveMedia/releases/latest)**:
- **Package ID:** `com.ross.livemedia` *(uninstall upstream `LiveMedia` first if installed, as this fork uses a different signing key)*
- **APK Profile:** `2.3 MB`, R8 minified & resource-shrunk, **16 KB page-size aligned**, signed with **APK Signature Scheme v3 (RSA-4096)**

### Option 2: Build from Source

#### Requirements
- **Android 16+** (`minSdk = 36`), optimized for **Android 17 / 18 (API 37)** on Google Pixel
- **JDK 17** and **Android SDK Platform 37.0**

#### Build Commands
Debug builds use the `.next` application ID suffix (`com.ross.livemedia.next`, launcher label **LiveMedia Next**) so you can install and test side-by-side alongside upstream `LiveMedia`:

```bash
# Clone the fork
git clone https://github.com/stonepulse/LiveMedia.git
cd LiveMedia

# Build side-by-side debug APK
./gradlew :app:assembleDebug

# Build minified R8 release APK (2.3 MB)
./gradlew :app:assembleRelease
```

### Required Permissions
1. **Notification access** — reads active `MediaSession` metadata, player icons, and trusted Media3 playback `PendingIntent`s.
2. **Post notifications** — publishes the Live Update card.
3. **Live Updates (`ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS`)** — allows Android to promote the notification into the status bar chip.
4. **Accessibility Service *(Optional)*** — hides the card automatically when Quick Settings or Notification Shade opens.

---

## 🙏 Credits

Built upon the original **[LiveMedia](https://github.com/RossSihovsk/LiveMedia)** by [RossSihovsk](https://github.com/RossSihovsk). All original architecture credits remain with the upstream author.
