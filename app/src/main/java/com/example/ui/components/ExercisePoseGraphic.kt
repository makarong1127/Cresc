package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.data.WorkoutPose
import kotlin.math.PI
import kotlin.math.sin

private val CardBg = Color(0xFF181C24)
private val NeonGreen = Color(0xFF4ADE80)
private val NeonBlue = Color(0xFF38BDF8)

fun poseDrawableRes(pose: WorkoutPose): Int = when (pose) {
    WorkoutPose.JOG_IN_PLACE -> R.drawable.img_pose_jog
    WorkoutPose.JUMP_ROPE -> R.drawable.img_workout_jumprope
    WorkoutPose.HIGH_KNEES -> R.drawable.img_pose_highknees
    WorkoutPose.SQUAT -> R.drawable.img_workout_squat
    WorkoutPose.LUNGE -> R.drawable.img_pose_lunge
    WorkoutPose.PUSH_UP -> R.drawable.img_pose_pushup
    WorkoutPose.PLANK -> R.drawable.img_pose_plank
    WorkoutPose.CALF_RAISE -> R.drawable.img_pose_calfraise
    WorkoutPose.DEAD_HANG -> R.drawable.img_pose_hang
    WorkoutPose.COBRA_POSE -> R.drawable.img_workout_stretch
    WorkoutPose.CAT_COW -> R.drawable.img_pose_catcow
    WorkoutPose.SIDE_STRETCH -> R.drawable.img_pose_side
    WorkoutPose.HIP_FLEXOR_STRETCH -> R.drawable.img_pose_hipflex
    WorkoutPose.DYNAMIC_WARMUP -> R.drawable.img_pose_warmup
    WorkoutPose.VOLLEYBALL_JUMP -> R.drawable.img_workout_jump
    WorkoutPose.COOLDOWN_STRETCH -> R.drawable.img_pose_cooldown
}

/**
 * Displays the unified anime-style ponytail girl line-art illustration matching EVERY exercise name,
 * enhanced with smooth physics-matched motion animations & subtle neon energy overlays.
 * - Uses `scale >= 1.07f` inside `clipToBounds()` so edges never reveal seams during bounce/sway.
 * - Flips smoothly via `mirrored` for bilateral left/right stretches.
 */
@Composable
fun ExercisePoseGraphic(
    pose: WorkoutPose,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    mirrored: Boolean = false,
    animated: Boolean = true,
    isActive: Boolean = true
) {
    Box(
        modifier = modifier
            .background(CardBg)
            .clipToBounds()
            .semantics { contentDescription = contentDescriptionText },
        contentAlignment = Alignment.Center
    ) {
        if (!animated) {
            Image(
                painter = painterResource(id = poseDrawableRes(pose)),
                contentDescription = contentDescriptionText,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = if (mirrored) -1f else 1f
                    }
            )
            return@Box
        }

        // Smooth animated crossfade + micro scale when changing exercise or switching left/right side
        AnimatedContent(
            targetState = pose to mirrored,
            transitionSpec = {
                (fadeIn(tween(260)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260))) togetherWith
                    (fadeOut(tween(180)) + scaleOut(targetScale = 1.04f, animationSpec = tween(180)))
            },
            label = "poseTransition"
        ) { (currentPose, currentMirrored) ->
            AnimatedCharacterFrame(
                pose = currentPose,
                mirrored = currentMirrored,
                isActive = isActive,
                contentDescriptionText = contentDescriptionText
            )
        }
    }
}

@Composable
private fun AnimatedCharacterFrame(
    pose: WorkoutPose,
    mirrored: Boolean,
    isActive: Boolean,
    contentDescriptionText: String
) {
    val inf = rememberInfiniteTransition(label = "charMotion_${pose.name}")

    // Base cycle duration matched to real exercise cadence
    val cycleMs = when {
        !isActive -> 2800
        pose == WorkoutPose.JUMP_ROPE -> 560
        pose == WorkoutPose.JOG_IN_PLACE -> 580
        pose == WorkoutPose.HIGH_KNEES -> 520
        pose == WorkoutPose.VOLLEYBALL_JUMP -> 1150
        pose == WorkoutPose.SQUAT -> 1700
        pose == WorkoutPose.PUSH_UP -> 1650
        pose == WorkoutPose.LUNGE -> 1850
        pose == WorkoutPose.CALF_RAISE -> 1450
        pose == WorkoutPose.DYNAMIC_WARMUP -> 1500
        pose == WorkoutPose.DEAD_HANG -> 2400
        pose == WorkoutPose.CAT_COW -> 2600
        pose == WorkoutPose.COBRA_POSE -> 2800
        pose == WorkoutPose.COOLDOWN_STRETCH -> 3000
        pose == WorkoutPose.PLANK -> 2200
        else -> 2300
    }

    val motion by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "motion"
    )

    val sweep by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    // Smooth energy factor (full motion while active, calm breathing while paused)
    val amp = if (isActive) 1f else 0.28f
    val mirrorSign = if (mirrored) -1f else 1f
    val sine = sin(motion * PI).toFloat() // 0 -> 1 -> 0 smooth pulse
    val wave = (motion - 0.5f) * 2f      // -1 -> 1 centered sway

    // Compute per-exercise physics transform
    val baseScale = 1.09f
    var tx = 0f
    var ty = 0f
    var rotZ = 0f
    var sx = baseScale
    var sy = baseScale
    var pivot = TransformOrigin.Center

    when (pose) {
        WorkoutPose.JUMP_ROPE -> {
            // Crisp vertical jump bounce with landing squash & mid-air stretch
            ty = -motion * 22f * amp
            val squash = (0.5f - motion) * 0.045f * amp
            sx = baseScale + squash
            sy = baseScale - squash
            pivot = TransformOrigin(0.5f, 0.85f)
        }
        WorkoutPose.JOG_IN_PLACE -> {
            // Light upbeat jog bounce & slight side tilt
            ty = -sine * 16f * amp
            rotZ = wave * 2.2f * amp
            sx = baseScale + (0.5f - sine) * 0.02f * amp
            sy = baseScale - (0.5f - sine) * 0.02f * amp
        }
        WorkoutPose.HIGH_KNEES -> {
            // Energetic higher skip bounce + dynamic lean
            ty = -motion * 24f * amp
            rotZ = wave * 3.0f * amp
            sx = baseScale
            sy = baseScale + motion * 0.03f * amp
        }
        WorkoutPose.VOLLEYBALL_JUMP -> {
            // Explosive leap arc with hang-time feel
            val arc = sin(motion * PI * 0.85f).toFloat()
            ty = -arc * 30f * amp
            rotZ = -arc * 2.5f * amp
            sx = baseScale - arc * 0.02f * amp
            sy = baseScale + arc * 0.045f * amp
            pivot = TransformOrigin(0.5f, 0.9f)
        }
        WorkoutPose.SQUAT -> {
            // Controlled squat depth dip
            ty = motion * 18f * amp
            sx = baseScale + motion * 0.025f * amp
            sy = baseScale - motion * 0.035f * amp
            pivot = TransformOrigin(0.5f, 0.85f)
        }
        WorkoutPose.LUNGE -> {
            // Controlled forward/downward lunge pulse
            ty = motion * 15f * amp
            tx = motion * 6f * amp * mirrorSign
            pivot = TransformOrigin(0.5f, 0.88f)
        }
        WorkoutPose.CALF_RAISE -> {
            // Slow rise onto tiptoes + hold
            ty = -motion * 18f * amp
            sy = baseScale + motion * 0.03f * amp
            pivot = TransformOrigin(0.5f, 0.92f)
        }
        WorkoutPose.DEAD_HANG -> {
            // Gentle pendulum sway pivoted right from the overhead pull-up bar!
            pivot = TransformOrigin(0.5f, 0.12f)
            rotZ = wave * 3.2f * amp
            sy = baseScale + sine * 0.028f * amp
        }
        WorkoutPose.COBRA_POSE -> {
            // Calm deep chest expansion breathing wave
            pivot = TransformOrigin(0.5f, 0.80f)
            sy = baseScale + motion * 0.035f * amp
            ty = -motion * 6f * amp
        }
        WorkoutPose.CAT_COW -> {
            // Rhythmic spinal wave dip/arch
            pivot = TransformOrigin(0.5f, 0.78f)
            sy = baseScale + wave * 0.04f * amp
            rotZ = wave * 1.8f * amp
        }
        WorkoutPose.SIDE_STRETCH -> {
            // Graceful side-bend lean pivoted at hips
            pivot = TransformOrigin(0.5f, 0.78f)
            rotZ = (-motion * 4.0f) * amp * mirrorSign
            tx = -motion * 6f * amp * mirrorSign
        }
        WorkoutPose.HIP_FLEXOR_STRETCH -> {
            // Gentle forward hip-opening press
            pivot = TransformOrigin(0.5f, 0.86f)
            tx = motion * 10f * amp * mirrorSign
            ty = motion * 4f * amp
        }
        WorkoutPose.DYNAMIC_WARMUP -> {
            // Upbeat warm-up bounce & twist
            ty = -sine * 10f * amp
            rotZ = wave * 2.5f * amp
            sx = baseScale + sine * 0.02f * amp
        }
        WorkoutPose.COOLDOWN_STRETCH -> {
            // Serene tall overhead breathing reach
            pivot = TransformOrigin(0.5f, 0.90f)
            sy = baseScale + motion * 0.032f * amp
            ty = -motion * 7f * amp
        }
        WorkoutPose.PUSH_UP -> {
            // Smooth toe-pivoted chest dip & push-up cycle
            pivot = TransformOrigin(0.84f, 0.78f)
            rotZ = -motion * 4.2f * amp
            ty = motion * 12f * amp
            sy = baseScale - motion * 0.018f * amp
        }
        WorkoutPose.PLANK -> {
            // Rock-solid core hold with subtle breathing
            sy = baseScale + motion * 0.015f * amp
            ty = -motion * 2.5f * amp
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle radial neon energy halo behind character
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowColor = when (pose) {
                WorkoutPose.JOG_IN_PLACE,
                WorkoutPose.JUMP_ROPE,
                WorkoutPose.HIGH_KNEES,
                WorkoutPose.VOLLEYBALL_JUMP -> NeonGreen
                WorkoutPose.PUSH_UP,
                WorkoutPose.PLANK,
                WorkoutPose.DEAD_HANG -> NeonBlue
                else -> Color(0xFF2DD4BF)
            }
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = (0.05f + sine * 0.06f) * amp),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.52f),
                    radius = size.minDimension * 0.62f
                )
            )
        }

        // Exact unified anime ponytail girl artwork with physics-matched animation
        Image(
            painter = painterResource(id = poseDrawableRes(pose)),
            contentDescription = contentDescriptionText,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = pivot
                    translationX = tx
                    translationY = ty
                    rotationZ = rotZ
                    scaleX = sx * mirrorSign
                    scaleY = sy
                }
        )

        // Subtle live neon motion overlay accent (pulse glow / alignment scan / floor shadow)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (pose) {
                WorkoutPose.JUMP_ROPE,
                WorkoutPose.JOG_IN_PLACE,
                WorkoutPose.HIGH_KNEES,
                WorkoutPose.VOLLEYBALL_JUMP -> {
                    // Expanding/shrinking energy ring on the floor synchronized with jump height
                    val floorFactor = 1f - motion * 0.35f * amp
                    drawOval(
                        color = NeonBlue.copy(alpha = (0.28f - motion * 0.14f).coerceAtLeast(0.06f)),
                        topLeft = Offset(w * (0.5f - 0.24f * floorFactor), h * 0.90f),
                        size = androidx.compose.ui.geometry.Size(w * 0.48f * floorFactor, h * 0.045f)
                    )
                }
                WorkoutPose.PUSH_UP -> {
                    // Pulsing sky-blue chest-drive guide dot moving vertically at hands/chest
                    val dotY = h * (0.48f + motion * 0.14f)
                    drawCircle(
                        color = NeonBlue.copy(alpha = 0.72f * amp),
                        radius = w * 0.018f,
                        center = Offset(w * 0.24f, dotY)
                    )
                }
                WorkoutPose.PLANK -> {
                    // Scanning sky-blue pulse dot traveling along the straight spine alignment line
                    val dotX = w * (0.38f + sweep * 0.48f)
                    val dotY = h * (0.41f + sweep * 0.14f)
                    drawCircle(
                        color = NeonBlue.copy(alpha = 0.70f * amp),
                        radius = w * 0.018f,
                        center = Offset(dotX, dotY)
                    )
                }
                WorkoutPose.DYNAMIC_WARMUP -> {
                    // Soft subtle pulsing border arc hinting dynamic energy
                    drawArc(
                        color = NeonBlue.copy(alpha = 0.22f * amp),
                        startAngle = sweep * 360f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(w * 0.05f, h * 0.05f),
                        size = androidx.compose.ui.geometry.Size(w * 0.90f, h * 0.90f),
                        style = Stroke(
                            width = 2.5f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )
                    )
                }
                else -> {
                    // Soft rising/falling calm breath glow rim at bottom
                    val rimAlpha = (0.10f + sine * 0.12f) * amp
                    drawLine(
                        color = NeonGreen.copy(alpha = rimAlpha),
                        start = Offset(w * 0.22f, h * 0.93f),
                        end = Offset(w * 0.78f, h * 0.93f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
