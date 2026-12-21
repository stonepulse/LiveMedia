package com.ross.livemedia.notification

import android.graphics.Bitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NotificationPreviewTrack(
    val trackKey: String,
    val title: String,
    val artist: String,
    val album: String,
    val providerName: String,
    val providerIconRes: Int,
    val positionMs: Long,
    val durationMs: Long,
    val isPlaying: Boolean,
    val albumArt: Bitmap?,
    val accentColor: Int?
)

/**
 * Lightweight in-memory bridge publishing the currently active track to the
 * Settings live preview card. Cleared immediately on noActiveMedia/cleanup.
 */
object NotificationPreviewState {
    private val mutableTrack = MutableStateFlow<NotificationPreviewTrack?>(null)
    val track: StateFlow<NotificationPreviewTrack?> = mutableTrack.asStateFlow()

    fun publishIfChanged(next: NotificationPreviewTrack) {
        val current = mutableTrack.value
        val sameVisualState = current != null &&
            current.trackKey == next.trackKey &&
            current.title == next.title &&
            current.artist == next.artist &&
            current.album == next.album &&
            current.providerName == next.providerName &&
            current.providerIconRes == next.providerIconRes &&
            current.durationMs == next.durationMs &&
            current.isPlaying == next.isPlaying &&
            current.accentColor == next.accentColor &&
            current.albumArt === next.albumArt &&
            (current.positionMs / 1000L) == (next.positionMs / 1000L)

        if (!sameVisualState) {
            mutableTrack.value = next
        }
    }

    fun clear() {
        if (mutableTrack.value != null) {
            mutableTrack.value = null
        }
    }
}
