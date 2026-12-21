package com.ross.livemedia.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ross.livemedia.R
import com.ross.livemedia.notification.NotificationPreviewState
import com.ross.livemedia.storage.NotificationCardStyle
import com.ross.livemedia.storage.PillContent
import com.ross.livemedia.storage.SettingsSnapshot
import com.ross.livemedia.utils.formatTime

enum class ExpressiveItemPosition {
    SINGLE,
    TOP,
    MIDDLE,
    BOTTOM
}

fun expressiveItemShape(position: ExpressiveItemPosition): RoundedCornerShape = when (position) {
    ExpressiveItemPosition.SINGLE -> RoundedCornerShape(24.dp)
    ExpressiveItemPosition.TOP -> RoundedCornerShape(
        topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp
    )
    ExpressiveItemPosition.MIDDLE -> RoundedCornerShape(6.dp)
    ExpressiveItemPosition.BOTTOM -> RoundedCornerShape(
        topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp
    )
}

@Composable
fun expressiveCanvasColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.background.luminance() < 0.5f) {
        scheme.surface
    } else {
        scheme.surfaceContainerLow
    }
}

@Composable
fun expressiveCardColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.background.luminance() < 0.5f) {
        scheme.surfaceContainer
    } else {
        scheme.surfaceContainerLowest
    }
}

@Composable
fun expressiveNestedCardColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.background.luminance() < 0.5f) {
        scheme.surfaceContainerHigh
    } else {
        scheme.surfaceContainer
    }
}

@Composable
fun ExpressiveSectionHeader(
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .padding(top = 20.dp, bottom = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (badge != null) {
                ExpressiveBadge(
                    text = badge,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ExpressiveBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ExpressiveSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    position: ExpressiveItemPosition = ExpressiveItemPosition.SINGLE,
    enabled: Boolean = true,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = expressiveItemShape(position),
        color = expressiveCardColor(),
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange
                )
                .alpha(if (enabled) 1f else 0.52f)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) {
                        ExpressiveBadge(
                            text = badge,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled
            )
        }
    }
}

@Composable
fun ExpressiveRadioRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
    position: ExpressiveItemPosition = ExpressiveItemPosition.SINGLE,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            expressiveCardColor()
        },
        label = "radioContainerColor"
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = expressiveItemShape(position),
        color = containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = onClick
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = null
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) {
                        ExpressiveBadge(
                            text = badge,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ExpressiveNavigationRow(
    title: String,
    subtitle: String? = null,
    trailingBadge: String? = null,
    onClick: () -> Unit,
    position: ExpressiveItemPosition = ExpressiveItemPosition.SINGLE,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = expressiveItemShape(position),
        color = expressiveCardColor(),
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (trailingBadge != null) {
                ExpressiveBadge(
                    text = trailingBadge,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Icon(
                painter = painterResource(R.drawable.ic_ui_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun LivePreviewHeroCard(
    snapshot: SettingsSnapshot,
    modifier: Modifier = Modifier
) {
    val liveTrack by NotificationPreviewState.track.collectAsState()
    var demoPlaying by remember { mutableStateOf(true) }
    val previewPlaying = liveTrack?.isPlaying ?: demoPlaying
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val fallbackAccent = if (isDark) Color(0xFF7B9EFF) else Color(0xFF3467EB)
    val artworkAccent = liveTrack?.accentColor?.let(::Color) ?: fallbackAccent
    val accentColor by animateColorAsState(
        targetValue = if (snapshot.useDynamicColor) artworkAccent else MaterialTheme.colorScheme.primary,
        label = "previewAccent"
    )
    val onAccentColor = if (accentColor.luminance() > 0.5f) Color(0xFF0A193D) else Color.White

    val displayTitle = liveTrack?.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.preview_track_title)
    val displayArtist = liveTrack?.artist ?: stringResource(R.string.preview_artist)
    val displayAlbum = liveTrack?.album ?: stringResource(R.string.preview_album)
    val displayProvider = liveTrack?.providerName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.preview_provider)
    val displayProviderIcon = liveTrack?.providerIconRes ?: R.drawable.qobuz_com
    val displayPositionMs = liveTrack?.positionMs ?: 102_000L
    val displayDurationMs = liveTrack?.durationMs ?: 260_000L
    val hasValidDuration = displayDurationMs > 0L
    val progressFraction = if (hasValidDuration) {
        (displayPositionMs.toFloat() / displayDurationMs.toFloat()).coerceIn(0.02f, 1f)
    } else {
        0.42f
    }
    val elapsedLabel = formatTime(displayPositionMs)
    val remainingLabel = if (hasValidDuration) {
        "-" + formatTime((displayDurationMs - displayPositionMs).coerceAtLeast(0L))
    } else {
        "--:--"
    }
    val durationLabel = if (hasValidDuration) formatTime(displayDurationMs) else "--:--"
    val chipShortTitle = if (liveTrack != null) {
        displayTitle.take(12)
    } else {
        stringResource(R.string.preview_chip_title)
    }

    // Android 16-18 renders the status bar Live Update chip in a neutral translucent system surface
    val chipContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val chipContentColor = MaterialTheme.colorScheme.onSurface

    val chipLabel = when (snapshot.pillContent) {
        PillContent.TITLE_THEN_CHRONO ->
            if (previewPlaying) "$chipShortTitle → $elapsedLabel"
            else chipShortTitle
        PillContent.ELAPSED -> if (previewPlaying) elapsedLabel else chipShortTitle
        PillContent.REMAINING -> if (previewPlaying && hasValidDuration) remainingLabel else chipShortTitle
        PillContent.TITLE ->
            if (snapshot.isScrollEnabled && snapshot.includeArtistInPill && displayArtist.isNotBlank()) {
                "${displayArtist.take(10)} → $chipShortTitle"
            } else {
                chipShortTitle
            }
    }

    val artistText = if (snapshot.showArtistName) displayArtist else ""
    val albumText = if (snapshot.showAlbumName) displayAlbum else ""
    val subtitleText = listOf(artistText, albumText).filter { it.isNotBlank() }.joinToString(" • ")

    val headerParts = buildList {
        if (snapshot.showMusicProvider) add(displayProvider)
        if (snapshot.showTimestamp && hasValidDuration) add("$elapsedLabel / $durationLabel")
        else if (snapshot.showTimestamp) add(elapsedLabel)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = expressiveNestedCardColor(),
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mock Android 18 Status Bar with Live Update Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "12:34",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = chipContainerColor,
                        contentColor = chipContentColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                painter = painterResource(displayProviderIcon),
                                contentDescription = null,
                                tint = chipContentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.preview_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Mock Android 18 Shade Notification Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = expressiveCardColor(),
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    // Header row (app icon + provider + timestamp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(displayProviderIcon),
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = if (headerParts.isNotEmpty()) {
                                headerParts.joinToString(" • ")
                            } else {
                                stringResource(R.string.app_name)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Title + subtitle + optional album art
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subtitleText.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = snapshot.showAlbumArt,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally()
                        ) {
                            val artBitmap = liveTrack?.albumArt
                            if (artBitmap != null && !artBitmap.isRecycled) {
                                Image(
                                    bitmap = artBitmap.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFF68A9FF),
                                                    Color(0xFF3B76F6),
                                                    Color(0xFF4C5EF5)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_music_note_rounded),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Dynamic middle body: ProgressStyle vs MetricStyle vs Compact
                    val hasBodyContent = snapshot.notificationStyle == NotificationCardStyle.METRIC || snapshot.showProgress
                    AnimatedVisibility(
                        visible = hasBodyContent,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            AnimatedContent(
                                targetState = Triple(
                                    snapshot.notificationStyle,
                                    snapshot.showProgress,
                                    previewPlaying
                                ),
                                label = "previewStyle"
                            ) { (style, showProgress, isPlaying) ->
                                when (style) {
                                    NotificationCardStyle.PROGRESS -> {
                                        if (showProgress) {
                                            PreviewProgressBar(accentColor = accentColor, progress = progressFraction)
                                        }
                                    }
                                    NotificationCardStyle.METRIC -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PreviewMetricChip(
                                                value = elapsedLabel,
                                                label = if (isPlaying) {
                                                    stringResource(R.string.metric_elapsed)
                                                } else {
                                                    stringResource(R.string.metric_paused)
                                                },
                                                highlight = true,
                                                accentColor = accentColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                            PreviewMetricChip(
                                                value = remainingLabel,
                                                label = stringResource(R.string.metric_remaining),
                                                highlight = false,
                                                accentColor = accentColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                            PreviewMetricChip(
                                                value = durationLabel,
                                                label = stringResource(R.string.metric_duration),
                                                highlight = false,
                                                accentColor = accentColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    NotificationCardStyle.COMPACT -> {
                                        if (showProgress) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(CircleShape)
                                                    .background(accentColor.copy(alpha = 0.2f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(progressFraction)
                                                        .fillMaxHeight()
                                                        .clip(CircleShape)
                                                        .background(accentColor)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Playback controls preview (interactive play/pause toggle)
                    AnimatedVisibility(
                        visible = snapshot.showActionButtons,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            if (snapshot.useIconOnlyActions) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PreviewIconPill(
                                        iconRes = if (snapshot.replacePrevWithDeviceSwitcher) {
                                            R.drawable.ic_cast
                                        } else {
                                            R.drawable.ic_skip_previous_rounded
                                        },
                                        contentDesc = if (snapshot.replacePrevWithDeviceSwitcher) {
                                            stringResource(R.string.action_output)
                                        } else {
                                            stringResource(R.string.action_previous)
                                        },
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        onClick = {},
                                        modifier = Modifier.weight(1f)
                                    )
                                    PreviewIconPill(
                                        iconRes = if (previewPlaying) {
                                            R.drawable.ic_pause_rounded
                                        } else {
                                            R.drawable.ic_play_rounded
                                        },
                                        contentDesc = if (previewPlaying) {
                                            stringResource(R.string.action_pause)
                                        } else {
                                            stringResource(R.string.action_play)
                                        },
                                        containerColor = accentColor,
                                        contentColor = onAccentColor,
                                        onClick = { if (liveTrack == null) demoPlaying = !demoPlaying },
                                        modifier = Modifier.weight(1.35f)
                                    )
                                    PreviewIconPill(
                                        iconRes = R.drawable.ic_skip_next_rounded,
                                        contentDesc = stringResource(R.string.action_next),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        onClick = {},
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (snapshot.replacePrevWithDeviceSwitcher) {
                                            stringResource(R.string.action_output)
                                        } else {
                                            stringResource(R.string.action_previous)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (previewPlaying) {
                                            stringResource(R.string.action_pause)
                                        } else {
                                            stringResource(R.string.action_play)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accentColor,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { if (liveTrack == null) demoPlaying = !demoPlaying }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.action_next),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewProgressBar(
    accentColor: Color,
    progress: Float
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(progress)
                .height(6.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        // Vertical M3 Expressive capsule playhead thumb (matches ic_progress_thumb)
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(14.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        Box(
            modifier = Modifier
                .weight(1f - progress)
                .height(6.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.22f))
        )
    }
}

@Composable
private fun PreviewMetricChip(
    value: String,
    label: String,
    highlight: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) {
            accentColor.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp
                ),
                color = if (highlight) accentColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PreviewIconPill(
    iconRes: Int,
    contentDesc: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(34.dp),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDesc,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
