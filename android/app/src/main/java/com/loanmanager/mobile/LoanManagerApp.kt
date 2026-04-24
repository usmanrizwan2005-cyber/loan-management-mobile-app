package com.loanmanager.mobile

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.loanmanager.mobile.core.firebase.AuthClient
import com.loanmanager.mobile.core.firebase.FirestoreLoanRepository
import com.loanmanager.mobile.core.model.Loan
import com.loanmanager.mobile.feature.auth.AuthScreen
import com.loanmanager.mobile.feature.dashboard.DashboardScreen
import com.loanmanager.mobile.feature.welcome.WelcomeScreen
import kotlinx.coroutines.launch

private enum class RootScreen {
    Auth,
    Welcome,
    Dashboard,
}

@Composable
fun LoanManagerApp() {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val authClient = remember(context) { AuthClient(context) }
    val loanRepository = remember { FirestoreLoanRepository() }
    val coroutineScope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var rootScreenName by rememberSaveable {
        mutableStateOf(if (auth.currentUser == null) RootScreen.Auth.name else RootScreen.Welcome.name)
    }
    var isAuthBusy by rememberSaveable { mutableStateOf(false) }
    var authErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var loans by remember { mutableStateOf<List<Loan>>(emptyList()) }
    var isLoadingLoans by remember { mutableStateOf(auth.currentUser != null) }
    var loanSyncError by remember { mutableStateOf<String?>(null) }
    val rootScreen = RootScreen.valueOf(rootScreenName)
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        coroutineScope.launch {
            if (result.resultCode != Activity.RESULT_OK) {
                authErrorMessage = "Google sign-in was cancelled."
                isAuthBusy = false
                return@launch
            }

            runCatching {
                authClient.signInWithGoogleResult(result.data)
            }.onFailure { error ->
                authErrorMessage = error.message ?: "Google sign-in failed."
            }
            isAuthBusy = false
        }
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            currentUser = user
            if (user == null) {
                rootScreenName = RootScreen.Auth.name
                loans = emptyList()
                isLoadingLoans = false
            } else if (rootScreenName == RootScreen.Auth.name) {
                rootScreenName = RootScreen.Welcome.name
                authErrorMessage = null
            }
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    DisposableEffect(currentUser?.uid) {
        val userId = currentUser?.uid
        if (userId == null) {
            loanSyncError = null
            loans = emptyList()
            isLoadingLoans = false
            onDispose {}
        } else {
            isLoadingLoans = true
            loanSyncError = null
            val registration = loanRepository.observeActiveLoans(
                userId = userId,
                onSuccess = { nextLoans ->
                    loans = nextLoans
                    isLoadingLoans = false
                },
                onFailure = { error ->
                    loanSyncError = error.message ?: "Failed to load loans."
                    isLoadingLoans = false
                },
            )
            onDispose {
                registration.remove()
            }
        }
    }

    when (rootScreen) {
        RootScreen.Auth -> AuthScreen(
            isBusy = isAuthBusy,
            errorMessage = authErrorMessage,
            onSignInClick = {
                isAuthBusy = true
                authErrorMessage = null
                runCatching {
                    googleSignInLauncher.launch(authClient.getGoogleSignInIntent())
                }.onFailure { error ->
                    authErrorMessage = error.message ?: "Could not open Google sign-in."
                    isAuthBusy = false
                }
            },
        )

        RootScreen.Welcome -> WelcomeScreen(
            signedInEmail = currentUser?.email ?: "Google account",
            onContinueClick = {
                rootScreenName = RootScreen.Dashboard.name
            },
            onSignOutClick = {
                coroutineScope.launch {
                    isAuthBusy = true
                    runCatching {
                        authClient.signOut()
                    }
                    isAuthBusy = false
                }
            },
        )

        RootScreen.Dashboard -> DashboardScreen(
            loans = loans,
            isLoadingLoans = isLoadingLoans,
            loanSyncError = loanSyncError,
            onCreateLoan = { draft ->
                val userId = currentUser?.uid ?: error("You must be signed in to add a loan.")
                loanRepository.addLoan(userId, draft)
            },
            onSignOutClick = {
                coroutineScope.launch {
                    isAuthBusy = true
                    runCatching {
                        authClient.signOut()
                    }
                    isAuthBusy = false
                }
            },
        )
    }
}
