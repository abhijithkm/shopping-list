package space.abhijithkm.shoppinglist.notify

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import space.abhijithkm.shoppinglist.MainActivity
import space.abhijithkm.shoppinglist.R
import space.abhijithkm.shoppinglist.domain.PinnedList

private const val CHANNEL = "priority"
const val TAG_PRIORITY = "priority"

/** Keeps the notification shade in step with the priority lists: one ongoing, silent notification each. */
class PriorityNotifier(private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)

    /** Posts or updates a notification for each of [lists] and removes the ones no longer wanted. */
    fun show(lists: List<PinnedList>) {
        val wanted = lists.map { it.listId.toInt() }.toSet()
        context.getSystemService(NotificationManager::class.java).activeNotifications
            .filter { it.tag == TAG_PRIORITY && it.id !in wanted }
            .forEach { manager.cancel(TAG_PRIORITY, it.id) }
        if (lists.isEmpty() || !manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName(context.getString(R.string.channel_priority))
                .setShowBadge(false)
                .build(),
        )
        lists.forEach(::post)
    }

    @SuppressLint("MissingPermission") // show() returns early when notifications are not allowed
    private fun post(list: PinnedList) {
        val id = list.listId.toInt()
        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val open = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_OPEN_LIST, list.listId)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP,
                ),
            flags,
        )
        val dismissed = PendingIntent.getBroadcast(
            context,
            id,
            Intent(context, PriorityReceiver::class.java).setAction(PriorityReceiver.ACTION_DISMISSED),
            flags,
        )
        val style = NotificationCompat.InboxStyle()
        list.lines.forEach { style.addLine(it) }
        if (list.hiddenCount > 0) style.addLine(context.getString(R.string.pinned_more, list.hiddenCount))
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_list)
            .setContentTitle(context.getString(R.string.pinned_title, list.name, list.openCount, list.totalCount))
            .setContentText(list.lines.joinToString(", "))
            .setStyle(style)
            .setContentIntent(open)
            .setDeleteIntent(dismissed)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        manager.notify(TAG_PRIORITY, id, notification)
    }
}
