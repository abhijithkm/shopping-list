package space.abhijithkm.shoppinglist

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import space.abhijithkm.shoppinglist.ui.AppNavHost
import space.abhijithkm.shoppinglist.ui.theme.ShoppingListTheme

class MainActivity : ComponentActivity() {

    /** The list a pinned notification asked for; cleared once the screen has gone there. */
    private var listToOpen by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // A recreated activity, or one reopened from Recents, still carries the old intent.
        val fromRecents = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (savedInstanceState == null && !fromRecents) readIntent(intent)
        setContent {
            ShoppingListTheme {
                AppNavHost(listToOpen = listToOpen, onListOpened = { listToOpen = null })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readIntent(intent)
    }

    /** Also runs after the permission dialog and after a trip to system settings, so both take effect. */
    override fun onResume() {
        super.onResume()
        val app = application as ShoppingListApp
        app.scope.launch { app.syncNotifications() }
    }

    private fun readIntent(intent: Intent) {
        intent.getLongExtra(EXTRA_OPEN_LIST, 0).takeIf { it > 0 }?.let { listToOpen = it }
    }

    companion object {
        const val EXTRA_OPEN_LIST = "open_list"
    }
}
