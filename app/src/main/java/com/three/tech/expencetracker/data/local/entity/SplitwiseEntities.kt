package com.three.tech.expencetracker.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupType
import com.three.tech.expencetracker.domain.model.SplitType

@Entity(tableName = "split_groups")
data class SplitGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val type: GroupType,
    val createdAt: Long
)

@Entity(
    tableName = "group_members",
    foreignKeys = [
        ForeignKey(
            entity = SplitGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupId"])]
)
data class GroupMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val groupId: Long,
    val name: String,
    val contact: String = "",
    val isCurrentUser: Boolean = false
)

@Entity(
    tableName = "split_expenses",
    foreignKeys = [
        ForeignKey(
            entity = SplitGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupId"]), Index(value = ["timestamp"])]
)
data class SplitExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val groupId: Long,
    val title: String,
    val totalAmount: Double,
    val paidByMemberId: Long,
    val splitType: SplitType,
    val category: ExpenseCategory,
    val timestamp: Long,
    val notes: String = "",
    val isSettlement: Boolean = false
)

@Entity(
    tableName = "split_shares",
    foreignKeys = [
        ForeignKey(
            entity = SplitExpenseEntity::class,
            parentColumns = ["id"],
            childColumns = ["splitExpenseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["splitExpenseId"]), Index(value = ["memberId"])]
)
data class SplitShareEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val splitExpenseId: Long,
    val memberId: Long,
    val amountOwed: Double,
    val shareInput: Double = 1.0
)

data class SplitExpenseWithShares(
    @Embedded val expense: SplitExpenseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "splitExpenseId"
    )
    val shares: List<SplitShareEntity>
)
