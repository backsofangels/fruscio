package com.fruscio.reader.ui.components.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.fruscio.reader.R
import com.fruscio.reader.ui.LocalAppColors

/** Title of the app's one screen, with sync and settings on the right. */
@Composable
fun LibraryHeader(isScanning: Boolean, hasPermission: Boolean, syncFailed: Boolean, onSyncClick: () -> Unit, onSettingsClick: () -> Unit) {
    val colors = LocalAppColors.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(start = dimensionResource(R.dimen.spacing_lg), end = dimensionResource(R.dimen.spacing_md), top = dimensionResource(R.dimen.spacing_sm)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.tab_library), style = MaterialTheme.typography.headlineSmall, color = colors.onBg, modifier = Modifier.weight(1f))
            if (hasPermission) {
                HeaderIcon(
                    R.drawable.ic_sync_icon, stringResource(if (isScanning) R.string.button_sync_busy else R.string.button_sync),
                    if (isScanning) spinning() else Modifier, enabled = !isScanning, onClick = onSyncClick
                )
            }
            HeaderIcon(R.drawable.ic_settings_icon, stringResource(R.string.tab_settings), onClick = onSettingsClick)
        }
        // Only a failure is worth a line.
        if (syncFailed && !isScanning) Text(
            stringResource(R.string.sync_failed), style = MaterialTheme.typography.labelMedium, color = colors.onBgMuted,
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_lg))
        )
    }
}

// Only while scanning: an infinite transition wakes the main thread every frame, even when nobody reads it.
@Composable
private fun spinning(): Modifier {
    val rotation by rememberInfiniteTransition(label = "sync").animateFloat(0f, 360f, infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "rotation")
    return Modifier.rotate(rotation)
}

@Composable
private fun HeaderIcon(icon: Int, label: String, iconModifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.size(dimensionResource(R.dimen.touch_target_min)).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), label, iconModifier.size(dimensionResource(R.dimen.icon_small)), LocalAppColors.current.onBg)
    }
}
