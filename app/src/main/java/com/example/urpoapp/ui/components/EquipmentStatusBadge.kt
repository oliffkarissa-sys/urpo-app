package com.example.urpoapp.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.urpoapp.ui.theme.DarkSuccess
import com.example.urpoapp.ui.theme.DarkWarning
import com.example.urpoapp.ui.theme.LightSuccess
import com.example.urpoapp.ui.theme.LightWarning

@Composable
fun EquipmentStatusBadge(
    statusId: Int,
    statusName: String
) {

    val darkTheme = isSystemInDarkTheme()

    val statusColor = when (statusId) {

        1 -> if (darkTheme) DarkSuccess else LightSuccess

        2 -> MaterialTheme.colorScheme.error

        3 -> if (darkTheme) DarkWarning else LightWarning

        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusIcon = when (statusId) {

        1 -> Icons.Default.CheckCircle

        2 -> Icons.Default.Warning

        3 -> Icons.Default.Build

        else -> Icons.Default.Info
    }

    Surface(
        color = statusColor.copy(alpha = 0.15f),
        contentColor = statusColor,
        shape = RoundedCornerShape(6.dp)
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Icon(
                imageVector = statusIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )

            Text(
                text = statusName,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}