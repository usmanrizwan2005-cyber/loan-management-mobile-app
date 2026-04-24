package com.loanmanager.mobile.feature.dashboard

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.loanmanager.mobile.core.model.Loan
import com.loanmanager.mobile.core.model.NewLoanDraft
import com.loanmanager.mobile.feature.addloan.AddLoanScreen
import com.loanmanager.mobile.feature.portfolio.PortfolioScreen
import kotlinx.coroutines.launch

private enum class DashboardDestination(
    val label: String,
) {
    Portfolio("Portfolio"),
    Insights("Insights"),
    Archive("Archive"),
    Settings("Settings"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    loans: List<Loan>,
    isLoadingLoans: Boolean,
    loanSyncError: String?,
    onCreateLoan: suspend (NewLoanDraft) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedDestination by rememberSaveable { mutableStateOf(DashboardDestination.Portfolio.name) }
    var isAddLoanOpen by rememberSaveable { mutableStateOf(false) }
    var isSavingLoan by rememberSaveable { mutableStateOf(false) }
    var addLoanError by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val currentDestination = DashboardDestination.valueOf(selectedDestination)

    if (isAddLoanOpen) {
        AddLoanScreen(
            isSaving = isSavingLoan,
            errorMessage = addLoanError,
            onCloseClick = {
                if (!isSavingLoan) {
                    addLoanError = null
                    isAddLoanOpen = false
                }
            },
            onSaveClick = { draft ->
                coroutineScope.launch {
                    isSavingLoan = true
                    addLoanError = null
                    runCatching {
                        onCreateLoan(draft)
                    }.onSuccess {
                        isSavingLoan = false
                        isAddLoanOpen = false
                        snackbarHostState.showSnackbar("Loan added successfully.")
                    }.onFailure { error ->
                        addLoanError = error.message ?: "Could not save this loan."
                        isSavingLoan = false
                    }
                }
            },
        )
        return
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Loan Manager")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            if (currentDestination == DashboardDestination.Portfolio) {
                FloatingActionButton(
                    onClick = {
                        addLoanError = null
                        isAddLoanOpen = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add loan")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                DashboardDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentDestination == destination,
                        onClick = {
                            selectedDestination = destination.name
                        },
                        icon = {
                            Icon(
                                imageVector = when (destination) {
                                    DashboardDestination.Portfolio -> Icons.Filled.AccountBalanceWallet
                                    DashboardDestination.Insights -> Icons.Filled.PieChart
                                    DashboardDestination.Archive -> Icons.Filled.Archive
                                    DashboardDestination.Settings -> Icons.Filled.Settings
                                },
                                contentDescription = null,
                            )
                        },
                        label = {
                            Text(text = destination.label)
                        },
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { innerPadding ->
        DashboardContent(
            currentDestination = currentDestination,
            innerPadding = innerPadding,
            loans = loans,
            isLoadingLoans = isLoadingLoans,
            loanSyncError = loanSyncError,
            onSignOutClick = onSignOutClick,
        )
    }
}

@Composable
private fun DashboardContent(
    currentDestination: DashboardDestination,
    innerPadding: PaddingValues,
    loans: List<Loan>,
    isLoadingLoans: Boolean,
    loanSyncError: String?,
    onSignOutClick: () -> Unit,
) {
    when (currentDestination) {
        DashboardDestination.Portfolio -> PortfolioScreen(
            loans = loans,
            isLoading = isLoadingLoans,
            syncErrorMessage = loanSyncError,
            modifier = Modifier.padding(innerPadding),
        )

        DashboardDestination.Insights -> PlaceholderScreen(
            title = "Insights",
            body = "Portfolio health and currency breakdown will use the same loan calculations already defined in this project.",
            modifier = Modifier.padding(innerPadding),
        )

        DashboardDestination.Archive -> PlaceholderScreen(
            title = "Archive",
            body = "Archived loans will appear here with restore and delete forever actions.",
            modifier = Modifier.padding(innerPadding),
        )

        DashboardDestination.Settings -> SettingsPlaceholderScreen(
            onSignOutClick = onSignOutClick,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
