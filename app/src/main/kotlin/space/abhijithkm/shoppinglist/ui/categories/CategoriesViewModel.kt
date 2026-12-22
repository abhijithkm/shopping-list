package space.abhijithkm.shoppinglist.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import space.abhijithkm.shoppinglist.data.Category
import space.abhijithkm.shoppinglist.data.ShoppingRepository
import space.abhijithkm.shoppinglist.domain.Limits
import space.abhijithkm.shoppinglist.domain.NameCheck
import space.abhijithkm.shoppinglist.domain.NameError
import space.abhijithkm.shoppinglist.domain.checkName

class CategoriesViewModel(private val repository: ShoppingRepository) : ViewModel() {

    val categories: StateFlow<List<Category>> = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Returns what is wrong with the name, or null when the category was added. */
    suspend fun addCategory(rawName: String): NameError? =
        when (val check = checkName(rawName, Limits.CATEGORY_NAME)) {
            is NameCheck.Invalid -> check.error
            is NameCheck.Valid -> if (repository.addCategory(check.name)) null else NameError.TAKEN
        }

    suspend fun renameCategory(id: Long, rawName: String): NameError? =
        when (val check = checkName(rawName, Limits.CATEGORY_NAME)) {
            is NameCheck.Invalid -> check.error
            is NameCheck.Valid -> if (repository.renameCategory(id, check.name)) null else NameError.TAKEN
        }

    suspend fun deleteCategory(id: Long) {
        repository.deleteCategory(id)
    }
}
