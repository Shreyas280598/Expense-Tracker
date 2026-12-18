package com.three.tech.expencetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.three.tech.expencetracker.data.local.entity.GroupMemberEntity
import com.three.tech.expencetracker.data.local.entity.SplitExpenseEntity
import com.three.tech.expencetracker.data.local.entity.SplitExpenseWithShares
import com.three.tech.expencetracker.data.local.entity.SplitGroupEntity
import com.three.tech.expencetracker.data.local.entity.SplitShareEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SplitwiseDao {
    @Query("SELECT * FROM split_groups ORDER BY createdAt DESC")
    fun observeGroups(): Flow<List<SplitGroupEntity>>

    @Query("SELECT * FROM split_groups WHERE id = :groupId")
    fun observeGroup(groupId: Long): Flow<SplitGroupEntity?>

    @Query("SELECT * FROM group_members WHERE groupId = :groupId ORDER BY isCurrentUser DESC, id ASC")
    fun observeMembers(groupId: Long): Flow<List<GroupMemberEntity>>

    @Query("SELECT * FROM group_members ORDER BY isCurrentUser DESC, id ASC")
    fun observeAllMembers(): Flow<List<GroupMemberEntity>>

    @Transaction
    @Query("SELECT * FROM split_expenses WHERE groupId = :groupId ORDER BY timestamp DESC, id DESC")
    fun observeExpensesWithShares(groupId: Long): Flow<List<SplitExpenseWithShares>>

    @Transaction
    @Query("SELECT * FROM split_expenses ORDER BY timestamp DESC, id DESC")
    fun observeAllExpensesWithShares(): Flow<List<SplitExpenseWithShares>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: SplitGroupEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: GroupMemberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<GroupMemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplitExpense(expense: SplitExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShares(shares: List<SplitShareEntity>)

    @Transaction
    suspend fun insertGroupWithMembers(
        group: SplitGroupEntity,
        members: List<GroupMemberEntity>
    ): Long {
        val groupId = insertGroup(group)
        val boundMembers = members.map { it.copy(groupId = groupId) }
        insertMembers(boundMembers)
        return groupId
    }

    @Transaction
    suspend fun insertExpenseWithShares(
        expense: SplitExpenseEntity,
        shares: List<SplitShareEntity>
    ): Long {
        val expenseId = insertSplitExpense(expense)
        val boundShares = shares.map { it.copy(splitExpenseId = expenseId) }
        insertShares(boundShares)
        return expenseId
    }

    @Query("DELETE FROM split_groups WHERE id = :groupId")
    suspend fun deleteGroup(groupId: Long)

    @Query("DELETE FROM split_expenses WHERE id = :expenseId")
    suspend fun deleteSplitExpense(expenseId: Long)

    @Query("DELETE FROM split_groups")
    suspend fun deleteAllGroups()
}
