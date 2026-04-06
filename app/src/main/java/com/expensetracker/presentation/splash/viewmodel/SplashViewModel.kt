package com.expensetracker.presentation.splash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.domain.repository.AuthRepository
import com.expensetracker.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: UserProfileRepository
) : ViewModel() {

    private val _route = MutableStateFlow<SplashRoute>(SplashRoute.Loading)
    val route: StateFlow<SplashRoute> = _route.asStateFlow()

    private var biometricHandled = false

    init {
        observeStartupState()
    }

    private fun observeStartupState() {
        viewModelScope.launch {
            _route.value = SplashRoute.Loading

            val currentUser = authRepository.currentUser

            if (currentUser == null) {
                _route.value = SplashRoute.GoToLogin
                return@launch
            }

            val profile = profileRepository.get(currentUser.uid)

            if (profile?.isBiometricEnabled == true) {
                _route.value = SplashRoute.RequireBiometric
            } else {
                _route.value = SplashRoute.GoToHome
            }
        }
    }

    fun onBiometricSuccess() {
        biometricHandled = true
        _route.value = SplashRoute.GoToHome
    }

    fun onBiometricFailure() {
        biometricHandled = true
        _route.value = SplashRoute.CloseApp
    }
}