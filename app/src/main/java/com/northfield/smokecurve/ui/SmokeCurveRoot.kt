package com.northfield.smokecurve.ui

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.smokecurve.R
import com.northfield.smokecurve.data.local.PrefToggle
import com.northfield.smokecurve.notification.CookNotificationManager
import com.northfield.smokecurve.ui.components.PinnedTelemetryHeader
import com.northfield.smokecurve.ui.components.ProPaywallSheet
import com.northfield.smokecurve.ui.screens.AddPitProfileDialog
import com.northfield.smokecurve.ui.screens.CureLabScreen
import com.northfield.smokecurve.ui.screens.HistoryAndPitsScreen
import com.northfield.smokecurve.ui.screens.LogProbeDialog
import com.northfield.smokecurve.ui.screens.SettingsSheet
import com.northfield.smokecurve.ui.screens.TimelineWorkbenchScreen
import com.northfield.smokecurve.ui.screens.WoodAndAiScreen
import com.northfield.smokecurve.ui.theme.SmokeCurveTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SmokeCurveRoot(viewModel: SmokeCurveViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.toggleLiveNotification(true)
    }

    LaunchedEffect(state.bannerMessage) {
        state.bannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    SmokeCurveTheme(useDynamicColor = state.preferences.useDynamicColor) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true }
                .navigationBarsPadding(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PinnedTelemetryHeader(
                        plan = state.plan,
                        isProUnlocked = state.billingState.isProUnlocked,
                        onOpenPaywall = { viewModel.setOverlay(SmokeCurveOverlay.PAYWALL) },
                        onOpenSettings = { viewModel.setOverlay(SmokeCurveOverlay.SETTINGS) },
                    )
                    InstrumentModeRail(selectedTab = state.selectedTab, onSelectTab = viewModel::selectTab)
                }
            },
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                SmokeCurveActiveTabContent(
                    state = state,
                    viewModel = viewModel,
                    context = context,
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                )
            }
        }
        SmokeCurveOverlays(state = state, viewModel = viewModel)
    }
}

@Composable
private fun SmokeCurveActiveTabContent(
    state: SmokeCurveUiState,
    viewModel: SmokeCurveViewModel,
    context: Context,
    onRequestNotificationPermission: () -> Unit,
) {
    when (state.selectedTab) {
        InstrumentTab.TIMELINE -> TimelineWorkbenchScreen(
            plan = state.plan,
            probeLogs = state.probeLogs,
            activeStage = state.preferences.activeStage,
            useCelsius = state.preferences.useCelsius,
            useMetricWeight = state.preferences.useMetricWeight,
            liveNotificationEnabled = state.preferences.liveNotificationEnabled,
            onUpdatePlan = viewModel::updatePlan,
            onSelectStage = viewModel::selectCookStage,
            onToggleNotification = { wantEnable ->
                if (wantEnable &&
                    !CookNotificationManager.hasNotificationPermission(context) &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ) {
                    onRequestNotificationPermission()
                } else {
                    viewModel.toggleLiveNotification(wantEnable)
                }
            },
            onOpenProbeDialog = { viewModel.setOverlay(SmokeCurveOverlay.PROBE_DIALOG) },
            onSaveCook = viewModel::saveCurrentCookToJournal,
            onExportCsv = { viewModel.shareExport(context, "schedule_csv") },
            onExportPdf = { viewModel.shareExport(context, "pdf") },
        )
        InstrumentTab.CURE_LAB -> CureLabScreen(
            cureResult = state.cureResult,
            onUpdateInput = viewModel::updateCureInput,
            onSaveBatch = viewModel::saveCureBatch,
            onShareCureCsv = { viewModel.shareExport(context, "cure_csv") },
        )
        InstrumentTab.WOOD_AI -> WoodAndAiScreen(
            selectedProtein = state.selectedProtein,
            isProUnlocked = state.billingState.isProUnlocked,
            aiPhotoUri = state.aiPhotoUri,
            aiTempText = state.aiCurrentTempText,
            aiHoursText = state.aiHoursElapsedText,
            aiNotesText = state.aiNotesText,
            aiLoading = state.aiLoading,
            aiAdvice = state.aiAdvice,
            onSelectProtein = viewModel::selectWoodProtein,
            onPickPhoto = viewModel::setAiPhotoUri,
            onUpdateAiFields = viewModel::updateAiFields,
            onRunAiAnalysis = viewModel::runBarkAiAnalysis,
            onOpenPaywall = { viewModel.setOverlay(SmokeCurveOverlay.PAYWALL) },
        )
        InstrumentTab.HISTORY -> HistoryAndPitsScreen(
            savedCooks = state.savedCooks,
            savedCures = state.savedCures,
            pitProfiles = state.pitProfiles,
            onOpenAddPitDialog = { viewModel.setOverlay(SmokeCurveOverlay.ADD_PIT_DIALOG) },
            onExportBackupJson = { viewModel.shareExport(context, "backup_json") },
            onImportBackupJson = viewModel::importBackupJson,
        )
    }
}

@Composable
private fun SmokeCurveOverlays(
    state: SmokeCurveUiState,
    viewModel: SmokeCurveViewModel,
) {
    when (state.activeOverlay) {
        SmokeCurveOverlay.PROBE_DIALOG -> LogProbeDialog(
            defaultTempF = state.plan.input.wrapTempF,
            onSave = viewModel::logProbeCheckpoint,
            onDismiss = { viewModel.setOverlay(null) },
        )
        SmokeCurveOverlay.ADD_PIT_DIALOG -> AddPitProfileDialog(
            onSave = viewModel::addPitProfile,
            onDismiss = { viewModel.setOverlay(null) },
        )
        SmokeCurveOverlay.PAYWALL -> ProPaywallSheet(
            billingState = state.billingState,
            debugPreviewEnabled = state.preferences.debugProPreview,
            onSelectProduct = viewModel::launchPurchase,
            onRestorePurchases = viewModel::restorePurchases,
            onToggleDebugPreview = { viewModel.setPreferenceToggle(PrefToggle.DEBUG_PRO_PREVIEW, it) },
            onDismiss = { viewModel.setOverlay(null) },
        )
        SmokeCurveOverlay.SETTINGS -> SettingsSheet(
            preferences = state.preferences,
            cloudAuthState = state.cloudAuthState,
            onToggleCelsius = { viewModel.setPreferenceToggle(PrefToggle.CELSIUS, it) },
            onToggleMetric = { viewModel.setPreferenceToggle(PrefToggle.METRIC_WEIGHT, it) },
            onToggleDynamicColor = { viewModel.setPreferenceToggle(PrefToggle.DYNAMIC_COLOR, it) },
            onGoogleSignIn = viewModel::signInWithGoogle,
            onSignOut = viewModel::signOutGoogle,
            onSyncNow = viewModel::syncCloudNow,
            onDismiss = { viewModel.setOverlay(null) },
        )
        null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstrumentModeRail(
    selectedTab: InstrumentTab,
    onSelectTab: (InstrumentTab) -> Unit,
) {
    val tabs = listOf(
        Triple(InstrumentTab.TIMELINE, R.string.tab_timeline, "tab_timeline"),
        Triple(InstrumentTab.CURE_LAB, R.string.tab_cure, "tab_cure"),
        Triple(InstrumentTab.WOOD_AI, R.string.tab_wood_ai, "tab_wood_ai"),
        Triple(InstrumentTab.HISTORY, R.string.tab_history, "tab_history"),
    )
    SecondaryTabRow(selectedTabIndex = selectedTab.ordinal) {
        tabs.forEach { (tab, titleRes, tag) ->
            Tab(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                text = {
                    Text(
                        text = stringResource(titleRes),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag(tag),
            )
        }
    }
}
