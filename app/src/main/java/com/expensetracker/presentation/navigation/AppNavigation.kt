package com.expensetracker.presentation.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.expensetracker.R
import com.expensetracker.presentation.analytics.AnalyticsScreen
import com.expensetracker.presentation.dashboard.DashboardScreen
import com.expensetracker.presentation.notifications.NotificationsScreen
import com.expensetracker.presentation.notifications.NotificationsViewModel

sealed class Screen(val route: String, val label: String, val iconRes: Int) {
    object Dashboard : Screen("dashboard", "Dashboard", R.drawable.ic_dashboard)
    object Analytics : Screen("analytics", "Analytics", R.drawable.ic_analytics)
    object Notifications : Screen("notifications", "Notifications", R.drawable.ic_notifications)
}

val bottomNavItems = listOf(Screen.Dashboard, Screen.Analytics, Screen.Notifications)

@Composable
fun AppNavigation(startRoute: String = Screen.Dashboard.route) {
    val navController = rememberNavController()
    val notificationsViewModel: NotificationsViewModel = hiltViewModel()
    val pendingCount by notificationsViewModel.pendingCount.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = {
                            Box {
                                Icon(
                                    imageVector = ImageVector.vectorResource(screen.iconRes),
                                    contentDescription = screen.label,
                                    modifier = Modifier.size(24.dp)
                                )
                                if (screen is Screen.Notifications && pendingCount > 0) {
                                    Badge(
                                        modifier = Modifier.align(Alignment.TopEnd),
                                        containerColor = MaterialTheme.colorScheme.error
                                    ) {
                                        Text(
                                            text = if (pendingCount > 99) "99+" else pendingCount.toString(),
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        },
                        label = { Text(screen.label) },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen() }
            composable(Screen.Analytics.route) { AnalyticsScreen() }
            composable(Screen.Notifications.route) { NotificationsScreen() }
        }
    }
}
