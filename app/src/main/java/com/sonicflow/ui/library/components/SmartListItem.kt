package com.sonicflow.ui.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sonicflow.domain.model.SmartList
import com.sonicflow.domain.model.SmartListType
import com.sonicflow.ui.theme.TextSecondary
import com.sonicflow.ui.theme.VioletPrimary

@Composable
fun SmartListItem(
    smartList: SmartList,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Déterminer l'icône en fonction du type
    val icon = when (smartList.type) {
        SmartListType.RECENTLY_ADDED -> Icons.Default.History
        SmartListType.MOST_PLAYED -> Icons.Default.PlayCircle
        SmartListType.FAVORITES -> Icons.Default.Star
        SmartListType.RECENTLY_PLAYED -> Icons.Default.Schedule
        SmartListType.TOP_RATED -> Icons.Default.ThumbUp
        else -> Icons.Default.AutoAwesome // Branche else pour couvrir tous les cas
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                color = VioletPrimary.copy(alpha = 0.2f),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = smartList.name,
                    modifier = Modifier.padding(12.dp),
                    tint = VioletPrimary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = smartList.name,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "${smartList.trackCount} tracks",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}