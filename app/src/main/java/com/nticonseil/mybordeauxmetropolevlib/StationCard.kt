package com.nticonseil.mybordeauxmetropolevlib

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun StationCard(
    station: Station,
    distanceKm: Float?,
    onClick: () -> Unit
) {
    val offline = !station.isConnected

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (offline) Color(0xFFF6F1F1) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = station.city,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                if (offline) {
                    Text(
                        text = "Station hors service",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFC0392B)
                    )
                }
                if (distanceKm != null) {
                    Text(
                        text = formatDistance(distanceKm),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${station.bikes} velos",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (station.bikes > 0) Color(0xFF1E7A3E) else Color(0xFFC0392B)
                )
                Text(
                    text = "${station.freeDocks} places",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

private fun formatDistance(distanceKm: Float): String {
    return if (distanceKm < 1f) {
        "${(distanceKm * 1000).toInt()} m"
    } else {
        String.format(Locale.US, "%.1f km", distanceKm)
    }
}
