package com.nticonseil.mybordeauxmetropolevlib

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: VeloViewModel,
    stationIndex: Int,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val station = uiState.stations.getOrNull(stationIndex)

    if (station == null) {
        onBack()
        return
    }

    val statusColor = if (station.isConnected) Color(0xFF1E7A3E) else Color(0xFFC0392B)
    val bikeColor = if (station.bikes > 0) Color(0xFF1E7A3E) else Color(0xFFC0392B)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(station.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DetailCard(label = "Commune", value = station.city)
            DetailCard(label = "Statut", value = station.status, valueColor = statusColor)
            DetailCard(label = "Velos disponibles", value = station.bikes.toString(), valueColor = bikeColor)
            DetailCard(label = "Places libres", value = station.freeDocks.toString())
            DetailCard(label = "Velos electriques", value = station.electricBikes.toString())
            DetailCard(label = "Derniere mise a jour", value = station.updatedAt ?: "Inconnue")

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Retour a la liste")
            }
        }
    }
}

@Composable
private fun DetailCard(
    label: String,
    value: String,
    valueColor: Color = Color.Unspecified
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, color = valueColor)
        }
    }
}
