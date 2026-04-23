package com.loanmanager.mobile.core.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

fun LocalDate.toLoanDateLabel(): String = format(dateFormatter)

fun formatLoanAmount(amount: Double, currencyCode: String): String {
    return try {
        NumberFormat.getCurrencyInstance(Locale.getDefault()).apply {
            currency = Currency.getInstance(currencyCode)
            maximumFractionDigits = 2
        }.format(amount).replace('\u00A0', ' ')
    } catch (_: IllegalArgumentException) {
        "$currencyCode ${"%.2f".format(Locale.US, amount)}"
    }
}
