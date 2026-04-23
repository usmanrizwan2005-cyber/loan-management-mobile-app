package com.loanmanager.mobile.feature.portfolio

import com.loanmanager.mobile.core.model.Loan
import com.loanmanager.mobile.core.model.PaymentEntry
import com.loanmanager.mobile.core.model.PaymentType
import java.time.LocalDate

val sampleLoans = listOf(
    Loan(
        id = "sample-usman",
        borrowerName = "Usman",
        phone = "+92 3553333763",
        amount = 4000.0,
        currency = "PKR",
        takenAt = LocalDate.of(2026, 4, 7),
        dueDate = LocalDate.of(2026, 4, 9),
        note = "PKR loan record",
    ),
    Loan(
        id = "sample-saad",
        borrowerName = "Saad Ahmed",
        phone = "+92 3000000000",
        amount = 15000.0,
        currency = "PKR",
        takenAt = LocalDate.of(2026, 4, 12),
        dueDate = null,
        note = "No due date agreement",
    ),
    Loan(
        id = "sample-aisha",
        borrowerName = "Aisha Khan",
        amount = 22000.0,
        currency = "PKR",
        takenAt = LocalDate.of(2026, 4, 2),
        dueDate = LocalDate.of(2026, 5, 2),
        paymentHistory = listOf(
            PaymentEntry(
                id = "sample-payment-1",
                type = PaymentType.Partial,
                amount = 7000.0,
                paidAt = LocalDate.of(2026, 4, 18),
            ),
        ),
    ),
)
