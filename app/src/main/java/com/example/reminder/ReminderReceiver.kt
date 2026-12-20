package com.example.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppMode
import com.example.data.ReminderKind
import com.example.data.RoutineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kindId = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_ID) ?: return
        val kind = ReminderKind.entries.firstOrNull { it.id == kindId } ?: return
        val mode = AppMode.fromId(intent.getStringExtra(ReminderScheduler.EXTRA_MODE_ID))

        ReminderScheduler.ensureChannel(context)

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (canNotify) {
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentIntent = PendingIntent.getActivity(
                context,
                kind.requestCode,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(kind.title)
                .setContentText(kind.bodyFor(mode))
                .setStyle(NotificationCompat.BigTextStyle().bigText(kind.bodyFor(mode)))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .build()

            try {
                NotificationManagerCompat.from(context).notify(kind.requestCode, notification)
            } catch (_: SecurityException) {
                // Permission revoked between check and post
            }
        }

        // Re-schedule next day from DataStore
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = RoutineRepository(context.applicationContext)
                val state = repo.getSnapshot()
                val setting = state.reminders[kind]
                if (setting != null && setting.enabled) {
                    ReminderScheduler.scheduleSingle(context.applicationContext, state.mode, setting)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
