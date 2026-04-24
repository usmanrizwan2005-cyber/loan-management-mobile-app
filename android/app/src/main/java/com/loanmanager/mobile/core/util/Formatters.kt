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
        val formatted = NumberFormat.getCurrencyInstance(Locale.getDefault()).apply {
            currency = Currency.getInstance(currencyCode)
            maximumFractionDigits = 2
        }.format(amount).replace('\u00A0', ' ')
        if (formatted.startsWith(currencyCode) && !formatted.startsWith("$currencyCode ")) {
            "$currencyCode ${formatted.removePrefix(currencyCode).trim()}"
        } else {
            formatted
        }
    } catch (_: IllegalArgumentException) {
        "$currencyCode ${"%.2f".format(Locale.US, amount)}"
    }
}
