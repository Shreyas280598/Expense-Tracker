package com.three.tech.expencetracker.data.local.db

import androidx.room.TypeConverter
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupType
import com.three.tech.expencetracker.domain.model.PaymentMethod
import com.three.tech.expencetracker.domain.model.RecurrenceInterval
import com.three.tech.expencetracker.domain.model.SplitType
import com.three.tech.expencetracker.domain.model.TransactionType

class Converters {
    @TypeConverter
    fun fromTags(tags: List<String>): String = tags.joinToString(separator = ";;")

    @TypeConverter
    fun toTags(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else raw.split(";;").filter { it.isNotBlank() }

    @TypeConverter
    fun fromTransactionType(v: TransactionType): String = v.name

    @TypeConverter
    fun toTransactionType(raw: String): TransactionType = TransactionType.valueOf(raw)

    @TypeConverter
    fun fromExpenseCategory(v: ExpenseCategory): String = v.name

    @TypeConverter
    fun toExpenseCategory(raw: String): ExpenseCategory = ExpenseCategory.valueOf(raw)

    @TypeConverter
    fun fromPaymentMethod(v: PaymentMethod): String = v.name

    @TypeConverter
    fun toPaymentMethod(raw: String): PaymentMethod = PaymentMethod.valueOf(raw)

    @TypeConverter
    fun fromRecurrenceInterval(v: RecurrenceInterval?): String? = v?.name

    @TypeConverter
    fun toRecurrenceInterval(raw: String?): RecurrenceInterval? =
        raw?.let { RecurrenceInterval.valueOf(it) }

    @TypeConverter
    fun fromAccountType(v: AccountType): String = v.name

    @TypeConverter
    fun toAccountType(raw: String): AccountType = AccountType.valueOf(raw)

    @TypeConverter
    fun fromGroupType(v: GroupType): String = v.name

    @TypeConverter
    fun toGroupType(raw: String): GroupType = GroupType.valueOf(raw)

    @TypeConverter
    fun fromSplitType(v: SplitType): String = v.name

    @TypeConverter
    fun toSplitType(raw: String): SplitType = SplitType.valueOf(raw)
}
