package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.data.HscRepository
import com.example.data.ThemePreferenceStore
import com.example.model.SubjectInfo
import com.example.ui.components.ReminderAndBackupCard
import com.example.ui.components.SoftRoundActionIconButton
import com.example.ui.components.StudentProfileSwitcherBar
import com.example.ui.components.ThemePickerCard
import com.example.ui.components.WallpaperPickerCard
import com.example.ui.screens.BoardPrepScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.SubjectsOverviewScreen
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.HscCommerceTheme
import com.example.ui.theme.LocalThemeAccents
import com.example.ui.theme.WallpaperStyle
import com.example.ui.theme.effectiveIsDark
import com.example.viewmodel.HscDashboardViewModel
import com.example.viewmodel.UiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            var currentTheme by remember {
                mutableStateOf(ThemePreferenceStore.getSavedTheme(context))
            }
            var currentWallpaper by remember {
                mutableStateOf(ThemePreferenceStore.getSavedWallpaper(context))
            }
            var frostedGlassEnabled by remember {
                mutableStateOf(ThemePreferenceStore.getFrostedGlassEnabled(context))
            }
            val isDarkSurface = effectiveIsDark(currentTheme, currentWallpaper)
            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !isDarkSurface
                    controller.isAppearanceLightNavigationBars = !isDarkSurface
                }
            }
            HscCommerceTheme(
                themeStyle = currentTheme,
                wallpaperStyle = currentWallpaper,
                frostedGlassEnabled = frostedGlassEnabled
            ) {
                HscCommerceApp(
                    currentTheme = currentTheme,
                    currentWallpaper = currentWallpaper,
                    frostedGlassEnabled = frostedGlassEnabled,
                    onSelectTheme = { style ->
                        currentTheme = style
                        ThemePreferenceStore.saveTheme(context, style)
                    },
                    onToggleWallpaperEnabled = { enabled ->
                        val next = if (enabled) {
                            ThemePreferenceStore.getLastWallpaperChoice(context)
                        } else {
                            WallpaperStyle.NONE
                        }
                        currentWallpaper = next
                        ThemePreferenceStore.saveWallpaper(context, next)
                    },
                    onSelectWallpaper = { style ->
                        currentWallpaper = style
                        ThemePreferenceStore.saveWallpaper(context, style)
                    },
                    onToggleFrostedGlass = { enabled ->
                        frostedGlassEnabled = enabled
                        ThemePreferenceStore.saveFrostedGlassEnabled(context, enabled)
                    }
                )
            }
        }
    }
}

private enum class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", R.string.nav_today, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    SYLLABUS("syllabus", R.string.nav_syllabus, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    PREP("prep", R.string.nav_prep, Icons.Filled.School, Icons.Outlined.School),
    REPORTS("reports", R.string.nav_reports, Icons.Filled.BarChart, Icons.Outlined.BarChart)
}

private const val ROUTE_SUBJECT_DETAIL = "subject/{subjectCode}"

@Composable
fun HscCommerceApp(
    currentTheme: AppThemeStyle = AppThemeStyle.IVORY_SAPPHIRE,
    currentWallpaper: WallpaperStyle = WallpaperStyle.NONE,
    frostedGlassEnabled: Boolean = true,
    onSelectTheme: (AppThemeStyle) -> Unit = {},
    onToggleWallpaperEnabled: (Boolean) -> Unit = {},
    onSelectWallpaper: (WallpaperStyle) -> Unit = {},
    onToggleFrostedGlass: (Boolean) -> Unit = {}
) {
    val viewModel: HscDashboardViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                HscDashboardViewModel(HscRepository(app))
            }
        }
    )

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val focusTimer by viewModel.focusTimer.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val navController = rememberNavController()
    var selectedStudySubTab by remember { mutableIntStateOf(0) } // 0=Chapters, 1=Notebooks, 2=Flashcards
    var selectedPrepSubTab by remember { mutableIntStateOf(0) }  // 0=Timetable, 1=Oral & IT, 2=Timer
    var showToolsDialog by remember { mutableStateOf(false) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: TopTab.TODAY.route
    val showTopLevelNav = TopTab.entries.any { it.route == currentRoute }

    fun navigateToTab(tab: TopTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val successState = (uiState as? UiState.Success)?.data
    if (showToolsDialog && successState != null) {
        AlertDialog(
            onDismissRequest = { showToolsDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Settings, Theme & Backup") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    WallpaperPickerCard(
                        currentWallpaper = currentWallpaper,
                        frostedGlassEnabled = frostedGlassEnabled,
                        onToggleWallpaperEnabled = onToggleWallpaperEnabled,
                        onSelectWallpaper = onSelectWallpaper,
                        onToggleFrostedGlass = onToggleFrostedGlass
                    )
                    ThemePickerCard(
                        currentTheme = currentTheme,
                        onSelectTheme = onSelectTheme
                    )
                    ReminderAndBackupCard(
                        reminderEnabled = successState.reminderEnabled,
                        reminderHour = successState.reminderHour,
                        reminderMinute = successState.reminderMinute,
                        onUpdateReminder = { enabled, hour, minute ->
                            viewModel.updateReminderSettings(context, enabled, hour, minute)
                        },
                        onSendTestReminder = { viewModel.sendTestReminder(context) },
                        onExportBackupUri = { uri -> viewModel.exportBackupToUri(context, uri) },
                        onRestoreBackupUri = { uri -> viewModel.restoreBackupFromUri(context, uri) }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showToolsDialog = false }) { Text("Close") }
            }
        )
    }

    val themeAccents = LocalThemeAccents.current
    val wallpaperRes = currentWallpaper.drawableRes

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        if (wallpaperRes != null) {
            Image(
                painter = painterResource(id = wallpaperRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(themeAccents.wallpaperScrim)
            )
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (wallpaperRes != null) Color.Transparent else MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && showTopLevelNav) {
                    val activeProfile = successState?.selectedProfile
                    Surface(
                        color = themeAccents.chromeSurface,
                        tonalElevation = if (themeAccents.frostedGlassEnabled) 0.dp else 3.dp,
                        shadowElevation = if (themeAccents.frostedGlassEnabled) 0.dp else 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            TopTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = activeProfile?.themedAccentColor() ?: MaterialTheme.colorScheme.primary,
                                        selectedTextColor = activeProfile?.themedAccentColor() ?: MaterialTheme.colorScheme.primary,
                                        indicatorColor = activeProfile?.themedContainerColor() ?: MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && showTopLevelNav) {
                    NavigationRail(
                        containerColor = themeAccents.chromeSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        TopTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (val state = uiState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(36.dp))
                                    Text(
                                        text = "Preparing Manisha & Kanishka's syllabus...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        is UiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Text(
                                        text = state.message,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }

                        is UiState.Success -> {
                            val dualState = state.data
                            val activeData = dualState.active

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 760.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (showTopLevelNav) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        StudentProfileSwitcherBar(
                                            dualState = dualState,
                                            onSelectProfile = viewModel::selectProfile,
                                            modifier = Modifier.weight(1f)
                                        )
                                        SoftRoundActionIconButton(
                                            icon = Icons.Filled.Settings,
                                            contentDescription = "Theme, reminders and backup settings",
                                            tint = dualState.selectedProfile.themedAccentColor(),
                                            onClick = { showToolsDialog = true },
                                            modifier = Modifier.testTag("open_tools_button")
                                        )
                                    }
                                }

                                NavHost(
                                    navController = navController,
                                    startDestination = TopTab.TODAY.route,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    composable(TopTab.TODAY.route) {
                                        DashboardScreen(
                                            dualState = dualState,
                                            nowMillis = nowMillis,
                                            onOpenSyllabusChapters = {
                                                selectedStudySubTab = 0
                                                navigateToTab(TopTab.SYLLABUS)
                                            },
                                            onOpenNotebooks = {
                                                selectedStudySubTab = 1
                                                navigateToTab(TopTab.SYLLABUS)
                                            },
                                            onOpenOralChecklist = {
                                                selectedPrepSubTab = 1
                                                navigateToTab(TopTab.PREP)
                                            },
                                            onOpenSubject = { subject ->
                                                navController.navigate("subject/${subject.code}")
                                            },
                                            onUpdateExamDates = { oral, written, goal ->
                                                viewModel.updateExamDates(oral, written, goal)
                                            },
                                            onSaveDailyLog = { hours, status, subjects, doneToday, note ->
                                                viewModel.saveTodayLog(
                                                    studyHours = hours,
                                                    dailyStatus = status,
                                                    subjectsStudied = subjects,
                                                    chaptersCompletedToday = doneToday,
                                                    reflectionNote = note,
                                                    currentData = activeData
                                                )
                                            },
                                            onUpdateChapterStatus = { id, status ->
                                                viewModel.setChapterStatus(id, status)
                                            }
                                        )
                                    }

                                    composable(TopTab.SYLLABUS.route) {
                                        SubjectsOverviewScreen(
                                            data = activeData,
                                            selectedStudySubTab = selectedStudySubTab,
                                            onSelectStudySubTab = { selectedStudySubTab = it },
                                            onSelectSubject = { subject ->
                                                navController.navigate("subject/${subject.code}")
                                            },
                                            onUpdateNotebookStatus = viewModel::updateNotebookStatus,
                                            onAdjustNotebookChapters = viewModel::adjustNotebookChapters,
                                            onUpdateNotebookDetails = viewModel::updateNotebookDetails,
                                            onAddSubjectNotebook = viewModel::addCustomSubjectNotebook,
                                            onDeleteSubjectNotebook = viewModel::deleteSubjectNotebook,
                                            onToggleMastered = viewModel::toggleFlashcardMastered
                                        )
                                    }

                                    composable(TopTab.PREP.route) {
                                        BoardPrepScreen(
                                            data = activeData,
                                            nowMillis = nowMillis,
                                            focusTimer = focusTimer,
                                            selectedPrepSubTab = selectedPrepSubTab,
                                            onSelectPrepSubTab = { selectedPrepSubTab = it },
                                            onSelectPreset = viewModel::selectTimerPreset,
                                            onToggleTimer = viewModel::toggleFocusTimer,
                                            onResetTimer = viewModel::resetFocusTimer,
                                            onLogEarnedFocusTime = { mins ->
                                                viewModel.logFocusTimeToToday(mins, activeData)
                                            },
                                            onUpdateSubjectPrep = viewModel::updateSubjectPrep,
                                            onToggleOralItem = viewModel::toggleOralChecklistItem,
                                            onAddCustomOralItem = viewModel::addCustomOralChecklistItem,
                                            onDeleteOralItem = viewModel::deleteOralChecklistItem
                                        )
                                    }

                                    composable(TopTab.REPORTS.route) {
                                        ReportsScreen(
                                            dualState = dualState,
                                            onSelectProfile = viewModel::selectProfile,
                                            onUpdateChallengeTarget = viewModel::updateWeeklyChallengeTarget
                                        )
                                    }

                                    composable(
                                        route = ROUTE_SUBJECT_DETAIL,
                                        arguments = listOf(navArgument("subjectCode") { type = NavType.StringType })
                                    ) { entry ->
                                        val code = entry.arguments?.getString("subjectCode") ?: "BK"
                                        val subject = SubjectInfo.fromCode(code)
                                        SubjectDetailScreen(
                                            subject = subject,
                                            data = activeData,
                                            onBack = { navController.popBackStack() },
                                            onUpdateStatus = viewModel::setChapterStatus,
                                            onToggleRevised = viewModel::toggleChapterRevised,
                                            onToggleOralReady = viewModel::toggleChapterOralReady,
                                            onSaveNotes = viewModel::saveChapterNotes,
                                            onAddChapter = viewModel::addCustomChapter,
                                            onUpdateChapterDetails = viewModel::updateChapterDetails,
                                            onDeleteChapter = viewModel::deleteChapter
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
