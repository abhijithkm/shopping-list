package space.abhijithkm.shoppinglist.domain

import space.abhijithkm.shoppinglist.data.Category
import space.abhijithkm.shoppinglist.data.Item

data class CategorySection(val category: Category, val items: List<Item>)

private val itemOrder = compareBy<Item>({ it.checked }, { it.createdAt }, { it.id })

/**
 * Groups items under their category, in the order of [categories]. Categories without items are
 * left out. Inside a category the open items come first, then the checked ones, each oldest first.
 */
fun groupByCategory(items: List<Item>, categories: List<Category>): List<CategorySection> {
    val byCategory = items.groupBy { it.categoryId }
    return categories.mapNotNull { category ->
        val inCategory = byCategory[category.id] ?: return@mapNotNull null
        CategorySection(category, inCategory.sortedWith(itemOrder))
    }
}
