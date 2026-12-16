package com.ross.livemedia.qs

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.graphics.Rect
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import com.ross.livemedia.BuildConfig
import com.ross.livemedia.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Optimized Quick Settings / Notification Shade detector for Android 17/18 (including Dual Shade).
 * Dynamically disables accessibility event delivery when no media is active or hide-on-QS is off.
 */
class QSStateListener : AccessibilityService() {
    private val logger = Logger("QSStateListener")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val boundsScratch = Rect()

    override fun onServiceConnected() {
        super.onServiceConnected()
        scope.launch {
            QSStateProvider.isMonitoringNeeded.collectLatest { needed ->
                applyEventMask(needed)
            }
        }
    }

    override fun onDestroy() {
        QSStateProvider.updateQsState(false)
        scope.cancel()
        super.onDestroy()
    }

    private fun applyEventMask(enabled: Boolean) {
        val info = serviceInfo ?: return
        val desiredEvents = if (enabled) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOWS_CHANGED
        } else {
            0
        }
        if (info.eventTypes != desiredEvents) {
            info.eventTypes = desiredEvents
            info.flags = AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            serviceInfo = info
            if (!enabled) QSStateProvider.updateQsState(false)
            if (BuildConfig.DEBUG) {
                logger.info("QS accessibility monitoring=$enabled")
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !QSStateProvider.isMonitoringNeeded.value) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) return

        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val screenBounds = wm.currentWindowMetrics.bounds
        val screenHeight = screenBounds.height()
        val screenWidth = screenBounds.width()
        var isQsOpen = false

        for (window in windows) {
            if (window.type != AccessibilityWindowInfo.TYPE_SYSTEM) continue
            val root = window.root ?: continue
            val pkgName = root.packageName?.toString()
            if (pkgName != SYSTEM_UI_PACKAGE) continue

            window.getBoundsInScreen(boundsScratch)
            val windowHeight = boundsScratch.height()
            val windowWidth = boundsScratch.width()
            val childCount = root.childCount

            val isClassicShade = windowHeight > screenHeight * 0.55f &&
                windowWidth > screenWidth * 0.9f &&
                childCount > 3
            val isDualShadePanel = windowHeight > screenHeight * 0.45f &&
                windowWidth > screenWidth * 0.42f &&
                boundsScratch.top <= screenHeight * 0.12f &&
                childCount > 4

            if (isClassicShade || isDualShadePanel) {
                isQsOpen = true
                break
            }
        }

        QSStateProvider.updateQsState(isQsOpen)
    }

    override fun onInterrupt() {}

    companion object {
        private const val SYSTEM_UI_PACKAGE = "com.android.systemui"
    }
}
