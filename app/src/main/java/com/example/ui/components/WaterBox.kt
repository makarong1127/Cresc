package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.ui.theme.AppColors
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive drag-only water box with dual sine waves.
 * STRICT RULE:
 * - NO +/- buttons inside WaterBox.
 * - NO top drag handle icon/bar inside WaterBox.
 * - Decoupled local dragFraction during dragging; persists to DataStore ONLY on drag release/cancel.
 */
@Composable
fun WaterBox(
    waterMl: Int,
    goalMl: Int,
    snapMl: Int,
    onCommitWaterMl: (Int) -> Unit,
    onSelectGoal: (Int) -> Unit,
    onSelectSnap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeGoal = goalMl.coerceAtLeast(100)
    val safeSnap = snapMl.coerceAtLeast(50)
    val storedFraction = (waterMl.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(storedFraction) }

    val displayFraction = if (isDragging) dragFraction else storedFraction
    val displayMl = if (isDragging) {
        snapToIncrement((dragFraction * safeGoal).roundToInt(), safeSnap, safeGoal)
    } else {
        waterMl
    }

    val infiniteTransition = rememberInfiniteTransition(label = "waterWaves")
    val phasePrimary by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phasePrimary"
    )
    val phaseSecondary by infiniteTransition.animateFloat(
        initialValue = (2f * PI).toFloat(),
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phaseSecondary"
    )

    val boxShape = RoundedCornerShape(26.dp)
    val borderColor = if (isDragging) AppColors.Water.copy(alpha = 0.80f) else AppColors.Border

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "오늘 수분 섭취",
                color = AppColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isDragging) "손을 떼면 저장" else "위아래로 쓸어 조절",
                color = if (isDragging) AppColors.Water else AppColors.TextMuted,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(boxShape)
                .background(AppColors.WaterBoxBg)
                .border(1.dp, borderColor, boxShape)
                .testTag("water_drag_box")
                .semantics {
                    contentDescription = "물 섭취량 ${DateUtils.formatMl(displayMl)} / ${DateUtils.formatMl(safeGoal)}. 상하 드래그로 조절"
                }
                .pointerInput(safeGoal, safeSnap, storedFraction) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val boxHeight = size.height.toFloat().coerceAtLeast(1f)
                        isDragging = true
                        dragFraction = (1f - (down.position.y / boxHeight)).coerceIn(0f, 1f)
                        down.consume()

                        var latestFraction = dragFraction
                        val completed = verticalDrag(down.id) { change ->
                            val deltaY = change.positionChange().y
                            val newFrac = (1f - (change.position.y / boxHeight)).coerceIn(0f, 1f)
                            latestFraction = if (kotlin.math.abs(deltaY) > 0f) newFrac else latestFraction
                            dragFraction = latestFraction
                            change.consume()
                        }

                        // Persist snapped value on drag release or cancel (never spam DataStore mid-drag)
                        val committedMl = snapToIncrement(
                            (latestFraction * safeGoal).roundToInt(),
                            safeSnap,
                            safeGoal
                        )
                        isDragging = false
                        if (completed || latestFraction != storedFraction) {
                            onCommitWaterMl(committedMl)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Dual sine animated water waves
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val levelY = h * (1f - displayFraction * 0.92f - 0.02f)
                val samples = 60

                // Subtle horizontal depth grid lines
                for (q in 1..3) {
                    val gy = h * (q / 4f)
                    drawLine(
                        color = AppColors.Border.copy(alpha = 0.35f),
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1f
                    )
                }

                if (displayFraction > 0.005f) {
                    // Back wave
                    val backPath = Path().apply {
                        moveTo(0f, h)
                        for (i in 0..samples) {
                            val t = i.toFloat() / samples
                            val x = t * w
                            val y = levelY + sin((t * 2f * PI + phaseSecondary).toDouble()).toFloat() * 10f
                            lineTo(x, y)
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(path = backPath, color = AppColors.WaterBackWave)

                    // Front wave
                    val frontPath = Path().apply {
                        moveTo(0f, h)
                        for (i in 0..samples) {
                            val t = i.toFloat() / samples
                            val x = t * w
                            val y = levelY + 4f + sin((t * 2f * PI + phasePrimary).toDouble()).toFloat() * 12f
                            lineTo(x, y)
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = frontPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                AppColors.Water.copy(alpha = 0.90f),
                                AppColors.WaterDeep.copy(alpha = 0.92f)
                            ),
                            startY = levelY,
                            endY = h
                        )
                    )
                }
            }

            // Center readout (no handle bar, no +/- buttons)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${DateUtils.formatMl(displayMl)} / ${DateUtils.formatMl(safeGoal)}",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = AppColors.TextPrimary,
                        shadow = Shadow(
                            color = Color(0xCC000000),
                            offset = Offset(0f, 2f),
                            blurRadius = 8f
                        )
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${(displayFraction * 100f).roundToInt()}% 달성",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary,
                        shadow = Shadow(
                            color = Color(0xCC000000),
                            offset = Offset(0f, 1f),
                            blurRadius = 6f
                        )
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Goal & snap selector capsules
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "목표", color = AppColors.TextMuted, fontSize = 12.sp)
                SegmentedMiniButton(
                    label = "1,500ml",
                    selected = safeGoal == 1500,
                    accent = AppColors.Water,
                    onClick = { onSelectGoal(1500) },
                    testTag = "water_goal_1500"
                )
                SegmentedMiniButton(
                    label = "2,000ml",
                    selected = safeGoal == 2000,
                    accent = AppColors.Water,
                    onClick = { onSelectGoal(2000) },
                    testTag = "water_goal_2000"
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "단위", color = AppColors.TextMuted, fontSize = 12.sp)
                SegmentedMiniButton(
                    label = "50",
                    selected = safeSnap == 50,
                    accent = AppColors.Rest,
                    onClick = { onSelectSnap(50) },
                    testTag = "water_snap_50"
                )
                SegmentedMiniButton(
                    label = "100",
                    selected = safeSnap == 100,
                    accent = AppColors.Rest,
                    onClick = { onSelectSnap(100) },
                    testTag = "water_snap_100"
                )
            }
        }
    }
}

private fun snapToIncrement(rawMl: Int, snapMl: Int, goalMl: Int): Int {
    val snapped = ((rawMl.toFloat() / snapMl.toFloat()).roundToInt()) * snapMl
    return snapped.coerceIn(0, goalMl)
}
