package com.example.ui.screens.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.RafiqViewModel

@Composable
fun AuthScreen(
    viewModel: RafiqViewModel,
    authError: String?,
    isCloudSyncing: Boolean,
    preselectedRole: String = "student",
    onBackToRoles: () -> Unit = {},
    onPrivacyClick: () -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LoginCard(
            viewModel = viewModel,
            authError = authError,
            isCloudSyncing = isCloudSyncing,
            preselectedRole = preselectedRole,
            onBackToRoles = onBackToRoles,
            onPrivacyClick = onPrivacyClick
        )
    }
}
