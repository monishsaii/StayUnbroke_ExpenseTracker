package com.example.expensetracker.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.expensetracker.ui.addexpense.AddEditExpenseScreen
import com.example.expensetracker.ui.auth.LoginScreen
import com.example.expensetracker.ui.auth.RegisterScreen
import com.example.expensetracker.ui.budget.BudgetScreen
import com.example.expensetracker.ui.dashboard.DashboardScreen
import com.example.expensetracker.ui.history.HistoryScreen
import com.example.expensetracker.ui.settings.SettingsScreen
import com.example.expensetracker.ui.statistics.StatisticsScreen

private data class BottomTab(val screen: Screen, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val bottomTabs = listOf(
    BottomTab(Screen.Dashboard, "Dashboard", Icons.Default.Home),
    BottomTab(Screen.History, "History", Icons.Default.List),
    BottomTab(Screen.Statistics, "Stats", Icons.Default.BarChart),
    BottomTab(Screen.Budget, "Budget", Icons.Default.Wallet),
    BottomTab(Screen.Settings, "Settings", Icons.Default.Settings)
)

/**
 * Root Composable: hosts the NavHost plus a bottom bar that's only shown
 * once the user is past Login/Register (those two routes render full-screen).
 */
@Composable
fun ExpenseTrackerRoot(
    postSplashDestination: String,
    darkModeEnabled: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    currencyCode: String,
    onChangeCurrency: (String) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomTabs.any { it.screen.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            ExpenseTrackerNavGraph(
                navController = navController,
                postSplashDestination = postSplashDestination,
                darkModeEnabled = darkModeEnabled,
                onToggleDarkMode = onToggleDarkMode,
                currencyCode = currencyCode,
                onChangeCurrency = onChangeCurrency
            )
        }
    }
}

@Composable
private fun ExpenseTrackerNavGraph(
    navController: NavHostController,
    postSplashDestination: String,
    darkModeEnabled: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    currencyCode: String,
    onChangeCurrency: (String) -> Unit
) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            com.example.expensetracker.ui.splash.SplashScreen(
                onFinished = {
                    navController.navigate(postSplashDestination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onAddExpense = { navController.navigate(Screen.AddExpense.createRoute()) },
                onViewHistory = { navController.navigate(Screen.History.route) },
                onViewBudget = { navController.navigate(Screen.Budget.route) },
                onViewMonthlyReport = { navController.navigate(Screen.MonthlyReport.route) },
                onScanReceipt = { navController.navigate(Screen.ReceiptScan.route) }
            )
        }

        composable(Screen.ReceiptScan.route) {
            com.example.expensetracker.ui.receiptscan.ReceiptScanScreen(
                onBack = { navController.popBackStack() },
                onScanComplete = {
                    navController.navigate(Screen.AddExpense.createRoute()) {
                        popUpTo(Screen.ReceiptScan.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.AddExpense.route,
            arguments = listOf(navArgument("expenseId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            AddEditExpenseScreen(
                expenseId = backStackEntry.arguments?.getString("expenseId"),
                onDone = { navController.popBackStack() }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onEditExpense = { id -> navController.navigate(Screen.AddExpense.createRoute(id)) }
            )
        }

        composable(Screen.Statistics.route) { StatisticsScreen() }

        composable(Screen.Budget.route) { BudgetScreen() }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenProfile = { navController.navigate(Screen.Profile.route) },
                onOpenRecurring = { navController.navigate(Screen.Recurring.route) },
                darkModeEnabled = darkModeEnabled,
                onToggleDarkMode = onToggleDarkMode,
                currencyCode = currencyCode,
                onChangeCurrency = onChangeCurrency
            )
        }

        composable(Screen.MonthlyReport.route) {
            com.example.expensetracker.ui.report.MonthlyReportScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Profile.route) {
            com.example.expensetracker.ui.profile.ProfileScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Recurring.route) {
            com.example.expensetracker.ui.recurring.RecurringScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
