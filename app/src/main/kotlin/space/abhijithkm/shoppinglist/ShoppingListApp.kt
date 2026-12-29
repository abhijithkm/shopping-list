package space.abhijithkm.shoppinglist

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import space.abhijithkm.shoppinglist.data.AppDatabase
import space.abhijithkm.shoppinglist.data.RoomShoppingRepository
import space.abhijithkm.shoppinglist.data.ShoppingRepository
import space.abhijithkm.shoppinglist.domain.pinnedLists
import space.abhijithkm.shoppinglist.notify.PriorityNotifier

/** Android drops notification updates that come too fast, so wait for a run of changes to settle. */
private const val UPDATE_PAUSE_MS = 300L

class ShoppingListApp : Application() {
    /** The one repository of the process; the database opens on first use. */
    val repository: ShoppingRepository by lazy { RoomShoppingRepository(AppDatabase.create(this)) }

    /** Lives as long as the process. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val notifier by lazy { PriorityNotifier(this) }

    @OptIn(FlowPreview::class)
    override fun onCreate() {
        super.onCreate()
        // Every change to a list goes through the database, so watching it catches them all.
        repository.observePinnedRows()
            .distinctUntilChanged()
            .debounce(UPDATE_PAUSE_MS)
            .onEach { notifier.show(pinnedLists(it)) }
            .launchIn(scope)
    }

    /** Brings the notifications up to date now, for callers that cannot wait for a database change. */
    suspend fun syncNotifications() = notifier.show(pinnedLists(repository.observePinnedRows().first()))
}
