package com.example.data

object Plans {

    /**
     * Unified sleep block (22:30–08:00 for VACATION, 22:00–07:00 for AFTER_SCHOOL).
     * List/detail views display it as a single block; the donut chart splits across midnight only inside drawArc.
     */
    fun scheduleFor(mode: AppMode): List<ScheduleBlock> = when (mode) {
        AppMode.VACATION -> listOf(
            ScheduleBlock(
                id = "vac_sleep",
                title = "숙면 · 성장 호르몬 골든타임",
                subtitle = "22:30 취침 ~ 08:00 기상 (목표 9.5시간)",
                startMinute = 22 * 60 + 30,
                endMinute = 32 * 60, // 08:00 next day
                category = ScheduleCategory.SLEEP,
                isUnifiedSleep = true
            ),
            ScheduleBlock(
                id = "vac_morning",
                title = "기상 · 아침 식사 & 물 한 컵",
                subtitle = "요일별 순환 식단 + 스트레칭 3분",
                startMinute = 8 * 60,
                endMinute = 9 * 60,
                category = ScheduleCategory.MEAL
            ),
            ScheduleBlock(
                id = "vac_study_am",
                title = "오전 집중 학습",
                subtitle = "국·영·수 핵심 복습 및 독서",
                startMinute = 9 * 60,
                endMinute = 12 * 60,
                category = ScheduleCategory.STUDY
            ),
            ScheduleBlock(
                id = "vac_lunch",
                title = "점심 식사 & 짧은 휴식",
                subtitle = "단백질·칼슘 균형 한식",
                startMinute = 12 * 60,
                endMinute = 13 * 60 + 30,
                category = ScheduleCategory.MEAL
            ),
            ScheduleBlock(
                id = "vac_study_pm",
                title = "오후 학습 · 자기계발",
                subtitle = "방학 과제 및 오답 정리",
                startMinute = 13 * 60 + 30,
                endMinute = 15 * 60,
                category = ScheduleCategory.STUDY
            ),
            ScheduleBlock(
                id = "vac_snack",
                title = "간식 & 수분 보충",
                subtitle = "운동 전 에너지 충전",
                startMinute = 15 * 60,
                endMinute = 16 * 60,
                category = ScheduleCategory.MEAL
            ),
            ScheduleBlock(
                id = "vac_workout",
                title = "성장 운동 3단계 루틴",
                subtitle = "줄넘기 · 하체 근력 · 척추 스트레칭 (야외 대체 가능)",
                startMinute = 16 * 60,
                endMinute = 17 * 60,
                category = ScheduleCategory.WORKOUT
            ),
            ScheduleBlock(
                id = "vac_free_pm",
                title = "샤워 · 자유 휴식",
                subtitle = "가벼운 취미 및 수분 보충",
                startMinute = 17 * 60,
                endMinute = 18 * 60 + 30,
                category = ScheduleCategory.REST
            ),
            ScheduleBlock(
                id = "vac_dinner",
                title = "저녁 식사 & 영양제 체크",
                subtitle = "소화 편한 고단백 저녁",
                startMinute = 18 * 60 + 30,
                endMinute = 19 * 60 + 30,
                category = ScheduleCategory.MEAL
            ),
            ScheduleBlock(
                id = "vac_free_eve",
                title = "저녁 자유 · 가족 시간",
                subtitle = "마음 편한 휴식과 일기 정리",
                startMinute = 19 * 60 + 30,
                endMinute = 21 * 60 + 30,
                category = ScheduleCategory.REST
            ),
            ScheduleBlock(
                id = "vac_winddown",
                title = "취침 준비 루틴",
                subtitle = "21:00/21:45 알림 · 화면 OFF · 허리 펴기",
                startMinute = 21 * 60 + 30,
                endMinute = 22 * 60 + 30,
                category = ScheduleCategory.REST
            )
        )

        AppMode.AFTER_SCHOOL -> listOf(
            ScheduleBlock(
                id = "as_sleep",
                title = "숙면 · 방과후 회복 수면",
                subtitle = "22:00 취침 ~ 07:00 기상 (목표 9.0시간)",
                startMinute = 22 * 60,
                endMinute = 31 * 60, // 07:00 next day
                category = ScheduleCategory.SLEEP,
                isUnifiedSleep = true
            ),
            ScheduleBlock(
                id = "as_morning",
                title = "기상 · 고정 간편 아침",
                subtitle = "계란간장밥 + 바나나 + 우유",
                startMinute = 7 * 60,
                endMinute = 8 * 60,
                category = ScheduleCategory.MEAL
            ),
            ScheduleBlock(
                id = "as_school",
                title = "학교 수업 · 정규 일정",
                subtitle = "쉬는 시간 스트레칭 & 물 마시기",
                startMinute = 8 * 60,
                endMinute = 12 * 60 + 20,
                category = ScheduleCategory.STUDY
            ),
            ScheduleBlock(
                id = "as_lunch",
                title = "학교 급식 · 점심 시간",
                subtitle = "단백질 반찬과 채소 골고루",
                startMinute = 12 * 60 + 20,
                endMinute = 13 * 60 + 20,
                category = ScheduleCategory.MEAL
            ),
            ScheduleBlock(
                id = "as_afterschool",
                title = "1월 3주 방과후 활동",
                subtitle = "방과후 수업 및 하교",
                startMinute = 13 * 60 + 20,
                endMinute = 16 * 60 + 20,
                category = ScheduleCategory.STUDY
            ),
            ScheduleBlock(
                id = "as_snack",
                title = "하교 간식 & 환복",
                subtitle = "운동 전 가벼운 간식과 수분 충전",
                startMinute = 16 * 60 + 20,
                endMinute = 17 * 60,
                category = ScheduleCategory.MEAL
            ),
            ScheduleBlock(
                id = "as_workout",
                title = "성장 운동 3단계 루틴",
                subtitle = "17:00 방과후 알림 연동 · 자세 교정 집중",
                startMinute = 17 * 60,
                endMinute = 18 * 60,
                category = ScheduleCategory.WORKOUT
            ),
            ScheduleBlock(
                id = "as_dinner",
                title = "저녁 식사 & 영양제 체크",
                subtitle = "샤워 후 든든한 회복 저녁",
                startMinute = 18 * 60,
                endMinute = 19 * 60 + 15,
                category = ScheduleCategory.MEAL
            ),
            ScheduleBlock(
                id = "as_study_eve",
                title = "저녁 복습 · 내일 준비",
                subtitle = "숙제 마무리 및 가방 챙기기",
                startMinute = 19 * 60 + 15,
                endMinute = 20 * 60 + 30,
                category = ScheduleCategory.STUDY
            ),
            ScheduleBlock(
                id = "as_winddown",
                title = "자유 휴식 & 취침 준비",
                subtitle = "21:00/21:45 알림 · 조명 낮추기",
                startMinute = 20 * 60 + 30,
                endMinute = 22 * 60,
                category = ScheduleCategory.REST
            )
        )
    }

    fun isMinuteInside(minute: Int, block: ScheduleBlock): Boolean {
        return if (block.endMinute > 1440) {
            minute >= block.startMinute || minute < (block.endMinute % 1440)
        } else {
            minute in block.startMinute until block.endMinute
        }
    }

    fun currentBlock(mode: AppMode, minuteOfDay: Int): ScheduleBlock {
        val list = scheduleFor(mode)
        return list.firstOrNull { isMinuteInside(minuteOfDay, it) } ?: list.first()
    }

    fun nextBlock(mode: AppMode, current: ScheduleBlock): ScheduleBlock {
        val list = scheduleFor(mode)
        val idx = list.indexOfFirst { it.id == current.id }
        return if (idx >= 0) list[(idx + 1) % list.size] else list.first()
    }

    fun elapsedMinutesInBlock(minuteOfDay: Int, block: ScheduleBlock): Int {
        return if (block.endMinute > 1440) {
            if (minuteOfDay >= block.startMinute) minuteOfDay - block.startMinute
            else (1440 - block.startMinute) + minuteOfDay
        } else {
            (minuteOfDay - block.startMinute).coerceIn(0, block.durationMinutes)
        }
    }

    fun remainingMinutesInBlock(minuteOfDay: Int, block: ScheduleBlock): Int {
        val elapsed = elapsedMinutesInBlock(minuteOfDay, block)
        return (block.durationMinutes - elapsed).coerceAtLeast(0)
    }

    fun blockProgress(minuteOfDay: Int, secondOfMinute: Int, block: ScheduleBlock): Float {
        val totalSec = (block.durationMinutes * 60).coerceAtLeast(1)
        val elapsedSec = elapsedMinutesInBlock(minuteOfDay, block) * 60 + secondOfMinute
        return (elapsedSec.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Exact milliseconds remaining until the end of the current schedule block (at :00.000).
     */
    fun remainingMillisInBlock(
        mode: AppMode,
        now: java.util.Calendar = java.util.Calendar.getInstance()
    ): Long {
        val minuteOfDay = DateUtils.currentMinuteOfDay(now)
        val current = currentBlock(mode, minuteOfDay)
        val endMinWrapped = current.endMinute % 1440
        val target = (now.clone() as java.util.Calendar).apply {
            set(java.util.Calendar.HOUR_OF_DAY, endMinWrapped / 60)
            set(java.util.Calendar.MINUTE, endMinWrapped % 60)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (target.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
    }

    /**
     * Returns epoch millis of the next schedule block boundary (1 second past end of current block).
     */
    fun nextBoundaryTriggerMillis(
        mode: AppMode,
        now: java.util.Calendar = java.util.Calendar.getInstance()
    ): Long {
        return now.timeInMillis + remainingMillisInBlock(mode, now) + 1000L
    }

    val afterSchoolFixedBreakfast = MealItem(
        slot = MealSlot.BREAKFAST,
        emoji = "🍳",
        title = "계란간장밥 + 바나나 + 우유",
        recipeNote = "1월 3주 방과후 고정 간편 아침 · 5분 완성 고단백·칼슘 조합",
        tags = listOf("단백질", "칼슘", "비타민D")
    )

    val weeklyDietPlan: List<DayMealPlan> = listOf(
        DayMealPlan(
            0, "월", listOf(
                MealItem(MealSlot.BREAKFAST, "🥣", "오트밀 요거트볼 & 삶은 달걀", "그릭요거트, 블루베리, 견과류 한 줌", listOf("단백질", "칼슘")),
                MealItem(MealSlot.LUNCH, "🍲", "소고기 미역국 & 잡곡밥", "두부조림, 시금치나물 곁들임", listOf("단백질", "아연", "칼슘")),
                MealItem(MealSlot.SNACK, "🥛", "우유 200ml & 아몬드", "오후 운동 45분 전 에너지 보충", listOf("칼슘", "마그네슘")),
                MealItem(MealSlot.DINNER, "🐟", "연어구이 & 브로콜리 볶음", "현미밥 반 공기, 맑은 콩나물국", listOf("오메가3", "비타민D", "단백질"))
            )
        ),
        DayMealPlan(
            1, "화", listOf(
                MealItem(MealSlot.BREAKFAST, "🥪", "에그치즈 통밀 토스트 & 우유", "슬라이스 치즈 1장, 사과 반 개", listOf("단백질", "칼슘")),
                MealItem(MealSlot.LUNCH, "🍗", "닭가슴살 카레덮밥", "당근·브로콜리 듬뿍, 김치", listOf("단백질", "아연")),
                MealItem(MealSlot.SNACK, "🍌", "바나나 & 플레인 요거트", "근육 경련 예방과 장 건강", listOf("마그네슘", "칼슘")),
                MealItem(MealSlot.DINNER, "🥘", "순두부 계란찌개 & 멸치볶음", "잡곡밥, 구운 김", listOf("칼슘", "단백질"))
            )
        ),
        DayMealPlan(
            2, "수", listOf(
                MealItem(MealSlot.BREAKFAST, "🍚", "계란간장밥 & 김", "따뜻한 우유 한 컵 곁들임", listOf("단백질", "칼슘", "비타민D")),
                MealItem(MealSlot.LUNCH, "🥩", "돼지불고기 & 쌈채소", "된장국, 현미잡곡밥", listOf("단백질", "아연")),
                MealItem(MealSlot.SNACK, "🧀", "스트링치즈 & 귤 2개", "비타민C로 칼슘 흡수 돕기", listOf("칼슘", "비타민D")),
                MealItem(MealSlot.DINNER, "🍤", "새우 두부 청경채 볶음", "가벼운 밥 반 공기, 미소국", listOf("단백질", "오메가3", "칼슘"))
            )
        ),
        DayMealPlan(
            3, "목", listOf(
                MealItem(MealSlot.BREAKFAST, "🥞", "바나나 오트 팬케이크", "우유 200ml, 삶은 달걀 1개", listOf("단백질", "마그네슘")),
                MealItem(MealSlot.LUNCH, "🐟", "고등어구이 & 시금치된장국", "잡곡밥, 계란말이", listOf("오메가3", "비타민D", "칼슘")),
                MealItem(MealSlot.SNACK, "🥜", "고구마 & 두유 한 팩", "포만감 높은 성장 간식", listOf("마그네슘", "단백질")),
                MealItem(MealSlot.DINNER, "🍲", "소고기 버섯전골", "팽이버섯·배추·두부 듬뿍", listOf("단백질", "아연", "비타민D"))
            )
        ),
        DayMealPlan(
            4, "금", listOf(
                MealItem(MealSlot.BREAKFAST, "🍳", "스크램블 에그 & 방울토마토", "통밀빵 1장, 치즈, 우유", listOf("단백질", "칼슘")),
                MealItem(MealSlot.LUNCH, "🍚", "소고기 채소 비빔밥", "반숙 달걀프라이, 멸치볶음", listOf("단백질", "아연", "칼슘")),
                MealItem(MealSlot.SNACK, "🥝", "키위 & 그릭요거트", "비타민과 유산균 보충", listOf("칼슘", "마그네슘")),
                MealItem(MealSlot.DINNER, "🍗", "오븐 닭다리살 스테이크", "구운 아스파라거스, 감자", listOf("단백질", "아연"))
            )
        ),
        DayMealPlan(
            5, "토", listOf(
                MealItem(MealSlot.BREAKFAST, "🍜", "떡만두국 (달걀 지단 듬뿍)", "사골 육수 기반 칼슘 한 그릇", listOf("단백질", "칼슘")),
                MealItem(MealSlot.LUNCH, "🍣", "연어 아보카도 포케 덮밥", "완두콩, 오이, 김 가루", listOf("오메가3", "비타민D", "마그네슘")),
                MealItem(MealSlot.SNACK, "🥛", "딸기 바나나 우유 스무디", "설탕 없이 생과일 블렌딩", listOf("칼슘", "비타민D")),
                MealItem(MealSlot.DINNER, "🥩", "소고기 안심구이 & 버섯", "마늘·브로콜리 곁들임", listOf("단백질", "아연"))
            )
        ),
        DayMealPlan(
            6, "일", listOf(
                MealItem(MealSlot.BREAKFAST, "🥗", "치킨 샐러드 & 삶은 달걀", "우유 한 컵, 통밀 롤빵", listOf("단백질", "칼슘")),
                MealItem(MealSlot.LUNCH, "🍝", "해산물 토마토 파스타", "새우·오징어·시금치 추가", listOf("단백질", "오메가3")),
                MealItem(MealSlot.SNACK, "🍎", "사과 슬라이스 & 땅콩버터", "건강한 지방과 식이섬유", listOf("마그네슘")),
                MealItem(MealSlot.DINNER, "🍲", "두부 청국장찌개 & 잔멸치볶음", "편안한 일요일 회복 저녁", listOf("칼슘", "단백질", "비타민D"))
            )
        )
    )

    val indoorWorkoutSteps: List<WorkoutStep> = listOf(
        // Stage 1: Warm-up & Jump Rope (~8 min)
        WorkoutStep(
            id = "s1_jog",
            stageIndex = 1,
            stageTitle = "1단계 · 워밍업 & 줄넘기",
            name = "제자리 뛰기",
            cue = "어깨 힘을 빼고 발앞꿈치로 가볍게 리듬을 타며 몸을 데워요.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 90,
            totalSets = 1,
            restSeconds = 15,
            pose = WorkoutPose.JOG_IN_PLACE
        ),
        WorkoutStep(
            id = "s1_rope",
            stageIndex = 1,
            stageTitle = "1단계 · 워밍업 & 줄넘기",
            name = "양발 리듬 줄넘기",
            cue = "무릎을 살짝 구부리고 수직으로 일정하게 뛰어 성장판에 적당한 자극을 줍니다.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 120,
            totalSets = 2,
            restSeconds = 30,
            pose = WorkoutPose.JUMP_ROPE
        ),
        WorkoutStep(
            id = "s1_highknee",
            stageIndex = 1,
            stageTitle = "1단계 · 워밍업 & 줄넘기",
            name = "하이니 스킵",
            cue = "무릎을 골반 높이까지 경쾌하게 끌어올리며 팔을 자연스럽게 흔드세요.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 60,
            totalSets = 1,
            restSeconds = 20,
            pose = WorkoutPose.HIGH_KNEES
        ),
        // Stage 2: Full body & Core (~14 min)
        WorkoutStep(
            id = "s2_squat",
            stageIndex = 2,
            stageTitle = "2단계 · 전신·코어 근력",
            name = "맨몸 스쿼트",
            cue = "허리를 곧게 펴고 엉덩이를 뒤로 빼며 천천히 앉았다가 발뒤꿈치로 밀어 일어납니다.",
            type = WorkoutStepType.REPS,
            durationSeconds = 0,
            repsText = "15회",
            totalSets = 3,
            restSeconds = 30,
            pose = WorkoutPose.SQUAT
        ),
        WorkoutStep(
            id = "s2_lunge",
            stageIndex = 2,
            stageTitle = "2단계 · 전신·코어 근력",
            name = "교차 런지",
            cue = "상체를 세우고 앞무릎이 발끝을 넘지 않게 내려가 좌우 균형을 잡아요.",
            type = WorkoutStepType.REPS,
            durationSeconds = 0,
            repsText = "좌우 각 10회",
            totalSets = 2,
            restSeconds = 30,
            pose = WorkoutPose.LUNGE
        ),
        WorkoutStep(
            id = "s2_pushup",
            stageIndex = 2,
            stageTitle = "2단계 · 전신·코어 근력",
            name = "팔 굽혀펴기",
            cue = "손을 어깨너비보다 살짝 넓게 짚고 몸을 일직선으로 유지한 채 내려갔다가 힘차게 밀어 올리세요. (무릎 대고 해도 좋아요!)",
            type = WorkoutStepType.REPS,
            durationSeconds = 0,
            repsText = "10회",
            totalSets = 2,
            restSeconds = 30,
            pose = WorkoutPose.PUSH_UP
        ),
        WorkoutStep(
            id = "s2_plank",
            stageIndex = 2,
            stageTitle = "2단계 · 전신·코어 근력",
            name = "코어 플랭크",
            cue = "머리부터 발뒤꿈치까지 일직선을 유지하고 복부에 단단히 힘을 주세요.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 45,
            totalSets = 2,
            restSeconds = 25,
            pose = WorkoutPose.PLANK
        ),
        WorkoutStep(
            id = "s2_calf",
            stageIndex = 2,
            stageTitle = "2단계 · 전신·코어 근력",
            name = "카프 레이즈",
            cue = "뒤꿈치를 최대한 높이 들었다가 1초 버티고 천천히 내려옵니다.",
            type = WorkoutStepType.REPS,
            durationSeconds = 0,
            repsText = "20회",
            totalSets = 2,
            restSeconds = 20,
            pose = WorkoutPose.CALF_RAISE
        ),
        // Stage 3: Spine & Posture Stretching (~10 min)
        WorkoutStep(
            id = "s3_hang",
            stageIndex = 3,
            stageTitle = "3단계 · 척추/자세 교정 스트레칭",
            name = "철봉 / 문틀 매달리기",
            cue = "어깨 힘을 빼고 척추 마디마디가 아래로 길게 늘어나는 느낌에 집중하세요.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 30,
            totalSets = 2,
            restSeconds = 20,
            pose = WorkoutPose.DEAD_HANG
        ),
        WorkoutStep(
            id = "s3_cobra",
            stageIndex = 3,
            stageTitle = "3단계 · 척추/자세 교정 스트레칭",
            name = "코브라 자세",
            cue = "어깨가 귀에서 멀어지게 내리고 가슴을 부드럽게 열어 시선을 대각선 위로 둡니다.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 45,
            totalSets = 2,
            restSeconds = 15,
            pose = WorkoutPose.COBRA_POSE
        ),
        WorkoutStep(
            id = "s3_catcow",
            stageIndex = 3,
            stageTitle = "3단계 · 척추/자세 교정 스트레칭",
            name = "고양이-소 자세",
            cue = "호흡을 마시며 허리를 아래로, 내쉬며 등을 둥글게 말아 척추를 풀어줘요.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 60,
            totalSets = 1,
            restSeconds = 10,
            pose = WorkoutPose.CAT_COW
        ),
        WorkoutStep(
            id = "s3_side",
            stageIndex = 3,
            stageTitle = "3단계 · 척추/자세 교정 스트레칭",
            name = "측면 옆구리 스트레칭",
            cue = "골반을 고정한 채 한쪽 팔을 귀 옆으로 길게 뻗어 옆구리를 늘립니다.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 30,
            totalSets = 1,
            restSeconds = 10,
            bilateral = true,
            switchSeconds = 6,
            pose = WorkoutPose.SIDE_STRETCH
        ),
        WorkoutStep(
            id = "s3_hipflex",
            stageIndex = 3,
            stageTitle = "3단계 · 척추/자세 교정 스트레칭",
            name = "장요근·허벅지 앞 스트레칭",
            cue = "골반을 살짝 앞으로 말며 앞쪽 허벅지와 고관절을 시원하게 펴 주세요.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 30,
            totalSets = 1,
            restSeconds = 0,
            bilateral = true,
            switchSeconds = 6,
            pose = WorkoutPose.HIP_FLEXOR_STRETCH
        )
    )

    val outdoorJumpSteps: List<WorkoutStep> = listOf(
        WorkoutStep(
            id = "out_warmup",
            stageIndex = 0,
            stageTitle = "야외 점프 대체 코스",
            name = "동적 스트레칭",
            cue = "발목·무릎·고관절·어깨를 크게 돌려 점프 착지 부상을 예방하세요.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 300,
            totalSets = 1,
            restSeconds = 20,
            pose = WorkoutPose.DYNAMIC_WARMUP
        ),
        WorkoutStep(
            id = "out_jump",
            stageIndex = 0,
            stageTitle = "야외 점프 대체 코스",
            name = "배구 스파이크 · 농구 리바운드 점프",
            cue = "양팔을 크게 스윙해 최고점을 터치하고 무릎으로 부드럽게 착지하세요.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 1800,
            totalSets = 1,
            restSeconds = 20,
            pose = WorkoutPose.VOLLEYBALL_JUMP
        ),
        WorkoutStep(
            id = "out_cooldown",
            stageIndex = 0,
            stageTitle = "야외 점프 대체 코스",
            name = "쿨다운 스트레칭",
            cue = "종아리·허벅지·척추를 천천히 늘리며 심박수를 안정시킵니다.",
            type = WorkoutStepType.TIMED,
            durationSeconds = 180,
            totalSets = 1,
            restSeconds = 0,
            pose = WorkoutPose.COOLDOWN_STRETCH
        )
    )
}
