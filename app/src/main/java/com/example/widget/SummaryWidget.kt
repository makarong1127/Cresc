package com.example.widget

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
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
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.AppMode
import com.example.data.DateUtils
import com.example.data.RoutineRepository
import com.example.data.crescDataStore

class SummaryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialState = RoutineRepository(context).getSnapshot()
        provideContent {
            val prefs by context.crescDataStore.data.collectAsState(initial = null)
            val state = if (prefs != null) RoutineRepository.parseState(prefs!!) else initialState
            val today = state.todayLog()
            val overallPct = today.overallPct(state.waterGoalMl)
            val waterFraction = (today.waterMl.toFloat() / state.waterGoalMl.coerceAtLeast(100))
                .coerceIn(0f, 1f)
            val modeColor = if (state.mode == AppMode.AFTER_SCHOOL) {
                Color(0xFFA78BFA)
            } else {
                Color(0xFFFB923C)
            }
            val waterBitmap = WidgetUpdater.renderMiniWaterBitmap(waterFraction)

            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF0B0D10))
                    .cornerRadius(24.dp)
                    .padding(16.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cresc · ${state.mode.label}",
                        style = TextStyle(
                            color = ColorProvider(modeColor),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "${overallPct}%",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFF1F5F9)),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "취침 ${state.mode.sleepWindow} (${state.mode.sleepHoursLabel})",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFA78BFA)),
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "물 ${DateUtils.formatMl(today.waterMl)} / ${DateUtils.formatMl(state.waterGoalMl)}",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF38BDF8)),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.width(4.dp))

                // Strictly static water level bitmap graphic — NO buttons allowed here!
                Box(
                    modifier = GlanceModifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(waterBitmap),
                        contentDescription = "오늘 물 섭취량 수위",
                        modifier = GlanceModifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

class SummaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SummaryWidget()
}
