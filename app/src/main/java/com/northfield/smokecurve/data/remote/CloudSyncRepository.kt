package com.northfield.smokecurve.data.remote

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.smokecurve.BuildConfig
import com.northfield.smokecurve.data.local.CookSessionEntity
import com.northfield.smokecurve.data.local.CureBatchEntity
import com.northfield.smokecurve.data.local.PitProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthState(
    val isFirebaseConfigured: Boolean = false,
    val uid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class CloudSyncRepository(private val context: Context) {

    private val _authState = MutableStateFlow(CloudAuthState())
    val authState: StateFlow<CloudAuthState> = _authState.asStateFlow()

    fun refreshAuthState() {
        val hasApp = FirebaseApp.getApps(context).isNotEmpty()
        if (!hasApp) {
            _authState.update {
                it.copy(
                    isFirebaseConfigured = false,
                    uid = null,
                    statusMessage = "Local-only preview (cloud config inactive in offline/CI build).",
                )
            }
            return
        }
        val auth = tenantAuth()
        val user = auth?.currentUser
        _authState.update {
            it.copy(
                isFirebaseConfigured = true,
                uid = user?.uid,
                displayName = user?.displayName,
                email = user?.email,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = withContext(Dispatchers.IO) {
        val hasApp = FirebaseApp.getApps(context).isNotEmpty()
        if (!hasApp) {
            return@withContext Result.failure(
                IllegalStateException("Cloud sync is unavailable without Firebase configuration."),
            )
        }

        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            return@withContext Result.failure(
                IllegalStateException("Google OAuth client ID is not configured."),
            )
        }

        val webClientId = context.getString(webClientIdRes)
        return@withContext runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val googleToken = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
            val auth = tenantAuth() ?: error("FirebaseAuth unavailable")
            auth.signInWithCredential(firebaseCred).await()
            refreshAuthState()
        }
    }

    fun signOut() {
        tenantAuth()?.signOut()
        refreshAuthState()
    }

    suspend fun syncRecords(
        cooks: List<CookSessionEntity>,
        cures: List<CureBatchEntity>,
        pits: List<PitProfileEntity>,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
        val uid = auth?.currentUser?.uid
        val db = namedFirestore()
        if (auth == null || uid == null || db == null) {
            return@withContext Result.failure(
                IllegalStateException("Sign in with Google to sync to SmokeCurve cloud."),
            )
        }
        _authState.update { it.copy(isSyncing = true, statusMessage = null) }
        val result = runCatching {
            var count = 0
            cooks.take(50).forEach { cook ->
                db.collection("users").document(uid)
                    .collection("records").document("smoke_cooks")
                    .collection("items").document(cook.cookId)
                    .set(
                        mapOf(
                            "cookId" to cook.cookId,
                            "title" to cook.title,
                            "cutName" to cook.cutName,
                            "weightLbs" to cook.weightLbs,
                            "pitTempF" to cook.pitTempF,
                            "wrapTempF" to cook.wrapTempF,
                            "wrapMethod" to cook.wrapMethod,
                            "pitType" to cook.pitType,
                            "restMinutes" to cook.restMinutes,
                            "serveEpochMillis" to cook.serveEpochMillis,
                            "currentStage" to cook.currentStage,
                            "updatedAtMillis" to cook.updatedAtMillis,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }
            cures.take(50).forEach { batch ->
                db.collection("users").document(uid)
                    .collection("records").document("cure_batches")
                    .collection("items").document(batch.batchId)
                    .set(
                        mapOf(
                            "batchId" to batch.batchId,
                            "label" to batch.label,
                            "cureType" to batch.cureType,
                            "meatWeightGrams" to batch.meatWeightGrams,
                            "cureGrams" to batch.cureGrams,
                            "targetNitritePpm" to batch.targetNitritePpm,
                            "createdAtMillis" to batch.createdAtMillis,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }
            pits.take(25).forEach { pit ->
                db.collection("users").document(uid)
                    .collection("records").document("pit_profiles")
                    .collection("items").document(pit.pitId)
                    .set(
                        mapOf(
                            "pitId" to pit.pitId,
                            "name" to pit.name,
                            "pitType" to pit.pitType,
                            "avgTempSwingF" to pit.avgTempSwingF,
                            "fuelType" to pit.fuelType,
                            "updatedAtMillis" to pit.updatedAtMillis,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }
            count
        }
        _authState.update {
            it.copy(
                isSyncing = false,
                statusMessage = result.fold(
                    onSuccess = { synced -> "Synced $synced records to ${BuildConfig.FIRESTORE_DATABASE_ID}." },
                    onFailure = { err -> err.localizedMessage ?: "Sync failed." },
                ),
            )
        }
        result
    }

    private fun tenantAuth(): FirebaseAuth? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun namedFirestore(): FirebaseFirestore? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }
}
