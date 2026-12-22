package space.abhijithkm.shoppinglist

import android.app.Application
import space.abhijithkm.shoppinglist.data.AppDatabase
import space.abhijithkm.shoppinglist.data.RoomShoppingRepository
import space.abhijithkm.shoppinglist.data.ShoppingRepository

class ShoppingListApp : Application() {
    /** The one repository of the process; the database opens on first use. */
    val repository: ShoppingRepository by lazy { RoomShoppingRepository(AppDatabase.create(this)) }
}
