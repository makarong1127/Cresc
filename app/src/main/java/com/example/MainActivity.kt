package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DateUtils
import com.example.ui.CrescViewModel
import com.example.ui.components.ModeToggleBar
import com.example.ui.screens.DietScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.WidgetsLogScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.AppColors
import com.example.ui.theme.AppType
import com.example.ui.theme.CrescTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class CrescTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("홈", Icons.Rounded.Home, Icons.Outlined.Home),
    SCHEDULE("시간표", Icons.Rounded.AccessTimeFilled, Icons.Outlined.AccessTime),
    DIET("식단", Icons.Rounded.Restaurant, Icons.Outlined.Restaurant),
    WORKOUT("운동", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    WIDGETS("위젯", Icons.Rounded.Widgets, Icons.Outlined.Widgets)
}

class MainActivity : ComponentActivity() {
    private val viewModel: CrescViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            CrescTheme {
                CrescAppShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun CrescAppShell(viewModel: CrescViewModel) {
    val state by viewModel.appState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by rememberSaveable { mutableStateOf(CrescTab.HOME) }
    val todayKoreanDate = remember { DateUtils.koreanFullDate() }

    BackHandler(enabled = currentTab != CrescTab.HOME) {
        currentTab = CrescTab.HOME
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // SAF JSON Backup Export
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = runCatching {
                    val json = viewModel.exportJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.isSuccess
                snackbarHostState.showSnackbar(
                    if (ok) "JSON 백업 파일을 저장했습니다." else "백업 파일 저장에 실패했습니다."
                )
            }
        }
    }

    // SAF JSON Backup Import
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            input.bufferedReader(Charsets.UTF_8).readText()
                        }
                    }.getOrNull()
                }
                if (!text.isNullOrBlank()) {
                    viewModel.importJson(text)
                } else {
                    snackbarHostState.showSnackbar("백업 파일을 읽을 수 없습니다.")
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgRoot),
        containerColor = AppColors.BgRoot,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = AppColors.SurfaceHover,
                    contentColor = AppColors.TextPrimary,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.BgRoot)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(AppColors.Sleep, AppColors.Rest, AppColors.Workout)
                                    )
                                )
                        )
                        Text(
                            text = "Cresc",
                            style = AppType.Title1,
                            letterSpacing = (-0.2).sp
                        )
                    }
                    Text(
                        text = todayKoreanDate,
                        color = AppColors.TextMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    ModeToggleBar(
                        currentMode = state.mode,
                        onSelectMode = { viewModel.setMode(it) }
                    )
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.BgElevated)
                    .navigationBarsPadding()
            ) {
                HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CrescTab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        val tint = if (selected) AppColors.Workout else AppColors.TextDim
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .testTag("nav_tab_${tab.name.lowercase()}")
                                .clickable { currentTab = tab },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                color = tint,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                CrescTab.HOME -> HomeScreen(
                    state = state,
                    onCommitWaterMl = { viewModel.setWaterMl(it) },
                    onSelectWaterGoal = { viewModel.setWaterGoal(it) },
                    onSelectWaterSnap = { viewModel.setWaterSnap(it) },
                    onToggleCheck = { viewModel.toggleCheck(it) },
                    onToggleOutdoorSport = { viewModel.toggleOutdoorSport() },
                    onNavigateToWorkout = { currentTab = CrescTab.WORKOUT },
                    onNavigateToWidgets = { currentTab = CrescTab.WIDGETS }
                )

                CrescTab.SCHEDULE -> ScheduleScreen(
                    mode = state.mode
                )

                CrescTab.DIET -> DietScreen(
                    mode = state.mode,
                    supplementDone = state.todayLog().supplementDone,
                    onToggleSupplement = { viewModel.toggleCheck(com.example.data.CoreCheckKey.SUPPLEMENT) }
                )

                CrescTab.WORKOUT -> WorkoutScreen(
                    todayLog = state.todayLog(),
                    soundEnabled = state.soundEnabled,
                    onToggleSound = { viewModel.setSoundEnabled(it) },
                    onStageComplete = { viewModel.markWorkoutStageComplete(it) }
                )

                CrescTab.WIDGETS -> WidgetsLogScreen(
                    state = state,
                    onUpdateReminder = { kind, enabled, h, m -> viewModel.updateReminder(kind, enabled, h, m) },
                    onAddHeightEntry = { viewModel.addHeightEntry(it) },
                    onDeleteHeightEntry = { viewModel.deleteHeightEntry(it) },
                    onExportJson = { exportLauncher.launch("cresc_backup_${DateUtils.todayKey()}.json") },
                    onImportJson = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    onResetAll = { viewModel.resetAll() },
                    onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            }
        }
    }
}
