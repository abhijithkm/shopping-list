package space.abhijithkm.shoppinglist.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {

    // ---- lists ----

    @Query(
        """
        SELECT l.id AS id, l.name AS name,
               (SELECT COUNT(*) FROM items i WHERE i.listId = l.id) AS totalCount,
               (SELECT COUNT(*) FROM items i WHERE i.listId = l.id AND i.checked = 0) AS openCount
        FROM shopping_lists l
        ORDER BY l.createdAt DESC, l.id DESC
        """,
    )
    fun observeListSummaries(): Flow<List<ListSummary>>

    @Query("SELECT * FROM shopping_lists WHERE id = :id")
    fun observeList(id: Long): Flow<ShoppingList?>

    @Query("SELECT * FROM shopping_lists WHERE id = :id")
    suspend fun getList(id: Long): ShoppingList?

    /** Inserts, or updates when the id exists; a restored list keeps its old id. */
    @Upsert
    suspend fun upsertList(list: ShoppingList): Long

    @Query("UPDATE shopping_lists SET name = :name WHERE id = :id")
    suspend fun renameList(id: Long, name: String)

    @Query("DELETE FROM shopping_lists WHERE id = :id")
    suspend fun deleteList(id: Long)

    // ---- items ----

    @Query("SELECT * FROM items WHERE listId = :listId")
    fun observeItems(listId: Long): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE listId = :listId")
    suspend fun getItems(listId: Long): List<Item>

    @Query("SELECT * FROM items WHERE listId = :listId AND checked = 1")
    suspend fun getCheckedItems(listId: Long): List<Item>

    @Upsert
    suspend fun upsertItem(item: Item): Long

    @Upsert
    suspend fun upsertItems(items: List<Item>)

    @Query("UPDATE items SET name = :name, quantity = :quantity, categoryId = :categoryId WHERE id = :id")
    suspend fun updateItem(id: Long, name: String, quantity: String, categoryId: Long)

    @Query("UPDATE items SET checked = :checked WHERE id = :id")
    suspend fun setChecked(id: Long, checked: Boolean)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteItem(id: Long)

    @Query("DELETE FROM items WHERE listId = :listId AND checked = 1")
    suspend fun deleteCheckedItems(listId: Long)

    @Query("UPDATE items SET checked = 0 WHERE listId = :listId")
    suspend fun uncheckAll(listId: Long)

    // ---- categories ----

    @Query("SELECT * FROM categories ORDER BY sortOrder, name")
    fun observeCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategory(id: Long): Category?

    @Query("SELECT id FROM categories")
    suspend fun getCategoryIds(): List<Long>

    @Query("SELECT * FROM categories WHERE isFallback = 1 LIMIT 1")
    suspend fun getFallback(): Category?

    @Query("SELECT * FROM categories WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findCategoryByName(name: String): Category?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM categories WHERE isFallback = 0")
    suspend fun maxSortOrder(): Int

    @Insert
    suspend fun insertCategory(category: Category): Long

    @Query("UPDATE categories SET name = :name WHERE id = :id")
    suspend fun renameCategory(id: Long, name: String)

    @Query("UPDATE items SET categoryId = :toId WHERE categoryId = :fromId")
    suspend fun moveItems(fromId: Long, toId: Long)

    /** Never deletes the fallback category. */
    @Query("DELETE FROM categories WHERE id = :id AND isFallback = 0")
    suspend fun deleteCategory(id: Long)
}
