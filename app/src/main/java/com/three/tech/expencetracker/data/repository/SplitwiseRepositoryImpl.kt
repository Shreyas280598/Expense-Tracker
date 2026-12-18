package com.three.tech.expencetracker.data.repository

import com.three.tech.expencetracker.data.local.dao.SplitwiseDao
import com.three.tech.expencetracker.data.mapper.toDomain
import com.three.tech.expencetracker.data.mapper.toEntity
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.SplitExpense
import com.three.tech.expencetracker.domain.model.SplitGroup
import com.three.tech.expencetracker.domain.model.SplitShare
import com.three.tech.expencetracker.domain.model.SplitType
import com.three.tech.expencetracker.domain.repository.SplitwiseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SplitwiseRepositoryImpl @Inject constructor(
    private val splitwiseDao: SplitwiseDao
) : SplitwiseRepository {

    override fun observeGroups(): Flow<List<SplitGroup>> =
        splitwiseDao.observeGroups().map { list -> list.map { it.toDomain() } }

    override fun observeGroup(groupId: Long): Flow<SplitGroup?> =
        splitwiseDao.observeGroup(groupId).map { it?.toDomain() }

    override fun observeMembers(groupId: Long): Flow<List<GroupMember>> =
        splitwiseDao.observeMembers(groupId).map { list -> list.map { it.toDomain() } }

    override fun observeAllMembers(): Flow<List<GroupMember>> =
        splitwiseDao.observeAllMembers().map { list -> list.map { it.toDomain() } }

    override fun observeExpenses(groupId: Long): Flow<List<SplitExpense>> =
        splitwiseDao.observeExpensesWithShares(groupId).map { list -> list.map { it.toDomain() } }

    override fun observeAllExpenses(): Flow<List<SplitExpense>> =
        splitwiseDao.observeAllExpensesWithShares().map { list -> list.map { it.toDomain() } }

    override suspend fun createGroupWithMembers(
        group: SplitGroup,
        members: List<GroupMember>
    ): Long = splitwiseDao.insertGroupWithMembers(
        group = group.toEntity(),
        members = members.map { it.toEntity() }
    )

    override suspend fun addMemberToGroup(member: GroupMember): Long =
        splitwiseDao.insertMember(member.toEntity())

    override suspend fun deleteGroup(groupId: Long) =
        splitwiseDao.deleteGroup(groupId)

    override suspend fun addSplitExpense(expense: SplitExpense): Long =
        splitwiseDao.insertExpenseWithShares(
            expense = expense.toEntity(),
            shares = expense.shares.map { it.toEntity() }
        )

    override suspend fun deleteSplitExpense(expenseId: Long) =
        splitwiseDao.deleteSplitExpense(expenseId)

    override suspend fun recordSettlement(
        groupId: Long,
        fromMemberId: Long,
        toMemberId: Long,
        amount: Double,
        notes: String
    ): Long {
        val settlement = SplitExpense(
            groupId = groupId,
            title = "Settlement",
            totalAmount = amount,
            paidByMemberId = fromMemberId,
            splitType = SplitType.EXACT,
            category = ExpenseCategory.OTHER,
            timestamp = System.currentTimeMillis(),
            notes = notes,
            isSettlement = true,
            shares = listOf(
                SplitShare(
                    memberId = toMemberId,
                    amountOwed = amount,
                    shareInput = amount
                )
            )
        )
        return addSplitExpense(settlement)
    }

    override suspend fun clearAllSplitwiseData() =
        splitwiseDao.deleteAllGroups()
}
