package com.three.tech.expencetracker.domain.usecase

import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.GroupType
import com.three.tech.expencetracker.domain.model.SplitExpense
import com.three.tech.expencetracker.domain.model.SplitGroup
import com.three.tech.expencetracker.domain.model.SplitShare
import com.three.tech.expencetracker.domain.model.SplitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DebtSimplifierUseCaseTest {

    private val useCase = DebtSimplifierUseCase()

    @Test
    fun `simplifies transitive debts into minimum transfers`() {
        val group = SplitGroup(id = 1L, name = "Trip", type = GroupType.TRIP)
        val alice = GroupMember(id = 1L, groupId = 1L, name = "Alice", isCurrentUser = true)
        val bob = GroupMember(id = 2L, groupId = 1L, name = "Bob")
        val charlie = GroupMember(id = 3L, groupId = 1L, name = "Charlie")

        // Alice pays 90 split equally (Alice, Bob, Charlie owe 30 each -> Bob -30, Charlie -30, Alice +60)
        // Bob pays 60 for Charlie & Bob equally (Bob +30, Charlie -30)
        // Net: Alice +60, Bob 0, Charlie -60 -> Simplified: Charlie pays Alice 60
        val expenses = listOf(
            SplitExpense(
                id = 1L,
                groupId = 1L,
                title = "Hotel",
                totalAmount = 90.0,
                paidByMemberId = 1L,
                splitType = SplitType.EQUAL,
                category = ExpenseCategory.TRAVEL,
                timestamp = 1000L,
                shares = listOf(
                    SplitShare(memberId = 1L, amountOwed = 30.0),
                    SplitShare(memberId = 2L, amountOwed = 30.0),
                    SplitShare(memberId = 3L, amountOwed = 30.0)
                )
            ),
            SplitExpense(
                id = 2L,
                groupId = 1L,
                title = "Taxi",
                totalAmount = 60.0,
                paidByMemberId = 2L,
                splitType = SplitType.EQUAL,
                category = ExpenseCategory.TRANSPORT,
                timestamp = 2000L,
                shares = listOf(
                    SplitShare(memberId = 2L, amountOwed = 30.0),
                    SplitShare(memberId = 3L, amountOwed = 30.0)
                )
            )
        )

        val summary = useCase.computeGroupSummary(group, listOf(alice, bob, charlie), expenses)

        assertEquals(60.0, summary.userNetBalance, 0.001)
        assertEquals(150.0, summary.totalGroupSpend, 0.001)
        assertEquals(1, summary.simplifiedDebts.size)
        val transfer = summary.simplifiedDebts.first()
        assertEquals(3L, transfer.fromMember.id)
        assertEquals(1L, transfer.toMember.id)
        assertEquals(60.0, transfer.amount, 0.001)
    }

    @Test
    fun `settlement clears group debts and excludes from total spend`() {
        val group = SplitGroup(id = 1L, name = "Home", type = GroupType.HOME)
        val you = GroupMember(id = 1L, groupId = 1L, name = "You", isCurrentUser = true)
        val friend = GroupMember(id = 2L, groupId = 1L, name = "Devon")

        val expenses = listOf(
            SplitExpense(
                id = 1L,
                groupId = 1L,
                title = "Internet",
                totalAmount = 100.0,
                paidByMemberId = 1L,
                splitType = SplitType.EQUAL,
                category = ExpenseCategory.UTILITIES,
                timestamp = 1000L,
                shares = listOf(
                    SplitShare(memberId = 1L, amountOwed = 50.0),
                    SplitShare(memberId = 2L, amountOwed = 50.0)
                )
            ),
            SplitExpense(
                id = 2L,
                groupId = 1L,
                title = "Settlement",
                totalAmount = 50.0,
                paidByMemberId = 2L,
                splitType = SplitType.EXACT,
                category = ExpenseCategory.OTHER,
                timestamp = 2000L,
                isSettlement = true,
                shares = listOf(SplitShare(memberId = 1L, amountOwed = 50.0))
            )
        )

        val summary = useCase.computeGroupSummary(group, listOf(you, friend), expenses)
        assertEquals(0.0, summary.userNetBalance, 0.001)
        assertEquals(100.0, summary.totalGroupSpend, 0.001)
        assertTrue(summary.simplifiedDebts.isEmpty())
    }
}
