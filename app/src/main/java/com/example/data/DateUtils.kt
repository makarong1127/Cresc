package com.example.data

import java.util.Calendar
import java.util.Locale

object DateUtils {
    private val weekdayKorean = arrayOf("일", "월", "화", "수", "목", "금", "토")

    fun todayKey(now: Calendar = Calendar.getInstance()): String {
        val y = now.get(Calendar.YEAR)
        val m = now.get(Calendar.MONTH) + 1
        val d = now.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun koreanFullDate(now: Calendar = Calendar.getInstance()): String {
        val y = now.get(Calendar.YEAR)
        val m = now.get(Calendar.MONTH) + 1
        val d = now.get(Calendar.DAY_OF_MONTH)
        val w = weekdayKorean[(now.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
        return "${y}년 ${m}월 ${d}일 ($w)"
    }

    fun shortDate(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return dateKey
        return "${parts[1].toIntOrNull() ?: 1}/${parts[2].toIntOrNull() ?: 1}"
    }

    /** 0=월 .. 6=일 */
    fun todayMondayIndex(now: Calendar = Calendar.getInstance()): Int {
        return when (now.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun currentMinuteOfDay(now: Calendar = Calendar.getInstance()): Int =
        now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

    fun currentSecondOfMinute(now: Calendar = Calendar.getInstance()): Int =
        now.get(Calendar.SECOND)

    fun formatMinutes(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val h = wrapped / 60
        val m = wrapped % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun formatTimeWithSeconds(now: Calendar = Calendar.getInstance()): String {
        val h = now.get(Calendar.HOUR_OF_DAY)
        val m = now.get(Calendar.MINUTE)
        val s = now.get(Calendar.SECOND)
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun formatRemainingMinutes(remainingMinutes: Int): String {
        val safe = remainingMinutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return when {
            h > 0 && m > 0 -> "${h}시간 ${m}분 남음"
            h > 0 -> "${h}시간 남음"
            m > 0 -> "${m}분 남음"
            else -> "곧 종료"
        }
    }

    fun countdownTo(targetHour: Int, targetMinute: Int, now: Calendar = Calendar.getInstance()): String {
        val currentSec = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)
        var targetSec = targetHour * 3600 + targetMinute * 60
        if (targetSec <= currentSec) targetSec += 86400
        val diff = targetSec - currentSec
        val h = diff / 3600
        val m = (diff % 3600) / 60
        return when {
            h > 0 && m > 0 -> "${h}시간 ${m}분 남음"
            h > 0 -> "${h}시간 남음"
            m > 0 -> "${m}분 남음"
            else -> "곧 시작"
        }
    }

    fun currentMonthDays(): List<CalendarCell> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
        val leadingEmpty = firstDayOfWeek - 1
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val today = Calendar.getInstance()
        val isCurrentMonth = today.get(Calendar.YEAR) == year && (today.get(Calendar.MONTH) + 1) == month
        val todayDom = today.get(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<CalendarCell>()
        repeat(leadingEmpty) {
            cells.add(CalendarCell(day = 0, dateKey = "", isToday = false))
        }
        for (day in 1..maxDay) {
            val key = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
            cells.add(CalendarCell(day = day, dateKey = key, isToday = isCurrentMonth && day == todayDom))
        }
        return cells
    }

    fun currentMonthTitle(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}년 ${cal.get(Calendar.MONTH) + 1}월"
    }

    fun formatMl(ml: Int): String = String.format(Locale.US, "%,dml", ml)
}

data class CalendarCell(
    val day: Int,
    val dateKey: String,
    val isToday: Boolean
)
