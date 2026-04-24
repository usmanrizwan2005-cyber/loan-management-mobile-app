package com.loanmanager.mobile.feature.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.loanmanager.mobile.core.model.Loan
import com.loanmanager.mobile.core.model.LoanVisualStatus
import com.loanmanager.mobile.core.util.computePaymentState
import com.loanmanager.mobile.core.util.formatLoanAmount
import com.loanmanager.mobile.core.util.label
import com.loanmanager.mobile.core.util.toLoanDateLabel

private enum class LoanFilter(val label: String) {
    All("All loans"),
    Pending("Pending"),
    OnTime("On time"),
    Late("Late"),
    Paid("Paid"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(
    loans: List<Loan>,
    isLoading: Boolean,
    syncErrorMessage: String?,
    modifier: Modifier = Modifier,
) {
    var searchTerm by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf(LoanFilter.All.name) }
    val selectedFilter = LoanFilter.valueOf(activeFilter)
    val filteredLoans = remember(loans, searchTerm, selectedFilter) {
        loans.filter { loan ->
            val state = loan.computePaymentState()
            val matchesFilter = when (selectedFilter) {
                LoanFilter.All -> true
                LoanFilter.Pending -> !state.isEffectivelyPaid && state.visualStatus != LoanVisualStatus.Late
                LoanFilter.OnTime -> state.visualStatus == LoanVisualStatus.PaidOnTime
                LoanFilter.Late -> state.visualStatus == LoanVisualStatus.Late || state.visualStatus == LoanVisualStatus.PaidLate
                LoanFilter.Paid -> state.isEffectivelyPaid
            }
            val query = searchTerm.trim().lowercase()
            val matchesSearch = query.isEmpty() ||
                loan.borrowerName.lowercase().contains(query) ||
                loan.phone.orEmpty().lowercase().contains(query) ||
                loan.note.orEmpty().lowercase().contains(query)
            matchesFilter && matchesSearch
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "PORTFOLIO",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Your loans",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    OutlinedTextField(
                        value = searchTerm,
                        onValueChange = { searchTerm = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                        },
                        placeholder = {
                            Text(text = "Search by name or phone")
                        },
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LoanFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = {
                                    activeFilter = filter.name
                                },
                                label = {
                                    Text(text = filter.label)
                                },
                            )
                        }
                    }
                    Text(
                        text = if (filteredLoans.isEmpty()) {
                            if (isLoading) "Loading your loans..." else "No loans match the current filters"
                        } else {
                            "Showing ${filteredLoans.size} of ${loans.size} loans"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!syncErrorMessage.isNullOrBlank()) {
                        Text(
                            text = syncErrorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            if (filteredLoans.isEmpty()) {
                item {
                    EmptyPortfolioState(isLoading = isLoading)
                }
            } else {
                items(filteredLoans, key = { it.id }) { loan ->
                    CompactLoanCard(loan = loan)
                }
            }
        }
    }
}

@Composable
private fun EmptyPortfolioState(isLoading: Boolean) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = if (isLoading) "Loading loans" else "No loans found",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (isLoading) "Waiting for Firestore to sync your portfolio." else "Try another search or filter.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CompactLoanCard(
    loan: Loan,
    modifier: Modifier = Modifier,
) {
    val state = loan.computePaymentState()
    val amountLabel = formatLoanAmount(loan.amount, loan.currency)

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AvatarLetter(name = loan.borrowerName)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = loan.borrowerName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusBadge(status = state.visualStatus)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "AMOUNT",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                    )
                    Text(
                        text = amountLabel,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "TAKEN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = loan.takenAt.toLoanDateLabel(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                loan.dueDate?.let { dueDate ->
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(text = "Due ${dueDate.toLoanDateLabel()}")
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarLetter(name: String) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StatusBadge(status: LoanVisualStatus) {
    val (container, content) = when (status) {
        LoanVisualStatus.Pending -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f) to MaterialTheme.colorScheme.tertiary
        LoanVisualStatus.Late, LoanVisualStatus.PaidLate -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f) to MaterialTheme.colorScheme.error
        LoanVisualStatus.Paid, LoanVisualStatus.PaidOnTime -> Color(0xFF12B76A).copy(alpha = 0.14f) to Color(0xFF067647)
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = container,
    ) {
        Text(
            text = status.label(),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = content,
        )
    }
}
