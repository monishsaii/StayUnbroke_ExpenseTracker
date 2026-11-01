package com.example.expensetracker.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object AddExpense : Screen("add_expense?expenseId={expenseId}") {
        fun createRoute(expenseId: String? = null) =
            if (expenseId != null) "add_expense?expenseId=$expenseId" else "add_expense"
    }
    object History : Screen("history")
    object Statistics : Screen("statistics")
    object Budget : Screen("budget")
    object Settings : Screen("settings")
    object Profile : Screen("profile")
    object Recurring : Screen("recurring")
    object MonthlyReport : Screen("monthly_report")
    object ReceiptScan : Screen("receipt_scan")
}
