package com.ross.livemedia.ui.screen

import android.content.SharedPreferences
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ross.livemedia.BuildConfig
import com.ross.livemedia.R
import com.ross.livemedia.storage.AppThemeMode
import com.ross.livemedia.storage.HideOnPauseOption
import com.ross.livemedia.storage.NotificationCardStyle
import com.ross.livemedia.storage.PillContent
import com.ross.livemedia.storage.StorageHelper
import com.ross.livemedia.ui.components.ExpressiveItemPosition
import com.ross.livemedia.ui.components.ExpressiveNavigationRow
import com.ross.livemedia.ui.components.ExpressiveRadioRow
import com.ross.livemedia.ui.components.ExpressiveSectionHeader
import com.ross.livemedia.ui.components.ExpressiveSwitchRow
import com.ross.livemedia.ui.components.LivePreviewHeroCard
import com.ross.livemedia.ui.components.expressiveCanvasColor
import com.ross.livemedia.ui.components.expressiveCardColor
import com.ross.livemedia.ui.components.expressiveItemShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    storageHelper: StorageHelper,
    hasAccessibilityPermission: Boolean,
    appThemeMode: AppThemeMode,
    onAppThemeModeChange: (AppThemeMode) -> Unit,
    onRequestAccessibilityPermission: () -> Unit,
    onNavigateToAppSelection: () -> Unit
) {
    var snapshot by remember { mutableStateOf(storageHelper.readSnapshot()) }
    var pendingEnableHideOnQs by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    DisposableEffect(storageHelper) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            snapshot = storageHelper.readSnapshot()
        }
        storageHelper.registerListener(listener)
        onDispose { storageHelper.unregisterListener(listener) }
    }

    // Automatically complete enabling "Hide when shade opens" right after granting Accessibility
    LaunchedEffect(hasAccessibilityPermission) {
        if (hasAccessibilityPermission && pendingEnableHideOnQs) {
            pendingEnableHideOnQs = false
            storageHelper.hideNotificationOnQsOpen = true
            snapshot = storageHelper.readSnapshot()
        }
    }

    fun update(block: StorageHelper.() -> Unit) {
        storageHelper.block()
        snapshot = storageHelper.readSnapshot()
    }

    val isMetricStyle = snapshot.notificationStyle == NotificationCardStyle.METRIC
    val isTitlePill = snapshot.pillContent == PillContent.TITLE

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = expressiveCanvasColor(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = expressiveCanvasColor(),
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 28.dp
            )
        ) {
            // 0. Status Banner + Real-Time Live Preview Hero
            item(key = "status_hero") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusBannerCard()
                    LivePreviewHeroCard(snapshot = snapshot)
                }
            }

            // 1. Status Bar Chip (highest priority daily interaction)
            item(key = "section_pill") {
                ExpressiveSectionHeader(
                    title = stringResource(R.string.section_status_bar_pill),
                    subtitle = stringResource(R.string.section_status_bar_pill_sub)
                )
                Column {
                    ExpressiveRadioRow(
                        title = stringResource(R.string.pill_option_title_then_chrono),
                        subtitle = stringResource(R.string.pill_option_title_then_chrono_desc),
                        badge = stringResource(R.string.badge_recommended),
                        selected = snapshot.pillContent == PillContent.TITLE_THEN_CHRONO,
                        onClick = { update { pillContent = PillContent.TITLE_THEN_CHRONO } },
                        position = ExpressiveItemPosition.TOP
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    ExpressiveRadioRow(
                        title = stringResource(R.string.pill_option_elapsed),
                        subtitle = stringResource(R.string.pill_option_elapsed_desc),
                        selected = snapshot.pillContent == PillContent.ELAPSED,
                        onClick = { update { pillContent = PillContent.ELAPSED } },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    ExpressiveRadioRow(
                        title = stringResource(R.string.pill_option_remaining),
                        subtitle = stringResource(R.string.pill_option_remaining_desc),
                        selected = snapshot.pillContent == PillContent.REMAINING,
                        onClick = { update { pillContent = PillContent.REMAINING } },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    ExpressiveRadioRow(
                        title = stringResource(R.string.pill_option_title),
                        subtitle = stringResource(R.string.pill_option_title_desc),
                        selected = isTitlePill,
                        onClick = { update { pillContent = PillContent.TITLE } },
                        position = if (isTitlePill) {
                            ExpressiveItemPosition.MIDDLE
                        } else {
                            ExpressiveItemPosition.BOTTOM
                        }
                    )
                    AnimatedVisibility(
                        visible = isTitlePill,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(2.dp))
                            ExpressiveSwitchRow(
                                title = stringResource(R.string.setting_scroll_text),
                                subtitle = stringResource(R.string.setting_scroll_text_desc),
                                checked = snapshot.isScrollEnabled,
                                onCheckedChange = { checked -> update { isScrollEnabled = checked } },
                                position = if (snapshot.isScrollEnabled) {
                                    ExpressiveItemPosition.MIDDLE
                                } else {
                                    ExpressiveItemPosition.BOTTOM
                                }
                            )
                            AnimatedVisibility(
                                visible = snapshot.isScrollEnabled,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    ExpressiveSwitchRow(
                                        title = stringResource(R.string.setting_include_artist_in_pill),
                                        subtitle = stringResource(R.string.setting_include_artist_in_pill_desc),
                                        checked = snapshot.includeArtistInPill,
                                        onCheckedChange = { checked ->
                                            update { includeArtistInPill = checked }
                                        },
                                        position = ExpressiveItemPosition.BOTTOM
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Notification Shade Card Style & Elements
            item(key = "section_card_style") {
                ExpressiveSectionHeader(
                    title = stringResource(R.string.section_notification_style),
                    subtitle = stringResource(R.string.section_notification_style_sub),
                    badge = stringResource(R.string.badge_android_17)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = expressiveItemShape(ExpressiveItemPosition.TOP),
                        color = expressiveCardColor(),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val styles = listOf(
                                NotificationCardStyle.PROGRESS to stringResource(R.string.style_label_progress),
                                NotificationCardStyle.METRIC to stringResource(R.string.style_label_metric),
                                NotificationCardStyle.COMPACT to stringResource(R.string.style_label_compact)
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                styles.forEachIndexed { index, (style, label) ->
                                    SegmentedButton(
                                        selected = snapshot.notificationStyle == style,
                                        onClick = { update { notificationStyle = style } },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = styles.size
                                        )
                                    ) {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Text(
                                text = when (snapshot.notificationStyle) {
                                    NotificationCardStyle.PROGRESS -> stringResource(R.string.style_hint_progress)
                                    NotificationCardStyle.METRIC -> stringResource(R.string.style_hint_metric)
                                    NotificationCardStyle.COMPACT -> stringResource(R.string.style_hint_compact)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_show_album_art),
                        subtitle = stringResource(R.string.setting_show_album_art_desc),
                        checked = snapshot.showAlbumArt,
                        onCheckedChange = { checked -> update { showAlbumArt = checked } },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_dynamic_color),
                        subtitle = stringResource(R.string.setting_dynamic_color_desc),
                        checked = snapshot.useDynamicColor,
                        onCheckedChange = { checked -> update { useDynamicColor = checked } },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_show_progress),
                        subtitle = if (isMetricStyle) {
                            stringResource(R.string.setting_show_progress_disabled_metric)
                        } else {
                            stringResource(R.string.setting_show_progress_desc)
                        },
                        checked = snapshot.showProgress && !isMetricStyle,
                        onCheckedChange = { checked -> update { showProgress = checked } },
                        enabled = !isMetricStyle,
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_show_artist_name),
                        subtitle = stringResource(R.string.setting_show_artist_name_desc),
                        checked = snapshot.showArtistName,
                        onCheckedChange = { checked -> update { showArtistName = checked } },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_show_album_name),
                        subtitle = stringResource(R.string.setting_show_album_name_desc),
                        checked = snapshot.showAlbumName,
                        onCheckedChange = { checked -> update { showAlbumName = checked } },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_show_music_provider),
                        subtitle = stringResource(R.string.setting_show_music_provider_desc),
                        checked = snapshot.showMusicProvider,
                        onCheckedChange = { checked -> update { showMusicProvider = checked } },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_show_timestamp),
                        subtitle = stringResource(R.string.setting_show_timestamp_desc),
                        checked = snapshot.showTimestamp,
                        onCheckedChange = { checked -> update { showTimestamp = checked } },
                        position = ExpressiveItemPosition.BOTTOM
                    )
                }
            }

            // 3. Playback Controls
            item(key = "section_controls") {
                ExpressiveSectionHeader(
                    title = stringResource(R.string.section_playback_controls),
                    subtitle = stringResource(R.string.section_playback_controls_sub)
                )
                Column {
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_show_action_buttons),
                        subtitle = stringResource(R.string.setting_show_action_buttons_desc),
                        checked = snapshot.showActionButtons,
                        onCheckedChange = { checked -> update { showActionButtons = checked } },
                        position = if (snapshot.showActionButtons) {
                            ExpressiveItemPosition.TOP
                        } else {
                            ExpressiveItemPosition.SINGLE
                        }
                    )
                    AnimatedVisibility(
                        visible = snapshot.showActionButtons,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(2.dp))
                            ExpressiveSwitchRow(
                                title = stringResource(R.string.setting_icon_only_actions),
                                subtitle = stringResource(R.string.setting_icon_only_actions_desc),
                                checked = snapshot.useIconOnlyActions,
                                onCheckedChange = { checked -> update { useIconOnlyActions = checked } },
                                position = ExpressiveItemPosition.MIDDLE
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            ExpressiveSwitchRow(
                                title = stringResource(R.string.setting_replace_prev_with_device_switcher),
                                subtitle = stringResource(R.string.setting_replace_prev_with_device_switcher_desc),
                                checked = snapshot.replacePrevWithDeviceSwitcher,
                                onCheckedChange = { checked ->
                                    update { replacePrevWithDeviceSwitcher = checked }
                                },
                                position = ExpressiveItemPosition.BOTTOM
                            )
                        }
                    }
                }
            }

            // 4. Smart Visibility & Lock Screen Behavior
            item(key = "section_visibility") {
                ExpressiveSectionHeader(
                    title = stringResource(R.string.section_smart_visibility),
                    subtitle = stringResource(R.string.section_smart_visibility_sub)
                )
                Column {
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_hide_on_pause),
                        subtitle = stringResource(R.string.setting_hide_on_pause_desc),
                        checked = snapshot.hideNotificationOnPause,
                        onCheckedChange = { checked -> update { hideNotificationOnPause = checked } },
                        position = ExpressiveItemPosition.TOP
                    )
                    AnimatedVisibility(
                        visible = snapshot.hideNotificationOnPause,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = expressiveItemShape(ExpressiveItemPosition.MIDDLE),
                                color = expressiveCardColor(),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val options = listOf(
                                        HideOnPauseOption.IMMEDIATELY to stringResource(R.string.setting_hide_on_pause_immediately),
                                        HideOnPauseOption.ONE_MINUTE to stringResource(R.string.setting_hide_on_pause_1min)
                                    )
                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                        options.forEachIndexed { index, (option, label) ->
                                            SegmentedButton(
                                                selected = snapshot.hideOnPauseOption == option,
                                                onClick = { update { hideOnPauseOption = option } },
                                                shape = SegmentedButtonDefaults.itemShape(
                                                    index = index,
                                                    count = options.size
                                                )
                                            ) {
                                                Text(text = label, maxLines = 1)
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (snapshot.hideOnPauseOption == HideOnPauseOption.IMMEDIATELY) {
                                            stringResource(R.string.setting_hide_on_pause_hint_imm)
                                        } else {
                                            stringResource(R.string.setting_hide_on_pause_hint_1min)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_hide_on_other_live_update),
                        subtitle = stringResource(R.string.setting_hide_on_other_live_update_desc),
                        checked = snapshot.hideNotificationOnOtherLiveUpdate,
                        onCheckedChange = { checked ->
                            update { hideNotificationOnOtherLiveUpdate = checked }
                        },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_show_on_aod),
                        subtitle = stringResource(R.string.setting_show_on_aod_desc),
                        checked = snapshot.showOnAod,
                        onCheckedChange = { checked -> update { showOnAod = checked } },
                        position = ExpressiveItemPosition.MIDDLE
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    ExpressiveSwitchRow(
                        title = stringResource(R.string.setting_hide_on_qs),
                        subtitle = stringResource(R.string.setting_hide_on_qs_desc),
                        badge = if (!hasAccessibilityPermission) {
                            stringResource(R.string.badge_accessibility)
                        } else {
                            null
                        },
                        checked = snapshot.hideNotificationOnQsOpen && hasAccessibilityPermission,
                        onCheckedChange = { checked ->
                            if (checked && !hasAccessibilityPermission) {
                                pendingEnableHideOnQs = true
                                onRequestAccessibilityPermission()
                            } else {
                                pendingEnableHideOnQs = false
                                update { hideNotificationOnQsOpen = checked }
                            }
                        },
                        position = ExpressiveItemPosition.BOTTOM
                    )
                }
            }

            // 5. Players & App Theme
            item(key = "section_players_app") {
                ExpressiveSectionHeader(
                    title = stringResource(R.string.section_players_and_app),
                    subtitle = stringResource(R.string.section_players_and_app_sub)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ExpressiveNavigationRow(
                        title = stringResource(R.string.setting_app_selection),
                        subtitle = stringResource(R.string.setting_app_selection_desc),
                        trailingBadge = if (snapshot.disabledPackages.isEmpty()) {
                            stringResource(R.string.app_all_enabled)
                        } else {
                            stringResource(R.string.app_disabled_count, snapshot.disabledPackages.size)
                        },
                        onClick = onNavigateToAppSelection,
                        position = ExpressiveItemPosition.TOP
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = expressiveItemShape(ExpressiveItemPosition.BOTTOM),
                        color = expressiveCardColor(),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.setting_app_theme),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val modes = listOf(
                                AppThemeMode.SYSTEM to stringResource(R.string.theme_system),
                                AppThemeMode.LIGHT to stringResource(R.string.theme_light),
                                AppThemeMode.DARK to stringResource(R.string.theme_dark)
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                modes.forEachIndexed { index, (mode, label) ->
                                    SegmentedButton(
                                        selected = appThemeMode == mode,
                                        onClick = { onAppThemeModeChange(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = modes.size
                                        )
                                    ) {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Version footer
            item(key = "footer") {
                Spacer(modifier = Modifier.height(22.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            R.string.version_footer,
                            stringResource(R.string.app_name),
                            BuildConfig.VERSION_NAME
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBannerCard() {
    val containerColor = MaterialTheme.colorScheme.primaryContainer
    val contentColor = MaterialTheme.colorScheme.onPrimaryContainer

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = contentColor.copy(alpha = 0.14f),
                contentColor = contentColor,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ui_check),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.status_ready_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor
                )
                Text(
                    text = stringResource(R.string.status_ready_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.86f)
                )
            }
        }
    }
}
