package com.example.walog

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class WaListener : NotificationListenerService() {

    private val packages = setOf("com.whatsapp", "com.whatsapp.w4b")

    private val deletedMarkers = listOf(
        "this message was deleted",
        "you deleted this message"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in packages) return
        val n = sbn.notification ?: return
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = n.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim() ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim() ?: return
        if (title.isEmpty() || text.isEmpty()) return

        // WhatsApp's own summary notifications ("2 new messages" etc.)
        if (title.equals("WhatsApp", ignoreCase = true)) return
        if (Regex("^\\d+ (new )?messages?.*", RegexOption.IGNORE_CASE).matches(text)) return

        val db = Db(applicationContext)
        val lower = text.lowercase()
        if (deletedMarkers.any { lower.contains(it) }) {
            db.markLastDeleted(title)
        } else {
            db.insert(title, text, System.currentTimeMillis())
        }
        onChange?.invoke()
    }

    companion object {
        /** Set by MainActivity while it is on screen so the list refreshes live. */
        @Volatile
        var onChange: (() -> Unit)? = null
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        try {
            requestRebind(android.content.ComponentName(this, WaListener::class.java))
        } catch (_: Exception) {
        }
    }
}
