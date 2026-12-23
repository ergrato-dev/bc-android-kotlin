package dev.bitacora

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WipeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION) return
        context.getSharedPreferences("session", Context.MODE_PRIVATE).edit().clear().apply()
    }

    companion object {
        const val ACTION = "dev.bitacora.WIPE"
    }
}
