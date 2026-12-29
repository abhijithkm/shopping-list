package space.abhijithkm.shoppinglist.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

/** What was removed with a list, kept so the delete can be undone. */
data class DeletedList(val list: ShoppingList, val items: List<Item>)

/**
 * Everything the screens need, in one place. Callers pass names that are already trimmed and
 * length-checked (see domain/Validation.kt); the repository only enforces what needs the database.
 */
interface ShoppingRepository {
    fun observeListSummaries(): Flow<List<ListSummary>>
    fun observeList(id: Long): Flow<ShoppingList?>
    fun observeItems(listId: Long): Flow<List<Item>>
    fun observeCategories(): Flow<List<Category>>
    fun observePinnedRows(): Flow<List<PinnedRow>>

    suspend fun createList(name: String): Long
    suspend fun renameList(id: Long, name: String)
    suspend fun setPriority(id: Long, priority: Boolean)

    /** Deletes the list and its items; null when it does not exist. */
    suspend fun deleteList(id: Long): DeletedList?
    suspend fun restoreList(deleted: DeletedList)

    suspend fun addItem(listId: Long, name: String, quantity: String, categoryId: Long): Long
    suspend fun updateItem(id: Long, name: String, quantity: String, categoryId: Long)
    suspend fun setChecked(id: Long, checked: Boolean)
    suspend fun deleteItem(id: Long)

    /** Puts deleted items back with their old ids; an item whose category is gone lands in the fallback one. */
    suspend fun restoreItems(items: List<Item>)
    suspend fun uncheckAll(listId: Long)

    /** Deletes the checked items of a list and returns them so the delete can be undone. */
    suspend fun removeChecked(listId: Long): List<Item>

    /** False when another category already has this name (ignoring case). */
    suspend fun addCategory(name: String): Boolean

    /** False when another category already has this name (ignoring case). */
    suspend fun renameCategory(id: Long, name: String): Boolean

    /** Moves the category's items to the fallback category, then deletes it. False for the fallback itself. */
    suspend fun deleteCategory(id: Long): Boolean
}

class RoomShoppingRepository(
    private val db: AppDatabase,
    private val clock: () -> Long = System::currentTimeMillis,
) : ShoppingRepository {

    private val dao = db.dao()

    override fun observeListSummaries() = dao.observeListSummaries()
    override fun observeList(id: Long) = dao.observeList(id)
    override fun observeItems(listId: Long) = dao.observeItems(listId)
    override fun observeCategories() = dao.observeCategories()
    override fun observePinnedRows() = dao.observePinnedRows()

    override suspend fun setPriority(id: Long, priority: Boolean) = dao.setPriority(id, priority)

    override suspend fun createList(name: String): Long =
        dao.upsertList(ShoppingList(name = name, createdAt = clock()))

    override suspend fun renameList(id: Long, name: String) = dao.renameList(id, name)

    override suspend fun deleteList(id: Long): DeletedList? = db.withTransaction {
        val list = dao.getList(id) ?: return@withTransaction null
        val items = dao.getItems(id)
        dao.deleteList(id)
        DeletedList(list, items)
    }

    override suspend fun restoreList(deleted: DeletedList) = db.withTransaction {
        dao.upsertList(deleted.list)
        dao.upsertItems(withExistingCategories(deleted.items))
    }

    override suspend fun addItem(listId: Long, name: String, quantity: String, categoryId: Long): Long =
        dao.upsertItem(
            Item(listId = listId, categoryId = categoryId, name = name, quantity = quantity, createdAt = clock()),
        )

    override suspend fun updateItem(id: Long, name: String, quantity: String, categoryId: Long) =
        dao.updateItem(id, name, quantity, categoryId)

    override suspend fun setChecked(id: Long, checked: Boolean) = dao.setChecked(id, checked)

    override suspend fun deleteItem(id: Long) = dao.deleteItem(id)

    override suspend fun restoreItems(items: List<Item>) = db.withTransaction {
        val withList = items.filter { dao.getList(it.listId) != null }
        dao.upsertItems(withExistingCategories(withList))
    }

    override suspend fun uncheckAll(listId: Long) = dao.uncheckAll(listId)

    override suspend fun removeChecked(listId: Long): List<Item> = db.withTransaction {
        val checked = dao.getCheckedItems(listId)
        dao.deleteCheckedItems(listId)
        checked
    }

    override suspend fun addCategory(name: String): Boolean = db.withTransaction {
        if (dao.findCategoryByName(name) != null) return@withTransaction false
        dao.insertCategory(Category(name = name, sortOrder = dao.maxSortOrder() + 1))
        true
    }

    override suspend fun renameCategory(id: Long, name: String): Boolean = db.withTransaction {
        val existing = dao.findCategoryByName(name)
        if (existing != null && existing.id != id) return@withTransaction false
        dao.renameCategory(id, name)
        true
    }

    override suspend fun deleteCategory(id: Long): Boolean = db.withTransaction {
        val category = dao.getCategory(id) ?: return@withTransaction false
        if (category.isFallback) return@withTransaction false
        val fallback = dao.getFallback() ?: return@withTransaction false
        dao.moveItems(fromId = id, toId = fallback.id)
        dao.deleteCategory(id)
        true
    }

    /** A restored item may point at a category deleted in the meantime; move such items to the fallback. */
    private suspend fun withExistingCategories(items: List<Item>): List<Item> {
        if (items.isEmpty()) return items
        val existing = dao.getCategoryIds().toSet()
        val fallbackId = dao.getFallback()?.id
        return items.mapNotNull { item ->
            when {
                item.categoryId in existing -> item
                fallbackId != null -> item.copy(categoryId = fallbackId)
                else -> null
            }
        }
    }
}
