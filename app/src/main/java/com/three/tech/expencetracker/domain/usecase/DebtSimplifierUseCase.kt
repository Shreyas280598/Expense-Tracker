package com.three.tech.expencetracker.domain.usecase

import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.GroupSummary
import com.three.tech.expencetracker.domain.model.MemberBalance
import com.three.tech.expencetracker.domain.model.OverallSplitOverview
import com.three.tech.expencetracker.domain.model.SettlementSuggestion
import com.three.tech.expencetracker.domain.model.SplitExpense
import com.three.tech.expencetracker.domain.model.SplitGroup
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToLong

/**
 * Computes net member balances and simplifies group debts into the minimum number
 * of settlement transfers using a cent-accurate greedy creditor/debtor matching algorithm.
 */
class DebtSimplifierUseCase @Inject constructor() {

    fun computeGroupSummary(
        group: SplitGroup,
        members: List<GroupMember>,
        expenses: List<SplitExpense>
    ): GroupSummary {
        val balanceCents = members.associate { it.id to 0L }.toMutableMap()

        for (expense in expenses) {
            val totalCents = expense.totalAmount.toCents()
            balanceCents[expense.paidByMemberId] =
                (balanceCents[expense.paidByMemberId] ?: 0L) + totalCents

            for (share in expense.shares) {
                val shareCents = share.amountOwed.toCents()
                balanceCents[share.memberId] =
                    (balanceCents[share.memberId] ?: 0L) - shareCents
            }
        }

        val memberMap = members.associateBy { it.id }
        val memberBalances = members.map { member ->
            MemberBalance(
                member = member,
                netBalance = (balanceCents[member.id] ?: 0L).fromCents()
            )
        }.sortedByDescending { it.netBalance }

        val simplifiedDebts = simplifyCents(balanceCents, memberMap)
        val currentUser = members.firstOrNull { it.isCurrentUser }
        val userNetBalance = currentUser?.let { (balanceCents[it.id] ?: 0L).fromCents() } ?: 0.0
        val totalGroupSpend = expenses.filter { !it.isSettlement }.sumOf { it.totalAmount }

        return GroupSummary(
            group = group,
            members = members,
            expenses = expenses.sortedByDescending { it.timestamp },
            memberBalances = memberBalances,
            simplifiedDebts = simplifiedDebts,
            userNetBalance = userNetBalance,
            totalGroupSpend = totalGroupSpend
        )
    }

    fun computeOverallOverview(
        groups: List<SplitGroup>,
        allMembers: List<GroupMember>,
        allExpenses: List<SplitExpense>
    ): OverallSplitOverview {
        val membersByGroup = allMembers.groupBy { it.groupId }
        val expensesByGroup = allExpenses.groupBy { it.groupId }

        val summaries = groups.map { group ->
            computeGroupSummary(
                group = group,
                members = membersByGroup[group.id].orEmpty(),
                expenses = expensesByGroup[group.id].orEmpty()
            )
        }.sortedByDescending { abs(it.userNetBalance) }

        val totalOwedToUser = summaries
            .filter { it.userNetBalance > 0.005 }
            .sumOf { it.userNetBalance }
        val totalUserOwes = summaries
            .filter { it.userNetBalance < -0.005 }
            .sumOf { abs(it.userNetBalance) }

        return OverallSplitOverview(
            groupSummaries = summaries,
            totalOwedToUser = totalOwedToUser,
            totalUserOwes = totalUserOwes
        )
    }

    private fun simplifyCents(
        balanceCents: Map<Long, Long>,
        memberMap: Map<Long, GroupMember>
    ): List<SettlementSuggestion> {
        data class Node(val memberId: Long, var amountCents: Long)

        val creditors = balanceCents
            .filter { it.value > 0L }
            .map { Node(it.key, it.value) }
            .sortedByDescending { it.amountCents }
            .toMutableList()

        val debtors = balanceCents
            .filter { it.value < 0L }
            .map { Node(it.key, -it.value) }
            .sortedByDescending { it.amountCents }
            .toMutableList()

        val result = mutableListOf<SettlementSuggestion>()
        var cIdx = 0
        var dIdx = 0

        while (cIdx < creditors.size && dIdx < debtors.size) {
            val creditor = creditors[cIdx]
            val debtor = debtors[dIdx]
            val settleCents = min(creditor.amountCents, debtor.amountCents)

            if (settleCents > 0L) {
                val fromMember = memberMap[debtor.memberId]
                val toMember = memberMap[creditor.memberId]
                if (fromMember != null && toMember != null) {
                    result.add(
                        SettlementSuggestion(
                            fromMember = fromMember,
                            toMember = toMember,
                            amount = settleCents.fromCents()
                        )
                    )
                }
            }

            creditor.amountCents -= settleCents
            debtor.amountCents -= settleCents
            if (creditor.amountCents == 0L) cIdx++
            if (debtor.amountCents == 0L) dIdx++
        }

        return result
    }

    private fun Double.toCents(): Long = (this * 100.0).roundToLong()
    private fun Long.fromCents(): Double = this / 100.0
}
