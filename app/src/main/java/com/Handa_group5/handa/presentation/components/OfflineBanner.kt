package com.teamname.handa.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Reusable banner. Week 7-8: driven by NetworkMonitor + pending sync count. */
@Composable
fun OfflineBanner(isOffline: Boolean, pendingCount: Int = 0, modifier: Modifier = Modifier) {
    if (!isOffline) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val suffix = if (pendingCount > 0) " ($pendingCount waiting to sync)" else ""
        Text(
            text = "You're offline. Saved data is still available.$suffix",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}
