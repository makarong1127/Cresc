package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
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
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.CoreCheckKey
import com.example.data.RoutineRepository
import com.example.data.crescDataStore

private val CHECK_KEY_PARAM = ActionParameters.Key<String>("check_key_name")

class ToggleRoutineCheckAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val checkKey = CoreCheckKey.fromName(parameters[CHECK_KEY_PARAM]) ?: return
        RoutineRepository(context.applicationContext).toggleCheck(checkKey)
    }
}

class QuickCheckWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialState = RoutineRepository(context).getSnapshot()
        provideContent {
            val prefs by context.crescDataStore.data.collectAsState(initial = null)
            val state = if (prefs != null) RoutineRepository.parseState(prefs!!) else initialState
            val today = state.todayLog()
            val doneCount = today.coreDoneCount

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF0B0D10))
                    .cornerRadius(24.dp)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cresc 빠른 체크",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFF1F5F9)),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = GlanceModifier.defaultWeight(),
                        maxLines = 1
                    )
                    Text(
                        text = "$doneCount/7",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF4ADE80)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.height(10.dp))

                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .padding(end = 6.dp)
                    ) {
                        WidgetCheckItem("아침 식사", today.mealBreakfast, CoreCheckKey.BREAKFAST, Color(0xFFFB923C))
                        Spacer(modifier = GlanceModifier.height(8.dp))
                        WidgetCheckItem("점심 식사", today.mealLunch, CoreCheckKey.LUNCH, Color(0xFFFB923C))
                        Spacer(modifier = GlanceModifier.height(8.dp))
                        WidgetCheckItem("저녁 식사", today.mealDinner, CoreCheckKey.DINNER, Color(0xFFFB923C))
                    }
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .padding(start = 6.dp)
                    ) {
                        WidgetCheckItem("1단계 줄넘기", today.workoutStage1, CoreCheckKey.WORKOUT_1, Color(0xFF4ADE80))
                        Spacer(modifier = GlanceModifier.height(8.dp))
                        WidgetCheckItem("2단계 근력", today.workoutStage2, CoreCheckKey.WORKOUT_2, Color(0xFF60A5FA))
                        Spacer(modifier = GlanceModifier.height(8.dp))
                        WidgetCheckItem("취침 준비", today.sleepPrepDone, CoreCheckKey.SLEEP_PREP, Color(0xFFA78BFA))
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetCheckItem(
    label: String,
    checked: Boolean,
    key: CoreCheckKey,
    accent: Color
) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(
                actionRunCallback<ToggleRoutineCheckAction>(
                    parameters = actionParametersOf(CHECK_KEY_PARAM to key.name)
                )
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(22.dp)
                .cornerRadius(7.dp)
                .background(if (checked) accent else Color(0xFF181C24)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Text(
                    text = "✓",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF0B0D10)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        Spacer(modifier = GlanceModifier.width(8.dp))
        Text(
            text = label,
            style = TextStyle(
                color = ColorProvider(if (checked) Color(0xFF64748B) else Color(0xFFCBD5E1)),
                fontSize = 12.sp,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
            ),
            maxLines = 1
        )
    }
}

class QuickCheckWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickCheckWidget()
}
