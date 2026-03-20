package com.nticonseil.mybordeauxmetropolevlib

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class VeloUiState(
    val stations: List<Station> = emptyList(),
    val displayedStations: List<Station> = emptyList(),
    val isRefreshing: Boolean = false,
    val statusMessage: String = "Chargement...",
    val searchQuery: String = "",
    val userLocation: Location? = null,
    val sortByDistance: Boolean = false
)

class VeloViewModel(
    private val repository: VeloRepository = VeloRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(VeloUiState())
    val uiState: StateFlow<VeloUiState> = _uiState.asStateFlow()

    val stations: List<Station>
        get() = _uiState.value.stations

    init {
        refreshStations()
    }

    fun refreshStations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            try {
                val stations = repository.fetchStations()
                val message = "Mis a jour a ${currentTimeLabel()}"
                _uiState.value = _uiState.value.copy(
                    stations = stations,
                    displayedStations = computeDisplayedStations(
                        stations = stations,
                        searchQuery = _uiState.value.searchQuery,
                        sortByDistance = _uiState.value.sortByDistance,
                        userLocation = _uiState.value.userLocation
                    ),
                    isRefreshing = false,
                    statusMessage = message
                )
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isRefreshing = false,
                    statusMessage = "Erreur de chargement : ${exception.localizedMessage ?: "inconnue"}"
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            displayedStations = computeDisplayedStations(
                stations = _uiState.value.stations,
                searchQuery = query,
                sortByDistance = _uiState.value.sortByDistance,
                userLocation = _uiState.value.userLocation
            )
        )
    }

    fun setSortByDistance(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            sortByDistance = enabled,
            displayedStations = computeDisplayedStations(
                stations = _uiState.value.stations,
                searchQuery = _uiState.value.searchQuery,
                sortByDistance = enabled,
                userLocation = _uiState.value.userLocation
            )
        )
    }

    fun findStation(stationId: Int): Station? {
        return _uiState.value.stations.firstOrNull { it.id == stationId }
    }

    fun stationAt(index: Int): Station? {
        return _uiState.value.stations.getOrNull(index)
    }

    @SuppressLint("MissingPermission")
    fun fetchUserLocation(context: Context) {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cancellationTokenSource = CancellationTokenSource()

        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.token)
            .addOnSuccessListener { location ->
                if (location == null) {
                    _uiState.value = _uiState.value.copy(
                        statusMessage = "Position indisponible pour le moment."
                    )
                    return@addOnSuccessListener
                }

                _uiState.value = _uiState.value.copy(
                    userLocation = location,
                    sortByDistance = true,
                    displayedStations = computeDisplayedStations(
                        stations = _uiState.value.stations,
                        searchQuery = _uiState.value.searchQuery,
                        sortByDistance = true,
                        userLocation = location
                    )
                )
            }
            .addOnFailureListener {
                _uiState.value = _uiState.value.copy(
                    statusMessage = "Impossible de recuperer la position."
                )
            }
    }

    fun distanceKm(station: Station, userLocation: Location?): Float? {
        val latitude = station.latitude ?: return null
        val longitude = station.longitude ?: return null
        val currentLocation = userLocation ?: return null
        val result = FloatArray(1)

        Location.distanceBetween(
            currentLocation.latitude,
            currentLocation.longitude,
            latitude,
            longitude,
            result
        )

        return result[0] / 1000f
    }

    private fun computeDisplayedStations(
        stations: List<Station>,
        searchQuery: String,
        sortByDistance: Boolean,
        userLocation: Location?
    ): List<Station> {
        val filteredStations = stations.filter { station ->
            station.name.contains(searchQuery, ignoreCase = true)
        }

        if (!sortByDistance || userLocation == null) {
            return filteredStations
        }

        return filteredStations.sortedBy { station ->
            distanceKm(station, userLocation) ?: Float.MAX_VALUE
        }
    }

    private fun currentTimeLabel(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
}
