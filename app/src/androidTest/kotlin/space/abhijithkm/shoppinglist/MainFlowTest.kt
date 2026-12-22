package space.abhijithkm.shoppinglist

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test

/**
 * Drives the real app on a device: make a list, add and tick an item, add a category.
 * It uses names with a time stamp and removes what it made, so it can run on a phone with real data.
 */
class MainFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val stamp = System.currentTimeMillis()
    private val listName = "UI test list $stamp"
    private val categoryName = "UI test category $stamp"

    @After
    fun cleanUp() = runBlocking {
        val repository = (context.applicationContext as ShoppingListApp).repository
        repository.observeListSummaries().first()
            .filter { it.name == listName }
            .forEach { repository.deleteList(it.id) }
        repository.observeCategories().first()
            .filter { it.name == categoryName }
            .forEach { repository.deleteCategory(it.id) }
    }

    private fun text(res: Int) = context.getString(res)

    private fun waitForText(text: String) {
        rule.waitUntil(timeoutMillis = 5_000) {
            rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun makeAListAddAnItemAndTickIt() {
        rule.onNodeWithContentDescription(text(R.string.new_list)).performClick()
        rule.onNodeWithText(text(R.string.list_name_label)).performTextInput(listName)
        rule.onNodeWithText(text(R.string.create)).performClick()

        waitForText(listName)
        rule.onNodeWithText(listName).performClick()
        waitForText(text(R.string.add_item_label)) // the detail screen is still sliding in on a slow device

        rule.onNodeWithText(text(R.string.add_item_label)).performTextInput("Milk")
        rule.onNodeWithContentDescription(text(R.string.add_item_button)).performClick()

        waitForText("Milk")
        rule.onNode(hasText("Milk") and isToggleable()).performClick()
        rule.waitUntil(timeoutMillis = 5_000) {
            rule.onAllNodesWithText(text(R.string.detail_all_done)).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNode(hasText("Milk") and isToggleable()).assertIsOn()
    }

    @Test
    fun anItemDeletedBySwipingComesBackWhole_whenUndoIsTapped() {
        rule.onNodeWithContentDescription(text(R.string.new_list)).performClick()
        rule.onNodeWithText(text(R.string.list_name_label)).performTextInput(listName)
        rule.onNodeWithText(text(R.string.create)).performClick()
        waitForText(listName)
        rule.onNodeWithText(listName).performClick()
        waitForText(text(R.string.add_item_label))
        rule.onNodeWithText(text(R.string.add_item_label)).performTextInput("Bread")
        rule.onNodeWithContentDescription(text(R.string.add_item_button)).performClick()
        waitForText("Bread")
        // A second item keeps the list on screen after the first is deleted. With an empty list the
        // whole list view leaves the screen and the bug below cannot happen.
        rule.onNodeWithText(text(R.string.add_item_label)).performTextInput("Soap")
        rule.onNodeWithContentDescription(text(R.string.add_item_button)).performClick()
        waitForText("Soap")

        rule.onNode(hasText("Bread") and isToggleable()).performTouchInput { swipeLeft() }
        waitForText(text(R.string.item_deleted))
        rule.onNodeWithText(text(R.string.undo)).performClick()

        // Before the fix the item returned still swiped away: present in the tree but off screen.
        waitForText("Bread")
        rule.onNode(hasText("Bread") and isToggleable())
            .assertIsDisplayed()
            .assertLeftPositionInRootIsEqualTo(0.dp)
    }

    @Test
    fun addACategory() {
        rule.onNodeWithContentDescription(text(R.string.categories)).performClick()
        rule.onNodeWithContentDescription(text(R.string.new_category)).performClick()
        rule.onNodeWithText(text(R.string.category_name_label)).performTextInput(categoryName)
        rule.onNodeWithText(text(R.string.create)).performClick()

        waitForText(categoryName)
        rule.onNodeWithText(categoryName).assertIsDisplayed()
    }
}
