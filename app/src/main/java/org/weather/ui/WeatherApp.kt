package org.weather.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.weather.domain.model.WeatherLocation
import org.weather.domain.model.AppSettings
import org.weather.ui.detail.DetailRoute
import org.weather.ui.favorites.FavoritesRoute
import org.weather.ui.home.HomeRoute
import org.weather.ui.settings.SettingsRoute

sealed class WeatherScreen(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Home : WeatherScreen("home", "Главная", Icons.Default.Home)
    data object Favorites : WeatherScreen("favorites", "Избранное", Icons.Default.Favorite)
    data object Settings : WeatherScreen("settings", "Настройки", Icons.Default.Settings)

    data object Detail : WeatherScreen("detail/{lat}/{lon}/{name}", "Прогноз", Icons.Default.Home) {
        fun createRoute(location: WeatherLocation): String =
            "detail/${location.latitude}/${location.longitude}/${Uri.encode(location.displayName)}"
    }
}

@Composable
fun WeatherApp(settings: AppSettings) {
    val navController = rememberNavController()
    val topLevelScreens = listOf(WeatherScreen.Home, WeatherScreen.Favorites, WeatherScreen.Settings)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = topLevelScreens.any { screen ->
        currentDestination?.hierarchy?.any { it.route == screen.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevelScreens.forEach { screen ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                            label = { Text(screen.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = WeatherScreen.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(WeatherScreen.Home.route) {
                HomeRoute(
                    temperatureUnit = settings.temperatureUnit,
                    onOpenForecast = { navController.navigate(WeatherScreen.Detail.createRoute(it)) },
                )
            }
            composable(WeatherScreen.Favorites.route) {
                FavoritesRoute(
                    onOpenForecast = { navController.navigate(WeatherScreen.Detail.createRoute(it)) },
                )
            }
            composable(
                route = WeatherScreen.Detail.route,
                arguments = listOf(
                    navArgument("lat") { type = NavType.StringType },
                    navArgument("lon") { type = NavType.StringType },
                    navArgument("name") { type = NavType.StringType },
                ),
            ) {
                DetailRoute(
                    temperatureUnit = settings.temperatureUnit,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(WeatherScreen.Settings.route) {
                SettingsRoute()
            }
        }
    }
}

@Composable
fun rememberLocationPermissionAction(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        if (permissions.values.any { it }) {
            onPermissionGranted()
        } else {
            onPermissionDenied()
        }
    }

    return {
        if (context.hasLocationPermission()) {
            onPermissionGranted()
        } else {
            launcher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                )
            )
        }
    }
}

private fun Context.hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}
