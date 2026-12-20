package com.example.data

enum class AppMode(
    val id: String,
    val label: String,
    val shortLabel: String,
    val periodNote: String,
    val sleepWindow: String,
    val sleepHoursLabel: String,
    val sleepHours: Float,
    val defaultWorkoutHour: Int,
    val defaultWorkoutMinute: Int,
    val bedStartHour: Int,
    val bedStartMinute: Int,
    val wakeHour: Int,
    val wakeMinute: Int
) {
    VACATION(
        id = "VACATION",
        label = "방학 기본 모드",
        shortLabel = "방학 기본",
        periodNote = "12/24 ~ 3월 초 (방과후 제외)",
        sleepWindow = "22:30–08:00",
        sleepHoursLabel = "9.5시간",
        sleepHours = 9.5f,
        defaultWorkoutHour = 16,
        defaultWorkoutMinute = 0,
        bedStartHour = 22,
        bedStartMinute = 30,
        wakeHour = 8,
        wakeMinute = 0
    ),
    AFTER_SCHOOL(
        id = "AFTER_SCHOOL",
        label = "방과후 모드",
        shortLabel = "방과후 (1월 3주)",
        periodNote = "1월 3주 학교 방과후 기간",
        sleepWindow = "22:00–07:00",
        sleepHoursLabel = "9.0시간",
        sleepHours = 9.0f,
        defaultWorkoutHour = 17,
        defaultWorkoutMinute = 0,
        bedStartHour = 22,
        bedStartMinute = 0,
        wakeHour = 7,
        wakeMinute = 0
    );

    companion object {
        fun fromId(id: String?): AppMode =
            entries.firstOrNull { it.id == id } ?: VACATION
    }
}

enum class ScheduleCategory(val label: String) {
    SLEEP("수면"),
    MEAL("식사"),
    STUDY("학업"),
    WORKOUT("운동"),
    REST("휴식")
}

data class ScheduleBlock(
    val id: String,
    val title: String,
    val subtitle: String,
    val startMinute: Int, // 0..1439
    val endMinute: Int,   // may exceed 1440 (wraps midnight) for unified sleep block
    val category: ScheduleCategory,
    val isUnifiedSleep: Boolean = false
) {
    val durationMinutes: Int
        get() = if (endMinute >= startMinute) endMinute - startMinute else (1440 - startMinute) + endMinute

    val timeRangeText: String
        get() = "${DateUtils.formatMinutes(startMinute)}–${DateUtils.formatMinutes(endMinute % 1440)}"

    val durationHoursText: String
        get() {
            val h = durationMinutes / 60f
            return if (h % 1f == 0f) "${h.toInt()}시간" else String.format("%.1f시간", h)
        }
}

enum class MealSlot(val label: String, val timeVacation: String, val timeAfterSchool: String) {
    BREAKFAST("아침", "08:15", "07:15"),
    LUNCH("점심", "12:30", "12:20"),
    SNACK("간식", "15:15", "16:20"),
    DINNER("저녁", "18:30", "18:30")
}

data class MealItem(
    val slot: MealSlot,
    val emoji: String,
    val title: String,
    val recipeNote: String,
    val tags: List<String>
)

data class DayMealPlan(
    val dayIndex: Int, // 0=월 .. 6=일
    val dayLabel: String,
    val meals: List<MealItem>
)

enum class WorkoutPose {
    JOG_IN_PLACE,
    JUMP_ROPE,
    HIGH_KNEES,
    SQUAT,
    LUNGE,
    PUSH_UP,
    PLANK,
    CALF_RAISE,
    DEAD_HANG,
    COBRA_POSE,
    CAT_COW,
    SIDE_STRETCH,
    HIP_FLEXOR_STRETCH,
    DYNAMIC_WARMUP,
    VOLLEYBALL_JUMP,
    COOLDOWN_STRETCH
}

enum class WorkoutStepType {
    TIMED,
    REPS
}

data class WorkoutStep(
    val id: String,
    val stageIndex: Int, // 1, 2, 3 (or 0 for outdoor jump course)
    val stageTitle: String,
    val name: String,
    val cue: String,
    val type: WorkoutStepType,
    val durationSeconds: Int,
    val repsText: String = "",
    val totalSets: Int = 1,
    val restSeconds: Int = 15,
    val bilateral: Boolean = false,
    val switchSeconds: Int = 6,
    val pose: WorkoutPose
)

enum class ReminderKind(
    val id: String,
    val requestCode: Int,
    val title: String,
    val bodyVacation: String,
    val bodyAfterSchool: String,
    val defaultHour: Int,
    val defaultMinute: Int,
    val defaultEnabled: Boolean
) {
    WORKOUT(
        id = "workout",
        requestCode = 1001,
        title = "Cresc · 성장 운동 시간",
        bodyVacation = "16:00 실내 3단계 루틴 또는 배구·농구 점프 코스를 시작해 보세요!",
        bodyAfterSchool = "17:00 방과후 성장 운동! 가벼운 줄넘기부터 시작해 볼까요?",
        defaultHour = 16,
        defaultMinute = 0,
        defaultEnabled = true
    ),
    BEDTIME_PREP_1(
        id = "bed_1",
        requestCode = 1002,
        title = "Cresc · 취침 준비 1차 알림",
        bodyVacation = "22:30 숙면을 위해 전자기기 조명을 낮추고 따뜻한 스트레칭을 준비하세요.",
        bodyAfterSchool = "22:00 숙면을 위해 책상 정리를 마치고 휴식 모드로 전환하세요.",
        defaultHour = 21,
        defaultMinute = 0,
        defaultEnabled = true
    ),
    BEDTIME_PREP_2(
        id = "bed_2",
        requestCode = 1003,
        title = "Cresc · 취침 준비 2차 알림",
        bodyVacation = "잠들기 45분 전! 조명 끄고 키 성장에 좋은 깊은 수면을 준비해 주세요.",
        bodyAfterSchool = "22:00 취침까지 15분! 양치와 침대 정리를 마무리하세요.",
        defaultHour = 21,
        defaultMinute = 45,
        defaultEnabled = true
    ),
    WATER(
        id = "water",
        requestCode = 1004,
        title = "Cresc · 수분 보충 체크",
        bodyVacation = "지금 물 한 컵 마시고 물 상자를 위로 쓸어 올려 기록해 보세요.",
        bodyAfterSchool = "방과후 수분 보충! 물 한 컵으로 컨디션을 채워 보세요.",
        defaultHour = 14,
        defaultMinute = 0,
        defaultEnabled = true
    ),
    SUPPLEMENT(
        id = "supplement",
        requestCode = 1005,
        title = "Cresc · 영양제 보조 체크",
        bodyVacation = "오늘의 성장 보조 영양제(텐텐·칼슘·비타민D 등) 챙겼나요?",
        bodyAfterSchool = "식후 영양제 보조 체크를 잊지 마세요!",
        defaultHour = 19,
        defaultMinute = 30,
        defaultEnabled = false
    );

    fun bodyFor(mode: AppMode): String =
        if (mode == AppMode.AFTER_SCHOOL) bodyAfterSchool else bodyVacation
}

data class ReminderSetting(
    val kind: ReminderKind,
    val enabled: Boolean = kind.defaultEnabled,
    val hour: Int = kind.defaultHour,
    val minute: Int = kind.defaultMinute
) {
    val timeText: String
        get() = String.format("%02d:%02d", hour, minute)
}

data class DayLog(
    val dateKey: String,
    val mealBreakfast: Boolean = false,
    val mealLunch: Boolean = false,
    val mealDinner: Boolean = false,
    val workoutStage1: Boolean = false,
    val workoutStage2: Boolean = false,
    val workoutStage3: Boolean = false,
    val outdoorSportDone: Boolean = false,
    val sleepPrepDone: Boolean = false,
    val supplementDone: Boolean = false,
    val waterMl: Int = 0
) {
    fun sleepPct(): Float = if (sleepPrepDone) 100f else 0f

    fun dietPct(waterGoalMl: Int): Float {
        val mealScore = (if (mealBreakfast) 25f else 0f) +
            (if (mealLunch) 25f else 0f) +
            (if (mealDinner) 25f else 0f)
        val goal = waterGoalMl.coerceAtLeast(100)
        val waterRatio = (waterMl.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
        return (mealScore + waterRatio * 25f).coerceIn(0f, 100f)
    }

    fun workoutPct(): Float {
        if (outdoorSportDone) return 100f
        val doneCount = (if (workoutStage1) 1 else 0) +
            (if (workoutStage2) 1 else 0) +
            (if (workoutStage3) 1 else 0)
        return (doneCount / 3f) * 100f
    }

    fun overallPct(waterGoalMl: Int): Int {
        val score = sleepPct() * 0.30f +
            dietPct(waterGoalMl) * 0.35f +
            workoutPct() * 0.35f
        return kotlin.math.round(score).toInt().coerceIn(0, 100)
    }

    val coreDoneCount: Int
        get() = (if (mealBreakfast) 1 else 0) +
            (if (mealLunch) 1 else 0) +
            (if (mealDinner) 1 else 0) +
            (if (workoutStage1) 1 else 0) +
            (if (workoutStage2) 1 else 0) +
            (if (workoutStage3) 1 else 0) +
            (if (sleepPrepDone) 1 else 0)
}

data class HeightEntry(
    val dateKey: String,
    val heightCm: Float,
    val postureMemo: String = "",
    val conditionNote: String = ""
)

data class AppState(
    val mode: AppMode = AppMode.VACATION,
    val waterGoalMl: Int = 2000,
    val waterSnapMl: Int = 100,
    val soundEnabled: Boolean = true,
    val logsByDate: Map<String, DayLog> = emptyMap(),
    val heightEntries: List<HeightEntry> = emptyList(),
    val reminders: Map<ReminderKind, ReminderSetting> = ReminderKind.entries.associateWith {
        ReminderSetting(it)
    },
    val githubRepo: String = "",
    val autoCheckUpdate: Boolean = true,
    val lastSyncedAtMillis: Long = System.currentTimeMillis()
) {
    fun todayLog(todayKey: String = DateUtils.todayKey()): DayLog =
        logsByDate[todayKey] ?: DayLog(dateKey = todayKey)
}

enum class CoreCheckKey(val label: String, val shortLabel: String) {
    BREAKFAST("아침 식사", "아침"),
    LUNCH("점심 식사", "점심"),
    DINNER("저녁 식사", "저녁"),
    WORKOUT_1("1단계 워밍업 & 줄넘기", "줄넘기"),
    WORKOUT_2("2단계 전신·코어 근력", "근력"),
    WORKOUT_3("3단계 척추·자세 스트레칭", "스트레칭"),
    SLEEP_PREP("취침 준비 루틴", "취침 준비"),
    SUPPLEMENT("영양제 보조 체크", "영양제");

    companion object {
        fun fromName(name: String?): CoreCheckKey? =
            entries.firstOrNull { it.name == name }
    }
}
