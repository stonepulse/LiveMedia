package com.ross.livemedia.ui.screen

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ross.livemedia.R
import com.ross.livemedia.ui.components.ExpressiveBadge
import com.ross.livemedia.ui.components.ExpressiveItemPosition
import com.ross.livemedia.ui.components.expressiveCanvasColor
import com.ross.livemedia.ui.components.expressiveCardColor
import com.ross.livemedia.ui.components.expressiveItemShape

@Composable
fun PermissionScreen(
    hasNotificationListenerPermission: Boolean,
    hasPostNotificationPermission: Boolean,
    hasPromotedNotificationPermission: Boolean,
    hasAccessibilityPermission: Boolean,
    onGrantNotificationListenerPermissionClick: () -> Unit,
    onGrantPostNotificationPermissionClick: () -> Unit,
    onGrantPromotedNotificationPermissionClick: () -> Unit,
    onGrantAccessibilityPermissionClick: () -> Unit,
    onSkipAccessibilityPermissionClick: () -> Unit
) {
    val allCoreGranted = hasNotificationListenerPermission &&
        hasPostNotificationPermission &&
        hasPromotedNotificationPermission

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = expressiveCanvasColor()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 28.dp,
                bottom = innerPadding.calculateBottomPadding() + 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Expressive Onboarding Header
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_play_rounded),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.permissions_header_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.permissions_header_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Required permissions segmented group
            item(key = "required_permissions") {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    PermissionItemCard(
                        title = stringResource(R.string.permission_notification_listener_title),
                        description = stringResource(R.string.permission_notification_listener_desc),
                        buttonLabel = stringResource(R.string.permission_notification_listener_button),
                        isGranted = hasNotificationListenerPermission,
                        position = ExpressiveItemPosition.TOP,
                        onGrantClick = onGrantNotificationListenerPermissionClick
                    )
                    PermissionItemCard(
                        title = stringResource(R.string.permission_post_notification_title),
                        description = stringResource(R.string.permission_post_notification_desc),
                        buttonLabel = stringResource(R.string.permission_post_notification_button),
                        isGranted = hasPostNotificationPermission,
                        position = ExpressiveItemPosition.MIDDLE,
                        onGrantClick = onGrantPostNotificationPermissionClick
                    )
                    PermissionItemCard(
                        title = stringResource(R.string.permission_promoted_title),
                        description = stringResource(R.string.permission_promoted_desc),
                        buttonLabel = stringResource(R.string.permission_promoted_button),
                        isGranted = hasPromotedNotificationPermission,
                        position = ExpressiveItemPosition.BOTTOM,
                        onGrantClick = onGrantPromotedNotificationPermissionClick
                    )
                }
            }

            // Optional Accessibility card
            item(key = "optional_accessibility") {
                PermissionItemCard(
                    title = stringResource(R.string.permission_accessibility_title),
                    description = stringResource(R.string.permission_accessibility_desc),
                    buttonLabel = stringResource(R.string.permission_accessibility_button),
                    badgeText = stringResource(R.string.badge_optional),
                    isGranted = hasAccessibilityPermission,
                    position = ExpressiveItemPosition.SINGLE,
                    onGrantClick = onGrantAccessibilityPermissionClick,
                    secondaryAction = if (allCoreGranted && !hasAccessibilityPermission) {
                        {
                            FilledTonalButton(
                                onClick = onSkipAccessibilityPermissionClick,
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = stringResource(R.string.permission_skip_button))
                            }
                        }
                    } else {
                        null
                    }
                )
            }
        }
    }
}

@Composable
private fun PermissionItemCard(
    title: String,
    description: String,
    buttonLabel: String,
    isGranted: Boolean,
    position: ExpressiveItemPosition,
    onGrantClick: () -> Unit,
    badgeText: String? = null,
    secondaryAction: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = expressiveItemShape(position),
        color = expressiveCardColor(),
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (badgeText != null && !isGranted) {
                        ExpressiveBadge(
                            text = badgeText,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                if (isGranted) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_ui_check),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.badge_granted),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!isGranted) {
                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = onGrantClick,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = buttonLabel)
                }
                if (secondaryAction != null) {
                    secondaryAction()
                }
            }
        }
    }
}
