package com.example.system

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import java.time.LocalDate

/**
 * Switches between the 31 frameless `<activity-alias>` launcher entries (`.Day01`..`.Day31`)
 * idempotently without background services or polling.
 */
object DailyIconManager {

    private const val ALIAS_CLASS_PREFIX = "com.example.Day"

    fun syncDailyIcon(context: Context, date: LocalDate = LocalDate.now()) {
        val pm = context.packageManager
        val appPackage = context.packageName
        val targetDay = date.dayOfMonth.coerceIn(1, 31)
        val targetClassName = "$ALIAS_CLASS_PREFIX${targetDay.toString().padStart(2, '0')}"
        val targetComponent = ComponentName(appPackage, targetClassName)

        // Check if target alias is already uniquely enabled to avoid unnecessary launcher refreshes
        val targetState = pm.getComponentEnabledSetting(targetComponent)
        val isTargetEnabled = targetState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
            (targetState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && targetDay == 18)

        var anyOtherEnabled = false
        for (day in 1..31) {
            if (day == targetDay) continue
            val comp = ComponentName(appPackage, "$ALIAS_CLASS_PREFIX${day.toString().padStart(2, '0')}")
            val state = pm.getComponentEnabledSetting(comp)
            val isEnabled = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && day == 18)
            if (isEnabled) {
                anyOtherEnabled = true
                break
            }
        }

        if (isTargetEnabled && !anyOtherEnabled) return

        // Enable target first so launcher always has at least one active icon
        pm.setComponentEnabledSetting(
            targetComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        for (day in 1..31) {
            if (day == targetDay) continue
            val comp = ComponentName(appPackage, "$ALIAS_CLASS_PREFIX${day.toString().padStart(2, '0')}")
            val state = pm.getComponentEnabledSetting(comp)
            if (state != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                pm.setComponentEnabledSetting(
                    comp,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}
