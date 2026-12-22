package space.abhijithkm.shoppinglist.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ValidationTest {

    @Test
    fun `trims the name and squeezes inner spaces`() {
        assertEquals(NameCheck.Valid("Weekly shop"), checkName("  Weekly   shop \n", Limits.LIST_NAME))
    }

    @Test
    fun `rejects an empty name`() {
        assertEquals(NameCheck.Invalid(NameError.EMPTY), checkName("", Limits.LIST_NAME))
    }

    @Test
    fun `rejects a name that is only spaces`() {
        assertEquals(NameCheck.Invalid(NameError.EMPTY), checkName("  \t ", Limits.LIST_NAME))
    }

    @Test
    fun `accepts a name exactly at the limit`() {
        val name = "a".repeat(Limits.LIST_NAME)
        assertEquals(NameCheck.Valid(name), checkName(name, Limits.LIST_NAME))
    }

    @Test
    fun `rejects a name one over the limit`() {
        val name = "a".repeat(Limits.LIST_NAME + 1)
        assertEquals(NameCheck.Invalid(NameError.TOO_LONG), checkName(name, Limits.LIST_NAME))
    }

    @Test
    fun `counts the length after cleaning`() {
        // "a   b" is 5 characters typed but 3 once cleaned, so it fits a limit of 3.
        assertEquals(NameCheck.Valid("a b"), checkName("a   b", 3))
    }

    @Test
    fun `cleans a quantity`() {
        assertEquals("2 kg", cleanQuantity("  2   kg "))
    }

    @Test
    fun `a blank quantity becomes empty`() {
        assertEquals("", cleanQuantity("   "))
    }

    @Test
    fun `cuts a long quantity at the limit`() {
        assertEquals(Limits.QUANTITY, cleanQuantity("x".repeat(Limits.QUANTITY + 10)).length)
    }
}
