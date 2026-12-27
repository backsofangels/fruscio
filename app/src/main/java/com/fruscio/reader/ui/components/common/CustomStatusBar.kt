package com.fruscio.reader.ui.components.common

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.fruscio.reader.ui.LocalAppColors

/** The reader's clock and battery strip, for the library and the settings when the launcher hides the system one. */
@Composable
fun CustomStatusBar(showClock: Boolean = true, showBattery: Boolean = true) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LocalAppColors.current.bg)
            .padding(horizontal = dimensionResource(id = com.fruscio.reader.R.dimen.spacing_16), vertical = dimensionResource(id = com.fruscio.reader.R.dimen.spacing_sm)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showClock) ClockItem()
        Spacer(Modifier.weight(1f))
        if (showBattery) BatteryStatus()
    }
}
