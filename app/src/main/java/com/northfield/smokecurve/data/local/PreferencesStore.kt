package com.northfield.smokecurve.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.smokecurve.domain.CookPlanInput
import com.northfield.smokecurve.domain.CookStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.smokeCurveDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "smoke_curve_prefs",
)

data class AppPreferences(
    val useCelsius: Boolean = false,
    val useMetricWeight: Boolean = false,
    val useDynamicColor: Boolean = false,
    val liveNotificationEnabled: Boolean = false,
    val debugProPreview: Boolean = false,
    val activeCookId: String = "default-cook",
    val activeStage: CookStage = CookStage.FIRE_PIT,
    val activePlan: CookPlanInput = CookPlanInput(),
    val lastSyncEpochMillis: Long = 0L,
    val rubPreset: String = "Dalmatian 50/50 Kosher Salt & 16-Mesh Black Pepper",
)

class PreferencesStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val USE_CELSIUS = booleanPreferencesKey("use_celsius")
        val USE_METRIC_WEIGHT = booleanPreferencesKey("use_metric_weight")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val LIVE_NOTIFICATION = booleanPreferencesKey("live_notification")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val ACTIVE_COOK_ID = stringPreferencesKey("active_cook_id")
        val ACTIVE_STAGE = stringPreferencesKey("active_stage")
        val ACTIVE_PLAN_JSON = stringPreferencesKey("active_plan_json")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val RUB_PRESET = stringPreferencesKey("rub_preset")
    }

    val preferencesFlow: Flow<AppPreferences> = context.smokeCurveDataStore.data.map { prefs ->
        parsePreferences(prefs)
    }

    suspend fun getSnapshot(): AppPreferences = withContext(Dispatchers.IO) {
        parsePreferences(context.smokeCurveDataStore.data.first())
    }

    suspend fun updateActivePlan(plan: CookPlanInput) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PLAN_JSON] = json.encodeToString(plan)
        }
    }

    suspend fun updateActiveStage(stage: CookStage) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_STAGE] = stage.name
        }
    }

    suspend fun updateActiveCookId(cookId: String) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_COOK_ID] = cookId
        }
    }

    suspend fun setUseCelsius(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { it[Keys.USE_CELSIUS] = enabled }
    }

    suspend fun setUseMetricWeight(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { it[Keys.USE_METRIC_WEIGHT] = enabled }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setLiveNotification(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { it[Keys.LIVE_NOTIFICATION] = enabled }
    }

    suspend fun setDebugProPreview(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
    }

    suspend fun setLastSyncMillis(epochMillis: Long) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { it[Keys.LAST_SYNC_MILLIS] = epochMillis }
    }

    suspend fun setRubPreset(preset: String) = withContext(Dispatchers.IO) {
        context.smokeCurveDataStore.edit { it[Keys.RUB_PRESET] = preset }
    }

    private fun parsePreferences(prefs: Preferences): AppPreferences {
        val stageName = prefs[Keys.ACTIVE_STAGE]
        val stage = CookStage.entries.firstOrNull { it.name == stageName } ?: CookStage.FIRE_PIT
        val plan = prefs[Keys.ACTIVE_PLAN_JSON]?.let { raw ->
            runCatching { json.decodeFromString<CookPlanInput>(raw) }.getOrNull()
        } ?: CookPlanInput()

        return AppPreferences(
            useCelsius = prefs[Keys.USE_CELSIUS] ?: false,
            useMetricWeight = prefs[Keys.USE_METRIC_WEIGHT] ?: false,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            liveNotificationEnabled = prefs[Keys.LIVE_NOTIFICATION] ?: false,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            activeCookId = prefs[Keys.ACTIVE_COOK_ID] ?: "default-cook",
            activeStage = stage,
            activePlan = plan,
            lastSyncEpochMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
            rubPreset = prefs[Keys.RUB_PRESET]
                ?: "Dalmatian 50/50 Kosher Salt & 16-Mesh Black Pepper",
        )
    }
}
