# Cresc (키움 루틴) · 프로젝트 계획서 & 디자인 시스템 통합본 (v2.3)

서비스 워커/PWA 없이 **진짜 Android 바탕화면 위젯 2종**과 **정확한 로컬 알림**, **15종 운동 고유 통일 캐릭터 애니메이션 가이드**를 포함한 순수 Android 네이티브 프로젝트입니다.  
*(기존 가제/저장소 맥락: `키움 루틴` / `VacationHeightGrowthPlaner` → 앱 브랜딩 `Cresc` 전환 완료)*

---

## 1. 핵심 기능 및 아키텍처 개요

- **브랜딩 & 아이콘**: 앱 이름 `Cresc`(라틴어 *crescere* 기반), 1번 시안(Crescendo Line: 딥 블랙 배경 `#090E12`, 퍼플→민트→그린 그라데이션 상승 곡선) 적응형 아이콘(`ic_launcher_foreground` `66dp` 안전 영역 / `cresc_icon_fg.png` / `ic_launcher_background` + 5밀도 PNG/원형 아이콘)
- **공통 블랙모드 테마**: `#0B0D10 ~ #12151B` 배경, `#181C24` 카드, `#262C38` 테두리, 포인트 컬러(수면 `#A78BFA` · 식단 `#FB923C` · 공부 `#60A5FA` · 운동 `#4ADE80` · 휴식 `#2DD4BF` · 물 `#38BDF8` / `#0369A1` · 경고 `#F43F5E`)
- **상단 모드 전환**: 방학 기본 모드(`22:30–08:00`, 운동 알림 `16:00`) / 1월 3주 방과후 모드(`22:00–07:00`, 운동 알림 `17:00`) — 시간표·간편 아침·알림 시간·홈 위젯 동시 갱신
- **5개 화면**: 오늘 홈(통합 게이지 + 드래그형 물결 물 상자 + 체크리스트 + 알림 요약), 24시간 원형 시간표, 7일 식단, 운동·자동 가이드 타이머(**15종 운동 전용 통일 캐릭터 애니메이션**), 위젯·기록
- **진짜 홈 화면 위젯 (Jetpack Glance `1.1.1`)**:
  - **요약 위젯 (`SummaryWidget`)**: 달성률(%), 현재 모드, 수면 목표, 버튼 없이 **정적 물 수위 그래픽(`Bitmap`)과 수치만 표시**
  - **빠른 체크 위젯 (`QuickCheckWidget`)**: 바탕화면에서 직접 체크하면 공유 `DataStore`가 갱신되고 앱·두 위젯이 즉시 동기화
- **로컬 알림 (`AlarmManager`)**: 운동 리마인더(기본 `16:00` / 방과후 `17:00`), 취침 준비(`21:00`, `21:45`), 물/영양제 보조 알림, Android 12+ `canScheduleExactAlarms()` 안전 폴백, 재부팅 후 자동 재등록(`BootReceiver`)
- **백업/복원**: Android 파일 저장소(SAF)로 JSON 내보내기·불러오기 및 확인 모달 기반 전체 초기화

---

## 2. 상단 모드 전환 시스템 (App Mode Switcher)

| 모드 구분 | `VACATION` (방학 기본 모드) | `AFTER_SCHOOL` (1월 3주 방과후 모드) |
| :--- | :--- | :--- |
| **적용 기간** | 12/24 ~ 3월 초 (방과후 제외 전 기간) | 1월 3주 학교 방과후 일정 적용 기간 |
| **수면 목표** | `22:30 – 08:00` (목표 수면 **9.5시간**) | `22:00 – 07:00` (목표 수면 **9.0시간**) |
| **운동 알림** | 매일 **16:00** (기본 알림) | 매일 **17:00** (방과후 일정 고려) |
| **아침 식단** | 요일별 순환 식단 (`08:15`) | **고정 간편 아침** (`07:15` - 계란간장밥 + 바나나 + 우유) |
| **시간표** | 24시간 방학 자율 생활계획표 | 24시간 학교/방과후 생활계획표 |

---

## 3. 색상 팔레트 & 타이포그래피 규격

### 3.1 배경·표면·테두리·텍스트 토큰

| 토큰명 | Hex 코드 | 설명 / 적용 영역 |
| :--- | :--- | :--- |
| `BgRoot` | `#0B0D10` | 최상위 앱 전체 배경, 달력 셀 기본 배경, 위젯 배경 |
| `BgElevated` | `#12151B` | 모드 전환 바 배경, 요일 탭 배경, 바텀 내비게이션, 보조 컨테이너 |
| `SurfaceCard` | `#181C24` | 메인 카드 기본 배경 (`DarkCard`), 운동 캐릭터 일러스트 배경 |
| `SurfaceTimer` | `#11151C` | *(추가)* 운동 타이머 메인 가이드 카드 배경 |
| `SurfaceHover` | `#1E242E` | 카드/버튼 터치 피드백 호버 색상, 스낵바 배경 |
| `WaterBoxBg` | `#0B0E14` | *(추가)* 물 섭취 드래그 상자 내부 배경 |
| `Border` | `#262C38` | 카드·구분선·입력창 기본 `1.dp` 테두리 |
| `BorderStrong` | `#363E4F` | 체크박스 해제 상태, 강조 컨테이너 테두리 |
| `TextPrimary` | `#F1F5F9` | 메인 타이틀, 강조 수치(%), 주요 메시지 |
| `TextSecondary` | `#CBD5E1` | 서브 타이틀, 항목 본문 |
| `TextMuted` | `#94A3B8` | 카테고리 라벨, 설명글, 단위 |
| `TextDim` | `#64748B` | 비활성 텍스트, 완료 체크리스트, 취소선 |

### 3.2 루틴 포인트 컬러 토큰

| 라벨 | 토큰명 | Hex 코드 | 알파 응용 (Background / Border) |
| :--- | :--- | :--- | :--- |
| **수면 (Sleep)** | `Sleep` | `#A78BFA` (Purple) | `0.14f` 배경 / `0.45f` 테두리 |
| **식단 (Meal)** | `Meal` | `#FB923C` (Orange) | `0.12f` 배경 / `0.40f` 테두리 |
| **공부 (Study)** | `Study` | `#60A5FA` (Blue) | `0.20f` 배경 |
| **운동 (Workout)** | `Workout` | `#4ADE80` (Green) | `0.14f` 배경 / `0.45f` 테두리 |
| **휴식 (Rest)** | `Rest` | `#2DD4BF` (Mint) | `0.20f` 배경 |
| **수분 (Water)** | `Water` | `#38BDF8` (Sky Blue) | Wave Gradient Top, 캐릭터 모션 화살표/소품 |
| **수분 딥 (WaterDeep)** | `WaterDeep` | `#0369A1` (Ocean Blue) | Wave Gradient Bottom |
| **위험/경고 (Danger)** | `Danger` | `#F43F5E` (Pink Red) | 전체 삭제 확인 버튼 |

### 3.3 타이포그래피 규격

- **기본 폰트**: Android 시스템 기본 샌세리프 (`FontFamily.Default`)
- **수치/시간 폰트**: 모노스페이스 (`FontFamily.Monospace`) — 달성률 %, 시간(`00:00`), 용량(`ml`), 키(`cm`)
- **크기/두께 가이드**:
  - **Display Large**: `38.sp` / Bold / Monospace — 운동 타이머 대형 카운트다운
  - **Display Medium**: `36.sp` / Bold / Monospace — 위젯 미리보기 대형 수치
  - **Heading 1**: `26.sp` / Bold / Monospace — 오늘 성장 달성률 대형 링 중앙
  - **Heading 2**: `24.sp` / Bold / Monospace — 물 섭취량 박스 중앙 수치
  - **Title 1**: `18.sp` / Bold — 상단 탑바 브랜드명 (`Cresc`)
  - **Title 2**: `16.sp` / Bold — 각 카드 메인 타이틀
  - **Title 3**: `15.sp` / Bold — 식단·운동 세부 항목 타이틀
  - **Body 1**: `14.sp` / Medium — 체크리스트·본문
  - **Body 2**: `13.sp` / Normal — 설명글·입력창
  - **Caption**: `12.sp` / Normal or Medium — 서브 라벨·모드 정보·단축 시간
  - **Micro**: `11.sp ~ 10.sp` — 하단 탭 바·달력·칩

---

## 4. 공통 컴포넌트 & 앱 프레임 구조

```text
+-------------------------------------------------------+
| Top Bar (54dp) : [• Cresc]       [2026년 12월 20일 (일)] |
| HorizontalDivider (#262C38)                           |
+-------------------------------------------------------+
| Mode Toggle Bar (방학 기본 모드 | 방과후 모드)           |
+-------------------------------------------------------+
|                                                       |
|                    [ 탭별 화면 콘텐츠 ]                 |
|                                                       |
+-------------------------------------------------------+
| HorizontalDivider (#262C38)                           |
| Bottom Bar (64dp): [홈] [시간표] [식단] [운동] [위젯]   |
+-------------------------------------------------------+
```

- **메인 다크 카드 (`DarkCard`)**: `RoundedCornerShape(24.dp)`, 패딩 `18.dp`, 배경 `#181C24`, 테두리 `1.dp #262C38`
- **상단 모드 전환 바 (`ModeToggleBar`)**: 외곽 `#12151B`, `16.dp` 라운딩, `1.dp #262C38`, 패딩 `4.dp`. 선택 시 활성 색(`Meal` / `Sleep`) `alpha = 0.2f`, 하단 안내 `"${periodNote} · 취침 ${sleepWindow}"`
- **세그먼트 미니 버튼 (`SegmentedMiniButton`)**: `10.dp` 라운딩, 최소 터치 영역 `48.dp` 보장, 선택 시 Accent `alpha = 0.2f`
- **탑바 / 바텀바**: 탑바 `54.dp` (`Cresc` + 한국어 날짜 + 퍼플→민트→그린 포인트 도트), 바텀바 `64.dp` (5탭 균등 분배, 활성 `#4ADE80`, 비활성 `#64748B`, `navigationBarsPadding()` 적용)

---

## 5. 5개 화면별 상세 기능 & 레이아웃 스펙

### 5.1 [오늘 홈] (`HomeScreen`)

- **통합 성장 달성률 공식 (`overallPct`)**:
  - `sleepPct`: 취침 준비 루틴 체크 여부 (`100%` 또는 `0%`)
  - `dietPct`: 아침/점심/저녁 3끼 체크 비율(각 `25%`) + 물 섭취량 달성률(`25%`)
  - `workoutPct`: 실내 3단계 완료 비율(각 `33.3%`) 또는 야외 대체 스포츠 완료 시 `100%`
  - `overallPct = round(sleepPct * 0.30 + dietPct * 0.35 + workoutPct * 0.35)`
- **통합 링 게이지 (`OverallRingGauge`)**: `128.dp` Canvas, 트랙 `11.dp #262C38`, `-90°` 회전 + `Brush.sweepGradient(listOf(Sleep, Meal, Workout, Sleep))` + `StrokeCap.Round`. 우측 3종 프로그레스(`수면`, `식단 · 물`, `운동 · 자세`, 높이 `8.dp`, 라운딩 `4.dp`).
- **물 섭취 드래그 상자 (`WaterBox`)**: 높이 `230.dp`, 라운딩 `26.dp`, 배경 `#0B0E14`, 테두리 `1.dp` (`#262C38` / 드래그 시 `#38BDF8` `0.8f`).
  - 후면 물결: `sin(2π + phaseSecondary) * 10f` (`#880284C7`)
  - 전면 물결: `sin(2π + phasePrimary) * 12f` (`verticalGradient(Water 0.9f -> WaterDeep 0.92f)`)
  - 중앙 수치: `1,500ml / 2,000ml` (`24.sp` Bold Monospace White + Drop Shadow)
  - 목표(`1,500ml` / `2,000ml`) 및 스냅(`50ml` / `100ml`) 캡슐 선택
  - **상태 분리 규칙**: 드래그 중에는 로컬 `dragFraction` (`0f..1f`)만 갱신하고 `onDragEnd`/`onDragCancel` 시점에만 스냅 후 `DataStore` 저장.
- **체크리스트 & 알림 요약**: 핵심 7종(`24.dp`, `8.dp` 라운딩, 완료 시 취소선) + 야외 배구·농구 점프 대체 완료 토글 + 보조 1종(텐텐 등 영양제 `20.dp`, `6.dp` 라운딩, Mint `#2DD4BF`) + 남은 시간 카운트다운.

### 5.2 [24시간 원형 시간표] (`ScheduleScreen`)

- **도넛 차트**: 높이 `280.dp` / Canvas `270.dp`, 두께 `34.dp`(선택 시 `40.dp`).
  - 숙면 통합: `22:30–08:00` / `22:00–07:00`을 리스트/상세 모델에서 단일 블록으로 병합하고, 도넛 차트 `drawArc` 내부만 자정 분할.
  - 시계 숫자: `0, 3, 6, 9, 12, 15, 18, 21`시 Monospace `11.sp` / 주요 시각(`0, 6, 12, 18`) `12.sp` 볼드 위계 분리. `angle = -90f + hour * 15f`, `Paint.Align.CENTER`, `baselineY = centerY - (fm.descent + fm.ascent) / 2f`.
  - 실시간 바늘: 현재 시각(`0~1440`분) 기준 `3.dp` 흰색 바늘.
- **5개 카테고리**: 수면(`#A78BFA`), 식사(`#FB923C`), 학업/학교(`#60A5FA`), 운동/자세(`#4ADE80`), 휴식/자유(`#2DD4BF`).
- **배분 칩 & 타임라인**: `16.dp` 라운딩 칩(`X.X시간`), `18.dp` 높이 비율 가로 바, `"지금"` 뱃지.

### 5.3 [7일 식단표] (`DietScreen`)

- **방과후 고정 간편 아침 배너**: `AFTER_SCHOOL` 모드 시 핀 고정(`Meal` `0.12f` 배경 / `0.40f` 테두리, `"1월 3주 방과후 · 고정 간편 아침"` — `"계란간장밥 + 바나나 + 우유"`).
- **7일 4끼 식단**: 아침/점심/간식/저녁 레시피, 영양소 태그(`단백질`, `칼슘`, `비타민D`, `아연`, `마그네슘`, `오메가3`), `42.dp` 이모지 타일.
- **뷰 전환**: 요일별(Daily) / 주간 전체(Weekly) + 영양제 보조 체크.

### 5.4 [운동·자동 가이드 타이머] (`WorkoutScreen`) *(v2.3 대규모 업그레이드)*

- **실내 3단계 성장 루틴 (12종)**:
  - 1단계 워밍업 & 줄넘기(약 8분 / `#4ADE80`): 제자리 뛰기(90초), 양발 리듬 줄넘기(120초 × 2세트), 하이니 스킵(60초)
  - 2단계 하체·코어 근력(약 12분 / `#60A5FA`): 맨몸 스쿼트(15회 × 3세트), 교차 런지(좌우 각 10회 × 2세트), 코어 플랭크(45초 × 2세트), 카프 레이즈(20회 × 2세트)
  - 3단계 척추/자세 교정 스트레칭(약 10분 / `#2DD4BF`): 철봉/문틀 매달리기(30초 × 2세트), 코브라 자세(45초 × 2세트), 고양이-소 자세(60초), 측면 옆구리 스트레칭(좌/우 30초 + 6초 전환), 장요근·허벅지 앞 스트레칭(좌/우 30초 + 6초 전환)
- **야외 배구·농구 점프 대체 코스 (3종)**: 동적 스트레칭(5분) → 배구 스파이크·농구 리바운드 점프(30분) → 쿨다운 스트레칭(3분).
- **자세 가이드 그래픽 & 애니메이션 사양 (`ExercisePoseGraphic.kt`)**:
  - 기존 4종 공용 그래픽에서 **전체 15종 운동 각각의 명칭과 1:1 일치하는 전용 포니테일 여성 캐릭터 라인 아트**(`#181C24` 배경, 화이트 윤곽선, 네온 그린 `#4ADE80` 의상/머리끈/운동화, 스카이 블루 `#38BDF8` 모션 화살표 & 소품, 워터마크 제거 `512×512` PNG)로 100% 통일.
  - **메인 가이드 뷰**: `188.dp` 라운드 카드 내 GPU 가속 물리 기반 애니메이션(`graphicsLayer`, 이음새 방지 `baseScale = 1.09f` + `clipToBounds()`).
  - **목록 썸네일**: 하단 운동 단계 리스트 각 카드에 `48.dp` 고유 동작 미리보기 썸네일 표시.
  - **전환·반전·상태 연동**: 운동 변경 및 좌↔우 전환 시 `AnimatedContent` 페이드/스케일 트랜지션, `bilateral` 동작(측면 옆구리·장요근) 오른쪽 전환 시 자동 좌우 반전(`scaleX = -1f`), 타이머 일시정지 시 `amp = 0.28f` 차분한 호흡 모션으로 자동 감속.

| 코스/단계 | 운동명 | `WorkoutPose` | Drawable 리소스 | 애니메이션 & 네온 오버레이 |
| :--- | :--- | :--- | :--- | :--- |
| 실내 1단계 | 제자리 뛰기 | `JOG_IN_PLACE` | `img_pose_jog.png` | 경쾌한 상하 조깅 바운스 · 좌우 틸트 · 바닥 리듬 링 |
| 실내 1단계 | 양발 리듬 줄넘기 | `JUMP_ROPE` | `img_workout_jumprope.png` | 빠른 수직 점프 바운스 · 착지 스쿼시&스트레치 · 바닥 링 |
| 실내 1단계 | 하이니 스킵 | `HIGH_KNEES` | `img_pose_highknees.png` | 높은 무릎 드라이브 바운스 · 역동적 기울기 · 바닥 링 |
| 실내 2단계 | 맨몸 스쿼트 | `SQUAT` | `img_workout_squat.png` | 하강/상승 스쿼트 깊이 · 하중 스쿼시 · 하단 호흡 글로우 |
| 실내 2단계 | 교차 런지 | `LUNGE` | `img_pose_lunge.png` | 하강 런지 딥 · 미세 전진 밸런스 · 하단 호흡 글로우 |
| 실내 2단계 | 코어 플랭크 | `PLANK` | `img_pose_plank.png` | 고정 코어 미세 호흡 · 등 정렬선 스캔 빔 도트 |
| 실내 2단계 | 카프 레이즈 | `CALF_RAISE` | `img_pose_calfraise.png` | 까치발 상승 리프트 · 정점 유지 호흡 · 하단 글로우 |
| 실내 3단계 | 철봉 / 문틀 매달리기 | `DEAD_HANG` | `img_pose_hang.png` | 상단 철봉(`0.5f, 0.12f`) 기준 진자 스윙 · 척추 이완 신장 |
| 실내 3단계 | 코브라 자세 | `COBRA_POSE` | `img_workout_stretch.png` | 가슴 확장 느린 호흡 파동 · 상체 미세 리프트 |
| 실내 3단계 | 고양이-소 자세 | `CAT_COW` | `img_pose_catcow.png` | 척추 아치/이완 리듬 웨이브 · 부드러운 틸트 |
| 실내 3단계 | 측면 옆구리 스트레칭 | `SIDE_STRETCH` | `img_pose_side.png` | 골반 축 측면 기울기 · **좌→우 자동 반전(`mirrored`)** |
| 실내 3단계 | 장요근·허벅지 앞 스트레칭 | `HIP_FLEXOR_STRETCH` | `img_pose_hipflex.png` | 전방 골반 펄스 푸시 · **좌→우 자동 반전(`mirrored`)** |
| 야외 대체 | 동적 스트레칭 | `DYNAMIC_WARMUP` | `img_pose_warmup.png` | 경쾌한 바운스 · 회전하는 점선 에너지 아크 |
| 야외 대체 | 배구 스파이크 · 농구 리바운드 점프 | `VOLLEYBALL_JUMP` | `img_workout_jump.png` | 폭발적 수직 도약 아크 · 체공감 · 바닥 리듬 링 |
| 야외 대체 | 쿨다운 스트레칭 | `COOLDOWN_STRETCH` | `img_pose_cooldown.png` | 깊은 상향 기지개 호흡 · 완만한 수직 신장 |

- **타이머 엔진**: `#11151C` 카드, `196.dp` 링(`12.dp`), `38.sp` 카운트다운, `[시작/일시정지/계속/다시 시작]` `[+10초]` `[건너뛰기]` `[세트 완료(REPS)]`, `bilateral` 자동 전환(`6초`), `ToneGenerator` 효과음(`48.dp` 터치 영역).

### 5.5 [위젯·기록] (`WidgetsLogScreen`)

- **위젯 미리보기 & 핀 추가**: 요약(`36.sp` + 정적 `MiniWaterBoxStatic` `92.dp`), 빠른 체크, `isRequestPinAppWidgetSupported` 가드.
- **로컬 알림 5종**: 운동, 1차 취침(`21:00`), 2차 취침(`21:45`), 물 보조, 영양제 보조 + TimePicker + Android 13+ `POST_NOTIFICATIONS` 권한 요청.
- **달성 달력**: `>=80%` 초록(`#4ADE80` `0.25f`), `>=40%` 보라(`#A78BFA` `0.22f`), `>0%` 주황(`#FB923C` `0.18f`).
- **2주 키·자세 기록 & 스파크라인**: 키(`cm`), 자세 메모, 한 줄 컨디션, `HeightSparkline` (추가·삭제 지원).
- **SAF JSON 백업/복원 & 전체 초기화**: `CreateDocument` / `OpenDocument` / 확인 모달 기반 팩토리 리셋.

---

## 6. Android 홈 화면 위젯 & 로컬 알림

- **요약 위젯 (`SummaryWidget`)**: `#0B0D10`, `24.dp` 라운딩, `16.dp` 패딩. `res/xml/summary_widget_info.xml`에 `4×2` 정적 `previewLayout` 및 `previewImage` 지정. 좌측 모드/달성률(`34.sp`)/취침/물 수치, 우측 정적 물 수위 Bitmap(`92.dp`, `276×276px`, 모서리 `52f`)은 DPI/폰트 스케일링 잘림 방지용 여백 및 폰트 스케일 클램프 적용.
- **빠른 체크 위젯 (`QuickCheckWidget`)**: `#0B0D10`, `24.dp` 라운딩, `14.dp` 패딩. `22.dp` (`7.dp` 라운딩) 체크박스 터치 시 `ToggleRoutineCheckAction`(`ActionCallback`)이 공유 `DataStore`를 갱신해 앱 및 두 위젯 즉시 동기화.
- **로컬 알림 & 부팅 재등록**: `AlarmManager.setExactAndAllowWhileIdle` 기반 정밀 알림(Android 12+ `canScheduleExactAlarms()` 확인 및 `setAndAllowWhileIdle` 안전 폴백), 시각 변경 시 기존 `PendingIntent` 취소 후 재등록, `BootReceiver`(`BOOT_COMPLETED` / `MY_PACKAGE_REPLACED`)에서 `DataStore` 기반 자동 재등록.

---

## 7. 수정 백로그 및 해결 현황 (v2.3)

1. ✅ **홈 화면 위젯 미리보기 오류**: `res/xml/*_widget_info.xml`에 정적 `previewLayout`·`previewImage`(`preview_*_widget.png`) 추가, `isRequestPinAppWidgetSupported` 가드 적용, `SummaryWidget` Bitmap 스케일 클램프 반영.
2. ✅ **시간표 숙면 항목 통합(`22:30–08:00` / `22:00–07:00`)**: 모델/리스트 단일 블록 병합, 원형 도넛 차트 `drawArc` 내부만 자정 분할.
3. ✅ **24시간 원형 시간표 숫자 좌표 보정**: `angle = -90f + hour * 15f`, `Paint.Align.CENTER`, `baselineY = centerY - (fm.descent + fm.ascent) / 2f`, 주요 시각(`0, 6, 12, 18`) 위계 분리.
4. ✅ **물 섭취 드래그 끊김 & 스크롤 충돌**: 로컬 `dragFraction` 분리, `onDragEnd`/`onDragCancel` 시 스냅·저장, `awaitEachGesture` + `down.consume()`으로 상하 드래그 분리.
5. ✅ **운동 그래픽 15종 전면 교체 & 통일 캐릭터 애니메이션 추가**: 4종 공용 그래픽 → **15개 운동 전체 고유 포니테일 캐릭터 라인 아트** 1:1 매핑 + 워터마크 제거 + 물리 기반 애니메이션/오버레이 + `bilateral` 자동 반전 + `48.dp` 리스트 썸네일 적용.
6. ✅ **브랜딩 & 알림/재부팅 구현**: `app_name` & `metadata.json` → `Cresc`, 1번 시안 적응형 아이콘 적용, Android 13+ `POST_NOTIFICATIONS` 및 `BootReceiver` 재등록 완료.

---

## 8. 빌드·설치 & 폴더 구조 (실제 구현본)

### 폴더 구조

```text
app/src/main/
├── AndroidManifest.xml                  # 권한(POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, SCHEDULE_EXACT_ALARM), 위젯/알림 리시버
├── res/
│   ├── drawable/
│   │   ├── cresc_icon_fg.png            # 1번 시안 Crescendo Line 전경
│   │   ├── ic_launcher_foreground.xml   # 66dp 안전 영역 래퍼
│   │   ├── ic_launcher_background.xml   # #090E12 단색 배경
│   │   ├── ic_notification.xml          # 단색 Crescendo Line 알림 아이콘
│   │   ├── preview_summary_widget.png   # 요약 위젯 정적 미리보기 PNG
│   │   ├── preview_quick_check_widget.png # 빠른 체크 위젯 정적 미리보기 PNG
│   │   ├── widget_*.xml                 # 위젯 배경/체크박스/물 프리뷰 드로어블
│   │   ├── img_workout_jumprope.png     # 양발 리듬 줄넘기
│   │   ├── img_workout_squat.png        # 맨몸 스쿼트
│   │   ├── img_workout_stretch.png      # 코브라 자세
│   │   ├── img_workout_jump.png         # 배구 스파이크·농구 리바운드 점프
│   │   └── img_pose_*.png (11종)        # jog, highknees, lunge, plank, calfraise, hang, catcow, side, hipflex, warmup, cooldown
│   ├── layout/                          # preview_summary_widget.xml, preview_quick_check_widget.xml
│   ├── mipmap-*/                        # ic_launcher.png, ic_launcher_round.png (기본 .webp 제거 완료)
│   ├── values/                          # colors.xml, strings.xml(Cresc), themes.xml(Theme.Cresc)
│   └── xml/                             # summary_widget_info.xml, quick_check_widget_info.xml
└── java/com/example/
    ├── MainActivity.kt                  # 5탭 셸, edge-to-edge, BackHandler, SAF JSON 백업/복원
    ├── data/
    │   ├── Models.kt                    # AppMode, 15종 WorkoutPose, DayLog, ReminderKind, AppState
    │   ├── DateUtils.kt                 # API 24 호환 Calendar 날짜/카운트다운/달력 유틸
    │   ├── Plans.kt                     # 통합 숙면 시간표, 7일 4끼 식단, 15종 운동 코스
    │   └── RoutineRepository.kt         # 공유 DataStore + JSON 내보내기/복원 + 위젯 갱신 트리거
    ├── reminder/
    │   ├── ReminderScheduler.kt         # AlarmManager 스케줄러 & 채널 생성
    │   ├── ReminderReceiver.kt          # 알림 발행 및 다음 날 자동 예약
    │   └── BootReceiver.kt              # 재부팅/업데이트 후 알람 재등록
    ├── widget/
    │   ├── WidgetUpdater.kt             # updateAll(), 핀 추가 가드, 정적 물 수위 Bitmap 렌더러
    │   ├── SummaryWidget.kt             # 요약 Glance 위젯 (버튼 없음)
    │   └── QuickCheckWidget.kt          # 빠른 체크 Glance 위젯 (ActionCallback 동기화)
    └── ui/
        ├── CrescViewModel.kt            # MVVM StateFlow 연결
        ├── theme/                       # Color.kt, Type.kt, Theme.kt
        ├── components/
        │   ├── CommonComponents.kt      # DarkCard, ModeToggleBar, SegmentedMiniButton, OverallRingGauge
        │   ├── WaterBox.kt              # 드래그 전용 이중 사인파 물 상자
        │   └── ExercisePoseGraphic.kt   # 15종 통일 캐릭터 + 물리 애니메이션 & 네온 오버레이
        └── screens/
            ├── HomeScreen.kt
            ├── ScheduleScreen.kt
            ├── DietScreen.kt
            ├── WorkoutScreen.kt
            └── WidgetsLogScreen.kt
```

### 현재 빌드 환경 기준

- **`applicationId`**: `com.aistudio.cresc.routine` (`namespace = "com.example"`)
- **주요 버전**: `AGP 9.1.1` / `Compose BOM 2026.06.01` / `Jetpack Glance 1.1.1` / `DataStore Preferences 1.1.7` / `minSdk 24` / `compileSdk 37`
- **설치 & 테스트**: USB 디버깅 후 `▶` 실행 또는 `Build → Build APK(s)`로 설치 → Android 13+ 기기에서 **위젯 → 로컬 알림 설정 → 권한 허용** 후 알림·부팅 재등록 확인.

---

## 9. 절대 금지 사항 (Strict Prohibition Rules)

> [!CAUTION]
> 1. ❌ **`WaterBox` 내 `+ / -` 버튼 추가 금지**: 상자 내부 위아래 직접 드래그/터치로만 조절.
> 2. ❌ **`WaterBox` 상단 드래그 핸들 추가 금지**: 서피스 핸들바/조절바 아이콘 미표시.
> 3. ❌ **`SummaryWidget` 우측 수위 영역 버튼 금지**: 버튼 없는 정적 파도 비트맵 그래픽만 표시.
> 4. ❌ **PWA / 서비스 워커 / 웹뷰 금지**: 100% Kotlin + Jetpack Compose + Jetpack Glance 순수 네이티브 유지.
> 5. ❌ **운동 캐릭터 스타일 혼용 금지** *(추가)*: 15종 운동 모두 동일 포니테일 라인 아트 캐릭터 유지 (도형/막대기 벡터 혼용 금지).
> 6. ❌ **구버전 `kotlinCompilerExtensionVersion` 금지**: `org.jetbrains.kotlin.plugin.compose` 플러그인 사용.

---

## 10. 구현 검증 체크리스트 (v2.3)

- [x] `Cresc` 명칭, `metadata.json` 동기화 및 1번 시안 적응형 아이콘 적용
- [x] `AppColors` 토큰(`SurfaceTimer`, `WaterBoxBg` 포함) 및 `DarkCard` (`1.dp #262C38`, `24.dp`) 유지
- [x] `WaterBox` 버튼/핸들 제거, `dragFraction` 분리 및 스크롤 간섭 완화
- [x] `SummaryWidget` 정적 Bitmap 잘림 방지, `previewLayout`/`previewImage`/핀 가드 적용
- [x] `QuickCheckWidget` 직접 체크 → 공유 `DataStore` 갱신 → 앱·두 위젯 즉시 동기화
- [x] `22:30–08:00` / `22:00–07:00` 단일화, 시계 숫자 좌표 보정, 도넛 링 그라데이션 보정
- [x] 15종 전체 운동 고유 포니테일 캐릭터 통일, 워터마크 제거 및 `512×512` PNG 적용
- [x] 운동별 물리 애니메이션, 바닥 리듬 링/플랭크 정렬 스캔, `bilateral` 자동 반전, `48.dp` 리스트 썸네일 적용
- [x] Android 13+ `POST_NOTIFICATIONS` 권한 흐름, `AlarmManager` 안전 폴백 및 `BootReceiver` 재등록 구현
- [x] SAF JSON 내보내기/불러오기 및 전체 초기화 확인 모달 구현
- [x] 최종 `compile_applet` 빌드 성공 확인
