package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.InsertChartOutlined
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InsertChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ArabicText
import com.example.ui.components.RubElHizbIcon
import com.example.ui.components.formatCount
import com.example.ui.screens.ChallengeScreen
import com.example.ui.screens.CounterScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbeehatScreen
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.GoldLuminous
import com.example.ui.theme.NoorTasbeehTheme
import com.example.ui.viewmodel.NoorViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NoorRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_TASBEEHAT = "tasbeehat"
    const val ROUTE_COUNTER = "counter"
    const val ROUTE_CHALLENGE = "challenge"
    const val ROUTE_PROGRESS = "progress"
    const val ROUTE_HISTORY = "history"
    const val ROUTE_SETTINGS = "settings"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showInBottomBar: Boolean = true
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as NoorTasbeehApp
        setContent {
            val viewModel: NoorViewModel = viewModel(
                factory = NoorViewModel.factory(
                    context = applicationContext,
                    repository = app.repository,
                    prefs = app.preferencesManager
                )
            )
            val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()

            NoorTasbeehTheme(themeMode = prefs.themeMode) {
                NoorTasbeehRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun NoorTasbeehRoot(viewModel: NoorViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NoorRoutes.ROUTE_HOME
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingCategoryFilter by remember { mutableStateOf("All") }

    val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val tasbeehat by viewModel.tasbeehat.collectAsStateWithLifecycle()
    val activeTasbeeh by viewModel.activeTasbeeh.collectAsStateWithLifecycle()
    val todayIso by viewModel.todayIso.collectAsStateWithLifecycle()
    val todayTotal by viewModel.todayTotal.collectAsStateWithLifecycle()
    val todayLogs by viewModel.todayLogs.collectAsStateWithLifecycle()
    val lifetimeTotal by viewModel.lifetimeTotal.collectAsStateWithLifecycle()
    val weeklyTotal by viewModel.weeklyTotal.collectAsStateWithLifecycle()
    val monthlyTotal by viewModel.monthlyTotal.collectAsStateWithLifecycle()
    val activeDaysCount by viewModel.activeDaysCount.collectAsStateWithLifecycle()
    val last35DaysTotals by viewModel.last35DaysTotals.collectAsStateWithLifecycle()
    val selectedCalendarDate by viewModel.selectedCalendarDate.collectAsStateWithLifecycle()
    val selectedDateLogs by viewModel.selectedDateLogs.collectAsStateWithLifecycle()
    val challenges by viewModel.challenges.collectAsStateWithLifecycle()
    val primaryChallenge by viewModel.primaryChallenge.collectAsStateWithLifecycle()
    val activeChallengeIdForCounter by viewModel.activeChallengeIdForCounter.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val historyRows by viewModel.historyRows.collectAsStateWithLifecycle()
    val undoCountForActive by viewModel.undoCountForActive.collectAsStateWithLifecycle()
    val isPaused by viewModel.isPaused.collectAsStateWithLifecycle()
    val celebrationChallenge by viewModel.celebrationChallenge.collectAsStateWithLifecycle()

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackupToUri(uri)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.restoreBackupFromUri(uri)
    }

    LaunchedEffect(Unit) {
        viewModel.refreshTodayDate()
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val allDestinations = remember {
        listOf(
            NavDestination(NoorRoutes.ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, true),
            NavDestination(NoorRoutes.ROUTE_TASBEEHAT, "Tasbeehat", Icons.Rounded.FormatListBulleted, Icons.Outlined.FormatListBulleted, true),
            NavDestination(NoorRoutes.ROUTE_COUNTER, "Counter", Icons.Rounded.TouchApp, Icons.Rounded.TouchApp, true),
            NavDestination(NoorRoutes.ROUTE_CHALLENGE, "100K", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, true),
            NavDestination(NoorRoutes.ROUTE_PROGRESS, "Progress", Icons.Rounded.InsertChart, Icons.Outlined.InsertChartOutlined, true),
            NavDestination(NoorRoutes.ROUTE_HISTORY, "History", Icons.Rounded.History, Icons.Outlined.History, false),
            NavDestination(NoorRoutes.ROUTE_SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, false)
        )
    }

    fun navigateSingleTop(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo(NoorRoutes.ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val linkedChallengeForCounter = remember(challenges, activeTasbeeh, activeChallengeIdForCounter) {
        when {
            activeChallengeIdForCounter != null -> challenges.firstOrNull {
                it.id == activeChallengeIdForCounter && it.tasbeehId == activeTasbeeh?.id
            }
            activeTasbeeh != null -> challenges.firstOrNull {
                it.tasbeehId == activeTasbeeh?.id && it.isActive
            }
            else -> null
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute == NoorRoutes.ROUTE_HOME,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(292.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMedium)))
                        .padding(horizontal = 20.dp, vertical = 28.dp)
                ) {
                    Column {
                        RubElHizbIcon(modifier = Modifier.size(34.dp), tint = GoldLuminous, strokeWidth = 2.2f)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontSize = 22.sp
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                allDestinations.forEach { dest ->
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = when (dest.route) {
                                    NoorRoutes.ROUTE_TASBEEHAT -> "All Tasbeehat"
                                    NoorRoutes.ROUTE_COUNTER -> "Digital Counter"
                                    NoorRoutes.ROUTE_CHALLENGE -> "100K Challenge"
                                    NoorRoutes.ROUTE_PROGRESS -> "Daily Progress"
                                    else -> dest.label
                                }
                            )
                        },
                        selected = currentRoute == dest.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navigateSingleTop(dest.route)
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == dest.route) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = null
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .testTag("drawer_item_${dest.route}")
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "100% Offline • Stored Locally",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            val showBottomBar = !useRail && currentRoute !in setOf(
                NoorRoutes.ROUTE_HISTORY,
                NoorRoutes.ROUTE_SETTINGS
            )

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        RubElHizbIcon(modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(16.dp))
                        allDestinations.forEach { dest ->
                            NavigationRailItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateSingleTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == dest.route) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 3.dp
                            ) {
                                allDestinations.filter { it.showInBottomBar }.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateSingleTop(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = NoorRoutes.ROUTE_HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(NoorRoutes.ROUTE_HOME) {
                            HomeScreen(
                                tasbeehat = tasbeehat,
                                activeTasbeeh = activeTasbeeh,
                                todayTotal = todayTotal,
                                dailyTarget = prefs.dailyTarget,
                                lifetimeTotal = lifetimeTotal,
                                todayLogs = todayLogs,
                                primaryChallenge = primaryChallenge,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onStartTasbeeh = { navigateSingleTop(NoorRoutes.ROUTE_COUNTER) },
                                onOpenTasbeeh = { id ->
                                    viewModel.selectActiveTasbeeh(id)
                                    navigateSingleTop(NoorRoutes.ROUTE_COUNTER)
                                },
                                onOpenCategory = { cat ->
                                    pendingCategoryFilter = cat
                                    navigateSingleTop(NoorRoutes.ROUTE_TASBEEHAT)
                                },
                                onOpenAllTasbeehat = {
                                    pendingCategoryFilter = "All"
                                    navigateSingleTop(NoorRoutes.ROUTE_TASBEEHAT)
                                },
                                onOpenChallenge = { navigateSingleTop(NoorRoutes.ROUTE_CHALLENGE) },
                                onOpenProgress = { navigateSingleTop(NoorRoutes.ROUTE_PROGRESS) },
                                onOpenHistory = { navController.navigate(NoorRoutes.ROUTE_HISTORY) },
                                onOpenSettings = { navController.navigate(NoorRoutes.ROUTE_SETTINGS) }
                            )
                        }

                        composable(NoorRoutes.ROUTE_TASBEEHAT) {
                            TasbeehatScreen(
                                tasbeehat = tasbeehat,
                                initialCategory = pendingCategoryFilter,
                                onSelectTasbeeh = { id ->
                                    viewModel.selectActiveTasbeeh(id)
                                    navigateSingleTop(NoorRoutes.ROUTE_COUNTER)
                                },
                                onAddCustom = { name, arabic, translit, meaning, target, targetDate ->
                                    viewModel.addCustomTasbeeh(name, arabic, translit, meaning, target, targetDate)
                                },
                                onUpdateTasbeeh = { viewModel.updateTasbeeh(it) },
                                onDeleteCustom = { viewModel.deleteCustomTasbeeh(it) }
                            )
                        }

                        composable(NoorRoutes.ROUTE_COUNTER) {
                            CounterScreen(
                                tasbeehat = tasbeehat,
                                activeTasbeeh = activeTasbeeh,
                                linkedChallenge = linkedChallengeForCounter,
                                todayTotal = todayTotal,
                                undoAvailableCount = undoCountForActive,
                                isPaused = isPaused,
                                keepScreenOn = prefs.keepScreenOn,
                                onTapCount = { viewModel.onCounterTap() },
                                onUndo = { viewModel.undoLastTap() },
                                onReset = { viewModel.resetActiveTasbeeh() },
                                onTogglePause = { viewModel.togglePause() },
                                onSwitchTasbeeh = { id -> viewModel.selectActiveTasbeeh(id) },
                                onOpenChallenge = { navigateSingleTop(NoorRoutes.ROUTE_CHALLENGE) }
                            )
                        }

                        composable(NoorRoutes.ROUTE_CHALLENGE) {
                            ChallengeScreen(
                                challenges = challenges,
                                tasbeehat = tasbeehat,
                                onContinueChallenge = { ch ->
                                    viewModel.selectActiveTasbeeh(ch.tasbeehId, ch.id)
                                    navigateSingleTop(NoorRoutes.ROUTE_COUNTER)
                                },
                                onCreateChallenge = { t, target, title ->
                                    viewModel.startNewChallenge(t, target, title)
                                },
                                onDeleteChallenge = { viewModel.deleteChallenge(it) }
                            )
                        }

                        composable(NoorRoutes.ROUTE_PROGRESS) {
                            ProgressScreen(
                                todayIso = todayIso,
                                selectedDateIso = selectedCalendarDate,
                                todayTotal = todayTotal,
                                dailyTarget = prefs.dailyTarget,
                                weeklyTotal = weeklyTotal,
                                monthlyTotal = monthlyTotal,
                                lifetimeTotal = lifetimeTotal,
                                activeDaysCount = activeDaysCount,
                                last35DaysTotals = last35DaysTotals,
                                selectedDateLogs = selectedDateLogs,
                                tasbeehat = tasbeehat,
                                onSelectDate = { viewModel.selectCalendarDate(it) },
                                onOpenHistory = { navController.navigate(NoorRoutes.ROUTE_HISTORY) },
                                onOpenTasbeeh = { id ->
                                    viewModel.selectActiveTasbeeh(id)
                                    navigateSingleTop(NoorRoutes.ROUTE_COUNTER)
                                }
                            )
                        }

                        composable(NoorRoutes.ROUTE_HISTORY) {
                            HistoryScreen(
                                historyRows = historyRows,
                                onBack = { navController.popBackStack() },
                                onOpenTasbeeh = { id ->
                                    viewModel.selectActiveTasbeeh(id)
                                    navigateSingleTop(NoorRoutes.ROUTE_COUNTER)
                                }
                            )
                        }

                        composable(NoorRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                prefs = prefs,
                                reminders = reminders,
                                onBack = { navController.popBackStack() },
                                onThemeChange = { viewModel.setThemeMode(it) },
                                onDailyTargetChange = { viewModel.setDailyTarget(it) },
                                onVibrationEnabledChange = { viewModel.setVibrationEnabled(it) },
                                onVibrationStrengthChange = { viewModel.setVibrationStrength(it) },
                                onSoundEnabledChange = { viewModel.setSoundEnabled(it) },
                                onKeepScreenOnChange = { viewModel.setKeepScreenOn(it) },
                                onToggleReminder = { rem, enabled -> viewModel.toggleReminder(rem, enabled) },
                                onUpdateReminderTime = { rem, h, m -> viewModel.updateReminderTime(rem, h, m) },
                                onTestReminder = { rem -> viewModel.sendTestNotification(rem) },
                                onExportBackup = {
                                    val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                                    exportBackupLauncher.launch("noor_tasbeeh_backup_$stamp.json")
                                },
                                onImportBackup = {
                                    importBackupLauncher.launch(arrayOf("application/json", "text/plain"))
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Celebratory completion modal when a Challenge target is reached
    celebrationChallenge?.let { completed ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissCelebration() },
            icon = {
                RubElHizbIcon(modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.secondary, strokeWidth = 2.4f)
            },
            title = {
                Text(
                    text = "MashaAllah! Target Completed",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ArabicText(
                        text = "الْحَمْدُ لِلّٰهِ",
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You reached ${formatCount(completed.targetCount)} repetitions in \"${completed.title}\". You may continue reciting beyond the target or begin a new challenge.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissCelebration() },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Continue Beyond Target") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        viewModel.dismissCelebration()
                        navigateSingleTop(NoorRoutes.ROUTE_CHALLENGE)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("View Challenges") }
            }
        )
    }
}
