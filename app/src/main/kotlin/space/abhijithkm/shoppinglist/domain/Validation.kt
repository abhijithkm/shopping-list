package space.abhijithkm.shoppinglist.domain

/** Longest text each field accepts. */
object Limits {
    const val LIST_NAME = 60
    const val CATEGORY_NAME = 40
    const val ITEM_NAME = 100
    const val QUANTITY = 20
}

enum class NameError { EMPTY, TOO_LONG, TAKEN }

sealed interface NameCheck {
    data class Valid(val name: String) : NameCheck
    data class Invalid(val error: NameError) : NameCheck
}

private val WHITESPACE = Regex("\\s+")

/** Trims the text and squeezes runs of spaces to one; rejects an empty or too long result. */
fun checkName(raw: String, maxLength: Int): NameCheck {
    val name = raw.trim().replace(WHITESPACE, " ")
    return when {
        name.isEmpty() -> NameCheck.Invalid(NameError.EMPTY)
        name.length > maxLength -> NameCheck.Invalid(NameError.TOO_LONG)
        else -> NameCheck.Valid(name)
    }
}

/** A quantity is optional free text; it is cleaned like a name and cut at the limit instead of rejected. */
fun cleanQuantity(raw: String): String = raw.trim().replace(WHITESPACE, " ").take(Limits.QUANTITY)
