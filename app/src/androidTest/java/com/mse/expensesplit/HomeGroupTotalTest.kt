package com.mse.expensesplit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.HomeScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Feature 3: Home shows how much each group has spent. */
@RunWith(AndroidJUnit4::class)
class HomeGroupTotalTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun emptyStore() {
        GroupStore.clear()
    }

    @Test
    fun groupWithExpenses_showsTheirTotal() {
        val group = GroupStore.createGroup("Trip")
        val sara = GroupStore.addMember(group.id, "Sara")
        listOf("Taxi" to 90_000L, "Lunch" to 30_000L).forEach { (title, amount) ->
            GroupStore.addExpense(
                group.id,
                Expense(title = title, amount = amount, paidById = sara.id, participantIds = listOf(sara.id))
            )
        }
        openHome()

        rule.onNodeWithText("1 members · 2 expenses · 120,000 tomans").assertIsDisplayed()
    }

    @Test
    fun groupWithoutExpenses_showsNoTotal() {
        GroupStore.createGroup("Trip")
        openHome()

        rule.onNodeWithText("0 members · 0 expenses").assertIsDisplayed()
    }

    private fun openHome() {
        rule.setContent { ExpenseSplitTheme { HomeScreen(onGroupClick = {}) } }
    }
}
