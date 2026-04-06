package com.expensetracker.presentation.navigation

import com.expensetracker.R

sealed class Screen(val route: String, val label: String, val iconRes: Int) {
    // Bottom nav
    object Home : Screen("home", "Home", R.drawable.ic_home)
    object Goal : Screen("goal", "Goals", R.drawable.outline_savings_24)
    object Insight : Screen("insight", "Insights", R.drawable.ic_analytics)
    object Transactions : Screen("transactions", "Transactions", R.drawable.ic_bills)
    object Profile : Screen("profile", "Profile", R.drawable.outline_person_24)

    // Stack
    object AddTransaction : Screen("add_transaction/{transactionId}", "Add", R.drawable.ic_add) {
        const val ARG = "transactionId"
        fun route(id: String? = null) = "add_transaction/${id ?: "new"}"
    }

    object Notifications : Screen("notifications", "Alerts", R.drawable.ic_notifications)

    // Auth
    object Splash : Screen("splash", "Splash", R.drawable.app_logo_outline)
    object Login : Screen("login", "Login", R.drawable.app_logo_outline)
    object Register : Screen("register", "Register", R.drawable.app_logo_outline)
    object ForgotPassword : Screen("forgot", "Forgot", R.drawable.app_logo_outline)
}