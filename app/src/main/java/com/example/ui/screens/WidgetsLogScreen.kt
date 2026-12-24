package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.data.AppMode
import com.example.data.AppState
import com.example.data.DateUtils
import com.example.data.HeightEntry
import com.example.data.Plans
import com.example.data.ReminderKind
import com.example.data.ReminderSetting
import com.example.data.ScheduleCategory
import com.example.ui.components.DarkCard
import com.example.ui.theme.AppColors
import com.example.ui.theme.AppType
import com.example.update.ReleaseInfo
import com.example.update.UpdateCheckResult
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

@Composable
fun WidgetsLogScreen(
    state: AppState,
    isCheckingUpdate: Boolean,
    updateResult: UpdateCheckResult?,
    onSaveUpdateConfig: (String, Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDownload: (ReleaseInfo) -> Unit,
    onUpdateReminder: (ReminderKind, Boolean, Int, Int) -> Unit,
    onAddHeightEntry: (HeightEntry) -> Unit,
    onDeleteHeightEntry: (String) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onResetAll: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val today = state.todayLog()
    val overallPct = today.overallPct(state.waterGoalMl)
    val waterFraction = (today.waterMl.toFloat() / state.waterGoalMl.coerceAtLeast(100)).coerceIn(0f, 1f)
    val pinSupported = remember { WidgetUpdater.isPinSupported(context) }

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        onShowMessage(if (granted) "알림 권한이 허용되었습니다." else "알림을 받으려면 권한을 허용해 주세요.")
    }

    var editingReminder by remember { mutableStateOf<ReminderSetting?>(null) }
    var showHeightDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var repoInput by remember { mutableStateOf(state.githubRepo) }

    LaunchedEffect(state.githubRepo) {
        repoInput = state.githubRepo
    }

    val staticWaterBitmap = remember(waterFraction) {
        WidgetUpdater.renderMiniWaterBitmap(waterFraction, sizePx = 276, cornerRadius = 52f).asImageBitmap()
    }
    var previewNowCal by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            previewNowCal = Calendar.getInstance()
            delay(1_000L)
        }
    }
    val monthCells = remember { DateUtils.currentMonthDays() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Summary Widget Preview & Pin
        item {
            DarkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "홈 위젯 미리보기", style = AppType.Title2)
                    Text(text = "Jetpack Glance", color = AppColors.TextMuted, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))

                // SummaryWidget Preview (static MiniWaterBoxStatic 92.dp — NO buttons!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(AppColors.BgRoot)
                        .border(1.dp, AppColors.Border, RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        val modeCol = if (state.mode == AppMode.AFTER_SCHOOL) AppColors.Sleep else AppColors.Meal
                        Text(
                            text = "Cresc · ${state.mode.label}",
                            color = modeCol,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${overallPct}%",
                            style = AppType.DisplayMedium,
                            color = AppColors.TextPrimary
                        )
                        Text(
                            text = "취침 ${state.mode.sleepWindow} (${state.mode.sleepHoursLabel})",
                            color = AppColors.Sleep,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "물 ${DateUtils.formatMl(today.waterMl)} / ${DateUtils.formatMl(state.waterGoalMl)}",
                            color = AppColors.Water,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Image(
                        bitmap = staticWaterBitmap,
                        contentDescription = "요약 위젯 정적 물 수위 미리보기",
                        modifier = Modifier.size(92.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // QuickCheckWidget Preview
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(AppColors.BgRoot)
                        .border(1.dp, AppColors.Border, RoundedCornerShape(24.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cresc 빠른 체크", color = AppColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${today.coreDoneCount}/7",
                            color = AppColors.Workout,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MiniCheckPreview("아침 식사", today.mealBreakfast, AppColors.Meal)
                            MiniCheckPreview("점심 식사", today.mealLunch, AppColors.Meal)
                            MiniCheckPreview("저녁 식사", today.mealDinner, AppColors.Meal)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MiniCheckPreview("1단계 줄넘기", today.workoutStage1, AppColors.Workout)
                            MiniCheckPreview("2단계 근력", today.workoutStage2, AppColors.Study)
                            MiniCheckPreview("취침 준비", today.sleepPrepDone, AppColors.Sleep)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // NowScheduleWidget Preview (live)
                run {
                    val nowMin = DateUtils.currentMinuteOfDay(previewNowCal)
                    val nowSec = DateUtils.currentSecondOfMinute(previewNowCal)
                    val curBlock = Plans.currentBlock(state.mode, nowMin)
                    val nxtBlock = Plans.nextBlock(state.mode, curBlock)
                    val remMin = Plans.remainingMinutesInBlock(nowMin, curBlock)
                    val prog = Plans.blockProgress(nowMin, nowSec, curBlock)
                    val catCol = when (curBlock.category) {
                        ScheduleCategory.SLEEP -> AppColors.Sleep
                        ScheduleCategory.MEAL -> AppColors.Meal
                        ScheduleCategory.STUDY -> AppColors.Study
                        ScheduleCategory.WORKOUT -> AppColors.Workout
                        ScheduleCategory.REST -> AppColors.Rest
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(AppColors.BgRoot)
                            .border(1.dp, AppColors.Border, RoundedCornerShape(24.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "지금 할 일 · ${curBlock.category.label}",
                                color = catCol,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(AppColors.Workout)
                                )
                                Text(
                                    text = DateUtils.formatTimeWithSeconds(previewNowCal),
                                    color = AppColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = curBlock.title,
                            color = AppColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${curBlock.timeRangeText} · ${DateUtils.formatRemainingMinutes(remMin)}",
                            color = catCol,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(AppColors.SurfaceHover)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(prog.coerceIn(0.03f, 1f))
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(catCol)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "다음 · ${nxtBlock.title} (${DateUtils.formatMinutes(nxtBlock.startMinute)})",
                            color = AppColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (pinSupported) {
                                val ok = WidgetUpdater.requestPinSummary(context)
                                if (!ok) onShowMessage("런처가 자동 위젯 고정을 지원하지 않습니다. 홈 화면 길게 눌러 추가해 주세요.")
                            } else {
                                onShowMessage("홈 화면을 길게 눌러 'Cresc 요약' 위젯을 추가해 주세요.")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pin_summary_widget_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = AppColors.Water, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("요약 위젯 추가", color = AppColors.TextPrimary, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            if (pinSupported) {
                                val ok = WidgetUpdater.requestPinQuickCheck(context)
                                if (!ok) onShowMessage("런처가 자동 위젯 고정을 지원하지 않습니다. 홈 화면 길게 눌러 추가해 주세요.")
                            } else {
                                onShowMessage("홈 화면을 길게 눌러 'Cresc 빠른 체크' 위젯을 추가해 주세요.")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pin_quick_widget_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = AppColors.Workout, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("체크 위젯 추가", color = AppColors.TextPrimary, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (pinSupported) {
                            val ok = WidgetUpdater.requestPinNowSchedule(context)
                            if (!ok) onShowMessage("런처가 자동 위젯 고정을 지원하지 않습니다. 홈 화면 길게 눌러 추가해 주세요.")
                        } else {
                            onShowMessage("홈 화면을 길게 눌러 'Cresc 지금 할 일' 위젯을 추가해 주세요.")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pin_now_schedule_widget_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = AppColors.Study, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("지금 할 일 위젯 추가", color = AppColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2. Local Reminders (AlarmManager + POST_NOTIFICATIONS)
        item {
            DarkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = AppColors.Sleep, modifier = Modifier.size(18.dp))
                        Text(text = "로컬 알림 설정 (5종)", style = AppType.Title2)
                    }
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        TextButton(
                            onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            modifier = Modifier.testTag("request_notif_permission_btn")
                        ) {
                            Text("권한 허용", color = AppColors.Meal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                ReminderKind.entries.forEach { kind ->
                    val setting = state.reminders[kind] ?: ReminderSetting(kind)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { editingReminder = setting }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = kind.title.removePrefix("Cresc · "),
                                color = AppColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${setting.timeText} · 탭하여 시각 변경",
                                color = AppColors.TextMuted,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Switch(
                            checked = setting.enabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onUpdateReminder(kind, enabled, setting.hour, setting.minute)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = AppColors.BgRoot,
                                checkedTrackColor = AppColors.Workout,
                                uncheckedTrackColor = AppColors.BgElevated
                            )
                        )
                    }
                }
            }
        }

        // 3. Monthly Achievement Calendar
        item {
            DarkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "달성 달력", style = AppType.Title2)
                    Text(
                        text = DateUtils.currentMonthTitle(),
                        color = AppColors.TextMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Weekday header
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("일", "월", "화", "수", "목", "금", "토").forEach { d ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(text = d, color = AppColors.TextDim, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                val rows = monthCells.chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            for (i in 0 until 7) {
                                val cell = week.getOrNull(i)
                                if (cell == null || cell.day == 0) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val log = state.logsByDate[cell.dateKey]
                                    val pct = log?.overallPct(state.waterGoalMl) ?: 0
                                    val bg = when {
                                        pct >= 80 -> AppColors.Workout.copy(alpha = 0.25f)
                                        pct >= 40 -> AppColors.Sleep.copy(alpha = 0.22f)
                                        pct > 0 -> AppColors.Meal.copy(alpha = 0.18f)
                                        else -> AppColors.BgRoot
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(bg)
                                            .border(
                                                1.dp,
                                                if (cell.isToday) AppColors.TextPrimary.copy(alpha = 0.65f) else AppColors.Border,
                                                RoundedCornerShape(10.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "${cell.day}",
                                                color = if (cell.isToday) AppColors.TextPrimary else AppColors.TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Normal,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            if (pct > 0) {
                                                Text(
                                                    text = "${pct}%",
                                                    color = AppColors.TextMuted,
                                                    fontSize = 9.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. 2-Week Height & Posture Log + Sparkline
        item {
            DarkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "2주 키 · 자세 기록", style = AppType.Title2)
                    Button(
                        onClick = { showHeightDialog = true },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_height_entry_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Workout.copy(alpha = 0.20f),
                            contentColor = AppColors.Workout
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("기록 추가", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (state.heightEntries.isEmpty()) {
                    Text(
                        text = "아직 기록된 키 측정값이 없습니다. 2주 간격으로 키와 자세 메모를 남겨 변화 그래프를 확인해 보세요.",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                } else {
                    HeightSparkline(
                        entries = state.heightEntries,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AppColors.BgRoot)
                            .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    state.heightEntries.reversed().forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.1f cm", entry.heightCm),
                                        color = AppColors.Workout,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = DateUtils.shortDate(entry.dateKey),
                                        color = AppColors.TextMuted,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                if (entry.postureMemo.isNotBlank() || entry.conditionNote.isNotBlank()) {
                                    Text(
                                        text = listOf(entry.postureMemo, entry.conditionNote)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · "),
                                        color = AppColors.TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteHeightEntry(entry.dateKey) }) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "기록 삭제",
                                    tint = AppColors.TextDim,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. GitHub Releases App Update Card
        item {
            DarkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = AppColors.Study,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(text = "앱 업데이트 (GitHub Releases)", style = AppType.Title2)
                    }
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        color = AppColors.TextMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "현재 버전: v${BuildConfig.VERSION_NAME} · 새 Release가 게시되면 브라우저에서 APK를 안전하게 내려받을 수 있습니다.",
                    color = AppColors.TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        label = { Text("GitHub 저장소", fontSize = 12.sp) },
                        placeholder = { Text("예: username/Cresc", color = AppColors.TextDim, fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Study,
                            unfocusedBorderColor = AppColors.Border,
                            focusedTextColor = AppColors.TextPrimary,
                            unfocusedTextColor = AppColors.TextPrimary,
                            focusedLabelColor = AppColors.Study,
                            unfocusedLabelColor = AppColors.TextMuted
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("update_repo_input")
                    )
                    Button(
                        onClick = { onSaveUpdateConfig(repoInput.trim(), state.autoCheckUpdate) },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("save_update_repo_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Study.copy(alpha = 0.22f),
                            contentColor = AppColors.Study
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Text("저장", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "앱 시작 시 자동 확인",
                            color = AppColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "저장된 저장소의 최신 릴리스를 실행 시 확인합니다.",
                            color = AppColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = state.autoCheckUpdate,
                        onCheckedChange = { enabled ->
                            onSaveUpdateConfig(repoInput.trim(), enabled)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AppColors.BgRoot,
                            checkedTrackColor = AppColors.Study,
                            uncheckedTrackColor = AppColors.BgElevated
                        ),
                        modifier = Modifier.testTag("auto_check_update_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onCheckForUpdates,
                    enabled = !isCheckingUpdate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("check_update_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = AppColors.Study
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("확인 중...", color = AppColors.TextSecondary, fontSize = 12.sp)
                    } else {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = AppColors.Study,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("업데이트 확인", color = AppColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (updateResult != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    when (updateResult) {
                        is UpdateCheckResult.UpToDate -> {
                            Text(
                                text = "최신 버전입니다 (v${updateResult.currentVersion})",
                                color = AppColors.Workout,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.testTag("update_status_uptodate")
                            )
                        }

                        is UpdateCheckResult.UpdateAvailable -> {
                            val release = updateResult.release
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.Study.copy(alpha = 0.14f))
                                    .border(1.dp, AppColors.Study.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "새 버전 v${release.versionName}",
                                    color = AppColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (release.notes.isNotBlank()) {
                                    Text(
                                        text = release.notes,
                                        color = AppColors.TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 17.sp
                                    )
                                }
                                Button(
                                    onClick = { onOpenUpdateDownload(release) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("download_update_btn"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AppColors.Study,
                                        contentColor = AppColors.BgRoot
                                    )
                                ) {
                                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("APK 다운로드", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        is UpdateCheckResult.Error -> {
                            Text(
                                text = updateResult.message,
                                color = AppColors.Danger,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.testTag("update_status_error")
                            )
                        }
                    }
                }
            }
        }

        // 6. SAF JSON Backup / Restore & Factory Reset
        item {
            DarkCard {
                Text(text = "백업 · 복원 · 초기화", style = AppType.Title2)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportJson,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("backup_export_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, tint = AppColors.Water, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("JSON 내보내기", color = AppColors.TextPrimary, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onImportJson,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("backup_import_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = AppColors.Rest, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("JSON 불러오기", color = AppColors.TextPrimary, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("factory_reset_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = AppColors.Danger, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("전체 기록 및 설정 초기화", color = AppColors.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    // Reminder TimePicker Dialog
    editingReminder?.let { current ->
        TimePickerDialog(
            title = current.kind.title.removePrefix("Cresc · "),
            initialHour = current.hour,
            initialMinute = current.minute,
            onDismiss = { editingReminder = null },
            onConfirm = { h, m ->
                onUpdateReminder(current.kind, current.enabled, h, m)
                editingReminder = null
            }
        )
    }

    // Add Height Entry Dialog
    if (showHeightDialog) {
        AddHeightDialog(
            onDismiss = { showHeightDialog = false },
            onSave = { entry ->
                onAddHeightEntry(entry)
                showHeightDialog = false
            }
        )
    }

    // Reset Confirmation Modal
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = AppColors.SurfaceCard,
            title = { Text("전체 초기화", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "모든 체크 기록, 물 섭취량, 키 측정 기록 및 알림 설정이 삭제됩니다. 먼저 JSON 내보내기로 백업할까요?",
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAll()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Danger,
                        contentColor = AppColors.TextPrimary
                    ),
                    modifier = Modifier.testTag("confirm_reset_btn")
                ) {
                    Text("초기화 실행", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("취소", color = AppColors.TextMuted)
                }
            }
        )
    }
}

@Composable
private fun MiniCheckPreview(label: String, checked: Boolean, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (checked) accent else AppColors.SurfaceCard)
                .border(1.dp, if (checked) accent else AppColors.BorderStrong, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = AppColors.BgRoot, modifier = Modifier.size(12.dp))
            }
        }
        Text(
            text = label,
            color = if (checked) AppColors.TextDim else AppColors.TextSecondary,
            fontSize = 12.sp,
            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
        )
    }
}

@Composable
private fun HeightSparkline(entries: List<HeightEntry>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (entries.isEmpty()) return@Canvas
        val minH = (entries.minOf { it.heightCm } - 0.5f)
        val maxH = (entries.maxOf { it.heightCm } + 0.5f).coerceAtLeast(minH + 1f)
        val range = (maxH - minH).coerceAtLeast(0.5f)

        val points = entries.mapIndexed { idx, entry ->
            val x = if (entries.size == 1) size.width / 2f else (idx.toFloat() / (entries.size - 1)) * size.width
            val y = size.height - ((entry.heightCm - minH) / range) * size.height
            Offset(x, y)
        }

        if (points.size > 1) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
            drawPath(
                path = path,
                color = AppColors.Workout,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        points.forEach { p ->
            drawCircle(color = AppColors.BgRoot, radius = 6.dp.toPx(), center = p)
            drawCircle(color = AppColors.Workout, radius = 4.dp.toPx(), center = p)
        }
    }
}

@Composable
private fun TimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.SurfaceCard,
        title = { Text("$title 시각 설정", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NumberStepper(label = "시", value = hour, range = 0..23, onValueChange = { hour = it })
                Text(":", color = AppColors.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                NumberStepper(label = "분", value = minute, range = 0..59, step = 5, onValueChange = { minute = it })
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(hour, minute) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Workout, contentColor = AppColors.BgRoot)
            ) {
                Text("저장", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = AppColors.TextMuted)
            }
        }
    )
}

@Composable
private fun NumberStepper(
    label: String,
    value: Int,
    range: IntRange,
    step: Int = 1,
    onValueChange: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = AppColors.TextMuted, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
            onClick = {
                val next = value + step
                onValueChange(if (next > range.last) range.first else next)
            },
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text("+", color = AppColors.TextPrimary, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = String.format(Locale.US, "%02d", value),
            color = AppColors.TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                val next = value - step
                onValueChange(if (next < range.first) range.last else next)
            },
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text("-", color = AppColors.TextPrimary, fontSize = 18.sp)
        }
    }
}

@Composable
private fun AddHeightDialog(
    onDismiss: () -> Unit,
    onSave: (HeightEntry) -> Unit
) {
    var heightText by remember { mutableStateOf("") }
    var postureMemo by remember { mutableStateOf("") }
    var conditionNote by remember { mutableStateOf("") }

    val parsedHeight = heightText.toFloatOrNull()
    val isValid = parsedHeight != null && parsedHeight in 50f..250f

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.SurfaceCard,
        title = { Text("키 · 자세 기록 추가", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = { Text("키 (cm)") },
                    placeholder = { Text("예: 162.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Workout,
                        unfocusedBorderColor = AppColors.Border,
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = postureMemo,
                    onValueChange = { postureMemo = it },
                    label = { Text("자세 메모 (선택)") },
                    placeholder = { Text("예: 거북목 교정 집중") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Rest,
                        unfocusedBorderColor = AppColors.Border,
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = conditionNote,
                    onValueChange = { conditionNote = it },
                    label = { Text("한 줄 컨디션 (선택)") },
                    placeholder = { Text("예: 숙면 덕분에 상쾌함") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Sleep,
                        unfocusedBorderColor = AppColors.Border,
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid && parsedHeight != null) {
                        onSave(
                            HeightEntry(
                                dateKey = DateUtils.todayKey(),
                                heightCm = parsedHeight,
                                postureMemo = postureMemo.trim(),
                                conditionNote = conditionNote.trim()
                            )
                        )
                    }
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Workout,
                    contentColor = AppColors.BgRoot
                )
            ) {
                Text("저장", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = AppColors.TextMuted)
            }
        }
    )
}
