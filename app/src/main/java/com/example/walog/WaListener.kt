package com.example.walog

import android.app.Notification
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class WaListener : NotificationListenerService() {

    private val packages = setOf("com.whatsapp", "com.whatsapp.w4b")

    private val deletedMarkers = listOf(
        "this message was deleted",
        "you deleted this message"
    )

    private val summaryRegex = Regex("^\\d+ (new )?messages?.*", RegexOption.IGNORE_CASE)

    override fun onListenerConnected() {
        super.onListenerConnected()
        connected = true
        onChange?.invoke()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        connected = false
        onChange?.invoke()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in packages) return
        val n = sbn.notification ?: return
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = n.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
        var text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
        if (text.isNullOrEmpty()) {
            text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
        }
        if (text.isNullOrEmpty()) {
            @Suppress("DEPRECATION")
            val arr = extras.getParcelableArray(Notification.EXTRA_MESSAGES)
            val last = arr?.lastOrNull() as? Bundle
            text = last?.getCharSequence("text")?.toString()?.trim()
        }
        if (title.isNullOrEmpty() || text.isNullOrEmpty()) return

        // WhatsApp's own summary notifications ("2 new messages" etc.)
        if (title.equals("WhatsApp", ignoreCase = true)) return
        if (summaryRegex.matches(text)) return

        // diagnostics (shown inside the app)
        getSharedPreferences("diag", MODE_PRIVATE).edit()
            .putInt("count", getSharedPreferences("diag", MODE_PRIVATE).getInt("count", 0) + 1)
            .apply()

        val db = Db.get(applicationContext)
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

        @Volatile
        var connected: Boolean = false
    }
}
