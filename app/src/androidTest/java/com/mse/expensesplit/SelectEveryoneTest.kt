package com.mse.expensesplit

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Feature 1: one tap shares an expense with the whole group. */
@RunWith(AndroidJUnit4::class)
class SelectEveryoneTest {

    @get:Rule
    val rule = createComposeRule()

    private val names = listOf("Sara", "Ali", "Nima")

    @Before
    fun openGroupWithMembers() {
        GroupStore.clear()
        val group = GroupStore.createGroup("Trip")
        names.forEach { GroupStore.addMember(group.id, it) }
        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }
    }

    @Test
    fun selectEveryone_checksMembersThatWereNotChecked() {
        participant("Ali").performClick()

        toggleEveryone()

        names.forEach { participant(it).assertIsOn() }
    }

    @Test
    fun selectEveryone_whenAllAreChecked_clearsTheSelection() {
        toggleEveryone()
        toggleEveryone()

        names.forEach { participant(it).assertIsOff() }
    }

    private fun toggleEveryone() {
        rule.onNodeWithTag("selectEveryone").performScrollTo().performClick()
    }

    private fun participant(name: String) =
        rule.onNodeWithTag("participant_$name").performScrollTo()
}
