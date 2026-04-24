package com.loanmanager.mobile.core.model

import java.time.Instant
import java.time.LocalDate

data class Loan(
    val id: String,
    val borrowerName: String,
    val phone: String? = null,
    val amount: Double,
    val currency: String = "PKR",
    val takenAt: LocalDate,
    val dueDate: LocalDate? = null,
    val note: String? = null,
    val status: String = "pending",
    val repaidAt: LocalDate? = null,
    val deletedAt: Instant? = null,
    val createdAt: Instant? = null,
    val paymentHistory: List<PaymentEntry> = emptyList(),
    val extensionHistory: List<ExtensionEntry> = emptyList(),
)

data class NewLoanDraft(
    val borrowerName: String,
    val phone: String?,
    val amount: Double,
    val currency: String,
    val takenAt: LocalDate,
    val dueDate: LocalDate?,
    val note: String?,
)

data class PaymentEntry(
    val id: String,
    val type: PaymentType,
    val amount: Double,
    val paidAt: LocalDate,
)

data class ExtensionEntry(
    val extendedFrom: LocalDate?,
    val extendedTo: LocalDate,
    val extendedAt: Instant,
)

enum class PaymentType {
    Partial,
    Full,
    Adjustment,
}

enum class LoanVisualStatus {
    Pending,
    Late,
    Paid,
    PaidOnTime,
    PaidLate,
}

data class LoanPaymentState(
    val totalPaid: Double,
    val remaining: Double,
    val isEffectivelyPaid: Boolean,
    val effectivePaidAt: LocalDate?,
    val visualStatus: LoanVisualStatus,
    val daysUntilDue: Long?,
    val isDueSoon: Boolean,
)
