package com.nticonseil.mybordeauxmetropolevlib

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private val BORDEAUX_CENTER = GeoPoint(44.8378, -0.5792)
private const val ZOOM_DEFAUT = 13.5

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    viewModel: VeloViewModel,
    onMarkerClick: (Station) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var mapViewRef: MapView? by remember { mutableStateOf(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.fetchUserLocation(context)
        }
    }

    LaunchedEffect(uiState.userLocation) {
        val location = uiState.userLocation ?: return@LaunchedEffect
        mapViewRef?.controller?.animateTo(
            GeoPoint(location.latitude, location.longitude),
            15.0,
            1200L
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(ZOOM_DEFAUT)
                    controller.setCenter(BORDEAUX_CENTER)
                    mapViewRef = this
                }
            },
            update = { mapView ->
                rafraichirMarqueurs(
                    mapView = mapView,
                    stations = uiState.stations,
                    userLocation = uiState.userLocation,
                    onMarkerClick = onMarkerClick
                )
            },
            onRelease = { mapView ->
                mapView.onDetach()
            }
        )

        FloatingActionButton(
            onClick = {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    viewModel.fetchUserLocation(context)
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = "Me localiser")
        }
    }
}

private fun creerIconeRonde(
    couleurFond: Int,
    couleurBord: Int = Color.WHITE,
    taillePx: Int = 48
): BitmapDrawable {
    val bitmap = Bitmap.createBitmap(taillePx, taillePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val rayon = taillePx / 2f

    val paintBord = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = couleurBord
        style = Paint.Style.FILL
    }
    canvas.drawCircle(rayon, rayon, rayon, paintBord)

    val paintFond = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = couleurFond
        style = Paint.Style.FILL
    }
    canvas.drawCircle(rayon, rayon, rayon * 0.80f, paintFond)

    return BitmapDrawable(Resources.getSystem(), bitmap)
}

private fun rafraichirMarqueurs(
    mapView: MapView,
    stations: List<Station>,
    userLocation: Location?,
    onMarkerClick: (Station) -> Unit
) {
    mapView.overlays.clear()

    stations.forEach { station ->
        val latitude = station.latitude ?: return@forEach
        val longitude = station.longitude ?: return@forEach
        val position = GeoPoint(latitude, longitude)

        val couleur = when {
            !station.isConnected -> Color.GRAY
            station.bikes == 0 -> Color.RED
            else -> Color.parseColor("#2E7D32")
        }

        val marker = Marker(mapView).apply {
            this.position = position
            title = station.name
            snippet = buildSnippet(station)
            icon = creerIconeRonde(couleur)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            setOnMarkerClickListener { _, _ ->
                onMarkerClick(station)
                true
            }
        }
        mapView.overlays.add(marker)
    }

    userLocation?.let { location ->
        val myMarker = Marker(mapView).apply {
            position = GeoPoint(location.latitude, location.longitude)
            title = "Ma position"
            icon = creerIconeRonde(Color.parseColor("#1565C0"), Color.WHITE, 40)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        }
        mapView.overlays.add(myMarker)
    }

    mapView.invalidate()
}

private fun buildSnippet(station: Station): String {
    val status = if (station.isConnected) "Connectee" else "Hors service"
    return "${station.bikes} velos  |  ${station.freeDocks} places  |  $status"
}
