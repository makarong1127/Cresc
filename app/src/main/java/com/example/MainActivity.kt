package com.example

import android.content.Intent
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.lifecycleScope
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
import com.example.update.AppUpdateChecker
import com.example.widget.EXTRA_START_TAB
import com.example.widget.START_TAB_SCHEDULE
import com.example.widget.WidgetUpdater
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
    private val requestedTab = mutableStateOf<CrescTab?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleStartIntent(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            CrescTheme {
                CrescAppShell(
                    viewModel = viewModel,
                    requestedTab = requestedTab.value,
                    onRequestedTabConsumed = { requestedTab.value = null }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch(Dispatchers.IO) {
            WidgetUpdater.updateAllWidgets(applicationContext)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleStartIntent(intent)
    }

    private fun handleStartIntent(intent: Intent?) {
        val target = intent?.getStringExtra(EXTRA_START_TAB) ?: return
        if (target == START_TAB_SCHEDULE) {
            requestedTab.value = CrescTab.SCHEDULE
        }
    }
}

@Composable
private fun CrescAppShell(
    viewModel: CrescViewModel,
    requestedTab: CrescTab? = null,
    onRequestedTabConsumed: () -> Unit = {}
) {
    val state by viewModel.appState.collectAsStateWithLifecycle()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsStateWithLifecycle()
    val updateResult by viewModel.updateResult.collectAsStateWithLifecycle()
    val updateDialogRelease by viewModel.updateDialogRelease.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val openReleaseDownload: (com.example.update.ReleaseInfo) -> Unit = { release ->
        val opened = AppUpdateChecker.openDownloadInBrowser(context, release)
        if (!opened) {
            scope.launch {
                snackbarHostState.showSnackbar("브라우저를 열 수 없습니다. GitHub Release 페이지를 직접 확인해 주세요.")
            }
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(CrescTab.HOME) }
    val todayKoreanDate = remember { DateUtils.koreanFullDate() }

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            currentTab = requestedTab
            onRequestedTabConsumed()
        }
    }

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
                    isCheckingUpdate = isCheckingUpdate,
                    updateResult = updateResult,
                    onSaveUpdateConfig = { repo, autoCheck -> viewModel.setUpdateConfig(repo, autoCheck) },
                    onCheckForUpdates = { viewModel.checkForUpdates(manual = true) },
                    onOpenUpdateDownload = openReleaseDownload,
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

    updateDialogRelease?.let { release ->
        val notesPreview = if (release.notes.length > 300) {
            release.notes.take(300) + "…"
        } else {
            release.notes
        }
        AlertDialog(
            onDismissRequest = { viewModel.dismissUpdateDialog() },
            containerColor = AppColors.SurfaceCard,
            title = {
                Text(
                    text = "새 업데이트 (${release.tagName.ifBlank { "v${release.versionName}" }})",
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (release.title.isNotBlank() && release.title != release.tagName) {
                        Text(
                            text = release.title,
                            color = AppColors.Study,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = if (notesPreview.isNotBlank()) notesPreview else "최신 APK 버전이 GitHub Releases에 게시되었습니다. 브라우저에서 내려받아 설치해 주세요.",
                        color = AppColors.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissUpdateDialog()
                        openReleaseDownload(release)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Study,
                        contentColor = AppColors.BgRoot
                    ),
                    modifier = Modifier.testTag("dialog_download_update_btn")
                ) {
                    Text("업데이트 받기", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissUpdateDialog() },
                    modifier = Modifier.testTag("dialog_dismiss_update_btn")
                ) {
                    Text("나중에", color = AppColors.TextMuted)
                }
            }
        )
    }
}
