package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DayLog
import com.example.data.Plans
import com.example.data.WorkoutStep
import com.example.data.WorkoutStepType
import com.example.ui.components.DarkCard
import com.example.ui.components.ExercisePoseGraphic
import com.example.ui.components.SegmentedMiniButton
import com.example.ui.theme.AppColors
import com.example.ui.theme.AppType
import kotlinx.coroutines.delay
import java.util.Locale

private enum class TimerPhase(val label: String) {
    IDLE("준비"),
    ACTIVE("운동 중"),
    SWITCH("반대쪽 전환"),
    REST("휴식"),
    COMPLETE("코스 완료")
}

private fun stageColor(stageIndex: Int): Color = when (stageIndex) {
    1 -> AppColors.Workout
    2 -> AppColors.Study
    3 -> AppColors.Rest
    else -> AppColors.Workout
}

@Composable
fun WorkoutScreen(
    todayLog: DayLog,
    soundEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onStageComplete: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isOutdoorCourse by remember { mutableStateOf(false) }
    val steps = remember(isOutdoorCourse) {
        if (isOutdoorCourse) Plans.outdoorJumpSteps else Plans.indoorWorkoutSteps
    }

    var currentIndex by remember(isOutdoorCourse) { mutableIntStateOf(0) }
    var currentSet by remember(isOutdoorCourse) { mutableIntStateOf(1) }
    var sideIndex by remember(isOutdoorCourse) { mutableIntStateOf(0) } // 0=left, 1=right
    var phase by remember(isOutdoorCourse) { mutableStateOf(TimerPhase.IDLE) }
    var remainingSec by remember(isOutdoorCourse) { mutableIntStateOf(steps.first().durationSeconds) }
    var phaseTotalSec by remember(isOutdoorCourse) { mutableIntStateOf(steps.first().durationSeconds.coerceAtLeast(1)) }
    var isRunning by remember(isOutdoorCourse) { mutableStateOf(false) }

    val currentStep = steps[currentIndex.coerceIn(0, steps.lastIndex)]
    val accent = stageColor(currentStep.stageIndex)

    val toneGen = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { toneGen?.release() } }
    }

    fun playCue(isFinish: Boolean = false) {
        if (!soundEnabled) return
        runCatching {
            toneGen?.startTone(
                if (isFinish) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP,
                if (isFinish) 220 else 120
            )
        }
    }

    fun loadStep(index: Int, autoStart: Boolean) {
        val safeIdx = index.coerceIn(0, steps.lastIndex)
        val step = steps[safeIdx]
        currentIndex = safeIdx
        currentSet = 1
        sideIndex = 0
        if (step.type == WorkoutStepType.TIMED) {
            phase = TimerPhase.ACTIVE
            remainingSec = step.durationSeconds
            phaseTotalSec = step.durationSeconds.coerceAtLeast(1)
            isRunning = autoStart
        } else {
            phase = TimerPhase.ACTIVE
            remainingSec = 0
            phaseTotalSec = 1
            isRunning = false
        }
    }

    fun advanceFlow() {
        val step = steps[currentIndex]
        val nextStepOrFinish: () -> Unit = {
            if (currentIndex + 1 < steps.size) {
                val nextStep = steps[currentIndex + 1]
                if (nextStep.stageIndex != step.stageIndex) {
                    onStageComplete(step.stageIndex)
                }
                loadStep(currentIndex + 1, autoStart = nextStep.type == WorkoutStepType.TIMED)
            } else {
                onStageComplete(step.stageIndex)
                phase = TimerPhase.COMPLETE
                isRunning = false
                remainingSec = 0
                playCue(isFinish = true)
            }
        }

        when (phase) {
            TimerPhase.ACTIVE -> {
                if (step.bilateral && sideIndex == 0) {
                    playCue()
                    phase = TimerPhase.SWITCH
                    remainingSec = step.switchSeconds
                    phaseTotalSec = step.switchSeconds.coerceAtLeast(1)
                    isRunning = true
                } else if (currentSet < step.totalSets) {
                    playCue()
                    if (step.restSeconds > 0) {
                        phase = TimerPhase.REST
                        remainingSec = step.restSeconds
                        phaseTotalSec = step.restSeconds.coerceAtLeast(1)
                        isRunning = true
                    } else {
                        currentSet += 1
                        sideIndex = 0
                        remainingSec = step.durationSeconds
                        phaseTotalSec = step.durationSeconds.coerceAtLeast(1)
                    }
                } else {
                    playCue(isFinish = true)
                    nextStepOrFinish()
                }
            }
            TimerPhase.SWITCH -> {
                playCue()
                sideIndex = 1
                phase = TimerPhase.ACTIVE
                remainingSec = step.durationSeconds
                phaseTotalSec = step.durationSeconds.coerceAtLeast(1)
                isRunning = true
            }
            TimerPhase.REST -> {
                playCue()
                currentSet += 1
                sideIndex = 0
                phase = TimerPhase.ACTIVE
                remainingSec = step.durationSeconds
                phaseTotalSec = step.durationSeconds.coerceAtLeast(1)
                isRunning = step.type == WorkoutStepType.TIMED
            }
            TimerPhase.IDLE -> loadStep(currentIndex, autoStart = true)
            TimerPhase.COMPLETE -> loadStep(0, autoStart = true)
        }
    }

    LaunchedEffect(isRunning, phase, remainingSec, currentIndex, currentSet, sideIndex) {
        if (isRunning && (phase == TimerPhase.ACTIVE || phase == TimerPhase.SWITCH || phase == TimerPhase.REST)) {
            if (remainingSec > 0) {
                delay(1000L)
                remainingSec -= 1
            } else {
                advanceFlow()
            }
        }
    }

    val ringFraction = when {
        phase == TimerPhase.COMPLETE -> 1f
        phase == TimerPhase.IDLE -> 1f
        currentStep.type == WorkoutStepType.REPS && phase == TimerPhase.ACTIVE ->
            currentSet.toFloat() / currentStep.totalSets.coerceAtLeast(1)
        else -> (remainingSec.toFloat() / phaseTotalSec.coerceAtLeast(1)).coerceIn(0f, 1f)
    }
    val animatedRing by animateFloatAsState(
        targetValue = ringFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "workoutRing"
    )

    val phaseColor = when (phase) {
        TimerPhase.SWITCH -> AppColors.Water
        TimerPhase.REST -> AppColors.Meal
        TimerPhase.COMPLETE -> AppColors.Workout
        else -> accent
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Course switcher + sound toggle
        item {
            DarkCard(padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SegmentedMiniButton(
                            label = "실내 3단계",
                            selected = !isOutdoorCourse,
                            accent = AppColors.Workout,
                            onClick = { isOutdoorCourse = false },
                            testTag = "workout_course_indoor"
                        )
                        SegmentedMiniButton(
                            label = "야외 점프 대체",
                            selected = isOutdoorCourse,
                            accent = AppColors.Water,
                            onClick = { isOutdoorCourse = true },
                            testTag = "workout_course_outdoor"
                        )
                    }

                    IconButton(
                        onClick = { onToggleSound(!soundEnabled) },
                        modifier = Modifier.testTag("workout_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = if (soundEnabled) "효과음 켜짐" else "효과음 꺼짐",
                            tint = if (soundEnabled) AppColors.Workout else AppColors.TextDim,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Main Guide Graphic + Timer Card (#11151C)
        item {
            DarkCard(
                backgroundColor = AppColors.SurfaceTimer,
                borderColor = phaseColor.copy(alpha = 0.45f),
                padding = 18.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentStep.stageTitle,
                            color = phaseColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        val sideLabel = if (currentStep.bilateral) {
                            if (sideIndex == 0) " · 왼쪽" else " · 오른쪽"
                        } else ""
                        Text(
                            text = "세트 $currentSet/${currentStep.totalSets}$sideLabel",
                            color = AppColors.TextMuted,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when (phase) {
                            TimerPhase.SWITCH -> "반대쪽 자세로 전환"
                            TimerPhase.REST -> "잠깐 휴식 & 호흡 정리"
                            TimerPhase.COMPLETE -> "오늘 루틴 완료!"
                            else -> currentStep.name
                        },
                        style = AppType.Title1,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentStep.cue,
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Exercise-specific anime-style line-art pose guide (mirrored automatically on bilateral right side)
                    Box(
                        modifier = Modifier
                            .size(188.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(AppColors.SurfaceCard)
                            .border(1.dp, phaseColor.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        ExercisePoseGraphic(
                            pose = currentStep.pose,
                            contentDescriptionText = "${currentStep.name} 자세 가이드 그래픽",
                            mirrored = currentStep.bilateral && sideIndex == 1,
                            animated = true,
                            isActive = isRunning || phase == TimerPhase.IDLE || currentStep.type == WorkoutStepType.REPS,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 196.dp Ring Timer (12.dp stroke) + 38.sp monospace countdown
                    Box(
                        modifier = Modifier.size(196.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(196.dp)) {
                            val strokePx = 12.dp.toPx()
                            val inset = strokePx / 2f + 2f
                            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                            drawArc(
                                color = AppColors.Border,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = phaseColor,
                                startAngle = -90f,
                                sweepAngle = animatedRing * 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = phase.label,
                                color = phaseColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (currentStep.type == WorkoutStepType.REPS && phase == TimerPhase.ACTIVE) {
                                    currentStep.repsText
                                } else {
                                    val m = remainingSec / 60
                                    val s = remainingSec % 60
                                    String.format(Locale.US, "%02d:%02d", m, s)
                                },
                                fontSize = if (currentStep.type == WorkoutStepType.REPS && phase == TimerPhase.ACTIVE) 24.sp else 38.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = AppColors.TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStep.type == WorkoutStepType.REPS && phase == TimerPhase.ACTIVE) {
                            Button(
                                onClick = { advanceFlow() },
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp)
                                    .testTag("workout_reps_done_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppColors.Workout,
                                    contentColor = AppColors.BgRoot
                                )
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("세트 완료", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        } else {
                            Button(
                                onClick = {
                                    when (phase) {
                                        TimerPhase.IDLE -> loadStep(currentIndex, autoStart = true)
                                        TimerPhase.COMPLETE -> loadStep(0, autoStart = true)
                                        else -> isRunning = !isRunning
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("workout_play_pause_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = phaseColor,
                                    contentColor = AppColors.BgRoot
                                )
                            ) {
                                Icon(
                                    imageVector = when {
                                        phase == TimerPhase.COMPLETE -> Icons.Rounded.Replay
                                        isRunning -> Icons.Rounded.Pause
                                        else -> Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = when {
                                        phase == TimerPhase.COMPLETE -> "다시 시작"
                                        phase == TimerPhase.IDLE -> "시작"
                                        isRunning -> "일시정지"
                                        else -> "계속"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    remainingSec += 10
                                    phaseTotalSec = maxOf(phaseTotalSec, remainingSec)
                                },
                                modifier = Modifier
                                    .weight(0.85f)
                                    .height(48.dp)
                                    .testTag("workout_plus10_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("+10초", color = AppColors.TextPrimary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            }
                        }

                        OutlinedButton(
                            onClick = { advanceFlow() },
                            modifier = Modifier
                                .weight(0.95f)
                                .height(48.dp)
                                .testTag("workout_skip_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = AppColors.TextPrimary, modifier = Modifier.size(16.dp))
                            Text("건너뛰기", color = AppColors.TextPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Step list
        itemsIndexed(steps, key = { _, step -> step.id }) { idx, step ->
            val col = stageColor(step.stageIndex)
            val isCurrent = idx == currentIndex
            val isStageDone = when (step.stageIndex) {
                0 -> todayLog.outdoorSportDone
                1 -> todayLog.workoutStage1
                2 -> todayLog.workoutStage2
                3 -> todayLog.workoutStage3
                else -> false
            }

            DarkCard(
                modifier = Modifier
                    .testTag("workout_step_${step.id}")
                    .clickable { loadStep(idx, autoStart = false) },
                padding = 14.dp,
                borderColor = if (isCurrent) col.copy(alpha = 0.65f) else AppColors.Border,
                backgroundColor = if (isCurrent) col.copy(alpha = 0.10f) else AppColors.SurfaceCard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.SurfaceCard)
                            .border(1.dp, if (isCurrent) col.copy(alpha = 0.55f) else AppColors.Border, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        ExercisePoseGraphic(
                            pose = step.pose,
                            contentDescriptionText = "${step.name} 동작 미리보기",
                            animated = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${idx + 1}.",
                                color = col,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(text = step.name, style = AppType.Title3)
                        }
                        val detail = if (step.type == WorkoutStepType.REPS) {
                            "${step.repsText} × ${step.totalSets}세트"
                        } else {
                            val side = if (step.bilateral) "좌/우 각 " else ""
                            "${side}${step.durationSeconds}초 × ${step.totalSets}세트"
                        }
                        Text(text = detail, color = AppColors.TextMuted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                    if (isStageDone) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "단계 완료됨",
                            tint = col,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
