package com.example.cybershield

import android.content.Context

object SenderBlocklist {
    private const val PREFS = "NammaSafeBlockedSenders"
    private fun normalize(value: String) = value.trim().uppercase()

    fun isBlocked(context: Context, sender: String): Boolean {
        if (sender.isBlank()) return false
        val blocked = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet("senders", emptySet()) ?: emptySet()
        return blocked.contains(normalize(sender))
    }

    fun block(context: Context, sender: String) {
        if (sender.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val blocked = (prefs.getStringSet("senders", emptySet()) ?: emptySet()).toMutableSet()
        blocked.add(normalize(sender))
        prefs.edit().putStringSet("senders", blocked).apply()
    }

    fun unblock(context: Context, sender: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val blocked = (prefs.getStringSet("senders", emptySet()) ?: emptySet()).toMutableSet()
        blocked.remove(normalize(sender))
        prefs.edit().putStringSet("senders", blocked).apply()
    }
}
