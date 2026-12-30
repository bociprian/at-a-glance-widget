package com.tommasoberlose.anotherwidget.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tommasoberlose.anotherwidget.ui.widgets.MainWidget

/** Handles in-app widget refreshes without sending Android's system-protected APPWIDGET_UPDATE action. */
class WidgetRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        MainWidget.updateWidgets(context)
    }
}
