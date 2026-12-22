package space.abhijithkm.shoppinglist.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import space.abhijithkm.shoppinglist.data.Category
import space.abhijithkm.shoppinglist.data.Item

class GroupingTest {

    private val dairy = Category(id = 1, name = "Dairy", sortOrder = 0)
    private val bakery = Category(id = 2, name = "Bakery", sortOrder = 1)
    private val other = Category(id = 3, name = "Other", sortOrder = 1_000_000, isFallback = true)
    private val categories = listOf(dairy, bakery, other)

    private fun item(id: Long, category: Category, checked: Boolean = false, createdAt: Long = id) = Item(
        id = id,
        listId = 1,
        categoryId = category.id,
        name = "item $id",
        checked = checked,
        createdAt = createdAt,
    )

    @Test
    fun `sections follow the category order, not the item order`() {
        val sections = groupByCategory(listOf(item(1, other), item(2, bakery), item(3, dairy)), categories)
        assertEquals(listOf(dairy, bakery, other), sections.map { it.category })
    }

    @Test
    fun `categories without items are left out`() {
        val sections = groupByCategory(listOf(item(1, bakery)), categories)
        assertEquals(listOf(bakery), sections.map { it.category })
    }

    @Test
    fun `no items gives no sections`() {
        assertTrue(groupByCategory(emptyList(), categories).isEmpty())
    }

    @Test
    fun `open items come before checked ones inside a category`() {
        val items = listOf(
            item(1, dairy, checked = true),
            item(2, dairy),
            item(3, dairy, checked = true),
            item(4, dairy),
        )
        val ids = groupByCategory(items, categories).single().items.map { it.id }
        assertEquals(listOf(2L, 4L, 1L, 3L), ids)
    }

    @Test
    fun `older items come first within the same state`() {
        val items = listOf(
            item(1, dairy, createdAt = 30),
            item(2, dairy, createdAt = 10),
            item(3, dairy, createdAt = 20),
        )
        val ids = groupByCategory(items, categories).single().items.map { it.id }
        assertEquals(listOf(2L, 3L, 1L), ids)
    }

    @Test
    fun `items created at the same moment keep a stable order by id`() {
        val items = listOf(item(5, dairy, createdAt = 7), item(4, dairy, createdAt = 7))
        val ids = groupByCategory(items, categories).single().items.map { it.id }
        assertEquals(listOf(4L, 5L), ids)
    }
}
