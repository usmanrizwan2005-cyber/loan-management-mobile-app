package com.loanmanager.mobile.core.firebase

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.loanmanager.mobile.core.model.ExtensionEntry
import com.loanmanager.mobile.core.model.Loan
import com.loanmanager.mobile.core.model.NewLoanDraft
import com.loanmanager.mobile.core.model.PaymentEntry
import com.loanmanager.mobile.core.model.PaymentType
import java.time.Instant
import java.time.LocalDate
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class FirestoreLoanRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    suspend fun addLoan(
        userId: String,
        draft: NewLoanDraft,
    ): String = suspendCancellableCoroutine { continuation ->
        val loan = mapOf(
            "borrowerName" to draft.borrowerName.trim(),
            "phone" to draft.phone.orEmpty().trim(),
            "phoneCountry" to "PK",
            "amount" to draft.amount,
            "currency" to draft.currency,
            "takenAt" to draft.takenAt.toString(),
            "dueDate" to draft.dueDate?.toString(),
            "note" to draft.note?.trim()?.ifBlank { null },
            "status" to "pending",
            "repaidAt" to null,
            "deletedAt" to null,
            "createdAt" to FieldValue.serverTimestamp(),
            "ownerUid" to userId,
        )

        firestore.collection("loans")
            .add(loan)
            .addOnSuccessListener { document ->
                continuation.resume(document.id)
            }
            .addOnFailureListener { error ->
                continuation.resumeWithException(error)
            }
    }

    fun observeActiveLoans(
        userId: String,
        onSuccess: (List<Loan>) -> Unit,
        onFailure: (Throwable) -> Unit,
    ): ListenerRegistration {
        return firestore.collection("loans")
            .whereEqualTo("ownerUid", userId)
            .whereEqualTo("deletedAt", null)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onFailure(error)
                    return@addSnapshotListener
                }

                val loans = snapshot?.documents
                    ?.mapNotNull(::toLoan)
                    ?.sortedByDescending { it.createdAt ?: Instant.EPOCH }
                    .orEmpty()
                onSuccess(loans)
            }
    }

    private fun toLoan(document: DocumentSnapshot): Loan? {
        val data = document.data ?: return null
        val borrowerName = data["borrowerName"] as? String ?: return null
        val takenAt = parseDate(data["takenAt"]) ?: return null

        return Loan(
            id = document.id,
            borrowerName = borrowerName,
            phone = (data["phone"] as? String)?.ifBlank { null },
            amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,
            currency = data["currency"] as? String ?: "PKR",
            takenAt = takenAt,
            dueDate = parseDate(data["dueDate"]),
            note = ((data["note"] as? String)?.ifBlank { null } ?: (data["description"] as? String)?.ifBlank { null }),
            status = data["status"] as? String ?: "pending",
            repaidAt = parseDate(data["repaidAt"]),
            deletedAt = parseInstant(data["deletedAt"]),
            createdAt = parseInstant(data["createdAt"]),
            paymentHistory = parsePaymentHistory(data["paymentHistory"]),
            extensionHistory = parseExtensionHistory(data["extensionHistory"]),
        )
    }

    private fun parsePaymentHistory(value: Any?): List<PaymentEntry> {
        val entries = value as? List<*> ?: return emptyList()
        return entries.mapNotNull { raw ->
            val item = raw as? Map<*, *> ?: return@mapNotNull null
            val amount = (item["amount"] as? Number)?.toDouble() ?: return@mapNotNull null
            val paidAt = parseDate(item["paidAt"]) ?: return@mapNotNull null
            val type = when ((item["type"] as? String).orEmpty().lowercase()) {
                "full" -> PaymentType.Full
                "adjustment" -> PaymentType.Adjustment
                else -> PaymentType.Partial
            }

            PaymentEntry(
                id = (item["_id"] as? String).orEmpty().ifBlank { "${type.name.lowercase()}-$paidAt-$amount" },
                type = type,
                amount = amount,
                paidAt = paidAt,
            )
        }
    }

    private fun parseExtensionHistory(value: Any?): List<ExtensionEntry> {
        val entries = value as? List<*> ?: return emptyList()
        return entries.mapNotNull { raw ->
            val item = raw as? Map<*, *> ?: return@mapNotNull null
            val extendedTo = parseDate(item["extendedTo"]) ?: return@mapNotNull null
            val extendedAt = parseInstant(item["extendedAt"]) ?: Instant.now()

            ExtensionEntry(
                extendedFrom = parseDate(item["extendedFrom"]),
                extendedTo = extendedTo,
                extendedAt = extendedAt,
            )
        }
    }

    private fun parseDate(value: Any?): LocalDate? {
        return when (value) {
            is String -> runCatching { LocalDate.parse(value) }.getOrNull()
            is Timestamp -> value.toDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            else -> null
        }
    }

    private fun parseInstant(value: Any?): Instant? {
        return when (value) {
            is Timestamp -> value.toDate().toInstant()
            is String -> runCatching { Instant.parse(value) }.getOrNull()
            else -> null
        }
    }
}
