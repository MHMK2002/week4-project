package com.mse.expensesplit.data

data class ExpenseErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
)

object ExpenseValidator {
    fun validate(
        title: String,
        amountText: String,
        payerId: String?,
        participantIds: List<String>,
        members: List<Member>
    ): ExpenseErrors {
        val memberIds = members.map { it.id }.toSet()
        val amount = amountText.toLongOrNull()
        return ExpenseErrors(
            title = if (title.isBlank()) "Enter a title." else null,
            amount = if (amount != null && amount > 0) null else "Amount must be a positive whole number",
            payer = if (payerId == null || payerId !in memberIds) "Choose who paid." else null,
            participants = if (participantIds.none { it in memberIds }) "Choose at least one participant." else null
        )
    }
}
