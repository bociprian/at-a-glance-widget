package com.tommasoberlose.anotherwidget.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.os.Build

// Android 12+ only allows exact alarms with a special permission. Without it,
// use a normal alarm: the widget may refresh a little late, but does not crash.

fun AlarmManager.setExactIfAllowed(type: Int, triggerAtMillis: Long, operation: PendingIntent) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || canScheduleExactAlarms()) {
        setExact(type, triggerAtMillis, operation)
    } else {
        set(type, triggerAtMillis, operation)
    }
}

fun AlarmManager.setExactAndAllowWhileIdleIfAllowed(type: Int, triggerAtMillis: Long, operation: PendingIntent) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
        setExact(type, triggerAtMillis, operation)
    } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || canScheduleExactAlarms()) {
        setExactAndAllowWhileIdle(type, triggerAtMillis, operation)
    } else {
        setAndAllowWhileIdle(type, triggerAtMillis, operation)
    }
}
