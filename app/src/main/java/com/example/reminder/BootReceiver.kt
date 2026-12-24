package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.RoutineRepository
import com.example.widget.NowScheduleWidget
import com.example.widget.ScheduleWidgetScheduler
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = RoutineRepository(context.applicationContext)
                val state = repo.getSnapshot()
                ReminderScheduler.scheduleAll(context.applicationContext, state.mode, state.reminders)
                runCatching { NowScheduleWidget().updateAll(context.applicationContext) }
                ScheduleWidgetScheduler.scheduleNext(context.applicationContext, state.mode)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
