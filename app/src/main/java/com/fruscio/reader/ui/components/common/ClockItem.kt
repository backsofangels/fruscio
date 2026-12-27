package com.fruscio.reader.ui.components.common

import com.fruscio.reader.ui.LocalAppColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockItem() {
    val currentTime by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(60_000 - value % 60_000) // change with the minute, not a minute after showing
        }
    }
    val sdf = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Text(
        text = sdf.format(Date(currentTime)),
        style = MaterialTheme.typography.bodySmall,
        color = LocalAppColors.current.onBgMuted
    )
}