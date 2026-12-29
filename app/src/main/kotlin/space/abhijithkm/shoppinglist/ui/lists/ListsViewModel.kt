package space.abhijithkm.shoppinglist.ui.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import space.abhijithkm.shoppinglist.data.DeletedList
import space.abhijithkm.shoppinglist.data.ListSummary
import space.abhijithkm.shoppinglist.data.ShoppingRepository
import space.abhijithkm.shoppinglist.domain.Limits
import space.abhijithkm.shoppinglist.domain.NameCheck
import space.abhijithkm.shoppinglist.domain.NameError
import space.abhijithkm.shoppinglist.domain.checkName

class ListsViewModel(private val repository: ShoppingRepository) : ViewModel() {

    /** Null until the first read finishes, so the screen does not flash its empty state. */
    val lists: StateFlow<List<ListSummary>?> = repository.observeListSummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Returns what is wrong with the name, or null when the list was created. */
    suspend fun createList(rawName: String): NameError? =
        when (val check = checkName(rawName, Limits.LIST_NAME)) {
            is NameCheck.Invalid -> check.error
            is NameCheck.Valid -> {
                repository.createList(check.name)
                null
            }
        }

    suspend fun renameList(id: Long, rawName: String): NameError? =
        when (val check = checkName(rawName, Limits.LIST_NAME)) {
            is NameCheck.Invalid -> check.error
            is NameCheck.Valid -> {
                repository.renameList(id, check.name)
                null
            }
        }

    suspend fun setPriority(id: Long, priority: Boolean) = repository.setPriority(id, priority)

    suspend fun deleteList(id: Long): DeletedList? = repository.deleteList(id)

    suspend fun restoreList(deleted: DeletedList) = repository.restoreList(deleted)
}
