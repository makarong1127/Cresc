package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppState
import com.example.data.CoreCheckKey
import com.example.data.DateUtils
import com.example.data.ReminderKind
import com.example.data.ReminderSetting
import com.example.ui.components.CategoryProgressBar
import com.example.ui.components.DarkCard
import com.example.ui.components.OverallRingGauge
import com.example.ui.components.WaterBox
import com.example.ui.theme.AppColors
import com.example.ui.theme.AppType
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: AppState,
    onCommitWaterMl: (Int) -> Unit,
    onSelectWaterGoal: (Int) -> Unit,
    onSelectWaterSnap: (Int) -> Unit,
    onToggleCheck: (CoreCheckKey) -> Unit,
    onToggleOutdoorSport: () -> Unit,
    onNavigateToWorkout: () -> Unit,
    onNavigateToWidgets: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = state.todayLog()
    val sleepPct = today.sleepPct().roundToInt()
    val dietPct = today.dietPct(state.waterGoalMl).roundToInt()
    val workoutPct = today.workoutPct().roundToInt()
    val overallPct = today.overallPct(state.waterGoalMl)

    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            tick = System.currentTimeMillis()
        }
    }

    val workoutReminder = state.reminders[ReminderKind.WORKOUT] ?: ReminderSetting(ReminderKind.WORKOUT)
    val bedReminder = state.reminders[ReminderKind.BEDTIME_PREP_1] ?: ReminderSetting(ReminderKind.BEDTIME_PREP_1)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Overall Growth Gauge + 3 Progress Bars
        item {
            DarkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    OverallRingGauge(percent = overallPct, size = 128.dp, strokeWidth = 11.dp)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryProgressBar(
                            label = "수면 (${state.mode.sleepHoursLabel})",
                            percent = sleepPct,
                            color = AppColors.Sleep
                        )
                        CategoryProgressBar(
                            label = "식단 · 물",
                            percent = dietPct,
                            color = AppColors.Meal
                        )
                        CategoryProgressBar(
                            label = "운동 · 자세",
                            percent = workoutPct,
                            color = AppColors.Workout
                        )
                    }
                }
            }
        }

        // 2. Drag-only animated wave WaterBox
        item {
            DarkCard {
                WaterBox(
                    waterMl = today.waterMl,
                    goalMl = state.waterGoalMl,
                    snapMl = state.waterSnapMl,
                    onCommitWaterMl = onCommitWaterMl,
                    onSelectGoal = onSelectWaterGoal,
                    onSelectSnap = onSelectWaterSnap
                )
            }
        }

        // 3. Today's Core 7 Checklist + Outdoor substitute + Supplement check
        item {
            DarkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "오늘 핵심 루틴", style = AppType.Title2)
                    Text(
                        text = "${today.coreDoneCount} / 7 완료",
                        color = AppColors.Workout,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                ChecklistRow(
                    label = CoreCheckKey.BREAKFAST.label,
                    subtitle = if (state.mode.id == "AFTER_SCHOOL") "07:15 고정 간편 아침" else "08:15 요일별 순환 식단",
                    checked = today.mealBreakfast,
                    accent = AppColors.Meal,
                    onToggle = { onToggleCheck(CoreCheckKey.BREAKFAST) },
                    testTag = "check_breakfast"
                )
                ChecklistRow(
                    label = CoreCheckKey.LUNCH.label,
                    subtitle = "단백질·칼슘 균형 한식",
                    checked = today.mealLunch,
                    accent = AppColors.Meal,
                    onToggle = { onToggleCheck(CoreCheckKey.LUNCH) },
                    testTag = "check_lunch"
                )
                ChecklistRow(
                    label = CoreCheckKey.DINNER.label,
                    subtitle = "소화 편한 회복 저녁",
                    checked = today.mealDinner,
                    accent = AppColors.Meal,
                    onToggle = { onToggleCheck(CoreCheckKey.DINNER) },
                    testTag = "check_dinner"
                )
                ChecklistRow(
                    label = CoreCheckKey.WORKOUT_1.label,
                    subtitle = "약 8분 · 제자리 뛰기·줄넘기·하이니",
                    checked = today.workoutStage1,
                    accent = AppColors.Workout,
                    onToggle = { onToggleCheck(CoreCheckKey.WORKOUT_1) },
                    testTag = "check_workout_1"
                )
                ChecklistRow(
                    label = CoreCheckKey.WORKOUT_2.label,
                    subtitle = "약 12분 · 스쿼트·런지·플랭크·카프",
                    checked = today.workoutStage2,
                    accent = AppColors.Study,
                    onToggle = { onToggleCheck(CoreCheckKey.WORKOUT_2) },
                    testTag = "check_workout_2"
                )
                ChecklistRow(
                    label = CoreCheckKey.WORKOUT_3.label,
                    subtitle = "약 10분 · 매달리기·코브라·고양이-소",
                    checked = today.workoutStage3,
                    accent = AppColors.Rest,
                    onToggle = { onToggleCheck(CoreCheckKey.WORKOUT_3) },
                    testTag = "check_workout_3"
                )
                ChecklistRow(
                    label = CoreCheckKey.SLEEP_PREP.label,
                    subtitle = "목표 ${state.mode.sleepWindow} 숙면 준비",
                    checked = today.sleepPrepDone,
                    accent = AppColors.Sleep,
                    onToggle = { onToggleCheck(CoreCheckKey.SLEEP_PREP) },
                    testTag = "check_sleep_prep"
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Outdoor substitute quick chip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (today.outdoorSportDone) AppColors.Workout.copy(alpha = 0.16f)
                            else AppColors.BgElevated
                        )
                        .border(
                            1.dp,
                            if (today.outdoorSportDone) AppColors.Workout.copy(alpha = 0.45f)
                            else AppColors.Border,
                            RoundedCornerShape(14.dp)
                        )
                        .testTag("toggle_outdoor_sport")
                        .clickable { onToggleOutdoorSport() }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsRun,
                            contentDescription = "야외 점프 스포츠 대체",
                            tint = if (today.outdoorSportDone) AppColors.Workout else AppColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "야외 배구·농구 점프 대체 완료",
                                color = if (today.outdoorSportDone) AppColors.Workout else AppColors.TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "체크 시 운동 달성률 100% 반영",
                                color = AppColors.TextDim,
                                fontSize = 11.sp
                            )
                        }
                    }
                    CheckVisualBox(
                        checked = today.outdoorSportDone,
                        accent = AppColors.Workout,
                        boxSize = 20.dp,
                        corner = 6.dp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Supplement Check (20dp, 6dp radius, Mint #2DD4BF)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (today.supplementDone) AppColors.Rest.copy(alpha = 0.14f)
                            else AppColors.BgElevated
                        )
                        .border(
                            1.dp,
                            if (today.supplementDone) AppColors.Rest.copy(alpha = 0.40f)
                            else AppColors.Border,
                            RoundedCornerShape(14.dp)
                        )
                        .testTag("check_supplement")
                        .clickable { onToggleCheck(CoreCheckKey.SUPPLEMENT) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Medication,
                            contentDescription = "보조 영양제",
                            tint = AppColors.Rest,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "보조 체크 · 영양제(텐텐 등) 섭취",
                            color = if (today.supplementDone) AppColors.TextDim else AppColors.TextSecondary,
                            fontSize = 13.sp,
                            textDecoration = if (today.supplementDone) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                    CheckVisualBox(
                        checked = today.supplementDone,
                        accent = AppColors.Rest,
                        boxSize = 20.dp,
                        corner = 6.dp
                    )
                }
            }
        }

        // 4. Reminder countdown summary card
        item {
            @Suppress("UNUSED_EXPRESSION")
            tick
            DarkCard(
                modifier = Modifier
                    .testTag("home_reminder_summary_card")
                    .clickable { onNavigateToWidgets() }
            ) {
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
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = "알림 요약",
                            tint = AppColors.Sleep,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(text = "다음 알림 카운트다운", style = AppType.Title2)
                    }
                    Text(text = "설정 →", color = AppColors.TextMuted, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CountdownPill(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToWorkout() },
                        icon = Icons.Rounded.DirectionsRun,
                        title = "운동 알림",
                        time = workoutReminder.timeText,
                        countdown = if (workoutReminder.enabled) {
                            DateUtils.countdownTo(workoutReminder.hour, workoutReminder.minute)
                        } else {
                            "꺼짐"
                        },
                        accent = AppColors.Workout
                    )
                    CountdownPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.NightsStay,
                        title = "취침 준비",
                        time = bedReminder.timeText,
                        countdown = if (bedReminder.enabled) {
                            DateUtils.countdownTo(bedReminder.hour, bedReminder.minute)
                        } else {
                            "꺼짐"
                        },
                        accent = AppColors.Sleep
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = AppColors.Water,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "홈 화면 위젯과 실시간 동기화됩니다 · 목표 ${DateUtils.formatMl(state.waterGoalMl)}",
                        color = AppColors.TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun ChecklistRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onToggle: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable(onClick = onToggle)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CheckVisualBox(
            checked = checked,
            accent = accent,
            boxSize = 24.dp,
            corner = 8.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = if (checked) AppColors.TextDim else AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = if (checked) FontWeight.Normal else FontWeight.Medium,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(
                text = subtitle,
                color = AppColors.TextDim,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun CheckVisualBox(
    checked: Boolean,
    accent: Color,
    boxSize: Dp,
    corner: Dp
) {
    val bg by animateColorAsState(
        targetValue = if (checked) accent else AppColors.BgRoot,
        label = "checkBg"
    )
    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(RoundedCornerShape(corner))
            .background(bg)
            .border(
                width = 1.5.dp,
                color = if (checked) accent else AppColors.BorderStrong,
                shape = RoundedCornerShape(corner)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "완료",
                tint = AppColors.BgRoot,
                modifier = Modifier.size(boxSize * 0.65f)
            )
        }
    }
}

@Composable
private fun CountdownPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    time: String,
    countdown: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Text(text = title, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = time,
            color = AppColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = countdown, color = AppColors.TextMuted, fontSize = 11.sp)
    }
}
