package com.loanmanager.mobile.feature.addloan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.loanmanager.mobile.core.model.NewLoanDraft
import com.loanmanager.mobile.core.util.toLoanDateLabel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val currencyOptions = listOf("PKR", "USD", "AED", "SAR")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanScreen(
    isSaving: Boolean,
    errorMessage: String?,
    onCloseClick: () -> Unit,
    onSaveClick: (NewLoanDraft) -> Unit,
    modifier: Modifier = Modifier,
) {
    var borrowerName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var currency by rememberSaveable { mutableStateOf("PKR") }
    var takenAt by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var dueDate by rememberSaveable { mutableStateOf(LocalDate.now().plusDays(7).toString()) }
    var hasNoDueDate by rememberSaveable { mutableStateOf(false) }
    var note by rememberSaveable { mutableStateOf("") }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedTakenAt = LocalDate.parse(takenAt)
    val selectedDueDate = dueDate.takeUnless { hasNoDueDate || it.isBlank() }?.let(LocalDate::parse)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "QUICK CAPTURE",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Add a new loan",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onCloseClick, enabled = !isSaving) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shadowElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val message = localError ?: errorMessage
                    if (!message.isNullOrBlank()) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Button(
                        onClick = {
                            val parsedAmount = amount.trim().toDoubleOrNull()
                            val name = borrowerName.trim()
                            val cleanPhone = phone.trim()
                            val cleanNote = note.trim()

                            localError = when {
                                name.isBlank() -> "Borrower name is required."
                                parsedAmount == null || parsedAmount <= 0.0 -> "Enter a valid amount."
                                !hasNoDueDate && selectedDueDate == null -> "Choose a due date or turn on no due date."
                                else -> null
                            }

                            if (localError == null && parsedAmount != null) {
                                onSaveClick(
                                    NewLoanDraft(
                                        borrowerName = name,
                                        phone = cleanPhone.ifBlank { null },
                                        amount = parsedAmount,
                                        currency = currency,
                                        takenAt = selectedTakenAt,
                                        dueDate = selectedDueDate,
                                        note = cleanNote.ifBlank { null },
                                    ),
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        enabled = !isSaving,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(text = if (isSaving) "Saving loan..." else "Save loan")
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Text(
                    text = "Capture the important details now. Repayments and archive controls come next.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                LoanInputSection(title = "Borrower") {
                    OutlinedTextField(
                        value = borrowerName,
                        onValueChange = {
                            borrowerName = it
                            localError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = "Borrower's name") },
                        placeholder = { Text(text = "e.g. Saad Ahmed") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = "Phone number") },
                        placeholder = { Text(text = "+92 3xxxxxxxxx") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }
            }
            item {
                LoanInputSection(title = "Loan") {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = {
                            amount = it.filter { character -> character.isDigit() || character == '.' }
                            localError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = "Amount") },
                        placeholder = { Text(text = "1000") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        currencyOptions.forEach { option ->
                            AssistChip(
                                onClick = { currency = option },
                                label = { Text(text = option) },
                                leadingIcon = if (currency == option) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                            )
                        }
                    }
                }
            }
            item {
                LoanInputSection(title = "Dates") {
                    LoanDateButton(
                        label = "Taken on",
                        date = selectedTakenAt,
                        enabled = !isSaving,
                        onDateSelected = { takenAt = it.toString() },
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "No due date",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Use this when the borrower has no deadline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = hasNoDueDate,
                                onCheckedChange = { hasNoDueDate = it },
                                enabled = !isSaving,
                            )
                        }
                    }
                    if (!hasNoDueDate) {
                        LoanDateButton(
                            label = "Due on",
                            date = selectedDueDate ?: LocalDate.now().plusDays(7),
                            enabled = !isSaving,
                            onDateSelected = { dueDate = it.toString() },
                        )
                    }
                }
            }
            item {
                LoanInputSection(title = "Note") {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = "Note") },
                        placeholder = { Text(text = "Add a short note") },
                        minLines = 3,
                        shape = RoundedCornerShape(18.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    )
                }
            }
        }
    }
}

@Composable
private fun LoanInputSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanDateButton(
    label: String,
    date: LocalDate,
    enabled: Boolean,
    onDateSelected: (LocalDate) -> Unit,
) {
    var isPickerOpen by rememberSaveable { mutableStateOf(false) }

    OutlinedButton(
        onClick = { isPickerOpen = true },
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(18.dp),
        enabled = enabled,
    ) {
        Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null)
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = "$label: ${date.toLoanDateLabel()}",
            style = MaterialTheme.typography.titleMedium,
        )
    }

    if (isPickerOpen) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.toUtcMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { isPickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis
                            ?.toLocalDateFromUtc()
                            ?.let(onDateSelected)
                        isPickerOpen = false
                    },
                ) {
                    Text(text = "Done")
                }
            },
            dismissButton = {
                TextButton(onClick = { isPickerOpen = false }) {
                    Text(text = "Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()

private fun Long.toLocalDateFromUtc(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
