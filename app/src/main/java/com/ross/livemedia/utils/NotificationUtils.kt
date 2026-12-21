package com.ross.livemedia.utils

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.Icon
import android.media.session.MediaSession
import android.os.Build
import android.os.SystemClock
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import com.ross.livemedia.R
import com.ross.livemedia.media.MusicState
import com.ross.livemedia.media.OutputSwitcherActivity
import com.ross.livemedia.notification.MediaActionReceiver
import com.ross.livemedia.storage.PillContent
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

private val resourceIconCache = ConcurrentHashMap<Int, Icon>()
private val tintedIconCache = ConcurrentHashMap<Long, Icon>()
private const val MAX_TINTED_ICON_CACHE = 16

private fun cachedResourceIcon(context: Context, @DrawableRes resId: Int): Icon =
    resourceIconCache.getOrPut(resId) { Icon.createWithResource(context, resId) }

private fun cachedTintedIcon(context: Context, @DrawableRes resId: Int, tintColor: Int): Icon {
    val brightened = brightenProgressAccent(tintColor)
    val key = (resId.toLong() shl 32) or (brightened.toLong() and 0xFFFF_FFFFL)
    tintedIconCache[key]?.let { return it }
    if (tintedIconCache.size >= MAX_TINTED_ICON_CACHE) {
        tintedIconCache.clear()
    }
    return Icon.createWithResource(context, resId).apply {
        setTint(brightened)
    }.also { tintedIconCache[key] = it }
}

/**
 * Ensures artwork-extracted accents stay vibrant and legible on dark notification surfaces.
 */
internal fun brightenProgressAccent(color: Int): Int {
    val hsv = FloatArray(3)
    Color.colorToHSV(color, hsv)
    hsv[1] = hsv[1].coerceAtLeast(0.62f)
    hsv[2] = hsv[2].coerceAtLeast(0.94f)
    return Color.HSVToColor(Color.alpha(color), hsv)
}

/**
 * Native Material 3 Expressive ProgressStyle (Android 16+ / API 36+).
 * Uses setStyledByProgress(true) + a single segment + setProgress(...) so SystemUI
 * handles smooth native animation and theme-adaptive styling automatically.
 */
fun buildNativeProgressStyle(
    context: Context,
    durationMs: Long,
    positionMs: Long,
    accentColor: Int?,
    isIndeterminate: Boolean,
): Notification.ProgressStyle {
    val style = Notification.ProgressStyle()
        .setStyledByProgress(true)

    if (isIndeterminate || durationMs <= 0L) {
        return style.setProgressIndeterminate(true)
    }

    val totalUnits = (durationMs / 1000L).coerceIn(1L, 86_400L).toInt()
    val currentUnits = (positionMs / 1000L).coerceIn(0L, totalUnits.toLong()).toInt()

    val segment = Notification.ProgressStyle.Segment(totalUnits).apply {
        if (accentColor != null) {
            setColor(brightenProgressAccent(accentColor))
        } else if (Build.VERSION.SDK_INT >= 37) {
            setSemanticStyle(Notification.SEMANTIC_STYLE_INFO)
        }
    }

    return style
        .setProgressSegments(listOf(segment))
        .setProgressTrackerIcon(cachedResourceIcon(context, R.drawable.ic_progress_thumb))
        .setProgress(currentUnits)
}

/**
 * Native Android 17+ MetricStyle (API 37+) with live system-ticked TimeDifference metrics,
 * paused-state support, and optional semantic color hint on the critical chip metric.
 */
@RequiresApi(37)
fun buildNativeMetricStyle(
    context: Context,
    state: MusicState,
    positionMs: Long,
    pillContent: PillContent,
    allowCriticalMetricInChip: Boolean,
    criticalSemanticStyle: Int = Notification.SEMANTIC_STYLE_UNSPECIFIED,
): Notification.MetricStyle {
    val nowElapsed = SystemClock.elapsedRealtime()
    val durationMs = state.duration
    val isNormalSpeed = abs(state.playbackSpeed - 1f) < 0.01f
    val isLive = state.isLiveStream

    val style = Notification.MetricStyle()

    if (isLive) {
        val liveSemantic = if (criticalSemanticStyle != Notification.SEMANTIC_STYLE_UNSPECIFIED) {
            criticalSemanticStyle
        } else {
            Notification.SEMANTIC_STYLE_INFO
        }
        val liveMetric = Notification.Metric(
            Notification.Metric.FixedText(
                context.getString(if (state.isEffectivelyPlaying) R.string.metric_live else R.string.metric_paused)
            ),
            context.getString(R.string.metric_elapsed),
            liveSemantic
        )
        style.addMetric(liveMetric)
        style.setCriticalMetric(if (allowCriticalMetricInChip) 0 else Notification.MetricStyle.METRIC_INDEX_NONE)
        return style
    }

    val remainingMs = (durationMs - positionMs).coerceAtLeast(0L)
    val preferRemainingPrimary = pillContent == PillContent.REMAINING

    val elapsedMetricValue: Notification.Metric.MetricValue = when {
        state.isPlaying && isNormalSpeed -> Notification.Metric.TimeDifference.forStopwatch(
            nowElapsed - positionMs,
            Notification.Metric.TimeDifference.FORMAT_CHRONOMETER
        )
        !state.isEffectivelyPlaying -> Notification.Metric.TimeDifference.forPausedStopwatch(
            Duration.ofMillis(positionMs),
            Notification.Metric.TimeDifference.FORMAT_CHRONOMETER
        )
        else -> Notification.Metric.FixedText(formatTime(positionMs))
    }

    val remainingMetricValue: Notification.Metric.MetricValue = when {
        state.isPlaying && isNormalSpeed -> Notification.Metric.TimeDifference.forTimer(
            nowElapsed + remainingMs,
            Notification.Metric.TimeDifference.FORMAT_CHRONOMETER
        )
        !state.isEffectivelyPlaying -> Notification.Metric.TimeDifference.forPausedTimer(
            Duration.ofMillis(remainingMs),
            Notification.Metric.TimeDifference.FORMAT_CHRONOMETER
        )
        else -> Notification.Metric.FixedText(formatTime(remainingMs))
    }

    val elapsedSemantic = if (!preferRemainingPrimary) criticalSemanticStyle else Notification.SEMANTIC_STYLE_UNSPECIFIED
    val remainingSemantic = if (preferRemainingPrimary) criticalSemanticStyle else Notification.SEMANTIC_STYLE_UNSPECIFIED

    val elapsedMetric = if (elapsedSemantic != Notification.SEMANTIC_STYLE_UNSPECIFIED) {
        Notification.Metric(elapsedMetricValue, context.getString(R.string.metric_elapsed), elapsedSemantic)
    } else {
        Notification.Metric(elapsedMetricValue, context.getString(R.string.metric_elapsed))
    }
    val remainingMetric = if (remainingSemantic != Notification.SEMANTIC_STYLE_UNSPECIFIED) {
        Notification.Metric(remainingMetricValue, context.getString(R.string.metric_remaining), remainingSemantic)
    } else {
        Notification.Metric(remainingMetricValue, context.getString(R.string.metric_remaining))
    }
    val durationMetric = Notification.Metric(
        Notification.Metric.FixedText(formatTime(durationMs)),
        context.getString(R.string.metric_duration)
    )

    if (preferRemainingPrimary) {
        style.addMetric(remainingMetric)
        style.addMetric(elapsedMetric)
    } else {
        style.addMetric(elapsedMetric)
        style.addMetric(remainingMetric)
    }

    if (!isNormalSpeed) {
        val speedLabel = String.format(java.util.Locale.US, "%.2gx", state.playbackSpeed)
        style.addMetric(
            Notification.Metric(
                Notification.Metric.FixedText(speedLabel),
                context.getString(R.string.metric_speed),
                Notification.SEMANTIC_STYLE_INFO
            )
        )
    } else {
        style.addMetric(durationMetric)
    }

    style.setCriticalMetric(
        if (allowCriticalMetricInChip) 0 else Notification.MetricStyle.METRIC_INDEX_NONE
    )
    return style
}

fun buildBaseBigTextStyle(): Notification.BigTextStyle = Notification.BigTextStyle()

/**
 * Direct Activity PendingIntent for OutputSwitcherActivity, avoiding Android 12+/14+
 * indirect notification trampoline and Background Activity Launch (BAL) restrictions.
 */
fun createDirectOutputSwitcherAction(
    context: Context,
    targetPackage: String,
    sessionToken: MediaSession.Token?,
    requestCode: Int,
    iconOnly: Boolean,
    iconTintColor: Int? = null,
): Notification.Action {
    val intent = Intent(context, OutputSwitcherActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        putExtra(OutputSwitcherActivity.EXTRA_TARGET_PACKAGE, targetPackage)
        if (sessionToken != null) {
            putExtra(OutputSwitcherActivity.EXTRA_MEDIA_TOKEN, sessionToken)
        }
    }
    val pendingIntent = PendingIntent.getActivity(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )
    return buildStyledAction(
        context = context,
        iconRes = R.drawable.ic_cast,
        title = context.getString(R.string.action_output),
        pendingIntent = pendingIntent,
        iconOnly = iconOnly,
        primaryEmphasis = false,
        semanticAction = Notification.Action.SEMANTIC_ACTION_NONE,
        iconTintColor = iconTintColor
    )
}

/**
 * Builds a native Notification.Action using either the player's own trusted PendingIntent
 * (extracted from its MediaStyle notification — 100% reliable on Media3 apps like Qobuz)
 * or our BroadcastReceiver fallback, while applying Android 17+ M3 Expressive
 * STYLE_ICON_ONLY, EMPHASIS_PRIMARY/SECONDARY, and semantic action hints.
 */
fun createNativeMediaAction(
    context: Context,
    @DrawableRes iconRes: Int,
    title: String,
    action: String,
    requestCode: Int,
    iconOnly: Boolean,
    primaryEmphasis: Boolean,
    directPendingIntent: PendingIntent? = null,
    semanticAction: Int = Notification.Action.SEMANTIC_ACTION_NONE,
    iconTintColor: Int? = null,
): Notification.Action {
    val pendingIntent = directPendingIntent ?: run {
        val intent = Intent(context, MediaActionReceiver::class.java).apply {
            this.action = action
        }
        PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
    return buildStyledAction(
        context = context,
        iconRes = iconRes,
        title = title,
        pendingIntent = pendingIntent,
        iconOnly = iconOnly,
        primaryEmphasis = primaryEmphasis,
        semanticAction = semanticAction,
        iconTintColor = iconTintColor
    )
}

private fun buildStyledAction(
    context: Context,
    @DrawableRes iconRes: Int,
    title: String,
    pendingIntent: PendingIntent,
    iconOnly: Boolean,
    primaryEmphasis: Boolean,
    semanticAction: Int,
    iconTintColor: Int? = null,
): Notification.Action {
    val icon = if (iconTintColor != null) {
        cachedTintedIcon(context, iconRes, iconTintColor)
    } else {
        cachedResourceIcon(context, iconRes)
    }
    val builder = Notification.Action.Builder(
        icon,
        title,
        pendingIntent
    )
    if (semanticAction != Notification.Action.SEMANTIC_ACTION_NONE) {
        builder.setSemanticAction(semanticAction)
    }
    if (Build.VERSION.SDK_INT >= 37) {
        builder.setStyleHint(
            if (iconOnly) Notification.Action.STYLE_ICON_ONLY else Notification.Action.STYLE_AUTO
        )
        builder.setEmphasisHint(
            if (primaryEmphasis) Notification.Action.EMPHASIS_PRIMARY else Notification.Action.EMPHASIS_SECONDARY
        )
    }
    return builder.build()
}
