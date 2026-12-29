package space.abhijithkm.shoppinglist.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import space.abhijithkm.shoppinglist.data.PinnedRow

class PinnedTest {

    private fun row(listId: Long, item: String, quantity: String = "", total: Int = 10) =
        PinnedRow(listId, "List $listId", total, item, quantity)

    @Test
    fun oneEntryPerListKeepingRowOrder() {
        val result = pinnedLists(
            listOf(row(2, "Milk", "2 l", total = 3), row(2, "Bread", total = 3), row(1, "Soap", total = 1)),
        )

        assertEquals(listOf(2L, 1L), result.map { it.listId })
        assertEquals("List 2", result[0].name)
        assertEquals(listOf("Milk (2 l)", "Bread"), result[0].lines)
        assertEquals(2, result[0].openCount)
        assertEquals(3, result[0].totalCount)
        assertEquals(0, result[0].hiddenCount)
    }

    @Test
    fun onlyTheFirstFiveItemsAreListed() {
        val result = pinnedLists((1..8).map { row(1, "Item $it") }).single()

        assertEquals(5, result.lines.size)
        assertEquals("Item 5", result.lines.last())
        assertEquals(8, result.openCount)
        assertEquals(3, result.hiddenCount)
    }

    @Test
    fun noRowsMeansNothingPinned() {
        assertTrue(pinnedLists(emptyList()).isEmpty())
    }
}
