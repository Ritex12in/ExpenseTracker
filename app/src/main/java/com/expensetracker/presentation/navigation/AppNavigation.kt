package com.expensetracker.presentation.navigation

import android.app.Activity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.expensetracker.core.security.BiometricAuthResult
import com.expensetracker.core.security.LocalBiometricLauncher
import com.expensetracker.presentation.auth.screen.ForgotPasswordScreen
import com.expensetracker.presentation.auth.screen.LoginScreen
import com.expensetracker.presentation.auth.screen.RegisterScreen
import com.expensetracker.presentation.auth.viewmodel.AuthViewModel
import com.expensetracker.presentation.splash.screen.SplashScreen
import com.expensetracker.presentation.splash.viewmodel.SplashRoute
import com.expensetracker.presentation.splash.viewmodel.SplashViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel = hiltViewModel<AuthViewModel>()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        composable(Screen.Splash.route) {
            val splashViewModel = hiltViewModel<SplashViewModel>()
            val route by splashViewModel.route.collectAsState()

            val biometricLauncher = LocalBiometricLauncher.current
            val context = LocalContext.current

            SplashScreen()

            when (route) {
                SplashRoute.Loading -> {
                }

                SplashRoute.GoToLogin -> {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }

                SplashRoute.GoToHome -> {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
                SplashRoute.RequireBiometric -> {
                    LaunchedEffect(Unit) {
                        biometricLauncher?.launchBiometric { result ->
                            when (result) {
                                is BiometricAuthResult.Success -> {
                                    splashViewModel.onBiometricSuccess()
                                }

                                is BiometricAuthResult.NotAvailable -> {
                                    splashViewModel.onBiometricSuccess()
                                }

                                is BiometricAuthResult.Error -> {
                                    splashViewModel.onBiometricFailure()
                                }

                                is BiometricAuthResult.Failed -> {
                                }
                            }
                        }
                    }
                }

                SplashRoute.CloseApp -> {
                    LaunchedEffect(Unit) {
                        (context as? Activity)?.finish()
                    }
                }
            }
        }

        composable(Screen.Login.route) {
            val vm = hiltViewModel<AuthViewModel>()
            val state by vm.uiState.collectAsState()

            LaunchedEffect(state.user) {
                if (state.user != null) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                uiState = state,
                onLogin = { email, pw -> vm.signInWithEmail(email, pw) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
            )
        }

        composable(Screen.Register.route) {
            val vm = hiltViewModel<AuthViewModel>()
            val state by vm.uiState.collectAsState()

            LaunchedEffect(state.user) {
                if (state.user != null) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            }

            RegisterScreen(
                uiState = state,
                onRegister = { name, email, pw -> vm.signUpWithEmail(email, pw, name) },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.ForgotPassword.route) {
            val vm = hiltViewModel<AuthViewModel>()
            val state by vm.uiState.collectAsState()

            ForgotPasswordScreen(
                uiState = state,
                onSendReset = { email -> vm.sendPasswordReset(email) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            MainAppScaffold()
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn == false) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }
}
