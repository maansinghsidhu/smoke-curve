package com.northfield.smokecurve.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.smokecurve.data.billing.BillingRepository
import com.northfield.smokecurve.data.billing.BillingState
import com.northfield.smokecurve.data.billing.ProProduct
import com.northfield.smokecurve.data.local.AppPreferences
import com.northfield.smokecurve.data.local.CookSessionEntity
import com.northfield.smokecurve.data.local.CureBatchEntity
import com.northfield.smokecurve.data.local.PitProfileEntity
import com.northfield.smokecurve.data.local.PrefToggle
import com.northfield.smokecurve.data.local.PreferencesStore
import com.northfield.smokecurve.data.local.ProbeLogEntity
import com.northfield.smokecurve.data.local.SmokeCurveBackupCodec
import com.northfield.smokecurve.data.local.SmokeCurveDatabase
import com.northfield.smokecurve.data.remote.BarkAiAdvice
import com.northfield.smokecurve.data.remote.BarkAiAdvisor
import com.northfield.smokecurve.data.remote.BarkAiRequest
import com.northfield.smokecurve.data.remote.CloudAuthState
import com.northfield.smokecurve.data.remote.CloudSyncRepository
import com.northfield.smokecurve.data.remote.CookPdfReportBuilder
import com.northfield.smokecurve.domain.CookPlanInput
import com.northfield.smokecurve.domain.CookPlanResult
import com.northfield.smokecurve.domain.CookStage
import com.northfield.smokecurve.domain.CookTimelineEngine
import com.northfield.smokecurve.domain.CureCalculator
import com.northfield.smokecurve.domain.CureInput
import com.northfield.smokecurve.domain.CureResult
import com.northfield.smokecurve.domain.ExportSanitizer
import com.northfield.smokecurve.domain.PitType
import com.northfield.smokecurve.domain.ProbeCheckpoint
import com.northfield.smokecurve.domain.WoodProtein
import com.northfield.smokecurve.notification.CookNotificationManager
import com.northfield.smokecurve.widget.SmokeCurveGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID

enum class InstrumentTab {
    TIMELINE,
    CURE_LAB,
    WOOD_AI,
    HISTORY,
}

data class SmokeCurveUiState(
    val selectedTab: InstrumentTab = InstrumentTab.TIMELINE,
    val preferences: AppPreferences = AppPreferences(),
    val plan: CookPlanResult = CookTimelineEngine.calculate(CookPlanInput()),
    val probeLogs: List<ProbeCheckpoint> = emptyList(),
    val cureInput: CureInput = CureInput(),
    val cureResult: CureResult = CureCalculator.calculate(CureInput()),
    val selectedProtein: WoodProtein = WoodProtein.BRISKET,
    val aiPhotoUri: Uri? = null,
    val aiCurrentTempText: String = "162",
    val aiHoursElapsedText: String = "6.5",
    val aiNotesText: String = "",
    val aiLoading: Boolean = false,
    val aiAdvice: BarkAiAdvice? = null,
    val savedCooks: List<CookSessionEntity> = emptyList(),
    val savedCures: List<CureBatchEntity> = emptyList(),
    val pitProfiles: List<PitProfileEntity> = emptyList(),
    val billingState: BillingState = BillingState(),
    val cloudAuthState: CloudAuthState = CloudAuthState(),
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showProbeDialog: Boolean = false,
    val showAddPitDialog: Boolean = false,
    val bannerMessage: String? = null,
)

class SmokeCurveViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    private val db = SmokeCurveDatabase.getInstance(appContext)
    private val prefsStore = PreferencesStore(appContext)
    private val billingRepo = BillingRepository(appContext)
    private val cloudSyncRepo = CloudSyncRepository(appContext)
    private val barkAiAdvisor = BarkAiAdvisor(appContext)

    private val _uiState = MutableStateFlow(SmokeCurveUiState())
    val uiState: StateFlow<SmokeCurveUiState> = _uiState.asStateFlow()

    init {
        billingRepo.startConnection()
        cloudSyncRepo.refreshAuthState()
        seedDefaultPitProfilesIfEmpty()
        observeStreams()
    }

    private fun seedDefaultPitProfilesIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (db.pitProfileDao().count() == 0) {
                val now = System.currentTimeMillis()
                db.pitProfileDao().upsertAll(
                    listOf(
                        PitProfileEntity(
                            pitId = "pit-offset-250",
                            name = "Workhorse 1975 Offset",
                            pitType = PitType.OFFSET_STICK.name,
                            avgTempSwingF = 12,
                            fuelType = "Seasoned Post Oak Splits",
                            notes = "Clean blue smoke @ 250°F exhaust stack open",
                            updatedAtMillis = now,
                        ),
                        PitProfileEntity(
                            pitId = "pit-pellet-225",
                            name = "Backyard Pellet Pro",
                            pitType = PitType.PELLET.name,
                            avgTempSwingF = 6,
                            fuelType = "Hickory / Cherry Blend Pellets",
                            notes = "Overnight autopilot with smoke tube",
                            updatedAtMillis = now - 1000L,
                        ),
                    ),
                )
            }
        }
    }

    private fun observeStreams() {
        viewModelScope.launch {
            prefsStore.preferencesFlow.collectLatest { prefs ->
                val computed = CookTimelineEngine.calculate(prefs.activePlan)
                _uiState.update { it.copy(preferences = prefs, plan = computed) }
                billingRepo.setDebugPreviewEnabled(prefs.debugProPreview)
            }
        }
        viewModelScope.launch {
            db.probeLogDao().observeForCook("default-cook").collectLatest { logs ->
                _uiState.update { state ->
                    state.copy(
                        probeLogs = logs.map {
                            ProbeCheckpoint(
                                id = it.logId,
                                elapsedMinutes = it.elapsedMinutes,
                                internalTempF = it.internalTempF,
                                pitTempF = it.pitTempF,
                                note = it.note,
                                recordedAtMillis = it.recordedAtMillis,
                            )
                        },
                    )
                }
            }
        }
        viewModelScope.launch {
            db.cookSessionDao().observeAll().collectLatest { cooks ->
                _uiState.update { it.copy(savedCooks = cooks) }
            }
        }
        viewModelScope.launch {
            db.cureBatchDao().observeAll().collectLatest { cures ->
                _uiState.update { it.copy(savedCures = cures) }
            }
        }
        viewModelScope.launch {
            db.pitProfileDao().observeAll().collectLatest { pits ->
                _uiState.update { it.copy(pitProfiles = pits) }
            }
        }
        viewModelScope.launch {
            billingRepo.billingState.collectLatest { billing ->
                _uiState.update { it.copy(billingState = billing) }
            }
        }
        viewModelScope.launch {
            cloudSyncRepo.authState.collectLatest { auth ->
                _uiState.update { it.copy(cloudAuthState = auth) }
            }
        }
    }

    fun selectTab(tab: InstrumentTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun reconcileBillingOnResume() {
        billingRepo.reconcileOnResume()
        cloudSyncRepo.refreshAuthState()
    }

    fun updatePlan(newPlan: CookPlanInput) {
        val computed = CookTimelineEngine.calculate(newPlan)
        _uiState.update { it.copy(plan = computed) }
        viewModelScope.launch {
            prefsStore.updateActivePlan(newPlan)
            refreshNotificationAndWidget()
        }
    }

    fun selectCookStage(stage: CookStage) {
        viewModelScope.launch {
            prefsStore.updateActiveStage(stage)
            refreshNotificationAndWidget(stageOverride = stage)
        }
    }

    fun toggleLiveNotification(enable: Boolean) {
        viewModelScope.launch {
            prefsStore.setToggle(PrefToggle.LIVE_NOTIFICATION, enable)
            if (enable) {
                val state = _uiState.value
                CookNotificationManager.showOrUpdate(
                    appContext,
                    state.plan,
                    state.preferences.activeStage,
                )
            } else {
                CookNotificationManager.dismiss(appContext)
            }
            runCatching { SmokeCurveGlanceWidget().updateAll(appContext) }
        }
    }

    private suspend fun refreshNotificationAndWidget(stageOverride: CookStage? = null) {
        val state = _uiState.value
        val stage = stageOverride ?: state.preferences.activeStage
        if (state.preferences.liveNotificationEnabled) {
            CookNotificationManager.showOrUpdate(appContext, state.plan, stage)
        }
        runCatching { SmokeCurveGlanceWidget().updateAll(appContext) }
    }

    fun updateUiFlags(
        showPaywall: Boolean? = null,
        showSettings: Boolean? = null,
        showProbeDialog: Boolean? = null,
        showAddPitDialog: Boolean? = null,
        bannerMessage: String? = null,
        clearBanner: Boolean = false,
    ) {
        _uiState.update {
            it.copy(
                showPaywallSheet = showPaywall ?: it.showPaywallSheet,
                showSettingsSheet = showSettings ?: it.showSettingsSheet,
                showProbeDialog = showProbeDialog ?: it.showProbeDialog,
                showAddPitDialog = showAddPitDialog ?: it.showAddPitDialog,
                bannerMessage = if (clearBanner) null else (bannerMessage ?: it.bannerMessage),
            )
        }
    }

    fun logProbeCheckpoint(tempF: Double, note: String) {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val elapsed = (state.plan.preStallMinutes + state.probeLogs.size * 45)
            .coerceIn(15, state.plan.totalCookMinutes)
        viewModelScope.launch(Dispatchers.IO) {
            db.cookSessionDao().upsert(buildActiveCookEntity(state, now))
            db.probeLogDao().upsert(
                ProbeLogEntity(
                    logId = UUID.randomUUID().toString(),
                    cookId = state.preferences.activeCookId,
                    elapsedMinutes = elapsed,
                    internalTempF = tempF.coerceIn(32.0, 225.0),
                    pitTempF = state.plan.input.pitTempF.toDouble(),
                    note = note.ifBlank { "Manual probe check" },
                    recordedAtMillis = now,
                ),
            )
        }
        _uiState.update {
            it.copy(
                showProbeDialog = false,
                bannerMessage = "Probe checkpoint ${tempF.toInt()}°F logged.",
            )
        }
    }

    fun saveCurrentCookToJournal() {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val weightLabel = String.format(Locale.US, "%.1f", state.plan.input.weightLbs)
        val title = "${state.plan.input.cut.name.replace('_', ' ')} ($weightLabel lb)"
        viewModelScope.launch(Dispatchers.IO) {
            db.cookSessionDao().upsert(
                buildActiveCookEntity(state, now).copy(
                    cookId = UUID.randomUUID().toString(),
                    title = title,
                ),
            )
        }
        _uiState.update { it.copy(bannerMessage = "Saved cook plan to Journal.") }
    }

    private fun buildActiveCookEntity(state: SmokeCurveUiState, now: Long): CookSessionEntity {
        val input = state.plan.input
        return CookSessionEntity(
            cookId = state.preferences.activeCookId,
            title = "${input.cut.name.replace('_', ' ')} Smoke",
            cutName = input.cut.name,
            weightLbs = input.weightLbs,
            pitTempF = input.pitTempF,
            wrapTempF = input.wrapTempF,
            wrapMethod = input.wrapMethod.name,
            pitType = input.pitType.name,
            restMinutes = input.restMinutes,
            serveEpochMillis = state.plan.serveMillis,
            currentStage = state.preferences.activeStage.name,
            updatedAtMillis = now,
        )
    }

    fun updateCureInput(next: CureInput) {
        _uiState.update {
            it.copy(
                cureInput = next,
                cureResult = CureCalculator.calculate(next),
            )
        }
    }

    fun saveCureBatch(label: String) {
        val res = _uiState.value.cureResult
        val cleanLabel = label.ifBlank {
            "${res.input.cureType.name} (${res.input.meatWeightGrams.toInt()}g)"
        }
        viewModelScope.launch(Dispatchers.IO) {
            db.cureBatchDao().upsert(
                CureBatchEntity(
                    batchId = UUID.randomUUID().toString(),
                    label = cleanLabel,
                    cureType = res.input.cureType.name,
                    meatWeightGrams = res.input.meatWeightGrams,
                    saltPercent = res.input.saltPercent,
                    sugarPercent = res.input.sugarPercent,
                    targetNitritePpm = res.effectiveNitritePpm,
                    cureGrams = res.cureGrams,
                    saltGrams = res.saltGrams,
                    sugarGrams = res.sugarGrams,
                    estimatedDays = res.estimatedCureDays,
                    createdAtMillis = System.currentTimeMillis(),
                ),
            )
        }
        _uiState.update { it.copy(bannerMessage = "Cure batch saved ($cleanLabel).") }
    }

    fun selectWoodProtein(protein: WoodProtein) {
        _uiState.update { it.copy(selectedProtein = protein) }
    }

    fun setAiPhotoUri(uri: Uri?) {
        _uiState.update { it.copy(aiPhotoUri = uri) }
    }

    fun updateAiFields(tempText: String? = null, hoursText: String? = null, notesText: String? = null) {
        _uiState.update {
            it.copy(
                aiCurrentTempText = tempText ?: it.aiCurrentTempText,
                aiHoursElapsedText = hoursText ?: it.aiHoursElapsedText,
                aiNotesText = notesText ?: it.aiNotesText,
            )
        }
    }

    fun runBarkAiAnalysis() {
        val state = _uiState.value
        if (!state.billingState.isProUnlocked) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        val currentTemp = state.aiCurrentTempText.toIntOrNull()?.coerceIn(40, 215) ?: 162
        val hours = state.aiHoursElapsedText.toDoubleOrNull()?.coerceIn(0.5, 24.0) ?: 6.5
        _uiState.update { it.copy(aiLoading = true) }
        viewModelScope.launch {
            val advice = barkAiAdvisor.analyze(
                BarkAiRequest(
                    cut = state.plan.input.cut,
                    weightLbs = state.plan.input.weightLbs,
                    pitType = state.plan.input.pitType,
                    pitTempF = state.plan.input.pitTempF,
                    currentInternalTempF = currentTemp,
                    hoursElapsed = hours,
                    barkObservation = state.aiNotesText,
                    photoUri = state.aiPhotoUri,
                ),
            )
            _uiState.update { it.copy(aiLoading = false, aiAdvice = advice) }
        }
    }

    fun addPitProfile(name: String, pitType: PitType, fuel: String) {
        val cleanName = name.ifBlank { "Custom ${pitType.name}" }
        val cleanFuel = fuel.ifBlank { "Oak & Hickory" }
        viewModelScope.launch(Dispatchers.IO) {
            db.pitProfileDao().upsert(
                PitProfileEntity(
                    pitId = UUID.randomUUID().toString(),
                    name = cleanName,
                    pitType = pitType.name,
                    avgTempSwingF = 10,
                    fuelType = cleanFuel,
                    notes = "Added to SmokeCurve Pit Roster",
                    updatedAtMillis = System.currentTimeMillis(),
                ),
            )
        }
        _uiState.update { it.copy(showAddPitDialog = false, bannerMessage = "Added pit profile: $cleanName") }
    }

    fun shareCookScheduleCsv(context: Context) {
        shareTextFile(
            context,
            "smokecurve-schedule.csv",
            "text/csv",
            ExportSanitizer.formatCsvCookSchedule(_uiState.value.plan),
        )
    }

    fun shareCureCsv(context: Context) {
        shareTextFile(
            context,
            "smokecurve-cure-batch.csv",
            "text/csv",
            ExportSanitizer.formatCsvCureBatch(_uiState.value.cureResult),
        )
    }

    fun shareProPdfReport(context: Context) {
        val state = _uiState.value
        if (!state.billingState.isProUnlocked) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch {
            val pdfFile = withContext(Dispatchers.IO) {
                CookPdfReportBuilder.generateCookReportPdf(context, state.plan, state.cureResult)
            }
            shareFile(context, pdfFile, "application/pdf")
        }
    }

    fun shareBackupJson(context: Context) {
        val state = _uiState.value
        val payload = SmokeCurveBackupCodec.encode(state.savedCooks, state.savedCures)
        shareTextFile(context, "smokecurve-backup.json", "application/json", payload)
    }

    fun importBackupJson(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes == null) {
                _uiState.update { it.copy(bannerMessage = "Unable to read selected backup file.") }
                return@launch
            }
            val validated = ExportSanitizer.validateImportPayload(bytes)
            if (validated.isFailure) {
                _uiState.update {
                    it.copy(bannerMessage = validated.exceptionOrNull()?.message ?: "Invalid file.")
                }
                return@launch
            }
            val parsed = SmokeCurveBackupCodec.decode(validated.getOrThrow())
            if (parsed == null) {
                _uiState.update { it.copy(bannerMessage = "Unrecognized SmokeCurve JSON backup.") }
                return@launch
            }
            val (cooks, cures) = SmokeCurveBackupCodec.toEntities(parsed, System.currentTimeMillis())
            cooks.forEach { db.cookSessionDao().upsert(it) }
            cures.forEach { db.cureBatchDao().upsert(it) }
            _uiState.update {
                it.copy(bannerMessage = "Imported ${cooks.size} cooks and ${cures.size} cure batches.")
            }
        }
    }

    fun launchPurchase(activity: Activity, product: ProProduct) {
        billingRepo.launchPurchase(activity, product)
    }

    fun restorePurchases() {
        billingRepo.restorePurchases()
    }

    fun setPreferenceToggle(toggle: PrefToggle, enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setToggle(toggle, enabled)
            if (toggle == PrefToggle.DEBUG_PRO_PREVIEW) {
                billingRepo.setDebugPreviewEnabled(enabled)
            }
        }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepo.signInWithGoogle(activity).onFailure { err ->
                _uiState.update {
                    it.copy(bannerMessage = err.localizedMessage ?: "Google Sign-In unavailable.")
                }
            }
        }
    }

    fun signOutGoogle() {
        cloudSyncRepo.signOut()
    }

    fun syncCloudNow() {
        val state = _uiState.value
        if (!state.billingState.isProUnlocked) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch {
            cloudSyncRepo.syncRecords(state.savedCooks, state.savedCures, state.pitProfiles)
                .onSuccess { count ->
                    prefsStore.setLastSyncMillis(System.currentTimeMillis())
                    _uiState.update { it.copy(bannerMessage = "Cloud synced $count records.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(bannerMessage = err.localizedMessage ?: "Sync skipped.") }
                }
        }
    }

    private fun shareTextFile(context: Context, fileName: String, mimeType: String, content: String) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                File(exportDir, fileName).apply { writeText(content) }
            }
            shareFile(context, file, mimeType)
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String) {
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, file.name))
        }.onFailure {
            _uiState.update { it.copy(bannerMessage = "Export saved to ${file.name}") }
        }
    }
}
