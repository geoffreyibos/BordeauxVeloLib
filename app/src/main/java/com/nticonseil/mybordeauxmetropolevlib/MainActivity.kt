package com.nticonseil.mybordeauxmetropolevlib

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.preference.PreferenceManager
import com.nticonseil.mybordeauxmetropolevlib.ui.theme.MyBordeauxMetropoleVlibTheme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Configuration.getInstance().load(
            applicationContext,
            PreferenceManager.getDefaultSharedPreferences(applicationContext)
        )
        Configuration.getInstance().userAgentValue = packageName

        setContent {
            MyBordeauxMetropoleVlibTheme {
                val navController = rememberNavController()
                val viewModel: VeloViewModel = viewModel()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val bottomItems = listOf(BottomNavItem.Liste, BottomNavItem.Carte)

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute in bottomItems.map { it.route }) {
                            NavigationBar {
                                bottomItems.forEach { item ->
                                    NavigationBarItem(
                                        selected = currentRoute == item.route,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(Routes.HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                viewModel = viewModel,
                                onStationClick = { station ->
                                    val index = viewModel.stations.indexOf(station)
                                    if (index >= 0) {
                                        navController.navigate(Routes.detail(index))
                                    }
                                }
                            )
                        }

                        composable(Routes.MAP) {
                            MapScreen(
                                viewModel = viewModel,
                                onMarkerClick = { station ->
                                    val index = viewModel.stations.indexOf(station)
                                    if (index >= 0) {
                                        navController.navigate(Routes.detail(index))
                                    }
                                }
                            )
                        }

                        composable(
                            route = Routes.DETAIL,
                            arguments = listOf(
                                navArgument(Routes.stationIndexArg) {
                                    type = NavType.IntType
                                }
                            )
                        ) { backStackEntryDetail ->
                            val stationIndex =
                                backStackEntryDetail.arguments?.getInt(Routes.stationIndexArg) ?: -1
                            DetailScreen(
                                viewModel = viewModel,
                                stationIndex = stationIndex,
                                onBack = navController::popBackStack
                            )
                        }
                    }
                }
            }
        }
    }
}
