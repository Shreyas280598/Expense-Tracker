package com.three.tech.expencetracker.di

import android.content.Context
import androidx.room.Room
import com.three.tech.expencetracker.data.local.dao.AccountDao
import com.three.tech.expencetracker.data.local.dao.BudgetDao
import com.three.tech.expencetracker.data.local.dao.SavingsGoalDao
import com.three.tech.expencetracker.data.local.dao.SplitwiseDao
import com.three.tech.expencetracker.data.local.dao.SubscriptionDao
import com.three.tech.expencetracker.data.local.dao.TransactionDao
import com.three.tech.expencetracker.data.local.db.ExpenseTrackerDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ExpenseTrackerDatabase {
        return Room.databaseBuilder(
            context,
            ExpenseTrackerDatabase::class.java,
            "expense_tracker_db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    fun provideAccountDao(db: ExpenseTrackerDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideTransactionDao(db: ExpenseTrackerDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideBudgetDao(db: ExpenseTrackerDatabase): BudgetDao = db.budgetDao()

    @Provides
    fun provideSavingsGoalDao(db: ExpenseTrackerDatabase): SavingsGoalDao = db.savingsGoalDao()

    @Provides
    fun provideSubscriptionDao(db: ExpenseTrackerDatabase): SubscriptionDao = db.subscriptionDao()

    @Provides
    fun provideSplitwiseDao(db: ExpenseTrackerDatabase): SplitwiseDao = db.splitwiseDao()
}
