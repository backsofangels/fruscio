package com.fruscio.reader.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.fruscio.reader.R
import com.fruscio.reader.ui.LocalAppColors

/** Home and Library with nothing to show: without file access it asks for it, otherwise for the folder of the books. */
@Composable
fun LibraryEmptyState(hasPermission: Boolean, isScanning: Boolean, onGrantPermission: () -> Unit, onChooseFolder: () -> Unit, onAddBook: () -> Unit) {
    // While a scan runs the books may still be coming: do not say there are none.
    if (hasPermission && isScanning) return
    val colors = LocalAppColors.current
    val pad = dimensionResource(id = R.dimen.spacing_16)
    Column(Modifier.fillMaxWidth().padding(pad), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_sm))) {
        Text(
            text = stringResource(id = if (hasPermission) R.string.library_empty_title else R.string.permission_needed_title),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBg
        )
        Text(
            text = if (hasPermission) stringResource(id = R.string.library_empty_body) else stringResource(id = R.string.permission_needed_body),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBgMuted
        )
        // One button: the next step.
        Text(
            text = stringResource(id = if (hasPermission) R.string.folder_choose else R.string.permission_grant),
            style = MaterialTheme.typography.titleMedium,
            color = colors.bg,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(dimensionResource(id = R.dimen.radius_button)))
                .background(colors.onBg)
                .clickable(role = Role.Button) { if (hasPermission) onChooseFolder() else onGrantPermission() }
                .heightIn(min = dimensionResource(id = R.dimen.touch_target_min))
                .wrapContentHeight(Alignment.CenterVertically)
        )
        // The other way in: bring a file into the folder already chosen.
        if (hasPermission) Text(
            text = stringResource(id = R.string.add_book),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBg,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { onAddBook() }
                .heightIn(min = dimensionResource(id = R.dimen.touch_target_min))
                .wrapContentHeight(Alignment.CenterVertically)
        )
    }
}
