package com.example.statusbar

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotifListener : NotificationListenerService() {
    companion object {
        @Volatile var mail = 0
        @Volatile var chat = 0
        @Volatile var onChange: (() -> Unit)? = null
        // Add or remove package names to change what each counter tracks
        val MAIL = setOf("com.google.android.gm", "com.samsung.android.email.provider", "com.microsoft.office.outlook")
        val CHAT = setOf("com.whatsapp", "org.telegram.messenger", "com.samsung.android.messaging",
            "com.google.android.apps.messaging", "com.discord", "com.facebook.orca")
    }
    override fun onListenerConnected() = recount()
    override fun onNotificationPosted(sbn: StatusBarNotification) = recount()
    override fun onNotificationRemoved(sbn: StatusBarNotification) = recount()

    private fun recount() {
        val list = try { activeNotifications } catch (e: Exception) { return }
        val real = list.filter { it.notification.flags and Notification.FLAG_GROUP_SUMMARY == 0 }
        mail = real.count { it.packageName in MAIL }
        chat = real.count { it.packageName in CHAT }
        onChange?.invoke()
    }
}
