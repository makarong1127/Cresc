package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppMode
import com.example.data.CoreCheckKey
import com.example.data.DateUtils
import com.example.data.MealItem
import com.example.data.MealSlot
import com.example.data.Plans
import com.example.ui.components.DarkCard
import com.example.ui.components.SegmentedMiniButton
import com.example.ui.theme.AppColors
import com.example.ui.theme.AppType

private fun tagColor(tag: String): Color = when (tag) {
    "단백질" -> AppColors.Meal
    "칼슘" -> AppColors.Water
    "비타민D" -> AppColors.Sleep
    "아연" -> AppColors.Workout
    "마그네슘" -> AppColors.Rest
    "오메가3" -> AppColors.Study
    else -> AppColors.TextMuted
}

@Composable
fun DietScreen(
    mode: AppMode,
    supplementDone: Boolean,
    onToggleSupplement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayIdx = remember { DateUtils.todayMondayIndex() }
    var selectedDayIndex by remember { mutableIntStateOf(todayIdx) }
    var isWeeklyView by remember { mutableStateOf(false) }

    val selectedDayPlan = Plans.weeklyDietPlan[selectedDayIndex.coerceIn(0, 6)]

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // View Toggle Header + Day Tabs
        item {
            DarkCard(padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "7일 성장 식단표", style = AppType.Title2)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SegmentedMiniButton(
                            label = "요일별",
                            selected = !isWeeklyView,
                            accent = AppColors.Meal,
                            onClick = { isWeeklyView = false },
                            testTag = "diet_view_daily"
                        )
                        SegmentedMiniButton(
                            label = "주간 전체",
                            selected = isWeeklyView,
                            accent = AppColors.Meal,
                            onClick = { isWeeklyView = true },
                            testTag = "diet_view_weekly"
                        )
                    }
                }

                if (!isWeeklyView) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Plans.weeklyDietPlan.forEach { day ->
                            val selected = day.dayIndex == selectedDayIndex
                            val isToday = day.dayIndex == todayIdx
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) AppColors.Meal.copy(alpha = 0.22f)
                                        else AppColors.BgElevated
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            selected -> AppColors.Meal.copy(alpha = 0.55f)
                                            isToday -> AppColors.TextSecondary.copy(alpha = 0.35f)
                                            else -> AppColors.Border
                                        },
                                        RoundedCornerShape(12.dp)
                                    )
                                    .testTag("diet_day_${day.dayIndex}")
                                    .clickable { selectedDayIndex = day.dayIndex }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isToday) "${day.dayLabel}·오늘" else day.dayLabel,
                                    color = if (selected) AppColors.Meal else AppColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pinned After-School Fixed Breakfast Banner
        if (mode == AppMode.AFTER_SCHOOL) {
            item {
                DarkCard(
                    backgroundColor = AppColors.Meal.copy(alpha = 0.12f),
                    borderColor = AppColors.Meal.copy(alpha = 0.40f),
                    padding = 16.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "고정 식단",
                            tint = AppColors.Meal,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "1월 3주 방과후 · 고정 간편 아침",
                            color = AppColors.Meal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Plans.afterSchoolFixedBreakfast.title,
                        style = AppType.Title3
                    )
                    Text(
                        text = Plans.afterSchoolFixedBreakfast.recipeNote,
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (!isWeeklyView) {
            // Daily 4 meals
            val mealsToShow = selectedDayPlan.meals.map { meal ->
                if (mode == AppMode.AFTER_SCHOOL && meal.slot == MealSlot.BREAKFAST) {
                    Plans.afterSchoolFixedBreakfast
                } else {
                    meal
                }
            }
            items(mealsToShow, key = { "${selectedDayPlan.dayIndex}_${it.slot.name}" }) { meal ->
                MealCard(meal = meal, mode = mode)
            }
        } else {
            // Weekly overview cards
            items(Plans.weeklyDietPlan, key = { "week_${it.dayIndex}" }) { day ->
                DarkCard(padding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${day.dayLabel}요일",
                            color = if (day.dayIndex == todayIdx) AppColors.Meal else AppColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (day.dayIndex == todayIdx) {
                            Text(
                                text = "오늘",
                                color = AppColors.Meal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    day.meals.forEach { rawMeal ->
                        val meal = if (mode == AppMode.AFTER_SCHOOL && rawMeal.slot == MealSlot.BREAKFAST) {
                            Plans.afterSchoolFixedBreakfast
                        } else rawMeal
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = meal.slot.label,
                                color = AppColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text(text = meal.emoji, fontSize = 14.sp)
                            Text(
                                text = meal.title,
                                color = AppColors.TextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Supplement auxiliary check card
        item {
            DarkCard(
                modifier = Modifier
                    .testTag("diet_supplement_check")
                    .clickable { onToggleSupplement() },
                borderColor = if (supplementDone) AppColors.Rest.copy(alpha = 0.45f) else AppColors.Border,
                backgroundColor = if (supplementDone) AppColors.Rest.copy(alpha = 0.12f) else AppColors.SurfaceCard,
                padding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Medication,
                            contentDescription = "보조 영양제",
                            tint = AppColors.Rest,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = CoreCheckKey.SUPPLEMENT.label,
                                color = if (supplementDone) AppColors.TextDim else AppColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (supplementDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = "텐텐 · 칼슘 · 비타민D 등 식후 보조 체크",
                                color = AppColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (supplementDone) AppColors.Rest else AppColors.BgRoot)
                            .border(
                                1.5.dp,
                                if (supplementDone) AppColors.Rest else AppColors.BorderStrong,
                                RoundedCornerShape(6.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (supplementDone) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "완료",
                                tint = AppColors.BgRoot,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealCard(meal: MealItem, mode: AppMode) {
    val timeText = if (mode == AppMode.AFTER_SCHOOL) meal.slot.timeAfterSchool else meal.slot.timeVacation
    DarkCard(padding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.BgElevated)
                    .border(1.dp, AppColors.Border, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = meal.emoji, fontSize = 20.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = meal.slot.label,
                        color = AppColors.Meal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = timeText,
                        color = AppColors.TextMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = meal.title, style = AppType.Title3)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = meal.recipeNote, color = AppColors.TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    meal.tags.forEach { tag ->
                        val col = tagColor(tag)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(col.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = tag,
                                color = col,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
