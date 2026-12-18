package com.three.tech.expencetracker.domain.model

enum class GroupType(val displayName: String) {
    HOME("Home"),
    TRIP("Trip"),
    COUPLE("Couple"),
    WORK("Work"),
    FRIENDS("Friends"),
    OTHER("Other")
}

enum class SplitType(val displayName: String) {
    EQUAL("Equally"),
    EXACT("Exact"),
    PERCENTAGE("Percent"),
    SHARES("Shares")
}

data class SplitGroup(
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val type: GroupType = GroupType.FRIENDS,
    val createdAt: Long = System.currentTimeMillis()
)

data class GroupMember(
    val id: Long = 0L,
    val groupId: Long,
    val name: String,
    val contact: String = "",
    val isCurrentUser: Boolean = false
)

data class SplitShare(
    val id: Long = 0L,
    val splitExpenseId: Long = 0L,
    val memberId: Long,
    val amountOwed: Double,
    val shareInput: Double = 1.0
)

data class SplitExpense(
    val id: Long = 0L,
    val groupId: Long,
    val title: String,
    val totalAmount: Double,
    val paidByMemberId: Long,
    val splitType: SplitType,
    val category: ExpenseCategory,
    val timestamp: Long,
    val notes: String = "",
    val isSettlement: Boolean = false,
    val shares: List<SplitShare> = emptyList()
)

data class MemberBalance(
    val member: GroupMember,
    val netBalance: Double
)

data class SettlementSuggestion(
    val fromMember: GroupMember,
    val toMember: GroupMember,
    val amount: Double
)

data class GroupSummary(
    val group: SplitGroup,
    val members: List<GroupMember>,
    val expenses: List<SplitExpense>,
    val memberBalances: List<MemberBalance>,
    val simplifiedDebts: List<SettlementSuggestion>,
    val userNetBalance: Double,
    val totalGroupSpend: Double
)

data class OverallSplitOverview(
    val groupSummaries: List<GroupSummary> = emptyList(),
    val totalOwedToUser: Double = 0.0,
    val totalUserOwes: Double = 0.0
) {
    val netBalance: Double get() = totalOwedToUser - totalUserOwes
}
