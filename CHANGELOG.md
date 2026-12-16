# Changelog

All notable changes in **LiveMedia Next** compared to upstream `RossSihovsk/LiveMedia` `v2.8` (`RELEASE_2.8`, commit `178e719`).

## [3.0-next] — 2026-12-16

### Added
- **Android 17 / 18 (`compileSdk = 37`, `targetSdk = 37`) Live Updates Engine:**
  - `Notification.MetricStyle` support with structured live timers (`Elapsed`, `Left`, `Length`) using `TimeDifference.forStopwatch` / `forTimer` / `forPausedStopwatch` / `forPausedTimer`.
  - API 37 `Notification.Action.Builder` enhancements: `STYLE_ICON_ONLY`, `EMPHASIS_PRIMARY` / `EMPHASIS_SECONDARY`, `SEMANTIC_ACTION_PLAY` / `SEMANTIC_ACTION_PAUSE`.
  - `Notification.ProgressStyle` with `setStyledByProgress(true)` and vertical Material 3 Expressive playhead pill (`ic_progress_thumb.xml`).
  - `Notification.EXTRA_PREFER_SMALL_ICON` + dynamic source player `smallIcon` + HSV dominant artwork color extraction (safe with `FLAG_PROMOTED_ONGOING`).
  - Zero-wakeup native SystemUI `Chronometer` chip modes + recommended `Title (3.5s) → Native timer` (`TITLE_THEN_CHRONO`).
  - Native `MediaRouter2.showSystemOutputSwitcher(token)` in `OutputSwitcherActivity` with SystemUI broadcast fallback.
- **Material 3 Expressive UI Redesign (`EN` & `RU`):**
  - Full Light / Dark / System theme support (`ui/theme/Theme.kt`, `res/values-night/themes.xml`) + Material You Dynamic Color + Edge-to-Edge.
  - Real-time interactive **Live Preview** of the Status Bar Chip & Notification Shade Card inside Settings.
  - User-ranked settings sections with logical option dependencies and smooth `AnimatedVisibility` transitions.
  - Redesigned Onboarding (`PermissionScreen`) and Media Players picker (`AppSelectionScreen`) with auto-detected media players (`MediaBrowserService`, `CATEGORY_AUDIO`/`VIDEO`) and filter chips (`Media apps`, `All apps`, `Enabled`).
- **Google Pixel-Style Adaptive Icon:**
  - Clean pure-white (`#FFFFFF`) circular canvas in both Light & Dark modes featuring a luminous Live-activity pill with Play + pulse bars, plus Light & Dark `Minimal` (`evenOdd`) monochrome icons.

### Fixed
- **Qobuz / Jetpack Media3 playback controls:** Extracted trusted source `PendingIntent`s directly from `sbn.notification.actions` in `AlbumArtCache` and wired them into our `Notification.Action`s, with guarded `AudioManager.dispatchMediaKeyEvent` fallback.
- **Startup RAM bloat (−69.5% process memory):** Switched `AllowedAppsViewModel` & `AppRepository` to lazy scanning + bounded `LruCache(48)` icon decoding on `Dispatchers.IO` (Bitmaps dropped from `33.0 MB` to `0.27 MB`, Native Heap from `78.2 MB` to `8.8 MB`).
- **Track-skip flicker & unnecessary updates:** Added 550 ms pause debounce and `MusicState.isRoutineHeartbeatOf` heartbeat suppression.
- **Main-thread I/O & edge cases:** Moved `cacheSourceNotificationInfo(sbn)` onto `Dispatchers.IO`, capped album-art downloads at 4 MB, prevented caching transient HTTP failures, fixed `QSStateListener` Dual Shade & screen-lock reset, eliminated 1-frame onboarding flash, and added permanent `POST_NOTIFICATIONS` denial fallback.

### Removed
- Unused dependencies (`Glide`, `material-icons-extended`, `localbroadcastmanager`, legacy `androidx.media`), dead drawables, stale legacy `.webp` launcher icons, dead `ACTION_CUSTOM` code, and incomplete legacy v2.8 translations. Release APK shrunk to **2.2 MB** with R8 + `isShrinkResources = true`.
