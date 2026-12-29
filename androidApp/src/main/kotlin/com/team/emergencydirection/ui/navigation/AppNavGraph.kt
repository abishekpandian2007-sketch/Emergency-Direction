package com.team.emergencydirection.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.team.emergencydirection.presentation.viewmodel.SignInViewModel
import com.team.emergencydirection.ui.screens.SignInScreen

sealed class ScreenRoute(val route: String) {
    object SignIn : ScreenRoute("sign_in")
    object Home : ScreenRoute("home")
    object Map : ScreenRoute("map")
    object Alerts : ScreenRoute("alerts")
    object Sos : ScreenRoute("sos")
    object Admin : ScreenRoute("admin")
}

/**
 * Clean Compose Navigation Controller for Android App.
 */
@Composable
fun AppNavGraph(
    signInViewModel: SignInViewModel,
    onGoogleSignInClicked: () -> Unit,
    onCallEmergency112: () -> Unit,
    onNavigateToFirstAid: () -> Unit,
    onSignInSuccess: () -> Unit
) {
    val authState by signInViewModel.authState.collectAsState()

    if (authState.currentUser == null) {
        SignInScreen(
            authState = authState,
            onSignInSubmitted = { email, pass ->
                signInViewModel.signInWithEmail(email, pass, onSignInSuccess)
            },
            onGoogleSignInClicked = onGoogleSignInClicked,
            onCallEmergency112 = onCallEmergency112,
            onNavigateToFirstAid = onNavigateToFirstAid
        )
    }
}
