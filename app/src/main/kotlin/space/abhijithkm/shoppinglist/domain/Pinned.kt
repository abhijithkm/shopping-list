package space.abhijithkm.shoppinglist.domain

import space.abhijithkm.shoppinglist.data.PinnedRow

/** How many open items a pinned notification names. */
private const val PINNED_LINES = 5

/** What one pinned notification shows. */
data class PinnedList(
    val listId: Long,
    val name: String,
    val openCount: Int,
    val totalCount: Int,
    /** The first few open items, in shopping order. */
    val lines: List<String>,
) {
    /** Open items that did not fit in [lines]. */
    val hiddenCount: Int get() = openCount - lines.size
}

/** [rows] are the open items of the priority lists, already in display order. */
fun pinnedLists(rows: List<PinnedRow>): List<PinnedList> =
    rows.groupBy { it.listId }.map { (listId, open) ->
        PinnedList(
            listId = listId,
            name = open.first().listName,
            openCount = open.size,
            totalCount = open.first().totalCount,
            lines = open.take(PINNED_LINES).map {
                if (it.quantity.isBlank()) it.itemName else "${it.itemName} (${it.quantity})"
            },
        )
    }
