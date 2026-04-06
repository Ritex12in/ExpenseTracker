package com.expensetracker.presentation.splash.viewmodel

sealed interface SplashRoute {
    data object Loading : SplashRoute
    data object GoToLogin : SplashRoute
    data object GoToHome : SplashRoute
    data object RequireBiometric : SplashRoute
    data object CloseApp : SplashRoute
}