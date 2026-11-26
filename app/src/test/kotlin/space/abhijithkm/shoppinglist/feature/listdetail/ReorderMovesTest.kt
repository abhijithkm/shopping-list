package space.abhijithkm.shoppinglist.feature.listdetail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReorderMovesTest {
    private val order = listOf("a", "b", "c", "d")

    @Test
    fun movingDownSwapsWithTheNextItem() {
        // a b c d: moving b down puts it between c and d.
        assertEquals(ReorderTarget(aboveId = "c", belowId = "d"), moveTarget(order, "b", +1))
    }

    @Test
    fun movingUpSwapsWithThePreviousItem() {
        // moving c up puts it between a and b.
        assertEquals(ReorderTarget(aboveId = "a", belowId = "b"), moveTarget(order, "c", -1))
    }

    @Test
    fun movingTheFirstItemDownPutsItBetweenTheSecondAndThird() {
        assertEquals(ReorderTarget(aboveId = "b", belowId = "c"), moveTarget(order, "a", +1))
    }

    @Test
    fun movingTheLastItemUpPutsItBetweenTheSecondAndThird() {
        assertEquals(ReorderTarget(aboveId = "b", belowId = "c"), moveTarget(order, "d", -1))
    }

    @Test
    fun movingToTheTopHasNoItemAbove() {
        assertEquals(ReorderTarget(aboveId = null, belowId = "a"), moveTarget(order, "b", -1))
    }

    @Test
    fun movingToTheBottomHasNoItemBelow() {
        assertEquals(ReorderTarget(aboveId = "d", belowId = null), moveTarget(order, "c", +1))
    }

    @Test
    fun theFirstItemCannotMoveUpAndTheLastCannotMoveDown() {
        assertNull(moveTarget(order, "a", -1))
        assertNull(moveTarget(order, "d", +1))
    }

    @Test
    fun anUnknownItemOrAnEmptyListMovesNothing() {
        assertNull(moveTarget(order, "zzz", +1))
        assertNull(moveTarget(emptyList(), "a", +1))
    }
}
