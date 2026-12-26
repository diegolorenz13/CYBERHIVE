package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CloudBackupDialog
import com.example.ui.components.CyberHiveDrawerContent
import com.example.ui.screens.SplitsScreen
import com.example.ui.screens.apiaries.ApiariesScreen
import com.example.ui.screens.bloom.BloomCalendarScreen
import com.example.ui.screens.calculators.HoneyJarsYieldCalculatorScreen
import com.example.ui.screens.calculators.SyrupNutritionCalculatorScreen
import com.example.ui.screens.calculators.VarroaBroodCalculatorScreen
import com.example.ui.screens.reminders.RemindersScreen
import com.example.ui.screens.frames.FrameMapScreen
import com.example.ui.screens.hives.HiveDetailScreen
import com.example.ui.screens.hives.HiveFolderScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.inspections.NewInspectionScreen
import com.example.ui.screens.more.*
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.screens.stats.StatsScreen
import com.example.ui.screens.treatments.TreatmentsScreen
import com.example.ui.screens.varroa.VarroaScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.CyberHiveViewModel
import kotlinx.coroutines.launch

enum class MainDestination(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    APIARIES("Apiari", Icons.Filled.Hive, Icons.Outlined.Hive),
    TREATMENTS("Trattamenti", Icons.Filled.Medication, Icons.Outlined.Medication),
    VARROA("Varroa", Icons.Filled.BugReport, Icons.Outlined.BugReport),
    BLOOM("Fioriture", Icons.Filled.LocalFlorist, Icons.Outlined.LocalFlorist),
    STATS("Raccolti", Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CyberHiveApp() {
    val viewModel: CyberHiveViewModel = viewModel()

    val isOnboarded by viewModel.isOnboardingCompleted.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val apiaries by viewModel.allApiaries.collectAsStateWithLifecycle()
    val hives by viewModel.allHives.collectAsStateWithLifecycle()
    val allTodos by viewModel.allTodos.collectAsStateWithLifecycle()
    val fieldReminders by viewModel.fieldReminders.collectAsStateWithLifecycle()
    val homeTasks by viewModel.homeTasks.collectAsStateWithLifecycle()
    val treatments by viewModel.allTreatments.collectAsStateWithLifecycle()
    val varroaRecords by viewModel.allVarroa.collectAsStateWithLifecycle()
    val harvests by viewModel.allHarvests.collectAsStateWithLifecycle()
    val splits by viewModel.allSplits.collectAsStateWithLifecycle()
    val inventory by viewModel.allInventory.collectAsStateWithLifecycle()
    val diaryEntries by viewModel.allDiaryEntries.collectAsStateWithLifecycle()
    val swarmTraps by viewModel.allSwarmTraps.collectAsStateWithLifecycle()
    val recentInspections by viewModel.recentInspections.collectAsStateWithLifecycle()
    val selectedApiaryId by viewModel.selectedApiaryId.collectAsStateWithLifecycle()
    val selectedHiveId by viewModel.selectedHiveId.collectAsStateWithLifecycle()
    val isTextEnlarged by viewModel.isTextSizeEnlarged.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val lastSavedAt by viewModel.lastSavedAt.collectAsStateWithLifecycle()
    val lastSavedAction by viewModel.lastSavedAction.collectAsStateWithLifecycle()

    val activeApiary by viewModel.activeApiary.collectAsStateWithLifecycle()
    val activeHive by viewModel.activeHive.collectAsStateWithLifecycle()

    val authUserState by viewModel.authUserState.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var showCloudBackupDialog by remember { mutableStateOf(false) }

    // Onboarding Gate
    if (!isOnboarded && apiaries.isEmpty()) {
        OnboardingScreen(
            onComplete = { apiaryName, zone, location, hiveName, colorHex ->
                viewModel.createApiaryWithFirstHive(
                    apiaryName = apiaryName,
                    zone = zone,
                    location = location,
                    latitude = 0.0,
                    longitude = 0.0,
                    hiveName = hiveName,
                    colorHex = colorHex
                )
                viewModel.setOnboardingCompleted(true)
            },
            onSkipWithDemo = {
                viewModel.reloadDemoData()
                viewModel.setOnboardingCompleted(true)
            }
        )
        return
    }

    // Back handling
    BackHandler(enabled = currentScreen != "HOME") {
        when {
            currentScreen in listOf("HIVE_DETAIL", "HIVE_FOLDER") -> viewModel.navigateTo("APIARIES")
            currentScreen in listOf("NEW_INSPECTION", "FRAME_MAP") -> viewModel.navigateTo("HIVE_DETAIL")
            currentScreen in listOf("REMINDERS", "HOME_TODOS", "CALC_HONEY_JARS", "CALC_SYRUP", "CALC_VARROA", "INVENTORY", "DIARY", "SWARM_TRAPS", "SETTINGS_BACKUP", "SPLITS", "MORE") -> viewModel.navigateTo("HOME")
            else -> viewModel.navigateTo("HOME")
        }
    }

    val isTopLevelScreen = currentScreen in listOf("HOME", "APIARIES", "TREATMENTS", "VARROA", "BLOOM", "STATS")

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopLevelScreen,
        drawerContent = {
            CyberHiveDrawerContent(
                currentScreen = currentScreen,
                isTextEnlarged = isTextEnlarged,
                onNavigate = { destId ->
                    coroutineScope.launch { drawerState.close() }
                    if (destId == "CLOUD_BACKUP") {
                        showCloudBackupDialog = true
                    } else {
                        viewModel.navigateTo(destId)
                    }
                },
                onOpenCloudBackup = {
                    coroutineScope.launch { drawerState.close() }
                    showCloudBackupDialog = true
                },
                onToggleTextSize = {
                    viewModel.toggleTextSize()
                },
                onReloadDemoData = {
                    coroutineScope.launch { drawerState.close() }
                    viewModel.reloadDemoData()
                },
                onCloseDrawer = {
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            containerColor = BackgroundLight,
            bottomBar = {
                if (isTopLevelScreen) {
                    Surface(
                        color = GlassSurface,
                        shadowElevation = 16.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp,
                            modifier = Modifier.height(72.dp)
                        ) {
                            MainDestination.values().forEach { destination ->
                                val isSelected = (currentScreen == destination.name)
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateTo(destination.name) },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                                            contentDescription = destination.title,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = destination.title,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyberBluePrimary,
                                        selectedTextColor = CyberBluePrimary,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                        indicatorColor = CyberBlueContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (currentScreen) {
                    "HOME" -> {
                        HomeScreen(
                            apiaries = apiaries,
                            hives = hives,
                            todos = fieldReminders,
                            isTextEnlarged = isTextEnlarged,
                            onToggleTextSize = { viewModel.toggleTextSize() },
                            onSelectHive = { hiveId ->
                                viewModel.selectHive(hiveId)
                            },
                            onSelectApiary = {
                                viewModel.navigateTo("APIARIES")
                            },
                            onNewInspection = {
                                viewModel.navigateTo("NEW_INSPECTION")
                            },
                            onNewTreatment = {
                                viewModel.navigateTo("TREATMENTS")
                            },
                            onNewHarvest = {
                                viewModel.navigateTo("STATS")
                            },
                            onNewSplit = {
                                viewModel.navigateTo("SPLITS")
                            },
                            onOpenVarroa = {
                                viewModel.navigateTo("VARROA")
                            },
                            onOpenDiary = {
                                viewModel.navigateTo("DIARY")
                            },
                            onToggleTodo = { todo -> viewModel.toggleTodoCompleted(todo) },
                            onViewAllTodos = { viewModel.navigateTo("REMINDERS") },
                            onExploreAllHives = { viewModel.navigateTo("APIARIES") },
                            onOpenDrawer = {
                                coroutineScope.launch { drawerState.open() }
                            }
                        )
                    }

                    "APIARIES" -> {
                        ApiariesScreen(
                            apiaries = apiaries,
                            allHives = hives,
                            selectedApiaryId = selectedApiaryId,
                            onSelectApiary = { id -> viewModel.selectApiary(id) },
                            onSelectHive = { hiveId -> viewModel.selectHive(hiveId) },
                            onCreateApiary = { name, zone, location ->
                                viewModel.createApiary(
                                    name = name,
                                    zone = zone,
                                    location = location
                                )
                            },
                            onUpdateApiary = { apiary -> viewModel.updateApiary(apiary) },
                            onDeleteApiary = { apiary -> viewModel.deleteApiary(apiary) },
                            onCreateHive = { apiaryId, name, colorHex ->
                                viewModel.createHive(apiaryId = apiaryId, name = name, colorHex = colorHex)
                            }
                        )
                    }

                    "HIVE_DETAIL" -> {
                        val currentH = activeHive ?: hives.firstOrNull()
                        if (currentH != null) {
                            val currentApiary = apiaries.firstOrNull { it.id == currentH.apiaryId }
                            val hiveInspections = recentInspections.filter { it.hiveId == currentH.id }
                            val hiveTreatments = treatments.filter { it.hiveId == currentH.id || it.hiveId == null }
                            val hiveVarroa = varroaRecords.filter { it.hiveId == currentH.id }

                            HiveDetailScreen(
                                hive = currentH,
                                apiary = currentApiary,
                                inspections = hiveInspections,
                                varroaRecords = hiveVarroa,
                                treatments = hiveTreatments,
                                harvests = harvests,
                                onBack = { viewModel.navigateTo("APIARIES") },
                                onOpenFolder = { hiveId ->
                                    viewModel.openHiveFolder(hiveId)
                                },
                                onNewInspection = { hiveId ->
                                    viewModel.selectHive(hiveId)
                                    viewModel.navigateTo("NEW_INSPECTION")
                                },
                                onOpenFrameMap = { hiveId ->
                                    viewModel.selectHive(hiveId)
                                    viewModel.navigateTo("FRAME_MAP")
                                },
                                onNewVarroa = { viewModel.navigateTo("VARROA") },
                                onNewTreatment = { viewModel.navigateTo("TREATMENTS") },
                                onNewHarvest = { viewModel.navigateTo("STATS") },
                                onUpdateHive = { updated -> viewModel.updateHive(updated) },
                                onDeleteHive = { toDelete ->
                                    viewModel.deleteHive(toDelete)
                                    viewModel.navigateTo("APIARIES")
                                }
                            )
                        } else {
                            viewModel.navigateTo("APIARIES")
                        }
                    }

                    "NEW_INSPECTION" -> {
                        val inspectionHive = activeHive ?: hives.firstOrNull()
                        if (inspectionHive != null) {
                            NewInspectionScreen(
                                hive = inspectionHive,
                                onBack = { viewModel.navigateTo("HIVE_DETAIL") },
                                onAutoSave = { sessionKey, inspectionDate, temperament, strength, queenSeen, eggsPresent, broodState, queenCellsCount, queenCellsType, varroaCount, diseaseSacBrood, diseaseFoulbrood, diseaseDeformedWing, diseaseNosema, pestWaxMoth, pestAnts, pestWasps, honeyStoresPercent, pollenStoresPercent, spaceAvailablePercent, feedingNeeded, notes, photoUri, nextCheckPlan, onSaved ->
                                    viewModel.autoSaveInspectionAsync(
                                        sessionKey = sessionKey,
                                        hiveId = inspectionHive.id,
                                        inspectionDate = inspectionDate,
                                        temperament = temperament,
                                        strength = strength,
                                        queenSeen = queenSeen,
                                        eggsPresent = eggsPresent,
                                        broodState = broodState,
                                        queenCellsCount = queenCellsCount,
                                        queenCellsType = queenCellsType,
                                        varroaCount = varroaCount,
                                        diseaseSacBrood = diseaseSacBrood,
                                        diseaseFoulbrood = diseaseFoulbrood,
                                        diseaseDeformedWing = diseaseDeformedWing,
                                        diseaseNosema = diseaseNosema,
                                        pestWaxMoth = pestWaxMoth,
                                        pestAnts = pestAnts,
                                        pestWasps = pestWasps,
                                        honeyStoresPercent = honeyStoresPercent,
                                        pollenStoresPercent = pollenStoresPercent,
                                        spaceAvailablePercent = spaceAvailablePercent,
                                        feedingNeeded = feedingNeeded,
                                        notes = notes,
                                        photoUri = photoUri,
                                        nextCheckPlan = nextCheckPlan,
                                        onSaved = onSaved
                                    )
                                },
                                onDiscardSaved = { savedId, sessionKey ->
                                    viewModel.deleteInspectionById(savedId, sessionKey)
                                }
                            )
                        } else {
                            LaunchedEffect(Unit) { viewModel.navigateTo("APIARIES") }
                        }
                    }

                    "FRAME_MAP" -> {
                        val frameHive = activeHive ?: hives.firstOrNull()
                        if (frameHive != null) {
                            val latestFrames by viewModel.getLatestFrameMapForHive(frameHive.id)
                                .collectAsStateWithLifecycle(initialValue = emptyList())
                            FrameMapScreen(
                                hive = frameHive,
                                existingFrames = latestFrames,
                                onBack = { viewModel.navigateTo("HIVE_DETAIL") },
                                onAutoSaveFrames = { snapshotDate, frames ->
                                    viewModel.saveFrameMaps(frameHive.id, snapshotDate, frames)
                                }
                            )
                        }
                    }

                    "TREATMENTS" -> {
                        TreatmentsScreen(
                            treatments = treatments,
                            apiaries = apiaries,
                            hives = hives,
                            onSaveTreatment = { apiaryId, hiveId, prod, active, dose, withDays, notes ->
                                viewModel.saveTreatment(apiaryId, hiveId, prod, active, dose, withDays, notes)
                            },
                            onDeleteTreatment = { viewModel.deleteTreatment(it) }
                        )
                    }

                    "VARROA" -> {
                        VarroaScreen(
                            varroaRecords = varroaRecords,
                            hives = hives,
                            onSaveVarroa = { hiveId, count, method, notes ->
                                viewModel.saveVarroaRecord(hiveId, count, method, notes)
                            },
                            onDeleteVarroa = { viewModel.deleteVarroa(it) }
                        )
                    }

                    "BLOOM" -> {
                        BloomCalendarScreen()
                    }

                    "STATS" -> {
                        StatsScreen(
                            harvests = harvests,
                            apiaries = apiaries,
                            hives = hives,
                            onSaveHarvest = { apiaryId, hiveId, kg, honeyType, notes ->
                                viewModel.saveHarvest(apiaryId, hiveId, kg, honeyType, notes)
                            },
                            onDeleteHarvest = { viewModel.deleteHarvest(it) }
                        )
                    }

                    "MORE" -> {
                        MoreMenuScreen(
                            onNavigateTo = { destId ->
                                if (destId == "CLOUD_BACKUP") {
                                    showCloudBackupDialog = true
                                } else {
                                    viewModel.navigateTo(destId)
                                }
                            }
                        )
                    }

                    "REMINDERS", "HOME_TODOS" -> {
                        RemindersScreen(
                            todos = allTodos,
                            apiaries = apiaries,
                            hives = hives,
                            onBack = { viewModel.navigateTo("HOME") },
                            onToggleTodo = { viewModel.toggleTodoCompleted(it) },
                            onSaveTodo = { title, desc, isHome, priority, dueDate, apiaryId, hiveId, enableNotification ->
                                viewModel.saveTodo(
                                    title = title,
                                    description = desc,
                                    isAtHome = isHome,
                                    priority = priority,
                                    dueDate = dueDate,
                                    apiaryId = apiaryId,
                                    hiveId = hiveId,
                                    enableNotification = enableNotification
                                )
                            },
                            onDeleteTodo = { viewModel.deleteTodo(it) }
                        )
                    }

                    "CALC_HONEY_JARS" -> {
                        HoneyJarsYieldCalculatorScreen(
                            harvests = harvests,
                            onBack = { viewModel.navigateTo("HOME") }
                        )
                    }

                    "CALC_SYRUP" -> {
                        SyrupNutritionCalculatorScreen(
                            onBack = { viewModel.navigateTo("HOME") }
                        )
                    }

                    "CALC_VARROA" -> {
                        VarroaBroodCalculatorScreen(
                            onBack = { viewModel.navigateTo("HOME") }
                        )
                    }

                    "INVENTORY" -> {
                        InventoryScreen(
                            inventory = inventory,
                            onBack = { viewModel.navigateTo("HOME") },
                            onUpdateQuantity = { item, delta ->
                                viewModel.updateInventoryQuantity(item, delta)
                            },
                            onSaveItem = { name, cat, qty, min, unit ->
                                viewModel.saveInventoryItem(name, cat, qty, min, unit)
                            },
                            onDeleteItem = { viewModel.deleteInventory(it) }
                        )
                    }

                    "DIARY" -> {
                        DiaryScreen(
                            diaryEntries = diaryEntries,
                            apiaries = apiaries,
                            onBack = { viewModel.navigateTo("HOME") },
                            onSaveEntry = { title, content, apiaryId, weather, temp ->
                                viewModel.saveDiaryEntry(title, content, apiaryId, null, weather, temp, null)
                            },
                            onDeleteEntry = { viewModel.deleteDiaryEntry(it) }
                        )
                    }

                    "SWARM_TRAPS" -> {
                        SwarmTrapsScreen(
                            swarmTraps = swarmTraps,
                            apiaries = apiaries,
                            onBack = { viewModel.navigateTo("HOME") },
                            onSaveTrap = { name, loc, apiaryId, notes ->
                                viewModel.saveSwarmTrap(name, loc, apiaryId, notes)
                            },
                            onConvertTrapToHive = { trap, targetApiaryId, hiveName ->
                                viewModel.convertSwarmTrapToHive(trap, targetApiaryId, hiveName)
                                viewModel.navigateTo("APIARIES")
                            },
                            onDeleteTrap = { viewModel.deleteSwarmTrap(it) }
                        )
                    }


                    "SETTINGS_BACKUP" -> {
                        SettingsBackupScreen(
                            userProfile = userProfile,
                            onUpdateUserProfile = { viewModel.updateUserProfile(it) },
                            lastSavedAt = lastSavedAt,
                            lastSavedAction = lastSavedAction,
                            onBack = { viewModel.navigateTo("HOME") },
                            onReloadDemoData = { viewModel.reloadDemoData() },
                            onClearAllData = { viewModel.clearAllData() },
                            onGetJsonExport = { viewModel.getExportJson() }
                        )
                    }

                "SPLITS" -> {
                    SplitsScreen(
                        splits = splits,
                        apiaries = apiaries,
                        hives = hives,
                        onSaveSplit = { name, splitType, targetApiaryId, donor1Name, donor1Brood, donor1Store, donor2Name, donor2Brood, donor2Store, shakenBeesNotes, queenType, queenDetails, notes, createAsHive ->
                            viewModel.saveColonySplit(
                                name = name,
                                splitType = splitType,
                                targetApiaryId = targetApiaryId,
                                donorHive1Name = donor1Name,
                                donorHive1BroodFrames = donor1Brood,
                                donorHive1StoreFrames = donor1Store,
                                donorHive2Name = donor2Name,
                                donorHive2BroodFrames = donor2Brood,
                                donorHive2StoreFrames = donor2Store,
                                shakenBeesNotes = shakenBeesNotes,
                                queenType = queenType,
                                queenDetails = queenDetails,
                                notes = notes,
                                createAsHiveEntity = createAsHive
                            )
                        },
                        onUpdateSplit = { viewModel.updateColonySplit(it) },
                        onDeleteSplit = { viewModel.deleteColonySplit(it) },
                        onNavigateBack = { viewModel.navigateTo("HOME") }
                    )
                }

                "HIVE_FOLDER" -> {
                    val currentH = activeHive ?: hives.firstOrNull()
                    if (currentH != null) {
                        val currentApiary = apiaries.firstOrNull { it.id == currentH.apiaryId }
                        val hiveInspections = recentInspections.filter { it.hiveId == currentH.id }
                        val hiveTreatments = treatments.filter { it.hiveId == currentH.id || it.hiveId == null }
                        val hiveVarroa = varroaRecords.filter { it.hiveId == currentH.id }

                        HiveFolderScreen(
                            hive = currentH,
                            apiary = currentApiary,
                            inspections = hiveInspections,
                            treatments = hiveTreatments,
                            varroaRecords = hiveVarroa,
                            onBack = { viewModel.navigateTo("HIVE_DETAIL") },
                            onNewManualInspection = { hiveId ->
                                viewModel.selectHive(hiveId)
                                viewModel.navigateTo("NEW_INSPECTION")
                            },
                            onOpenFrameMap = { hiveId ->
                                viewModel.selectHive(hiveId)
                                viewModel.navigateTo("FRAME_MAP")
                            },
                            onUpdateHive = { updated -> viewModel.updateHive(updated) }
                        )
                    } else {
                        viewModel.navigateTo("APIARIES")
                    }
                }
            }
        }
    }

    // Personal Cloud Backup Dialog (no family sharing)
    if (showCloudBackupDialog) {
        CloudBackupDialog(
            authUserState = authUserState,
            onDismiss = { showCloudBackupDialog = false },
            onGoogleSignIn = {
                (context as? android.app.Activity)?.let { act ->
                    viewModel.firestoreManager.signInWithGoogle(act, coroutineScope)
                }
            },
            onGoogleSignOut = {
                viewModel.firestoreManager.signOut(coroutineScope)
            },
            onSyncFirestore = {
                viewModel.syncWithFirestore()
            }
        )
    }
    }
}

