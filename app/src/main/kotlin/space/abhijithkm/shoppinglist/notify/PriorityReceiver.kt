package space.abhijithkm.shoppinglist.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.launch
import space.abhijithkm.shoppinglist.ShoppingListApp

/**
 * Puts the pinned notifications back: after one is swiped away (Android 14+ allows that),
 * after a reboot and after an app update.
 */
class PriorityReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED) return
        val app = context.applicationContext as ShoppingListApp
        val pending = goAsync()
        app.scope.launch {
            try {
                app.syncNotifications()
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_DISMISSED = "space.abhijithkm.shoppinglist.PINNED_DISMISSED"
        private val HANDLED = setOf(ACTION_DISMISSED, Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED)
    }
}
