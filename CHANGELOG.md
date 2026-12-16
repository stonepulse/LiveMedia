# Changelog

All notable changes in **LiveMedia Next** compared to upstream `RossSihovsk/LiveMedia` `v2.8` (`RELEASE_2.8`, commit `178e719`).

## [3.3] — 2026-12-17

### Added
- **Google Sans Flex Typography with Cyrillic Bold Calibration:** Wired system `GoogleSansFlex-Regular.ttf` (`wght` + `opsz` via `SystemFonts.getAvailableFonts()` & `Typeface.CustomFallbackBuilder`, zero APK bloat) paired with Pixel's `GoogleSans-Regular.ttf` Cyrillic fallback calibrated along the `GRAD` axis (`0 / +14 / +28 / +48`, clamped to true `wght <= 700`), ensuring identical optical density between English and Russian headings with zero fake-bold or Roboto fallback (graceful `SansSerif` fallback on non-Pixel devices).
- **Artist + Track Name in Scrolling Status Bar Chip:** Added `"Include artist in ticker"` (`includeArtistInPill`, EN & RU) toggle under Track Title word-by-word scrolling; sequences artist pages cleanly before track title pages with automatic deduplication when titles already contain the artist (e.g., YouTube), plus real-time Live Preview support.

### Optimized
- **Faster Heads-Up Detection & Lower Tap-Race Risk:** Reduced `accessibility_service_config.xml` `notificationTimeout` from `100 ms` to `16 ms` (1 frame) for near-instant Heads-Up freeze activation, and relaxed header timecode refresh from `1 s` to `2 s` to cut Binder IPC and mid-tap update overlap in half.

## [3.2] — 2026-12-16

### Fixed
- **Notification Shade & Quick Settings Auto-Hide (Android 17/18 Compose Flexiglass):** Rewrote `QSStateListener` to detect `NotificationShade` / `QuickSettings` by window title and screen geometry instead of relying on legacy `root.childCount > 3` (which failed on Android 17/18 Compose `SceneContainer` where `childCount <= 2`); preserved existing Accessibility flags (`info.flags or ...`) and added immediate window scanning when monitoring activates.
- **"Hide when paused → Immediately" Reliability:** Cancelled any in-flight `renderJob` and incremented `renderGeneration` upon entering pause-hide, tracked `activePauseHideOption` so switching `1 min → Immediately` replaces an active 60 s timer right away (0 ms on preference toggle, 350 ms anti-skip debounce on live pause), excluded `STATE_BUFFERING` / `STATE_CONNECTING` from `isEffectivelyPlaying`, cleanly unregistered `activeMediaController` on `STATE_STOPPED` / `NONE` / `ERROR`, and re-evaluated pause state on `onSourceNotificationRemoved`.
- **Smooth Chip-Tap Expand/Collapse Animations & Action Button Stability:** Added `QSStateProvider.isHeadsUpOpen` detection (`NotificationShade` floating Heads-Up bounds below status bar) to freeze periodic `ProgressStyle` / `timestamp` `notify()` ticks and cancel in-flight periodic renders during chip-tap expansion and while the popup is open, with a 650 ms collapse cooldown — eliminating mid-transition button zooming/re-measuring and animation stutter.

### Optimized
- **Lower Binder IPC Overhead:** Preferred cached vector resource `smallIcon` for all known `MusicProvider` apps (no per-tick 64×64 bitmap parceling), downscaled notification `largeIcon` to 144×144 px (3.1× smaller Binder parcel), cached `Icon` objects for the progress tracker and media actions, added notification render fingerprint deduplication to skip identical `notify()` posts, and relaxed `ProgressStyle` refresh cadence to 4–8 s.

## [3.1] — 2026-12-16

### Added
- **Semantic artwork-colored primary live timer** in Android 17+ `MetricStyle` (`Notification.SEMANTIC_STYLE_*` mapped from dominant cover art hue when Dynamic Color is enabled).
- **Native paused timer rendering** (`forPausedStopwatch` / `forPausedTimer`) in the `MetricStyle` status bar chip.
- **Predictive Back & backup rules:** enabled `android:enableOnBackInvokedCallback="true"` and added explicit `NotificationPrefs.xml` backup rules.

### Fixed
- **Album art & scheduler race:** fixed async `renderJob` vs `NotificationUpdateScheduler` race that could starve HTTP album art downloads.
- **LockScreen / AOD & Quick Settings sync:** resolved LockScreen / AOD desync via `ACTION_SCREEN_ON` + `PowerManager.isInteractive`, and fixed `deviceLocked` vs `QSStateProvider.isQsOpen` race.
- **Android 12+/14+ notification trampoline / BAL:** eliminated indirect BAL risk by switching the Output Switcher action to a direct `PendingIntent.getActivity`.
- **Media controller & playback controls:** excluded `STATE_ERROR` in `selectBestController`, fixed `SEMANTIC_ACTION_STOP` mis-mapping and stale `sourceActionsCache` invalidation on notification removal, and added a double-skip guard for repeat-one / identical metadata.
- **Artwork & icon rendering:** handled `Bitmap.Config.HARDWARE` in `downscaleBitmap` and preserved aspect ratio for cached `smallIcon`s.
- **Accessibility & preferences UX:** auto-enabled "Hide when shade opens" immediately on return from Accessibility Settings with live `SharedPreferences` sync, plus grapheme-count truncation in `buildArtistAlbumTitle`.
- **UI polish:** added silent background app-list refresh on revisiting the Media Players screen, eliminated ghost spacing when `AnimatedVisibility` collapses, and enabled horizontal scrolling for narrow-screen filter chips.

### Optimized & Cleaned
- **Wakeups & IPC:** eliminated 1.6 s ticker wakeups for short titles (`needsTickerScroll`), pre-compiled ticker whitespace `Regex`, filtered UI-only keys in `prefsListener`, eliminated double `updateNotification` and idle `activeNotifications` Binder IPC, and cached `PackageManager` app names and fallback launch `PendingIntent`s.
- **Assets & dead code:** normalized 15 provider vector drawables to `24dp × 24dp`, removed unused `Color.kt`, dead fallback color schemes, and unused strings/constants/imports, achieving **0 Kotlin compiler warnings** and **0 Lint errors**.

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
