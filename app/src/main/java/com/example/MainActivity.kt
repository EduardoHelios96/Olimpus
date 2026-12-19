package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.LocaleHelper
import com.example.ui.components.SystemBannerOverlay
import com.example.ui.screens.AjustesScreen
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HistorialScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.TemploScreen
import com.example.ui.theme.DarkMarble
import com.example.ui.theme.MarbleMuted
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OlympicGold
import com.example.ui.theme.OlymposTheme
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.OlymposViewModel
import com.example.ui.viewmodel.SystemBannerTone

private data class NavItemSpec(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItemSpec(AppDestination.TEMPLE, R.string.nav_temple, Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance, "nav_temple"),
    NavItemSpec(AppDestination.ARENA, R.string.nav_arena, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_arena"),
    NavItemSpec(AppDestination.GALLERY, R.string.nav_gallery, Icons.Filled.PhotoLibrary, Icons.Outlined.PhotoLibrary, "nav_gallery"),
    NavItemSpec(AppDestination.HISTORY, R.string.nav_history, Icons.Filled.History, Icons.Outlined.History, "nav_history"),
    NavItemSpec(AppDestination.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable full-bleed edge-to-edge display
        enableEdgeToEdge()

        setContent {
            OlymposTheme {
                OlymposApp()
            }
        }
    }
}

@Composable
private fun OlymposApp(vm: OlymposViewModel = viewModel()) {
    val dashboard by vm.dashboardState.collectAsStateWithLifecycle()
    val currentDest by vm.currentDestination.collectAsStateWithLifecycle()
    val arena by vm.arenaState.collectAsStateWithLifecycle()
    val pendingPhotoPath by vm.pendingPhotoPath.collectAsStateWithLifecycle()
    val banner by vm.banner.collectAsStateWithLifecycle()
    val exportState by vm.exportState.collectAsStateWithLifecycle()

    val baseContext = LocalContext.current
    val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
    val backPressedDispatcherOwner = LocalOnBackPressedDispatcherOwner.current
    val localizedContext = remember(baseContext, dashboard.prefs.languageCode) {
        LocaleHelper.wrapContext(baseContext, dashboard.prefs.languageCode)
    }

    var historyInitialTab by remember { mutableIntStateOf(0) }

    // Trigger Android Share Sheet when backup file is exported
    LaunchedEffect(exportState) {
        val state = exportState ?: return@LaunchedEffect
        val uri = state.uri
        if (uri != null) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = state.mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, state.formatLabel)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            baseContext.startActivity(chooser)
        }
        vm.consumeExportState()
    }

    val providedLocals = buildList {
        add(LocalContext provides localizedContext)
        if (activityResultRegistryOwner != null) {
            add(LocalActivityResultRegistryOwner provides activityResultRegistryOwner)
        }
        if (backPressedDispatcherOwner != null) {
            add(LocalOnBackPressedDispatcherOwner provides backPressedDispatcherOwner)
        }
    }

    CompositionLocalProvider(*providedLocals.toTypedArray()) {
        if (!dashboard.initialized) {
            Box(modifier = Modifier.fillMaxSize().background(Obsidian))
            return@CompositionLocalProvider
        }

        if (!dashboard.prefs.onboardingCompleted) {
            OnboardingScreen(
                selectedLanguage = dashboard.prefs.languageCode,
                onLanguageChange = vm::setLanguage,
                onComplete = vm::completeOnboarding
            )
            return@CompositionLocalProvider
        }

        // Handle back navigation on secondary tabs cleanly to return to Temple
        BackHandler(enabled = currentDest != AppDestination.TEMPLE) {
            vm.navigateTo(AppDestination.TEMPLE)
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Obsidian)
        ) {
            val useRail = maxWidth >= 680.dp

            val contentSlot: @Composable (Modifier) -> Unit = { contentMod ->
                Box(modifier = contentMod) {
                    AnimatedContent(
                        targetState = currentDest,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screen_transition"
                    ) { dest ->
                        when (dest) {
                            AppDestination.TEMPLE -> TemploScreen(
                                state = dashboard,
                                onEnterArena = { vm.navigateTo(AppDestination.ARENA) },
                                onOpenCodex = {
                                    historyInitialTab = 1
                                    vm.navigateTo(AppDestination.HISTORY)
                                }
                            )
                            AppDestination.ARENA -> ArenaScreen(
                                dashboard = dashboard,
                                arena = arena,
                                onModeChange = vm::setArenaMode,
                                onVariantSelect = vm::selectVariant,
                                onIncrement = vm::incrementArenaRep,
                                onDecrement = vm::decrementArenaRep,
                                onResetSet = vm::resetArenaSet,
                                onManualRepsChange = vm::updateManualReps,
                                onLogSet = vm::logCurrentArenaSet,
                                onProximityNear = vm::setProximityNear,
                                onStartRest = vm::startRestTimer,
                                onSkipRest = vm::skipRestTimer,
                                onToggleCadence = vm::toggleCadencePacer,
                                onToggleWarmupStep = vm::toggleWarmupStep
                            )
                            AppDestination.GALLERY -> GalleryScreen(
                                dashboard = dashboard,
                                pendingPhotoPath = pendingPhotoPath,
                                createCameraUri = vm::createCameraCaptureUri,
                                onPhotoCapturedOrPicked = vm::stageGalleryPhoto,
                                onSavePendingPhoto = vm::commitPendingPhoto,
                                onDiscardPendingPhoto = vm::discardPendingPhoto,
                                onUpdatePhotoNote = vm::updateProgressPhotoNote,
                                onDeletePhoto = vm::deleteProgressPhoto,
                                onCameraDenied = {
                                    vm.showBanner(
                                        localizedContext.getString(R.string.gallery_camera_denied),
                                        SystemBannerTone.INFO
                                    )
                                }
                            )
                            AppDestination.HISTORY -> HistorialScreen(
                                dashboard = dashboard,
                                initialTab = historyInitialTab,
                                onDeleteSession = vm::deleteSession
                            )
                            AppDestination.SETTINGS -> AjustesScreen(
                                dashboard = dashboard,
                                onLanguageChange = vm::setLanguage,
                                onSaveName = vm::updateWarriorName,
                                onRestSecondsChange = vm::updateDefaultRestSeconds,
                                onCadenceToggle = vm::setCadenceEnabled,
                                onHapticsToggle = vm::setHapticsEnabled,
                                onExportJsonToUri = { uri -> vm.exportBackupToUri(uri, "json") },
                                onExportCsvToUri = { uri -> vm.exportBackupToUri(uri, "csv") },
                                onExportCancelled = vm::notifyExportCancelled,
                                onCheckPenalty = { vm.checkAndApplyPenalty(silentIfNone = false) },
                                onEraseAll = vm::eraseAllData
                            )
                        }
                    }

                    SystemBannerOverlay(
                        banner = banner,
                        onDismiss = vm::dismissBanner,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }

            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NavigationRail(
                        containerColor = DarkMarble,
                        contentColor = OlympicGold,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDest == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (item.destination == AppDestination.HISTORY) historyInitialTab = 0
                                    vm.navigateTo(item.destination)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Obsidian,
                                    selectedTextColor = OlympicGold,
                                    indicatorColor = OlympicGold,
                                    unselectedIconColor = MarbleMuted,
                                    unselectedTextColor = MarbleMuted
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                    contentSlot(Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                Scaffold(
                    containerColor = Obsidian,
                    contentWindowInsets = WindowInsets.statusBars,
                    bottomBar = {
                        NavigationBar(
                            containerColor = DarkMarble,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navItems.forEach { item ->
                                val selected = currentDest == item.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (item.destination == AppDestination.HISTORY) historyInitialTab = 0
                                        vm.navigateTo(item.destination)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(item.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Obsidian,
                                        selectedTextColor = OlympicGold,
                                        indicatorColor = OlympicGold,
                                        unselectedIconColor = MarbleMuted,
                                        unselectedTextColor = MarbleMuted
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    contentSlot(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}
