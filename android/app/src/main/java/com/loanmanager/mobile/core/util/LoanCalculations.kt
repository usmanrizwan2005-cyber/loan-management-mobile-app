package com.loanmanager.mobile.core.util

import com.loanmanager.mobile.core.model.Loan
import com.loanmanager.mobile.core.model.LoanPaymentState
import com.loanmanager.mobile.core.model.LoanVisualStatus
import com.loanmanager.mobile.core.model.PaymentType
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.min

private val relevantPaymentTypes = setOf(
    PaymentType.Partial,
    PaymentType.Full,
    PaymentType.Adjustment,
)

fun Loan.computePaymentState(referenceDate: LocalDate = LocalDate.now()): LoanPaymentState {
    val safeAmount = max(amount, 0.0)
    val relevantPayments = paymentHistory.filter { it.type in relevantPaymentTypes }
    val historyTotal = relevantPayments.sumOf { it.amount }
    val totalPaid = if (repaidAt != null) {
        safeAmount
    } else {
        min(max(historyTotal, 0.0), safeAmount)
    }
    val remaining = max(safeAmount - totalPaid, 0.0)
    val latestPaymentDate = relevantPayments.maxByOrNull { it.paidAt }?.paidAt
    val effectivePaidAt = repaidAt ?: latestPaymentDate
    val isEffectivelyPaid = repaidAt != null || remaining == 0.0
    val daysUntilDue = dueDate?.let { ChronoUnit.DAYS.between(referenceDate, it) }
    val visualStatus = when {
        isEffectivelyPaid && dueDate != null && effectivePaidAt != null && effectivePaidAt <= dueDate -> {
            LoanVisualStatus.PaidOnTime
        }

        isEffectivelyPaid && dueDate != null && effectivePaidAt != null && effectivePaidAt > dueDate -> {
            LoanVisualStatus.PaidLate
        }

        isEffectivelyPaid -> LoanVisualStatus.Paid
        dueDate != null && dueDate < referenceDate -> LoanVisualStatus.Late
        status.equals("late", ignoreCase = true) && dueDate == null -> LoanVisualStatus.Late
        else -> LoanVisualStatus.Pending
    }

    return LoanPaymentState(
        totalPaid = totalPaid,
        remaining = remaining,
        isEffectivelyPaid = isEffectivelyPaid,
        effectivePaidAt = effectivePaidAt,
        visualStatus = visualStatus,
        daysUntilDue = daysUntilDue,
        isDueSoon = !isEffectivelyPaid && daysUntilDue != null && daysUntilDue in 0..7,
    )
}

fun LoanVisualStatus.label(): String = when (this) {
    LoanVisualStatus.Pending -> "Pending"
    LoanVisualStatus.Late -> "Late"
    LoanVisualStatus.Paid -> "Paid"
    LoanVisualStatus.PaidOnTime -> "Paid on time"
    LoanVisualStatus.PaidLate -> "Paid late"
}
