package space.abhijithkm.shoppinglist.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import space.abhijithkm.shoppinglist.data.Category
import space.abhijithkm.shoppinglist.data.Item
import space.abhijithkm.shoppinglist.data.ShoppingList
import space.abhijithkm.shoppinglist.data.ShoppingRepository
import space.abhijithkm.shoppinglist.domain.CategorySection
import space.abhijithkm.shoppinglist.domain.Limits
import space.abhijithkm.shoppinglist.domain.NameCheck
import space.abhijithkm.shoppinglist.domain.NameError
import space.abhijithkm.shoppinglist.domain.checkName
import space.abhijithkm.shoppinglist.domain.cleanQuantity
import space.abhijithkm.shoppinglist.domain.groupByCategory
import space.abhijithkm.shoppinglist.ui.LIST_ID_ARG

sealed interface DetailUiState {
    data object Loading : DetailUiState

    /** The list no longer exists (deleted elsewhere); the screen leaves. */
    data object Missing : DetailUiState

    data class Ready(
        val listName: String,
        val sections: List<CategorySection>,
        val categories: List<Category>,
        val openCount: Int,
        val checkedCount: Int,
    ) : DetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ShoppingRepository,
) : ViewModel() {

    private val listId: Long = checkNotNull(savedStateHandle.get<Long>(LIST_ID_ARG))

    val state: StateFlow<DetailUiState> = combine(
        repository.observeList(listId),
        repository.observeItems(listId),
        repository.observeCategories(),
    ) { list, items, categories -> buildState(list, items, categories) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    /** Returns what is wrong with the name, or null when the item was added. */
    suspend fun addItem(rawName: String, rawQuantity: String, categoryId: Long): NameError? =
        when (val check = checkName(rawName, Limits.ITEM_NAME)) {
            is NameCheck.Invalid -> check.error
            is NameCheck.Valid -> {
                repository.addItem(listId, check.name, cleanQuantity(rawQuantity), categoryId)
                null
            }
        }

    suspend fun updateItem(id: Long, rawName: String, rawQuantity: String, categoryId: Long): NameError? =
        when (val check = checkName(rawName, Limits.ITEM_NAME)) {
            is NameCheck.Invalid -> check.error
            is NameCheck.Valid -> {
                repository.updateItem(id, check.name, cleanQuantity(rawQuantity), categoryId)
                null
            }
        }

    fun setChecked(id: Long, checked: Boolean) {
        viewModelScope.launch { repository.setChecked(id, checked) }
    }

    fun uncheckAll() {
        viewModelScope.launch { repository.uncheckAll(listId) }
    }

    suspend fun deleteItem(item: Item) = repository.deleteItem(item.id)

    suspend fun restoreItems(items: List<Item>) = repository.restoreItems(items)

    suspend fun removeChecked(): List<Item> = repository.removeChecked(listId)

    suspend fun renameList(rawName: String): NameError? =
        when (val check = checkName(rawName, Limits.LIST_NAME)) {
            is NameCheck.Invalid -> check.error
            is NameCheck.Valid -> {
                repository.renameList(listId, check.name)
                null
            }
        }
}

private fun buildState(list: ShoppingList?, items: List<Item>, categories: List<Category>): DetailUiState =
    if (list == null) {
        DetailUiState.Missing
    } else {
        DetailUiState.Ready(
            listName = list.name,
            sections = groupByCategory(items, categories),
            categories = categories,
            openCount = items.count { !it.checked },
            checkedCount = items.count { it.checked },
        )
    }
