package com.expensetracker.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.expensetracker.core.security.BiometricAuthHelper
import com.expensetracker.core.security.BiometricAuthResult
import com.expensetracker.core.security.BiometricLauncher
import com.expensetracker.core.security.LocalBiometricLauncher
import com.expensetracker.presentation.navigation.AppNavigation
import com.expensetracker.presentation.profile.viewmodel.ProfileViewModel
import com.expensetracker.presentation.ui.theme.ExpenseTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity(), BiometricLauncher {

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestRequiredPermissions()

        setContent {
            val profileVm = hiltViewModel<ProfileViewModel>()
            val uiState by profileVm.uiState.collectAsState()
            ExpenseTrackerTheme(darkTheme = uiState.profile?.isDarkMode ?: true) {
                CompositionLocalProvider(
                    LocalBiometricLauncher provides this
                ) {
                    AppNavigation()
                }
            }
        }
    }

    private fun requestRequiredPermissions() {
        val smsPermissions = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )
        val missingSms = smsPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingSms.isNotEmpty()) {
            smsPermissionLauncher.launch(missingSms.toTypedArray())
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun launchBiometric(onResult: (BiometricAuthResult) -> Unit) {
        val activity = this as? FragmentActivity

        if (activity == null) {
            onResult(BiometricAuthResult.NotAvailable)
            return
        }

        BiometricAuthHelper.showBiometricPrompt(
            activity = activity,
            onResult = {
                onResult(it)
            }
        )
    }
}