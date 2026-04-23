package com.loanmanager.mobile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.loanmanager.mobile.feature.auth.AuthScreen
import com.loanmanager.mobile.feature.dashboard.DashboardScreen
import com.loanmanager.mobile.feature.welcome.WelcomeScreen

private enum class RootScreen {
    Auth,
    Welcome,
    Dashboard,
}

@Composable
fun LoanManagerApp() {
    var rootScreenName by rememberSaveable { mutableStateOf(RootScreen.Auth.name) }
    val rootScreen = RootScreen.valueOf(rootScreenName)

    when (rootScreen) {
        RootScreen.Auth -> AuthScreen(
            onSignInClick = {
                rootScreenName = RootScreen.Welcome.name
            },
        )

        RootScreen.Welcome -> WelcomeScreen(
            signedInEmail = "Firebase account",
            onContinueClick = {
                rootScreenName = RootScreen.Dashboard.name
            },
            onSignOutClick = {
                rootScreenName = RootScreen.Auth.name
            },
        )

        RootScreen.Dashboard -> DashboardScreen(
            onSignOutClick = {
                rootScreenName = RootScreen.Auth.name
            },
        )
    }
}
