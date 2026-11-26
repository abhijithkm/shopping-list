package space.abhijithkm.shoppinglist.feature.listdetail

/** The items that would sit directly above and below a moved item (null at an edge), as `onMoveItem` expects them. */
data class ReorderTarget(val aboveId: String?, val belowId: String?)

/**
 * Where [itemId] lands when it moves [delta] places in [order] (-1 up, +1 down), for the "Move up" and "Move down"
 * accessibility actions that replace dragging. Null when the item is unknown or already at that end.
 */
fun moveTarget(order: List<String>, itemId: String, delta: Int): ReorderTarget? {
    val from = order.indexOf(itemId)
    val to = from + delta
    if (from < 0 || to !in order.indices) return null
    val moved = order.toMutableList().apply { add(to, removeAt(from)) }
    return ReorderTarget(aboveId = moved.getOrNull(to - 1), belowId = moved.getOrNull(to + 1))
}
