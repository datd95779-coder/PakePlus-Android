package com.app.pakeplus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Mirrors only notifications posted by the official Android Messenger app.
 * Message content stays on-device; this service does not send it to a server.
 */
class MessengerNotificationListener : NotificationListenerService() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != MESSENGER_PACKAGE) return

        val source = sbn.notification ?: return
        if (source.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = source.extras ?: Bundle.EMPTY
        val conversationTitle = extras
            .getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)
            ?.toString()
            ?.trim()
        val notificationTitle = extras
            .getCharSequence(Notification.EXTRA_TITLE)
            ?.toString()
            ?.trim()
        val title = conversationTitle
            ?.takeIf { it.isNotBlank() }
            ?: notificationTitle?.takeIf { it.isNotBlank() }
            ?: "Messenger"

        val body = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?.toString()
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)
                ?.toString()
                ?.trim()
                ?.takeIf { it.isNotBlank() }
            ?: latestMessageText(extras)
            ?: "Bạn có thông báo mới"

        val notificationId = "${sbn.packageName}|${sbn.key}".hashCode()
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val mirroredNotification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(this).notify(notificationId, mirroredNotification)
        } catch (_: SecurityException) {
            // Android 13+ blocks posting until the user grants POST_NOTIFICATIONS.
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName != MESSENGER_PACKAGE) return
        val notificationId = "${sbn.packageName}|${sbn.key}".hashCode()
        NotificationManagerCompat.from(this).cancel(notificationId)
    }

    private fun latestMessageText(extras: Bundle): String? {
        val messages = extras.getParcelableArray(Notification.EXTRA_MESSAGES)
            ?: return null
        return messages.lastOrNull()
            ?.let { it as? Bundle }
            ?.getCharSequence("text")
            ?.toString()
            ?.trim()
            ?.takeIf { it.isNotBlank() }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Messenger messages",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo được chuyển tiếp từ Messenger chính thức"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val MESSENGER_PACKAGE = "com.facebook.orca"
        private const val CHANNEL_ID = "messenger_desktop_messages"
    }
}
