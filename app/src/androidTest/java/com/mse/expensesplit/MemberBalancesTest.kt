package com.mse.expensesplit

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Feature 2: the receipt shows where each member stands. */
@RunWith(AndroidJUnit4::class)
class MemberBalancesTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun emptyStore() {
        GroupStore.clear()
    }

    @Test
    fun receipt_showsOneBalancePerMember() {
        val group = GroupStore.createGroup("Trip")
        val sara = GroupStore.addMember(group.id, "Sara")
        val ali = GroupStore.addMember(group.id, "Ali")
        GroupStore.addMember(group.id, "Nima")
        GroupStore.addExpense(
            group.id,
            Expense(title = "Taxi", amount = 90_000, paidById = sara.id, participantIds = listOf(sara.id, ali.id))
        )
        openGroup(group.id)

        rule.onAllNodesWithTag("balanceRow").assertCountEquals(3)
        rule.onNodeWithText("Sara gets back 45,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Ali owes 45,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Nima is settled").performScrollTo().assertIsDisplayed()
    }

    private fun openGroup(groupId: String) {
        rule.setContent { ExpenseSplitTheme { GroupScreen(groupId) } }
    }
}
