package com.ezbake.wearablemetronome.ui.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material.MaterialTheme

@Composable
fun WearableMetronomeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        content = content
    )
}

