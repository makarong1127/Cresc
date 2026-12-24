package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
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

private fun categoryHexColor(category: ScheduleCategory): Color = when (category) {
    ScheduleCategory.SLEEP -> Color(0xFFA78BFA)
    ScheduleCategory.MEAL -> Color(0xFFFB923C)
    ScheduleCategory.STUDY -> Color(0xFF60A5FA)
    ScheduleCategory.WORKOUT -> Color(0xFF4ADE80)
    ScheduleCategory.REST -> Color(0xFF2DD4BF)
}

private fun categoryArgbInt(category: ScheduleCategory): Int = when (category) {
    ScheduleCategory.SLEEP -> 0xFFA78BFA.toInt()
    ScheduleCategory.MEAL -> 0xFFFB923C.toInt()
    ScheduleCategory.STUDY -> 0xFF60A5FA.toInt()
    ScheduleCategory.WORKOUT -> 0xFF4ADE80.toInt()
    ScheduleCategory.REST -> 0xFF2DD4BF.toInt()
}

class RefreshNowScheduleAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val appCtx = context.applicationContext
        val mode = RoutineRepository(appCtx).getSnapshot().mode
        runCatching { NowScheduleWidget().updateAll(appCtx) }
        ScheduleWidgetScheduler.scheduleNext(appCtx, mode)
    }
}

class NowScheduleWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialState = RoutineRepository(context).getSnapshot()
        provideContent {
            val prefs by context.crescDataStore.data.collectAsState(initial = null)
            val state = if (prefs != null) RoutineRepository.parseState(prefs!!) else initialState

            val now = Calendar.getInstance()
            val minuteOfDay = DateUtils.currentMinuteOfDay(now)
            val secondOfMinute = DateUtils.currentSecondOfMinute(now)
            val currentBlock = Plans.currentBlock(state.mode, minuteOfDay)
            val nextBlock = Plans.nextBlock(state.mode, currentBlock)
            val remainingMin = Plans.remainingMinutesInBlock(minuteOfDay, currentBlock)
            val progress = Plans.blockProgress(minuteOfDay, secondOfMinute, currentBlock)

            val accent = categoryHexColor(currentBlock.category)
            val accentInt = categoryArgbInt(currentBlock.category)
            val modeText = if (state.mode == AppMode.AFTER_SCHOOL) "방과후" else "방학 기본"
            val progressBitmap = WidgetUpdater.renderScheduleProgressBitmap(progress, accentInt)

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF0B0D10))
                    .cornerRadius(24.dp)
                    .padding(16.dp)
                    .clickable(
                        actionStartActivity<MainActivity>(
                            parameters = actionParametersOf(START_TAB_PARAM to START_TAB_SCHEDULE)
                        )
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Header row: category & mode badge + live time + refresh button
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier
                            .background(Color(0xFF181C24))
                            .cornerRadius(8.dp)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "지금 · ${currentBlock.category.label}",
                            style = TextStyle(
                                color = ColorProvider(accent),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Text(
                        text = modeText,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF94A3B8)),
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Text(
                        text = DateUtils.formatMinutes(minuteOfDay),
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFCBD5E1)),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Box(
                        modifier = GlanceModifier
                            .size(28.dp)
                            .background(Color(0xFF181C24))
                            .cornerRadius(9.dp)
                            .clickable(actionRunCallback<RefreshNowScheduleAction>()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "↻",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF94A3B8)),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(6.dp))

                // Current task title
                Text(
                    text = currentBlock.title,
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFF1F5F9)),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )

                Spacer(modifier = GlanceModifier.height(2.dp))

                // Time window + remaining minutes
                Text(
                    text = "${currentBlock.timeRangeText} · ${DateUtils.formatRemainingMinutes(remainingMin)}",
                    style = TextStyle(
                        color = ColorProvider(accent),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                // Crisp static rounded progress bar
                Image(
                    provider = ImageProvider(progressBitmap),
                    contentDescription = "현재 일정 진행률",
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(8.dp)
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                // Next task preview
                Text(
                    text = "다음 · ${nextBlock.title} (${DateUtils.formatMinutes(nextBlock.startMinute)})",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF94A3B8)),
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

class NowScheduleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NowScheduleWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val mode = RoutineRepository(appCtx).getSnapshot().mode
            ScheduleWidgetScheduler.scheduleNext(appCtx, mode)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val mode = RoutineRepository(appCtx).getSnapshot().mode
            ScheduleWidgetScheduler.scheduleNext(appCtx, mode)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        ScheduleWidgetScheduler.cancel(context.applicationContext)
    }
}

/**
 * Receives scheduled alarms when a schedule block boundary (or 15-min refresh tick) arrives,
 * refreshes NowScheduleWidget immediately, and schedules the next refresh.
 */
class ScheduleWidgetAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (ScheduleWidgetScheduler.hasActiveWidgets(appCtx)) {
                    val mode = RoutineRepository(appCtx).getSnapshot().mode
                    runCatching { NowScheduleWidget().updateAll(appCtx) }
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
    private const val PERIODIC_TICK_MS = 10 * 60 * 1000L // refresh remaining time every 10 min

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
        val nowMs = now.timeInMillis
        val nextBoundaryMs = Plans.nextBoundaryTriggerMillis(mode, now)
        // Fire at the earlier of the exact schedule block boundary or the next 10-minute mark
        val nextTickMs = nowMs + PERIODIC_TICK_MS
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
