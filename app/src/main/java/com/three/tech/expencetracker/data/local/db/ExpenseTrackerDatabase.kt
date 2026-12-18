package com.three.tech.expencetracker.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.three.tech.expencetracker.data.local.dao.AccountDao
import com.three.tech.expencetracker.data.local.dao.BudgetDao
import com.three.tech.expencetracker.data.local.dao.SavingsGoalDao
import com.three.tech.expencetracker.data.local.dao.SplitwiseDao
import com.three.tech.expencetracker.data.local.dao.SubscriptionDao
import com.three.tech.expencetracker.data.local.dao.TransactionDao
import com.three.tech.expencetracker.data.local.entity.AccountEntity
import com.three.tech.expencetracker.data.local.entity.BudgetEntity
import com.three.tech.expencetracker.data.local.entity.GroupMemberEntity
import com.three.tech.expencetracker.data.local.entity.SavingsGoalEntity
import com.three.tech.expencetracker.data.local.entity.SplitExpenseEntity
import com.three.tech.expencetracker.data.local.entity.SplitGroupEntity
import com.three.tech.expencetracker.data.local.entity.SplitShareEntity
import com.three.tech.expencetracker.data.local.entity.SubscriptionEntity
import com.three.tech.expencetracker.data.local.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        SubscriptionEntity::class,
        SplitGroupEntity::class,
        GroupMemberEntity::class,
        SplitExpenseEntity::class,
        SplitShareEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ExpenseTrackerDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun splitwiseDao(): SplitwiseDao
}
