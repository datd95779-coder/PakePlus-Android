package com.datd95779.messengerdesktop

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Mirrors visible Chrome notifications only; it does not access Facebook cookies or private APIs. */
class ChromeNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != CHROME_PACKAGE) return
        val source = sbn.notification ?: return
        if (source.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val extras = source.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
        val text = "$title $body".lowercase()
        if (!text.contains("facebook") && !text.contains("messenger")) return
        val id = ("chrome|" + sbn.key).hashCode()
        val pending = PendingIntent.getActivity(this, id, Intent(this, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP }, PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0))
        val notice = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle(title.ifBlank { "Messenger" })
            .setContentText(body.ifBlank { "Bạn có thông báo mới" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true).setContentIntent(pending).build()
        try { NotificationManagerCompat.from(this).notify(id, notice) } catch (_: SecurityException) { }
    }
    companion object {
        private const val CHROME_PACKAGE = "com.android.chrome"
        const val CHANNEL_ID = "messenger_chrome_relay"
    }
}
