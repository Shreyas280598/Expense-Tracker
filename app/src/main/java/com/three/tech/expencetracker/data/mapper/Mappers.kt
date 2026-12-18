package com.three.tech.expencetracker.data.mapper

import com.three.tech.expencetracker.data.local.entity.AccountEntity
import com.three.tech.expencetracker.data.local.entity.BudgetEntity
import com.three.tech.expencetracker.data.local.entity.GroupMemberEntity
import com.three.tech.expencetracker.data.local.entity.SavingsGoalEntity
import com.three.tech.expencetracker.data.local.entity.SplitExpenseEntity
import com.three.tech.expencetracker.data.local.entity.SplitExpenseWithShares
import com.three.tech.expencetracker.data.local.entity.SplitGroupEntity
import com.three.tech.expencetracker.data.local.entity.SplitShareEntity
import com.three.tech.expencetracker.data.local.entity.SubscriptionEntity
import com.three.tech.expencetracker.data.local.entity.TransactionEntity
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.SavingsGoal
import com.three.tech.expencetracker.domain.model.SplitExpense
import com.three.tech.expencetracker.domain.model.SplitGroup
import com.three.tech.expencetracker.domain.model.SplitShare
import com.three.tech.expencetracker.domain.model.Subscription
import com.three.tech.expencetracker.domain.model.Transaction

fun AccountEntity.toDomain() = Account(
    id = id,
    name = name,
    type = type,
    balance = balance,
    creditLimit = creditLimit,
    accentColorHex = accentColorHex,
    lastFourDigits = lastFourDigits,
    isDefault = isDefault
)

fun Account.toEntity() = AccountEntity(
    id = id,
    name = name,
    type = type,
    balance = balance,
    creditLimit = creditLimit,
    accentColorHex = accentColorHex,
    lastFourDigits = lastFourDigits,
    isDefault = isDefault
)

fun TransactionEntity.toDomain() = Transaction(
    id = id,
    title = title,
    amount = amount,
    type = type,
    category = category,
    paymentMethod = paymentMethod,
    accountId = accountId,
    toAccountId = toAccountId,
    timestamp = timestamp,
    notes = notes,
    merchantName = merchantName,
    tags = tags,
    isRecurring = isRecurring,
    recurrenceInterval = recurrenceInterval,
    linkedGroupId = linkedGroupId
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    title = title,
    amount = amount,
    type = type,
    category = category,
    paymentMethod = paymentMethod,
    accountId = accountId,
    toAccountId = toAccountId,
    timestamp = timestamp,
    notes = notes,
    merchantName = merchantName,
    tags = tags,
    isRecurring = isRecurring,
    recurrenceInterval = recurrenceInterval,
    linkedGroupId = linkedGroupId
)

fun BudgetEntity.toDomain() = Budget(
    id = id,
    category = category,
    monthlyLimit = monthlyLimit,
    monthKey = monthKey,
    alertThresholdPercent = alertThresholdPercent
)

fun Budget.toEntity() = BudgetEntity(
    id = id,
    category = category,
    monthlyLimit = monthlyLimit,
    monthKey = monthKey,
    alertThresholdPercent = alertThresholdPercent
)

fun SavingsGoalEntity.toDomain() = SavingsGoal(
    id = id,
    name = name,
    targetAmount = targetAmount,
    currentAmount = currentAmount,
    targetDateMillis = targetDateMillis,
    accentColorHex = accentColorHex
)

fun SavingsGoal.toEntity() = SavingsGoalEntity(
    id = id,
    name = name,
    targetAmount = targetAmount,
    currentAmount = currentAmount,
    targetDateMillis = targetDateMillis,
    accentColorHex = accentColorHex
)

fun SubscriptionEntity.toDomain() = Subscription(
    id = id,
    name = name,
    amount = amount,
    billingCycle = billingCycle,
    nextBillingDateMillis = nextBillingDateMillis,
    category = category,
    accountId = accountId,
    isActive = isActive
)

fun Subscription.toEntity() = SubscriptionEntity(
    id = id,
    name = name,
    amount = amount,
    billingCycle = billingCycle,
    nextBillingDateMillis = nextBillingDateMillis,
    category = category,
    accountId = accountId,
    isActive = isActive
)

fun SplitGroupEntity.toDomain() = SplitGroup(
    id = id,
    name = name,
    description = description,
    type = type,
    createdAt = createdAt
)

fun SplitGroup.toEntity() = SplitGroupEntity(
    id = id,
    name = name,
    description = description,
    type = type,
    createdAt = createdAt
)

fun GroupMemberEntity.toDomain() = GroupMember(
    id = id,
    groupId = groupId,
    name = name,
    contact = contact,
    isCurrentUser = isCurrentUser
)

fun GroupMember.toEntity() = GroupMemberEntity(
    id = id,
    groupId = groupId,
    name = name,
    contact = contact,
    isCurrentUser = isCurrentUser
)

fun SplitShareEntity.toDomain() = SplitShare(
    id = id,
    splitExpenseId = splitExpenseId,
    memberId = memberId,
    amountOwed = amountOwed,
    shareInput = shareInput
)

fun SplitShare.toEntity() = SplitShareEntity(
    id = id,
    splitExpenseId = splitExpenseId,
    memberId = memberId,
    amountOwed = amountOwed,
    shareInput = shareInput
)

fun SplitExpenseWithShares.toDomain() = SplitExpense(
    id = expense.id,
    groupId = expense.groupId,
    title = expense.title,
    totalAmount = expense.totalAmount,
    paidByMemberId = expense.paidByMemberId,
    splitType = expense.splitType,
    category = expense.category,
    timestamp = expense.timestamp,
    notes = expense.notes,
    isSettlement = expense.isSettlement,
    shares = shares.map { it.toDomain() }
)

fun SplitExpense.toEntity() = SplitExpenseEntity(
    id = id,
    groupId = groupId,
    title = title,
    totalAmount = totalAmount,
    paidByMemberId = paidByMemberId,
    splitType = splitType,
    category = category,
    timestamp = timestamp,
    notes = notes,
    isSettlement = isSettlement
)
