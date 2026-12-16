package com.ross.livemedia.notification

import android.app.Application
import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.drawable.Icon
import android.media.session.PlaybackState
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import com.ross.livemedia.R
import com.ross.livemedia.lockscreen.LockScreenManager
import com.ross.livemedia.media.AlbumArtCache
import com.ross.livemedia.media.MediaStateManager
import com.ross.livemedia.media.MusicProvider
import com.ross.livemedia.media.MusicState
import com.ross.livemedia.qs.QSStateProvider
import com.ross.livemedia.storage.HideOnPauseOption
import com.ross.livemedia.storage.NotificationCardStyle
import com.ross.livemedia.storage.PillContent
import com.ross.livemedia.storage.SettingsSnapshot
import com.ross.livemedia.storage.StorageHelper
import com.ross.livemedia.utils.Logger
import com.ross.livemedia.utils.buildArtistAlbumTitle
import com.ross.livemedia.utils.buildBaseBigTextStyle
import com.ross.livemedia.utils.buildNativeMetricStyle
import com.ross.livemedia.utils.buildNativeProgressStyle
import com.ross.livemedia.utils.combineProviderAndTimestamp
import com.ross.livemedia.utils.createDirectOutputSwitcherAction
import com.ross.livemedia.utils.createNativeMediaAction
import com.ross.livemedia.utils.getAppName
import com.ross.livemedia.utils.needsTickerScroll
import com.ross.livemedia.utils.provideShortCriticalText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

private const val BRIEF_TITLE_DURATION_MS = 3_500L
private const val WORD_TICKER_INTERVAL_MS = 1_600L
private const val NON_UNIT_SPEED_UPDATE_MS = 1_000L
private const val PROGRESS_MIN_REFRESH_MS = 2_500L
private const val PROGRESS_MAX_REFRESH_MS = 5_000L
private const val PAUSE_DEBOUNCE_MS = 550L
private const val PAUSE_HIDE_DELAY_MS = 60_000L
private const val CHANNEL_ID = "MediaLiveUpdateChannel"

class NotificationViewModel(
    private val context: Application,
    private val onShowNotification: (Notification) -> Unit,
    private val onCancelNotification: () -> Unit,
    private val hasOtherLiveUpdateNotification: () -> Boolean = { false }
) {
    private val logger = Logger("NotificationViewModel")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val storageHelper = StorageHelper(context)
    private val artCache = AlbumArtCache(context)

    // Avoid repeated PackageManager IPC on every 1-5s notification refresh
    private val appNameCache = ConcurrentHashMap<String, String>()
    private val launchPendingIntentCache = ConcurrentHashMap<String, PendingIntent>()

    private lateinit var mediaStateManager: MediaStateManager
    private lateinit var lockScreenManager: LockScreenManager
    private lateinit var notificationUpdateScheduler: NotificationUpdateScheduler

    private var isInitialized = false
    private var isQsOpen = false
    private var isNotificationDismissed = false
    private var isPausedHidden = false
    private var cachedOtherLiveUpdateActive: Boolean = false

    private var lastTrackKey: String? = null
    private var trackStartElapsedMs: Long = 0L

    private var renderJob: Job? = null
    private var pauseHideJob: Job? = null
    private val renderGeneration = AtomicLong(0L)

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        // Ignore UI-only preferences so changing app theme never causes notification churn
        if (key == StorageHelper.KEY_APP_THEME_MODE ||
            key == StorageHelper.KEY_ACCESSIBILITY_PERMISSION_SKIPPED
        ) {
            return@OnSharedPreferenceChangeListener
        }

        syncQsDetectorActivation()
        cachedOtherLiveUpdateActive = if (storageHelper.hideNotificationOnOtherLiveUpdate) {
            hasOtherLiveUpdateNotification()
        } else {
            false
        }

        val controllerPushedUpdate = if (key == StorageHelper.KEY_DISABLED_PACKAGES) {
            mediaStateManager.maybeUpdateMediaController()
        } else {
            false
        }

        if (!controllerPushedUpdate) {
            mediaStateManager.getUpdatedMusicState()?.let {
                updateNotification(it)
            }
        }
    }

    fun init() {
        if (isInitialized) {
            mediaStateManager.start()
            return
        }
        isInitialized = true
        logger.info("init")

        lockScreenManager = LockScreenManager(
            context = context,
            deviceLocked = {
                // Synchronously reset local QS flag before async Flow dispatch so AOD update never races
                isQsOpen = false
                QSStateProvider.updateQsState(false)
                if (!storageHelper.showOnAod) {
                    logger.info("Device locked & showOnAod=false: cancelling notification")
                    cancelAndStop()
                } else {
                    notificationUpdateScheduler.stop()
                    mediaStateManager.getUpdatedMusicState()?.let {
                        updateNotification(it)
                    }
                }
            },
            deviceUnlocked = {
                logger.info("Device unlocked: refreshing notification")
                mediaStateManager.getUpdatedMusicState()?.let {
                    updateNotification(it)
                }
            }
        )

        mediaStateManager = MediaStateManager(
            context = context,
            isAppEnabled = { pkg -> storageHelper.isAppEnabled(pkg) },
            onStateUpdated = { state ->
                syncQsDetectorActivation(hasActiveMedia = true)
                updateNotification(state)
            },
            noActiveMedia = {
                logger.info("No active media: clearing notification and artwork cache")
                syncQsDetectorActivation(hasActiveMedia = false)
                isPausedHidden = false
                isNotificationDismissed = false
                lastTrackKey = null
                artCache.clearArtwork()
                cancelAndStop()
            }
        )

        // Next tick is always scheduled after async renderJob finishes, preventing HTTP art starvation
        notificationUpdateScheduler = NotificationUpdateScheduler {
            val state = mediaStateManager.getUpdatedMusicState()
            if (state != null) {
                updateNotification(state)
            }
            null
        }

        storageHelper.registerListener(prefsListener)

        scope.launch {
            QSStateProvider.isQsOpen.collectLatest { isOpen ->
                val wasOpen = isQsOpen
                isQsOpen = isOpen
                if (isOpen) {
                    if (storageHelper.hideNotificationOnQsOpen) {
                        cancelAndStop()
                    }
                } else if (wasOpen) {
                    mediaStateManager.getUpdatedMusicState()?.let {
                        updateNotification(it)
                    }
                }
            }
        }

        cachedOtherLiveUpdateActive = if (storageHelper.hideNotificationOnOtherLiveUpdate) {
            hasOtherLiveUpdateNotification()
        } else {
            false
        }

        mediaStateManager.start()
        syncQsDetectorActivation(hasActiveMedia = mediaStateManager.hasActiveSession())
    }

    fun cleanup() {
        logger.info("cleanup")
        if (!isInitialized) return
        isInitialized = false
        cancelAndStop()
        storageHelper.unregisterListener(prefsListener)
        lockScreenManager.cleanup()
        mediaStateManager.cleanup()
        artCache.clearAll()
        appNameCache.clear()
        launchPendingIntentCache.clear()
        QSStateProvider.setMonitoringNeeded(false)
        scope.cancel()
    }

    fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (!isInitialized || sbn == null) return
        val notification = sbn.notification ?: return
        val isMediaNotif = notification.category == Notification.CATEGORY_TRANSPORT ||
            notification.extras?.containsKey(Notification.EXTRA_MEDIA_SESSION) == true

        if (isMediaNotif) {
            scope.launch {
                val actionsChanged = withContext(Dispatchers.IO) {
                    artCache.cacheSourceNotificationInfo(sbn)
                }
                val needsSessionCheck = actionsChanged || !mediaStateManager.hasActiveSession()
                val pushed = if (needsSessionCheck) {
                    mediaStateManager.maybeUpdateMediaController()
                } else {
                    false
                }
                if (actionsChanged && !pushed) {
                    mediaStateManager.getUpdatedMusicState()?.let { state ->
                        if (state.packageName == sbn.packageName) {
                            updateNotification(state)
                        }
                    }
                }
            }
        }
    }

    fun onSourceNotificationRemoved(packageName: String) {
        if (!isInitialized) return
        artCache.clearPackageActions(packageName)
    }

    fun onTransportControlAction(action: String?) {
        mediaStateManager.handleTransportControl(action)
    }

    fun onNotificationDismissed() {
        isNotificationDismissed = true
        cancelAndStop()
        logger.info("Notification dismissed by user")
    }

    fun onAnyNotificationChanged() {
        if (!isInitialized) return
        if (!storageHelper.hideNotificationOnOtherLiveUpdate) {
            cachedOtherLiveUpdateActive = false
            return
        }
        // Avoid activeNotifications Binder IPC when no media session is active
        if (!mediaStateManager.hasActiveSession()) return

        val isOtherActive = hasOtherLiveUpdateNotification()
        if (isOtherActive != cachedOtherLiveUpdateActive) {
            cachedOtherLiveUpdateActive = isOtherActive
            mediaStateManager.getUpdatedMusicState()?.let {
                updateNotification(it)
            }
        }
    }

    private fun syncQsDetectorActivation(
        hasActiveMedia: Boolean = mediaStateManager.hasActiveSession()
    ) {
        QSStateProvider.setMonitoringNeeded(hasActiveMedia && storageHelper.hideNotificationOnQsOpen)
    }

    private fun cancelAndStop() {
        renderGeneration.incrementAndGet()
        renderJob?.cancel()
        renderJob = null
        pauseHideJob?.cancel()
        pauseHideJob = null
        notificationUpdateScheduler.stop()
        onCancelNotification()
    }

    private fun updateNotification(musicState: MusicState) {
        val prefs = storageHelper.readSnapshot()
        val effectivelyPlaying = musicState.isEffectivelyPlaying

        if (effectivelyPlaying) {
            isNotificationDismissed = false
            isPausedHidden = false
            pauseHideJob?.cancel()
            pauseHideJob = null
        } else {
            if (prefs.hideNotificationOnPause) {
                when (prefs.hideOnPauseOption) {
                    HideOnPauseOption.IMMEDIATELY -> {
                        if (isPausedHidden) {
                            cancelAndStop()
                            return
                        }
                        notificationUpdateScheduler.stop()
                        if (pauseHideJob == null || pauseHideJob?.isActive != true) {
                            pauseHideJob = scope.launch {
                                delay(PAUSE_DEBOUNCE_MS)
                                val latest = mediaStateManager.getUpdatedMusicState()
                                if (latest == null || !latest.isEffectivelyPlaying) {
                                    isPausedHidden = true
                                    cancelAndStop()
                                }
                            }
                        }
                        return
                    }
                    HideOnPauseOption.ONE_MINUTE -> {
                        if (isPausedHidden) {
                            cancelAndStop()
                            return
                        }
                        if (pauseHideJob == null || pauseHideJob?.isActive != true) {
                            logger.info("Scheduling hide-on-pause in 1 minute")
                            pauseHideJob = scope.launch {
                                delay(PAUSE_HIDE_DELAY_MS)
                                val latest = mediaStateManager.getUpdatedMusicState()
                                if (latest == null || !latest.isEffectivelyPlaying) {
                                    isPausedHidden = true
                                    cancelAndStop()
                                }
                            }
                        }
                    }
                }
            } else {
                isPausedHidden = false
                pauseHideJob?.cancel()
                pauseHideJob = null
            }
        }

        if (isNotificationDismissed) return

        val screenUnlocked = lockScreenManager.isScreenUnlocked()
        if ((!screenUnlocked && !prefs.showOnAod) ||
            (isQsOpen && prefs.hideNotificationOnQsOpen) ||
            prefs.disabledPackages.contains(musicState.packageName) ||
            (prefs.hideNotificationOnOtherLiveUpdate && cachedOtherLiveUpdateActive)
        ) {
            cancelAndStop()
            return
        }

        val nowElapsed = SystemClock.elapsedRealtime()
        if (musicState.trackKey != lastTrackKey) {
            lastTrackKey = musicState.trackKey
            trackStartElapsedMs = nowElapsed
        }

        val generation = renderGeneration.incrementAndGet()
        val elapsedSinceTrackStart = (nowElapsed - trackStartElapsedMs).coerceAtLeast(0L)

        // Stop any pending timer before launching IO render so slow HTTP artwork is never starved
        notificationUpdateScheduler.stop()
        renderJob?.cancel()
        renderJob = scope.launch {
            val notification = withContext(Dispatchers.IO) {
                buildNotification(musicState, prefs, elapsedSinceTrackStart)
            }
            ensureActive()
            if (generation == renderGeneration.get()) {
                onShowNotification(notification)
                val nextDelay = computeNextRefreshDelayMs(musicState, prefs)
                if (nextDelay != null && nextDelay > 0L) {
                    notificationUpdateScheduler.scheduleAfter(nextDelay)
                } else {
                    notificationUpdateScheduler.stop()
                }
            }
        }
    }

    private fun computeNextRefreshDelayMs(state: MusicState, prefs: SettingsSnapshot): Long? {
        if (!lockScreenManager.isScreenUnlocked()) return null
        if (!state.isPlaying) return null

        val nowElapsed = SystemClock.elapsedRealtime()
        val elapsedSinceStart = (nowElapsed - trackStartElapsedMs).coerceAtLeast(0L)
        val pillMode = prefs.pillContent
        val styleMode = prefs.notificationStyle
        val isNormalSpeed = abs(state.playbackSpeed - 1f) < 0.01f

        var minDelay: Long? = null
        fun consider(ms: Long) {
            minDelay = if (minDelay == null) ms else minOf(minDelay!!, ms)
        }

        if (pillMode == PillContent.TITLE_THEN_CHRONO && elapsedSinceStart < BRIEF_TITLE_DURATION_MS) {
            consider((BRIEF_TITLE_DURATION_MS - elapsedSinceStart).coerceAtLeast(150L))
        }

        if (!isNormalSpeed && (pillMode == PillContent.ELAPSED || pillMode == PillContent.REMAINING || pillMode == PillContent.TITLE_THEN_CHRONO)) {
            consider(NON_UNIT_SPEED_UPDATE_MS)
        }

        if (pillMode == PillContent.TITLE && prefs.isScrollEnabled && needsTickerScroll(state.title)) {
            consider(WORD_TICKER_INTERVAL_MS)
        }

        if (prefs.showTimestamp) {
            consider(NON_UNIT_SPEED_UPDATE_MS)
        }

        val showingProgressBar = prefs.showProgress &&
            !state.isLiveStream &&
            styleMode != NotificationCardStyle.METRIC
        if (showingProgressBar) {
            val adaptiveStep = (state.duration / 100L).coerceIn(PROGRESS_MIN_REFRESH_MS, PROGRESS_MAX_REFRESH_MS)
            consider(adaptiveStep)
        }

        return minDelay
    }

    private fun resolveAppName(packageName: String): String {
        return appNameCache.getOrPut(packageName) {
            context.packageManager.getAppName(
                packageName,
                context.getString(R.string.unknown_app)
            ).toString()
        }
    }

    private fun resolveFallbackContentIntent(packageName: String): PendingIntent? {
        launchPendingIntentCache[packageName]?.let { return it }
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return null
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pi = PendingIntent.getActivity(
            context,
            packageName.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        launchPendingIntentCache[packageName] = pi
        return pi
    }

    private fun buildNotification(
        musicState: MusicState,
        prefs: SettingsSnapshot,
        elapsedSinceTrackStartMs: Long,
    ): Notification {
        val nowElapsed = SystemClock.elapsedRealtime()
        val nowWall = System.currentTimeMillis()
        val positionMs = musicState.interpolatedPosition(nowElapsed)
        val durationMs = musicState.duration
        val isNormalSpeed = abs(musicState.playbackSpeed - 1f) < 0.01f

        val contentIntent = musicState.sessionActivity ?: resolveFallbackContentIntent(musicState.packageName)
        val musicAppName = resolveAppName(musicState.packageName)

        val cachedArtwork = if (prefs.showAlbumArt || prefs.useDynamicColor) {
            artCache.getOrLoadArtwork(musicState)
        } else {
            null
        }

        val accentColor: Int? = if (prefs.useDynamicColor) {
            cachedArtwork?.accentColor ?: artCache.getSourceColor(musicState.packageName)
        } else {
            null
        }

        val smallIcon: Icon = artCache.getSourceSmallIcon(musicState.packageName)
            ?: Icon.createWithResource(
                context,
                MusicProvider.getByAppNameOrPackage(musicAppName, musicState.packageName).iconRes
            )

        val effectiveStyle = if (prefs.notificationStyle == NotificationCardStyle.METRIC && Build.VERSION.SDK_INT < 37) {
            NotificationCardStyle.PROGRESS
        } else {
            prefs.notificationStyle
        }

        val pillMode = prefs.pillContent
        val useNativeMetricInChip = effectiveStyle == NotificationCardStyle.METRIC && Build.VERSION.SDK_INT >= 37
        val shortCriticalText = if (useNativeMetricInChip && pillMode != PillContent.TITLE && !musicState.isPlaying) {
            null
        } else {
            provideShortCriticalText(
                title = musicState.title,
                positionMs = positionMs,
                durationMs = durationMs,
                isPlaying = musicState.isPlaying,
                playbackSpeed = musicState.playbackSpeed,
                pillContent = pillMode,
                isScrollEnabled = prefs.isScrollEnabled,
                elapsedSinceTrackStartMs = elapsedSinceTrackStartMs,
                canUseNativeChronometer = true,
                briefTitleDurationMs = BRIEF_TITLE_DURATION_MS,
            )
        }

        val wantsNativeChronometer = shortCriticalText == null &&
            musicState.isPlaying &&
            isNormalSpeed &&
            !useNativeMetricInChip

        val isCountdownChrono = pillMode == PillContent.REMAINING && durationMs > 0L

        val builder = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIcon)
            .setContentTitle(musicState.title)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setVisibility(
                if (prefs.showOnAod) Notification.VISIBILITY_PUBLIC
                else Notification.VISIBILITY_PRIVATE
            )
            .setShortCriticalText(shortCriticalText)
            .setSubText(
                combineProviderAndTimestamp(
                    musicProvider = musicAppName,
                    showMusicProvider = prefs.showMusicProvider,
                    showTimestamp = prefs.showTimestamp,
                    positionMs = positionMs,
                    durationMs = durationMs
                )
            )

        if (wantsNativeChronometer) {
            val targetWhen = if (isCountdownChrono) {
                nowWall + (durationMs - positionMs).coerceAtLeast(0L)
            } else {
                nowWall - positionMs
            }
            builder
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(isCountdownChrono)
                .setWhen(targetWhen)
        } else {
            builder
                .setShowWhen(false)
                .setUsesChronometer(false)
        }

        if (Build.VERSION.SDK_INT >= 37) {
            builder.setRequestPromotedOngoing(true)
            builder.addExtras(Bundle().apply {
                putBoolean(Notification.EXTRA_PREFER_SMALL_ICON, true)
            })
        } else {
            builder.addExtras(Bundle().apply {
                putBoolean("android.requestPromotedOngoing", true)
            })
        }

        if (accentColor != null) {
            builder.setColor(accentColor)
        }

        when (effectiveStyle) {
            NotificationCardStyle.PROGRESS -> {
                if (prefs.showProgress) {
                    builder.setStyle(
                        buildNativeProgressStyle(
                            context = context,
                            durationMs = durationMs,
                            positionMs = positionMs,
                            accentColor = accentColor,
                            isIndeterminate = musicState.isLiveStream
                        )
                    )
                } else {
                    builder.setStyle(buildBaseBigTextStyle())
                }
            }
            NotificationCardStyle.METRIC -> {
                if (Build.VERSION.SDK_INT >= 37) {
                    val semanticStyle = if (prefs.useDynamicColor) {
                        AlbumArtCache.mapAccentColorToSemanticStyle(accentColor)
                    } else {
                        Notification.SEMANTIC_STYLE_UNSPECIFIED
                    }
                    builder.setStyle(
                        buildNativeMetricStyle(
                            context = context,
                            state = musicState,
                            positionMs = positionMs,
                            pillContent = pillMode,
                            allowCriticalMetricInChip = shortCriticalText == null,
                            criticalSemanticStyle = semanticStyle
                        )
                    )
                } else {
                    builder.setStyle(buildBaseBigTextStyle())
                }
            }
            NotificationCardStyle.COMPACT -> {
                builder.setStyle(buildBaseBigTextStyle())
                if (prefs.showProgress && !musicState.isLiveStream) {
                    builder.setProgress(
                        (durationMs / 1000L).coerceIn(1L, Int.MAX_VALUE.toLong()).toInt(),
                        (positionMs / 1000L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                        false
                    )
                }
            }
        }

        if (prefs.showAlbumArt && cachedArtwork?.bitmap != null) {
            builder.setLargeIcon(cachedArtwork.bitmap)
        }

        if (prefs.showArtistName || prefs.showAlbumName) {
            val contentText = buildArtistAlbumTitle(
                showArtistName = prefs.showArtistName,
                showAlbumName = prefs.showAlbumName,
                musicState = musicState
            )
            if (contentText.isNotEmpty()) {
                builder.setContentText(contentText)
            }
        }

        if (prefs.showActionButtons) {
            addSmartTransportActions(builder, musicState, prefs)
        }

        if (contentIntent != null) {
            builder.setContentIntent(contentIntent)
        }

        return builder.build()
    }

    private fun addSmartTransportActions(
        builder: Notification.Builder,
        state: MusicState,
        prefs: SettingsSnapshot,
    ) {
        val iconOnly = prefs.useIconOnlyActions
        val sourceActions = artCache.getSourceActions(state.packageName)

        if (prefs.replacePrevWithDeviceSwitcher) {
            builder.addAction(
                createDirectOutputSwitcherAction(
                    context = context,
                    targetPackage = state.packageName,
                    sessionToken = state.sessionToken,
                    requestCode = MediaStateManager.REQUEST_CODE_MEDIA_OUTPUT,
                    iconOnly = iconOnly
                )
            )
        } else if (state.actions == 0L || state.supportsAction(PlaybackState.ACTION_SKIP_TO_PREVIOUS)) {
            builder.addAction(
                createNativeMediaAction(
                    context = context,
                    iconRes = R.drawable.ic_skip_previous_rounded,
                    title = context.getString(R.string.action_previous),
                    action = MediaStateManager.ACTION_SKIP_TO_PREVIOUS,
                    requestCode = MediaStateManager.REQUEST_CODE_PREVIOUS,
                    iconOnly = iconOnly,
                    primaryEmphasis = false,
                    directPendingIntent = sourceActions?.previousIntent
                )
            )
        } else if (state.supportsAction(PlaybackState.ACTION_REWIND)) {
            builder.addAction(
                createNativeMediaAction(
                    context = context,
                    iconRes = R.drawable.ic_replay_10_rounded,
                    title = context.getString(R.string.action_rewind),
                    action = MediaStateManager.ACTION_REWIND,
                    requestCode = MediaStateManager.REQUEST_CODE_REWIND,
                    iconOnly = iconOnly,
                    primaryEmphasis = false,
                    directPendingIntent = sourceActions?.rewindIntent
                )
            )
        }

        val showPause = state.isEffectivelyPlaying
        builder.addAction(
            createNativeMediaAction(
                context = context,
                iconRes = if (showPause) R.drawable.ic_pause_rounded else R.drawable.ic_play_rounded,
                title = context.getString(if (showPause) R.string.action_pause else R.string.action_play),
                action = MediaStateManager.ACTION_PLAY_PAUSE,
                requestCode = MediaStateManager.REQUEST_CODE_PLAY_PAUSE,
                iconOnly = iconOnly,
                primaryEmphasis = true,
                directPendingIntent = sourceActions?.playPauseIntent,
                semanticAction = if (showPause) {
                    Notification.Action.SEMANTIC_ACTION_PAUSE
                } else {
                    Notification.Action.SEMANTIC_ACTION_PLAY
                }
            )
        )

        if (state.actions == 0L || state.supportsAction(PlaybackState.ACTION_SKIP_TO_NEXT)) {
            builder.addAction(
                createNativeMediaAction(
                    context = context,
                    iconRes = R.drawable.ic_skip_next_rounded,
                    title = context.getString(R.string.action_next),
                    action = MediaStateManager.ACTION_SKIP_TO_NEXT,
                    requestCode = MediaStateManager.REQUEST_CODE_NEXT,
                    iconOnly = iconOnly,
                    primaryEmphasis = false,
                    directPendingIntent = sourceActions?.nextIntent
                )
            )
        } else if (state.supportsAction(PlaybackState.ACTION_FAST_FORWARD)) {
            builder.addAction(
                createNativeMediaAction(
                    context = context,
                    iconRes = R.drawable.ic_forward_30_rounded,
                    title = context.getString(R.string.action_fast_forward),
                    action = MediaStateManager.ACTION_FAST_FORWARD,
                    requestCode = MediaStateManager.REQUEST_CODE_FAST_FORWARD,
                    iconOnly = iconOnly,
                    primaryEmphasis = false,
                    directPendingIntent = sourceActions?.fastForwardIntent
                )
            )
        }
    }
}
