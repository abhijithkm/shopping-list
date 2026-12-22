package space.abhijithkm.shoppinglist.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import space.abhijithkm.shoppinglist.ShoppingListApp
import space.abhijithkm.shoppinglist.ui.categories.CategoriesViewModel
import space.abhijithkm.shoppinglist.ui.detail.DetailViewModel
import space.abhijithkm.shoppinglist.ui.lists.ListsViewModel

/** Builds the view models by hand: the app is small enough that no injection framework is needed. */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { ListsViewModel(shoppingApp().repository) }
        initializer { DetailViewModel(createSavedStateHandle(), shoppingApp().repository) }
        initializer { CategoriesViewModel(shoppingApp().repository) }
    }
}

private fun CreationExtras.shoppingApp(): ShoppingListApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ShoppingListApp
