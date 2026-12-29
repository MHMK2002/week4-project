package com.mse.expensesplit

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.GroupStore
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The end-to-end check from AGENTS.md: create a group with three members,
 * reject an incomplete expense, then save one and read the receipt.
 */
@RunWith(AndroidJUnit4::class)
class ExpenseFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Before
    fun openNewGroup() {
        GroupStore.clear()
        rule.onNodeWithTag("newGroup").performClick()
        rule.onNodeWithTag("groupName").performTextInput("Northern trip")
        rule.onNodeWithTag("createGroup").performClick()
        rule.onNodeWithText("Northern trip").performClick()
        listOf("Sara", "Ali", "Nima").forEach(::addMember)
    }

    @Test
    fun incompleteExpense_showsFieldErrorsAndSavesNothing() {
        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()

        listOf("titleError", "amountError", "payerError", "participantsError").forEach { tag ->
            rule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        }
        rule.onNodeWithTag("receiptEmpty").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun sharedExpense_showsTotalAndTransfers() {
        rule.onNodeWithTag("expenseTitle").performScrollTo().performTextInput("Taxi")
        rule.onNodeWithTag("expenseAmount").performScrollTo().performTextInput("90000")
        rule.onNodeWithTag("payer").performScrollTo().performClick()
        // "Sara" is also a participant row, so pick the one in the dropdown.
        rule.onNode(hasText("Sara") and hasAnyAncestor(isPopup())).performClick()
        listOf("Sara", "Ali", "Nima").forEach { name ->
            rule.onNodeWithTag("participant_$name").performScrollTo().performClick()
        }
        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()

        rule.onNodeWithText("Taxi: 90,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("receiptTotal").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Total: 90,000 tomans").assertIsDisplayed()
        rule.onAllNodesWithTag("transferRow").assertCountEquals(2)
        rule.onNodeWithText("Ali pays Sara 30,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Nima pays Sara 30,000 tomans").performScrollTo().assertIsDisplayed()
    }

    private fun addMember(name: String) {
        rule.onNodeWithTag("memberName").performScrollTo().performTextInput(name)
        rule.onNodeWithTag("addMember").performScrollTo().performClick()
    }
}
