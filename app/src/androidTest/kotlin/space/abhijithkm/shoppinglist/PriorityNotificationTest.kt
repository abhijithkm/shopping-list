package space.abhijithkm.shoppinglist

import android.Manifest
import android.app.NotificationManager
import android.os.Build
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import space.abhijithkm.shoppinglist.notify.TAG_PRIORITY

/** The real app on a device: the notification follows the list and survives a dismissal. */
class PriorityNotificationTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val app = context.applicationContext as ShoppingListApp
    private val manager = context.getSystemService(NotificationManager::class.java)
    private var listId = 0L
    private var milk = 0L

    @Before
    fun setUp() = runBlocking {
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        listId = app.repository.createList("Pinned test ${System.currentTimeMillis()}")
        val other = app.repository.observeCategories().first().single { it.isFallback }.id
        milk = app.repository.addItem(listId, "Milk", "", other)
    }

    @After
    fun cleanUp() = runBlocking<Unit> {
        app.repository.deleteList(listId)
    }

    private fun pinned() =
        manager.activeNotifications.firstOrNull { it.tag == TAG_PRIORITY && it.id == listId.toInt() }

    private fun waitUntil(what: String, condition: () -> Boolean) {
        val end = SystemClock.elapsedRealtime() + 5_000
        while (!condition()) {
            assertTrue("Timed out waiting for $what", SystemClock.elapsedRealtime() < end)
            SystemClock.sleep(100)
        }
    }

    @Test
    fun theNotificationFollowsTheList() = runBlocking {
        app.repository.setPriority(listId, true)
        waitUntil("the notification") { pinned() != null }
        assertTrue(pinned()!!.isOngoing)

        app.repository.setChecked(milk, true)
        waitUntil("it to go when all is ticked") { pinned() == null }

        app.repository.setChecked(milk, false)
        waitUntil("it to return after unticking") { pinned() != null }

        app.repository.setPriority(listId, false)
        waitUntil("it to go without priority") { pinned() == null }
    }

    @Test
    fun aDismissedNotificationComesBack() = runBlocking {
        app.repository.setPriority(listId, true)
        waitUntil("the notification") { pinned() != null }
        val dismissed = pinned()!!.notification.deleteIntent

        manager.cancel(TAG_PRIORITY, listId.toInt())
        waitUntil("it to be gone") { pinned() == null }
        dismissed.send()

        waitUntil("it to come back") { pinned() != null }
    }
}
