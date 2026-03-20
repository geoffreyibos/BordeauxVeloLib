package com.nticonseil.mybordeauxmetropolevlib

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val HOME = "home"
    const val MAP = "map"
    const val stationIndexArg = "stationId"
    const val DETAIL = "detail/{$stationIndexArg}"

    fun detail(stationIndex: Int): String = "detail/$stationIndex"
}

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Liste : BottomNavItem(Routes.HOME, "Liste", Icons.Default.List)
    data object Carte : BottomNavItem(Routes.MAP, "Carte", Icons.Default.Map)
}
