package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.AppMode
import com.example.data.DateUtils
import com.example.data.Plans
import com.example.data.ScheduleBlock
import com.example.data.ScheduleCategory
import com.example.ui.components.DarkCard
import com.example.ui.theme.AppColors
import com.example.ui.theme.AppType
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

private fun categoryColor(cat: ScheduleCategory): Color = when (cat) {
    ScheduleCategory.SLEEP -> AppColors.Sleep
    ScheduleCategory.MEAL -> AppColors.Meal
    ScheduleCategory.STUDY -> AppColors.Study
    ScheduleCategory.WORKOUT -> AppColors.Workout
    ScheduleCategory.REST -> AppColors.Rest
}

private fun isMinuteInside(minute: Int, block: ScheduleBlock): Boolean =
    Plans.isMinuteInside(minute, block)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleScreen(
    mode: AppMode,
    modifier: Modifier = Modifier
) {
    val blocks = remember(mode) { Plans.scheduleFor(mode) }
    var nowCal by remember { mutableStateOf(Calendar.getInstance()) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Tick every second while this screen is visible so clock, needle, progress, and active block update live
    LaunchedEffect(Unit) {
        while (true) {
            nowCal = Calendar.getInstance()
            delay(1000L)
        }
    }

    // Refresh immediately whenever returning to foreground or unlocking phone
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                nowCal = Calendar.getInstance()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val currentMinute = DateUtils.currentMinuteOfDay(nowCal)
    val currentSecond = DateUtils.currentSecondOfMinute(nowCal)
    val currentBlock = Plans.currentBlock(mode, currentMinute)
    val nextBlock = Plans.nextBlock(mode, currentBlock)
    val currentRemainingMin = Plans.remainingMinutesInBlock(currentMinute, currentBlock)
    val currentProgress = Plans.blockProgress(currentMinute, currentSecond, currentBlock)

    var followCurrent by remember(mode) { mutableStateOf(true) }
    var selectedBlockId by remember(mode) { mutableStateOf(currentBlock.id) }

    // Automatically jump selection when time crosses into the next schedule block
    LaunchedEffect(currentBlock.id, followCurrent) {
        if (followCurrent) {
            selectedBlockId = currentBlock.id
        }
    }

    val selectedBlock = blocks.firstOrNull { it.id == selectedBlockId } ?: currentBlock

    val minutesByCategory = remember(blocks) {
        ScheduleCategory.entries.associateWith { cat ->
            blocks.filter { it.category == cat }.sumOf { it.durationMinutes }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0. Live "지금 할 일" Card (updates every second)
        item {
            val nowAccent = categoryColor(currentBlock.category)
            DarkCard(
                borderColor = nowAccent.copy(alpha = 0.50f),
                backgroundColor = nowAccent.copy(alpha = 0.08f),
                padding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AppColors.Workout)
                        )
                        Text(
                            text = "지금 할 일 · ${currentBlock.category.label}",
                            color = nowAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = DateUtils.formatTimeWithSeconds(nowCal),
                        color = AppColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = currentBlock.title,
                    style = AppType.Title1,
                    fontSize = 19.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${currentBlock.timeRangeText} · ${DateUtils.formatRemainingMinutes(currentRemainingMin)}",
                    color = nowAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Progress bar through current block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(AppColors.BgRoot)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(currentProgress.coerceIn(0.02f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(nowAccent)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "다음 · ${nextBlock.title} (${DateUtils.formatMinutes(nextBlock.startMinute)})",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (!followCurrent) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(nowAccent.copy(alpha = 0.22f))
                                .border(1.dp, nowAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .clickable {
                                    followCurrent = true
                                    selectedBlockId = currentBlock.id
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("schedule_snap_now_btn")
                        ) {
                            Text(
                                text = "지금으로",
                                color = nowAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 1. 24-Hour Donut Chart Card
        item {
            DarkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "24시간 원형 생활계획표", style = AppType.Title2)
                    Text(
                        text = DateUtils.formatMinutes(currentMinute),
                        color = AppColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(270.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val labelMargin = 24.dp.toPx()
                        val radius = (size.minDimension / 2f) - labelMargin - 16.dp.toPx()
                        val arcTopLeft = Offset(center.x - radius, center.y - radius)
                        val arcSize = Size(radius * 2f, radius * 2f)

                        // Background track
                        drawArc(
                            color = AppColors.Border,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = 34.dp.toPx())
                        )

                        // Draw schedule blocks; unified sleep block splits across midnight ONLY inside drawArc
                        blocks.forEach { block ->
                            val isSelected = block.id == selectedBlock.id
                            val strokeWidth = if (isSelected) 40.dp.toPx() else 34.dp.toPx()
                            val col = categoryColor(block.category).copy(alpha = if (isSelected) 1f else 0.72f)

                            if (block.endMinute > 1440) {
                                // Segment 1: startMinute -> 1440
                                val start1 = -90f + (block.startMinute / 1440f) * 360f
                                val sweep1 = ((1440 - block.startMinute) / 1440f) * 360f
                                drawArc(
                                    color = col,
                                    startAngle = start1,
                                    sweepAngle = sweep1,
                                    useCenter = false,
                                    topLeft = arcTopLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                                // Segment 2: 0 -> (endMinute - 1440)
                                val sweep2 = ((block.endMinute - 1440) / 1440f) * 360f
                                drawArc(
                                    color = col,
                                    startAngle = -90f,
                                    sweepAngle = sweep2,
                                    useCenter = false,
                                    topLeft = arcTopLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                            } else {
                                val startAngle = -90f + (block.startMinute / 1440f) * 360f
                                val sweepAngle = (block.durationMinutes / 1440f) * 360f
                                drawArc(
                                    color = col,
                                    startAngle = startAngle,
                                    sweepAngle = (sweepAngle - 0.6f).coerceAtLeast(0.5f),
                                    useCenter = false,
                                    topLeft = arcTopLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                            }
                        }

                        // Clock numbers (0, 3, 6, 9, 12, 15, 18, 21) aligned with -90f + hour * 15f & fontMetrics centering
                        val labelRadius = radius + 28.dp.toPx()
                        val hours = listOf(0, 3, 6, 9, 12, 15, 18, 21)
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            textAlign = Paint.Align.CENTER
                            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                        }
                        hours.forEach { hour ->
                            val isMajor = hour % 6 == 0
                            paint.textSize = if (isMajor) 12.sp.toPx() else 11.sp.toPx()
                            paint.color = if (isMajor) 0xFFF1F5F9.toInt() else 0xFF94A3B8.toInt()
                            val angleRad = Math.toRadians((-90f + hour * 15f).toDouble())
                            val lx = center.x + (cos(angleRad) * labelRadius).toFloat()
                            val ly = center.y + (sin(angleRad) * labelRadius).toFloat()
                            val fm = paint.fontMetrics
                            val baselineY = ly - (fm.descent + fm.ascent) / 2f
                            drawContext.canvas.nativeCanvas.drawText("$hour", lx, baselineY, paint)
                        }

                        // Live current time 3.dp white hand (tracks exact seconds smoothly)
                        val exactMinute = currentMinute + currentSecond / 60f
                        val handAngleRad = Math.toRadians((-90f + (exactMinute / 1440f) * 360f).toDouble())
                        val innerEnd = Offset(
                            center.x + (cos(handAngleRad) * (radius - 26.dp.toPx())).toFloat(),
                            center.y + (sin(handAngleRad) * (radius - 26.dp.toPx())).toFloat()
                        )
                        val outerEnd = Offset(
                            center.x + (cos(handAngleRad) * (radius + 20.dp.toPx())).toFloat(),
                            center.y + (sin(handAngleRad) * (radius + 20.dp.toPx())).toFloat()
                        )
                        drawLine(
                            color = Color.White,
                            start = innerEnd,
                            end = outerEnd,
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = outerEnd
                        )
                    }

                    // Center detail readout
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 42.dp)
                    ) {
                        val accent = categoryColor(selectedBlock.category)
                        Text(
                            text = selectedBlock.category.label,
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedBlock.timeRangeText,
                            color = AppColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedBlock.durationHoursText,
                            color = AppColors.TextMuted,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Horizontal proportion bar (18.dp height)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(AppColors.BgRoot)
                ) {
                    ScheduleCategory.entries.forEach { cat ->
                        val mins = minutesByCategory[cat] ?: 0
                        if (mins > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(mins.toFloat())
                                    .height(18.dp)
                                    .background(categoryColor(cat))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category allocation chips (16.dp rounding)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScheduleCategory.entries.forEach { cat ->
                        val mins = minutesByCategory[cat] ?: 0
                        val hours = mins / 60f
                        val accent = categoryColor(cat)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(accent.copy(alpha = 0.14f))
                                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Text(
                                text = "${cat.label} ${String.format("%.1f시간", hours)}",
                                color = AppColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // 2. Unified timeline block list (sleep is a single merged item)
        items(blocks, key = { it.id }) { block ->
            val accent = categoryColor(block.category)
            val isNow = isMinuteInside(currentMinute, block)
            val isSelected = block.id == selectedBlock.id

            DarkCard(
                modifier = Modifier
                    .testTag("schedule_block_${block.id}")
                    .clickable {
                        selectedBlockId = block.id
                        followCurrent = (block.id == currentBlock.id)
                    },
                padding = 14.dp,
                borderColor = when {
                    isSelected -> accent.copy(alpha = 0.65f)
                    isNow -> AppColors.TextPrimary.copy(alpha = 0.35f)
                    else -> AppColors.Border
                },
                backgroundColor = if (isSelected) accent.copy(alpha = 0.10f) else AppColors.SurfaceCard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accent)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = block.timeRangeText,
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = block.durationHoursText,
                                color = AppColors.TextMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            if (isNow) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AppColors.Workout.copy(alpha = 0.22f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "지금 · ${DateUtils.formatRemainingMinutes(currentRemainingMin)}",
                                        color = AppColors.Workout,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(text = block.title, style = AppType.Title3)
                        Text(text = block.subtitle, color = AppColors.TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
