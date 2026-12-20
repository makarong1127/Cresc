# Cresc

> 성장 루틴(수면 · 식단 · 수분 · 운동 · 자세)을 한곳에서 관리하는 **순수 Android 네이티브** 앱  
> Kotlin · Jetpack Compose · Jetpack Glance 홈 화면 위젯 · AlarmManager 로컬 알림

---

## 주요 기능

### 1. 상단 모드 전환 (Mode Switcher)
모드 전환 한 번으로 **시간표 · 고정 아침 식단 · 운동 알림 시각 · 홈 화면 위젯**이 동시에 동기화됩니다.

| 모드 | 적용 기간 | 수면 목표 | 기본 운동 알림 | 아침 식단 |
| :--- | :--- | :--- | :--- | :--- |
| **방학 기본 모드** (`VACATION`) | 12/24 ~ 3월 초 (방과후 제외) | `22:30–08:00` (9.5시간) | `16:00` | 요일별 순환 식단 (`08:15`) |
| **방과후 모드** (`AFTER_SCHOOL`) | 1월 3주 학교 방과후 기간 | `22:00–07:00` (9.0시간) | `17:00` | 고정 간편 아침 (`07:15`, 계란간장밥 + 바나나 + 우유) |

### 2. 5개 화면 구성
- **오늘 홈 (`HomeScreen`)**
  - 통합 성장 달성률 링 게이지 (`수면 30% + 식단·물 35% + 운동·자세 35%`)
  - 이중 사인파 드래그 전용 물 상자 (`WaterBox`): 목표(`1,500ml` / `2,000ml`), 단위(`50ml` / `100ml`), 로컬 `dragFraction` 분리 저장
  - 핵심 루틴 7종 체크리스트 + 야외 점프 스포츠 대체 완료 토글 + 영양제 보조 체크
  - 다음 운동/취침 알림 카운트다운 요약
- **24시간 원형 시간표 (`ScheduleScreen`)**
  - `270.dp` 원형 도넛 차트 (숙면 블록은 리스트 단일화, 차트 `drawArc` 내부만 자정 분할)
  - 실시간 현재 시각 바늘, 카테고리 비율 가로 바, 배분 칩 및 `"지금"` 뱃지
- **7일 식단표 (`DietScreen`)**
  - 방과후 모드 고정 간편 아침 배너 상단 핀 고정
  - 요일별 / 주간 전체 보기 전환, 7일 4끼 레시피 & 영양소 태그, 식후 영양제 체크
- **운동 · 자동 가이드 타이머 (`WorkoutScreen`)**
  - 실내 3단계 성장 루틴(12종) + 야외 배구·농구 점프 대체 코스(3종)
  - **전체 15종 운동 각각에 통일된 포니테일 라인 아트 캐릭터 & 동작별 물리 애니메이션** 적용
  - `196.dp` 링 타이머, `[시작/일시정지/계속/다시 시작]`, `[+10초]`, `[건너뛰기]`, `[세트 완료(REPS)]`
  - 양측(`bilateral`) 스트레칭 6초 자동 전환 & 캐릭터 좌우 자동 반전, `ToneGenerator` 효과음
- **위젯 · 기록 (`WidgetsLogScreen`)**
  - 요약 위젯 / 빠른 체크 위젯 실시간 미리보기 및 홈 화면 핀 추가 가드
  - 로컬 알림 5종(운동 · 1/2차 취침 · 물 · 영양제) + 시각 설정 다이얼로그 + Android 13+ `POST_NOTIFICATIONS` 권한 요청
  - 월간 달성 달력, 2주 키·자세 기록 & `HeightSparkline` 추세 그래프
  - SAF(Storage Access Framework) 기반 JSON 백업 내보내기 / 불러오기 및 전체 초기화

### 3. 홈 화면 위젯 (Jetpack Glance)
- **`SummaryWidget` (4×2)**: 오늘 달성률(%), 현재 모드, 수면 목표, 수분 수치 + 버튼 없는 정적 파도 `Bitmap` (`92.dp`)
- **`QuickCheckWidget` (4×2)**: 바탕화면에서 직접 체크 시 공유 `DataStore` 갱신 → 앱과 두 위젯 즉시 동기화

### 4. 로컬 알림 & 재부팅 복구
- `AlarmManager.setExactAndAllowWhileIdle` 기반 정밀 알림 (Android 12+ `canScheduleExactAlarms()` 확인 및 `setAndAllowWhileIdle` 안전 폴백)
- `BootReceiver`를 통한 재부팅(`BOOT_COMPLETED`) 및 앱 업데이트(`MY_PACKAGE_REPLACED`) 후 알람 자동 재등록

---

## 운동 15종 캐릭터 가이드 매핑

| 코스 / 단계 | 운동명 | 리소스 (`res/drawable/`) | 애니메이션 / 효과 |
| :--- | :--- | :--- | :--- |
| 실내 1단계 | 제자리 뛰기 | `img_pose_jog.png` | 상하 조깅 바운스 · 좌우 틸트 · 바닥 리듬 링 |
| 실내 1단계 | 양발 리듬 줄넘기 | `img_workout_jumprope.png` | 수직 점프 바운스 · 스쿼시&스트레치 · 바닥 링 |
| 실내 1단계 | 하이니 스킵 | `img_pose_highknees.png` | 높은 무릎 드라이브 바운스 · 바닥 링 |
| 실내 2단계 | 맨몸 스쿼트 | `img_workout_squat.png` | 스쿼트 깊이 하강/상승 · 호흡 글로우 |
| 실내 2단계 | 교차 런지 | `img_pose_lunge.png` | 런지 딥 · 미세 전진 밸런스 |
| 실내 2단계 | 코어 플랭크 | `img_pose_plank.png` | 미세 코어 호흡 · 등 정렬선 스캔 빔 |
| 실내 2단계 | 카프 레이즈 | `img_pose_calfraise.png` | 까치발 상승 리프트 · 정점 호흡 |
| 실내 3단계 | 철봉 / 문틀 매달리기 | `img_pose_hang.png` | 상단 철봉 기준 진자 스윙 · 척추 이완 신장 |
| 실내 3단계 | 코브라 자세 | `img_workout_stretch.png` | 가슴 확장 느린 호흡 파동 |
| 실내 3단계 | 고양이-소 자세 | `img_pose_catcow.png` | 척추 아치/이완 리듬 웨이브 |
| 실내 3단계 | 측면 옆구리 스트레칭 | `img_pose_side.png` | 측면 기울기 · **좌→우 자동 반전** |
| 실내 3단계 | 장요근·허벅지 앞 스트레칭 | `img_pose_hipflex.png` | 전방 골반 푸시 · **좌→우 자동 반전** |
| 야외 대체 | 동적 스트레칭 | `img_pose_warmup.png` | 바운스 · 회전 점선 에너지 아크 |
| 야외 대체 | 배구 스파이크 · 농구 리바운드 점프 | `img_workout_jump.png` | 폭발적 수직 도약 · 체공감 · 바닥 링 |
| 야외 대체 | 쿨다운 스트레칭 | `img_pose_cooldown.png` | 깊은 상향 기지개 호흡 신장 |

---

## 기술 스택

- **Language**: Kotlin
- **UI**: Jetpack Compose, Material 3 (다크 모드 전용 팔레트 `#0B0D10 ~ #181C24`)
- **Home Screen Widgets**: Jetpack Glance `1.1.1`
- **Local Storage**: Jetpack DataStore Preferences `1.1.7` (앱·위젯 공유 저장소 + JSON 백업/복원)
- **Notifications**: `AlarmManager`, `NotificationCompat`, `BroadcastReceiver` (`BootReceiver`)
- **Build Config**: `AGP 9.1.1` · `Compose BOM 2026.06.01` · `minSdk 24` · `compileSdk 37`
- **App ID**: `com.aistudio.cresc.routine` (`namespace = "com.example"`)

---

## 폴더 구조

```text
app/src/main/
├── AndroidManifest.xml
├── res/
│   ├── drawable/          # 적응형 아이콘, 위젯 미리보기, 알림 아이콘, 15종 통일 운동 일러스트
│   ├── layout/            # 위젯 정적 미리보기 레이아웃 (preview_*.xml)
│   ├── mipmap-*/          # 런처 아이콘 (기본/원형 PNG)
│   ├── values/            # colors.xml, strings.xml (Cresc), themes.xml (Theme.Cresc)
│   └── xml/               # summary_widget_info.xml, quick_check_widget_info.xml
└── java/com/example/
    ├── MainActivity.kt              # 5탭 셸, edge-to-edge, SAF JSON 백업/복원
    ├── data/                        # Models.kt, DateUtils.kt, Plans.kt, RoutineRepository.kt
    ├── reminder/                    # ReminderScheduler.kt, ReminderReceiver.kt, BootReceiver.kt
    ├── widget/                      # SummaryWidget.kt, QuickCheckWidget.kt, WidgetUpdater.kt
    └── ui/
        ├── CrescViewModel.kt
        ├── theme/                   # Color.kt, Type.kt, Theme.kt
        ├── components/              # CommonComponents.kt, WaterBox.kt, ExercisePoseGraphic.kt
        └── screens/                 # Home, Schedule, Diet, Workout, WidgetsLog
```

---

## 빌드 & 설치 방법

### Android Studio
1. 이 저장소 루트를 Android Studio(Ladybug 이상 권장)로 엽니다.
2. Gradle Sync가 완료되면 기기를 연결해 실행(`▶`)하거나, **`Build → Build Bundle(s) / APK(s) → Build APK(s)`**로 APK를 생성합니다.
3. 생성된 APK(`app/build/outputs/apk/debug/app-debug.apk`)를 스마트폰에 설치합니다.

### 명령줄 (CLI)
```bash
./gradlew :app:assembleDebug
```

> **Android 13+ 알림 설정 안내**: 앱 설치 후 **위젯 → 로컬 알림 설정 → 권한 허용**을 눌러야 운동·취침·수분·영양제 정시 알림을 정상적으로 받을 수 있습니다.

---

## 설계 원칙

- **순수 네이티브**: WebView / PWA / 서비스 워커 없이 100% Kotlin + Compose + Glance로 구성
- **드래그 전용 물 상자**: `WaterBox` 내부에 `+ / -` 버튼과 상단 드래그 핸들을 두지 않음
- **정적 요약 위젯**: `SummaryWidget` 우측 수위 영역에는 버튼 없이 정적 파도 Bitmap만 표시
- **일관된 캐릭터 아트**: 15종 운동 모두 동일한 포니테일 라인 아트 캐릭터 스타일 유지

---

## 상세 문서

- 프로젝트 전체 설계 규격 및 변경 이력: [`CRESC_SUMMARY_v2.3.md`](./CRESC_SUMMARY_v2.3.md)
