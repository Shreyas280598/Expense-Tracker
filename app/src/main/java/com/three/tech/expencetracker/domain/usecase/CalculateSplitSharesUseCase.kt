package com.three.tech.expencetracker.domain.usecase

import com.three.tech.expencetracker.domain.model.SplitShare
import com.three.tech.expencetracker.domain.model.SplitType
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToLong

enum class SplitErrorType {
    AMOUNT_NOT_POSITIVE,
    NO_MEMBERS,
    EXACT_MISMATCH,
    PERCENT_SUM,
    SHARES_NOT_POSITIVE
}

sealed class SplitCalculationResult {
    data class Success(val shares: List<SplitShare>) : SplitCalculationResult()
    data class Error(
        val message: String,
        val errorType: SplitErrorType,
        val param: String? = null
    ) : SplitCalculationResult()
}

/**
 * Calculates cent-accurate SplitShares for Equal, Exact, Percentage, and Shares split modes.
 */
class CalculateSplitSharesUseCase @Inject constructor() {

    fun calculate(
        totalAmount: Double,
        splitType: SplitType,
        participantInputs: Map<Long, Double>
    ): SplitCalculationResult {
        if (totalAmount <= 0.0) {
            return SplitCalculationResult.Error(
                message = "Amount must be greater than zero.",
                errorType = SplitErrorType.AMOUNT_NOT_POSITIVE
            )
        }
        if (participantInputs.isEmpty()) {
            return SplitCalculationResult.Error(
                message = "Select at least one member to split with.",
                errorType = SplitErrorType.NO_MEMBERS
            )
        }

        val totalCents = (totalAmount * 100.0).roundToLong()
        val memberIds = participantInputs.keys.toList()

        return when (splitType) {
            SplitType.EQUAL -> {
                val count = memberIds.size
                val baseCents = totalCents / count
                val remainder = (totalCents % count).toInt()
                val shares = memberIds.mapIndexed { index, memberId ->
                    val cents = baseCents + if (index < remainder) 1L else 0L
                    SplitShare(
                        memberId = memberId,
                        amountOwed = cents / 100.0,
                        shareInput = 1.0
                    )
                }
                SplitCalculationResult.Success(shares)
            }

            SplitType.EXACT -> {
                val enteredCents = memberIds.associateWith { id ->
                    ((participantInputs[id] ?: 0.0) * 100.0).roundToLong()
                }
                val sumCents = enteredCents.values.sum()
                if (abs(sumCents - totalCents) > 1L) {
                    val diff = (totalCents - sumCents) / 100.0
                    val diffStr = String.format(Locale.US, "%.2f", abs(diff))
                    return SplitCalculationResult.Error(
                        message = "Exact amounts differ from total by $diffStr",
                        errorType = SplitErrorType.EXACT_MISMATCH,
                        param = diffStr
                    )
                }
                val shares = memberIds.map { memberId ->
                    val input = participantInputs[memberId] ?: 0.0
                    SplitShare(
                        memberId = memberId,
                        amountOwed = (enteredCents[memberId] ?: 0L) / 100.0,
                        shareInput = input
                    )
                }
                SplitCalculationResult.Success(shares)
            }

            SplitType.PERCENTAGE -> {
                val totalPercent = participantInputs.values.sum()
                if (abs(totalPercent - 100.0) > 0.1) {
                    val pctStr = String.format(Locale.US, "%.1f", totalPercent)
                    return SplitCalculationResult.Error(
                        message = "Percentages must add up to 100% (currently $pctStr%)",
                        errorType = SplitErrorType.PERCENT_SUM,
                        param = pctStr
                    )
                }
                val rawCents = memberIds.map { id ->
                    val pct = participantInputs[id] ?: 0.0
                    id to (totalCents * pct / 100.0).roundToLong()
                }.toMutableList()

                val drift = totalCents - rawCents.sumOf { it.second }
                if (drift != 0L && rawCents.isNotEmpty()) {
                    rawCents[0] = rawCents[0].first to (rawCents[0].second + drift)
                }

                val shares = rawCents.map { (memberId, cents) ->
                    SplitShare(
                        memberId = memberId,
                        amountOwed = cents / 100.0,
                        shareInput = participantInputs[memberId] ?: 0.0
                    )
                }
                SplitCalculationResult.Success(shares)
            }

            SplitType.SHARES -> {
                val totalWeight = participantInputs.values.sum()
                if (totalWeight <= 0.0) {
                    return SplitCalculationResult.Error(
                        message = "Total shares must be greater than 0.",
                        errorType = SplitErrorType.SHARES_NOT_POSITIVE
                    )
                }
                val rawCents = memberIds.map { id ->
                    val weight = (participantInputs[id] ?: 0.0).coerceAtLeast(0.0)
                    id to (totalCents * weight / totalWeight).roundToLong()
                }.toMutableList()

                val drift = totalCents - rawCents.sumOf { it.second }
                if (drift != 0L && rawCents.isNotEmpty()) {
                    val firstNonZero = rawCents.indexOfFirst { (participantInputs[it.first] ?: 0.0) > 0.0 }
                        .coerceAtLeast(0)
                    rawCents[firstNonZero] = rawCents[firstNonZero].first to (rawCents[firstNonZero].second + drift)
                }

                val shares = rawCents.map { (memberId, cents) ->
                    SplitShare(
                        memberId = memberId,
                        amountOwed = cents / 100.0,
                        shareInput = participantInputs[memberId] ?: 0.0
                    )
                }
                SplitCalculationResult.Success(shares)
            }
        }
    }
}
