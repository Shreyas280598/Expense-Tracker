package com.three.tech.expencetracker.domain.usecase

import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.Transaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class ExportTransactionsCsvUseCase @Inject constructor() {

    fun export(transactions: List<Transaction>, accounts: List<Account>): String {
        val accountMap = accounts.associateBy { it.id }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("Date,Title,Type,Category,Amount,PaymentMethod,Account,Merchant,Tags,Notes")
        transactions.sortedByDescending { it.timestamp }.forEach { tx ->
            val date = dateFormat.format(Date(tx.timestamp))
            val accountName = accountMap[tx.accountId]?.name ?: "Unknown"
            val tags = tx.tags.joinToString("|")
            sb.appendLine(
                listOf(
                    date,
                    tx.title.csvEscape(),
                    tx.type.name,
                    tx.category.displayName.csvEscape(),
                    String.format(Locale.US, "%.2f", tx.amount),
                    tx.paymentMethod.displayName.csvEscape(),
                    accountName.csvEscape(),
                    tx.merchantName.csvEscape(),
                    tags.csvEscape(),
                    tx.notes.csvEscape()
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun String.csvEscape(): String {
        val needsQuotes = contains(',') || contains('"') || contains('\n')
        val escaped = replace("\"", "\"\"")
        return if (needsQuotes) "\"$escaped\"" else escaped
    }
}
