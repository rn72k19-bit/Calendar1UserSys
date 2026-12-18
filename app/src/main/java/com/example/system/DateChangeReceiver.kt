package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Lightweight manifest receiver updating the active daily launcher icon alias
 * when the date, clock, timezone, or package changes. Zero background services.
 */
class DateChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            DailyIconManager.syncDailyIcon(context.applicationContext)
        }
    }
}
