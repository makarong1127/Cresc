package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import androidx.glance.appwidget.updateAll
import com.example.data.RoutineRepository
import kotlin.math.PI
import kotlin.math.sin

object WidgetUpdater {

    suspend fun updateAllWidgets(context: Context) {
        val appCtx = context.applicationContext
        runCatching { SummaryWidget().updateAll(appCtx) }
        runCatching { QuickCheckWidget().updateAll(appCtx) }
        runCatching { NowScheduleWidget.forceUpdateAll(appCtx) }
        runCatching {
            val mode = RoutineRepository(appCtx).getSnapshot().mode
            ScheduleWidgetScheduler.scheduleNext(appCtx, mode)
        }
    }

    fun isPinSupported(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = AppWidgetManager.getInstance(context)
            mgr.isRequestPinAppWidgetSupported
        } else {
            false
        }
    }

    fun requestPinSummary(context: Context): Boolean {
        return requestPin(context, SummaryWidgetReceiver::class.java)
    }

    fun requestPinQuickCheck(context: Context): Boolean {
        return requestPin(context, QuickCheckWidgetReceiver::class.java)
    }

    fun requestPinNowSchedule(context: Context): Boolean {
        return requestPin(context, NowScheduleWidgetReceiver::class.java)
    }

    private fun requestPin(context: Context, receiverClass: Class<*>): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val mgr = AppWidgetManager.getInstance(context)
        if (!mgr.isRequestPinAppWidgetSupported) return false
        val provider = ComponentName(context, receiverClass)
        return mgr.requestPinAppWidget(provider, null, null)
    }

    /**
     * Renders a static water-level Bitmap for SummaryWidget (no buttons, safe margins,
     * clamped text scale so launchers with aggressive DPI/font scaling never clip).
     */
    fun renderMiniWaterBitmap(
        fraction: Float,
        sizePx: Int = 276,
        cornerRadius: Float = 52f
    ): Bitmap {
        val safeFraction = fraction.coerceIn(0f, 1f)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = sizePx.toFloat()
        val h = sizePx.toFloat()

        val clipPath = Path().apply {
            addRoundRect(RectF(2f, 2f, w - 2f, h - 2f), cornerRadius, cornerRadius, Path.Direction.CW)
        }

        // Background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0B0E14.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawPath(clipPath, bgPaint)

        // Clipped wave layers
        canvas.save()
        canvas.clipPath(clipPath)

        val levelY = h * (1f - safeFraction * 0.90f - 0.04f)
        val steps = 48

        if (safeFraction > 0.01f) {
            // Secondary wave
            val backWave = Path().apply {
                moveTo(0f, h)
                for (i in 0..steps) {
                    val x = (i.toFloat() / steps) * w
                    val y = levelY + sin((i.toDouble() / steps) * 2.0 * PI + 1.2).toFloat() * 10f
                    lineTo(x, y)
                }
                lineTo(w, h)
                close()
            }
            val backPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x880284C7.toInt()
                style = Paint.Style.FILL
            }
            canvas.drawPath(backWave, backPaint)

            // Primary wave
            val frontWave = Path().apply {
                moveTo(0f, h)
                for (i in 0..steps) {
                    val x = (i.toFloat() / steps) * w
                    val y = levelY + 5f + sin((i.toDouble() / steps) * 2.0 * PI).toFloat() * 11f
                    lineTo(x, y)
                }
                lineTo(w, h)
                close()
            }
            val frontPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, levelY, 0f, h,
                    0xE638BDF8.toInt(),
                    0xEB0369A1.toInt(),
                    Shader.TileMode.CLAMP
                )
                style = Paint.Style.FILL
            }
            canvas.drawPath(frontWave, frontPaint)
        }

        // Centered clamped percentage text
        val pctLabel = "${kotlin.math.round(safeFraction * 100f).toInt()}%"
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF1F5F9.toInt()
            textSize = (w * 0.21f).coerceIn(36f, 64f) // Clamped against DPI distortion
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setShadowLayer(8f, 0f, 3f, 0xCC000000.toInt())
        }
        val fm = textPaint.fontMetrics
        val textY = (h / 2f) - (fm.descent + fm.ascent) / 2f
        canvas.drawText(pctLabel, w / 2f, textY, textPaint)

        canvas.restore()

        // Border stroke
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (safeFraction > 0.01f) 0x8038BDF8.toInt() else 0xFF262C38.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawPath(clipPath, borderPaint)

        return bitmap
    }

    /**
     * Renders a crisp rounded horizontal progress bar Bitmap for NowScheduleWidget.
     */
    fun renderScheduleProgressBitmap(
        progress: Float,
        accentColorInt: Int,
        widthPx: Int = 520,
        heightPx: Int = 20
    ): Bitmap {
        val safeProgress = progress.coerceIn(0f, 1f)
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()
        val r = h / 2f

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1E242E.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(0f, 0f, w, h), r, r, trackPaint)

        if (safeProgress > 0.01f) {
            val fillWidth = (w * safeProgress).coerceAtLeast(h)
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColorInt
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(0f, 0f, fillWidth, h), r, r, fillPaint)
        }

        return bitmap
    }
}
