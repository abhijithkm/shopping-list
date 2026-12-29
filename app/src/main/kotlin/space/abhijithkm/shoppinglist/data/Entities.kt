package space.abhijithkm.shoppinglist.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Sort position of the fallback category, so it always comes last. */
const val FALLBACK_SORT_ORDER = 1_000_000

@Entity(tableName = "shopping_lists")
data class ShoppingList(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Creation time, epoch milliseconds. */
    val createdAt: Long,
    /** Sorts first, and is pinned as a notification while it has open items. */
    @ColumnInfo(defaultValue = "0") val priority: Boolean = false,
)

@Entity(tableName = "categories", indices = [Index(value = ["name"], unique = true)])
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Compared without regard to case, so "Dairy" and "dairy" cannot both exist. */
    @ColumnInfo(collate = ColumnInfo.NOCASE) val name: String,
    val sortOrder: Int,
    /** The one category ("Other") that cannot be deleted; it receives items of deleted categories. */
    val isFallback: Boolean = false,
)

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingList::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("listId"), Index("categoryId")],
)
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val categoryId: Long,
    val name: String,
    /** Free text such as "2 kg"; empty when not set. */
    val quantity: String = "",
    val checked: Boolean = false,
    /** Creation time, epoch milliseconds. */
    val createdAt: Long,
)

/** One row of the lists screen: a list with how many items it holds and how many are still open. */
data class ListSummary(
    val id: Long,
    val name: String,
    val totalCount: Int,
    val openCount: Int,
    val priority: Boolean = false,
)

/** One open item of a priority list, as the pinned notification needs it. */
data class PinnedRow(
    val listId: Long,
    val listName: String,
    /** All items of the list, ticked or not. */
    val totalCount: Int,
    val itemName: String,
    val quantity: String,
)
