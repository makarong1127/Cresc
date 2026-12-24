package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.currentState
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.example.MainActivity
import com.example.R
import com.example.data.AppMode
import com.example.data.DateUtils
import com.example.data.Plans
import com.example.data.RoutineRepository
import com.example.data.ScheduleCategory
import com.example.data.crescDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

const val EXTRA_START_TAB = "extra_start_tab"
const val START_TAB_SCHEDULE = "SCHEDULE"

private val START_TAB_PARAM = ActionParameters.Key<String>(EXTRA_START_TAB)
private val KEY_REFRESH_EPOCH_MS = longPreferencesKey("now_schedule_refresh_epoch_ms")

private fun categoryArgbInt(category: ScheduleCategory): Int = when (category) {
    ScheduleCategory.SLEEP -> 0xFFA78BFA.toInt()
    ScheduleCategory.MEAL -> 0xFFFB923C.toInt()
    ScheduleCategory.STUDY -> 0xFF60A5FA.toInt()
    ScheduleCategory.WORKOUT -> 0xFF4ADE80.toInt()
    ScheduleCategory.REST -> 0xFF2DD4BF.toInt()
}

class NowScheduleWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialState = RoutineRepository(context).getSnapshot()
        provideContent {
            // Read both Glance refresh token and DataStore prefs so EVERY refresh/alarm forces a fresh render
            val widgetPrefs = currentState<Preferences>()
            val refreshToken = widgetPrefs[KEY_REFRESH_EPOCH_MS] ?: 0L
            val prefs by context.crescDataStore.data.collectAsState(initial = null)
            val state = if (prefs != null) RoutineRepository.parseState(prefs!!) else initialState

            // Explicitly reference refreshToken so Compose recomputes `now` whenever forced
            val now = Calendar.getInstance().apply {
                if (refreshToken < 0L) timeInMillis = 0L
            }
            val minuteOfDay = DateUtils.currentMinuteOfDay(now)
            val secondOfMinute = DateUtils.currentSecondOfMinute(now)
            val currentBlock = Plans.currentBlock(state.mode, minuteOfDay)
            val nextBlock = Plans.nextBlock(state.mode, currentBlock)
            val remainingMs = Plans.remainingMillisInBlock(state.mode, now)
            val progress = Plans.blockProgress(minuteOfDay, secondOfMinute, currentBlock)

            val accentInt = categoryArgbInt(currentBlock.category)
            val modeText = if (state.mode == AppMode.AFTER_SCHOOL) "방과후" else "방학 기본"
            val progressBitmap = WidgetUpdater.renderScheduleProgressBitmap(progress, accentInt)

            val remoteViews = RemoteViews(context.packageName, R.layout.widget_now_schedule_live).apply {
                setTextViewText(R.id.widget_category_badge, "지금 · ${currentBlock.category.label}")
                setTextColor(R.id.widget_category_badge, accentInt)
                setTextViewText(R.id.widget_mode_label, modeText)
                setTextViewText(R.id.widget_current_title, currentBlock.title)
                setTextViewText(R.id.widget_time_range, "${currentBlock.timeRangeText} · ")
                setTextColor(R.id.widget_time_range, accentInt)

                // Live countdown Chronometer ticking every second directly in the launcher
                val baseElapsed = SystemClock.elapsedRealtime() + remainingMs
                setChronometerCountDown(R.id.widget_countdown, true)
                setChronometer(R.id.widget_countdown, baseElapsed, "%s 남음", true)
                setTextColor(R.id.widget_countdown, accentInt)

                setImageViewBitmap(R.id.widget_progress_img, progressBitmap)
                setTextViewText(
                    R.id.widget_next_text,
                    "다음 · ${nextBlock.title} (${DateUtils.formatMinutes(nextBlock.startMinute)})"
                )
            }

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(24.dp)
                    .clickable(
                        actionStartActivity<MainActivity>(
                            parameters = actionParametersOf(START_TAB_PARAM to START_TAB_SCHEDULE)
                        )
                    )
            ) {
                AndroidRemoteViews(
                    remoteViews = remoteViews,
                    modifier = GlanceModifier.fillMaxSize()
                )
            }
        }
    }

    companion object {
        /**
         * Writes a fresh timestamp token into every placed NowScheduleWidget instance and forces Glance
         * to push updated RemoteViews (re-syncing task title, progress bar, and Chronometer base).
         */
        suspend fun forceUpdateAll(context: Context) {
            val appCtx = context.applicationContext
            val manager = GlanceAppWidgetManager(appCtx)
            val ids = manager.getGlanceIds(NowScheduleWidget::class.java)
            val nowToken = System.currentTimeMillis()
            val widget = NowScheduleWidget()
            ids.forEach { glanceId ->
                runCatching {
                    updateAppWidgetState(appCtx, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                        prefs.toMutablePreferences().apply {
                            this[KEY_REFRESH_EPOCH_MS] = nowToken
                        }
                    }
                    widget.update(appCtx, glanceId)
                }
            }
        }
    }
}

class NowScheduleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NowScheduleWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        val appCtx = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                NowScheduleWidget.forceUpdateAll(appCtx)
                val mode = RoutineRepository(appCtx).getSnapshot().mode
                ScheduleWidgetScheduler.scheduleNext(appCtx, mode)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        val appCtx = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                NowScheduleWidget.forceUpdateAll(appCtx)
                val mode = RoutineRepository(appCtx).getSnapshot().mode
                ScheduleWidgetScheduler.scheduleNext(appCtx, mode)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        ScheduleWidgetScheduler.cancel(context.applicationContext)
    }
}

/**
 * Receives scheduled block-boundary / periodic alarms AND system clock/timezone changes,
 * forces a fresh NowScheduleWidget sync immediately, and schedules the next wakeup.
 */
class ScheduleWidgetAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (ScheduleWidgetScheduler.hasActiveWidgets(appCtx)) {
                    val mode = RoutineRepository(appCtx).getSnapshot().mode
                    NowScheduleWidget.forceUpdateAll(appCtx)
                    ScheduleWidgetScheduler.scheduleNext(appCtx, mode)
                } else {
                    ScheduleWidgetScheduler.cancel(appCtx)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

object ScheduleWidgetScheduler {
    private const val REQUEST_CODE = 2001
    private const val PERIODIC_TICK_MS = 5 * 60 * 1000L // sync progress bar every 5 min

    fun hasActiveWidgets(context: Context): Boolean {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, NowScheduleWidgetReceiver::class.java))
        return ids.isNotEmpty()
    }

    fun scheduleNext(context: Context, mode: AppMode) {
        if (!hasActiveWidgets(context)) {
            cancel(context)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ScheduleWidgetAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val now = Calendar.getInstance()
        val nextBoundaryMs = Plans.nextBoundaryTriggerMillis(mode, now)
        val nextTickMs = now.timeInMillis + PERIODIC_TICK_MS
        val triggerAt = minOf(nextBoundaryMs, nextTickMs)
        val isBoundary = triggerAt == nextBoundaryMs

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isBoundary && alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            } else if (isBoundary) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ScheduleWidgetAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
