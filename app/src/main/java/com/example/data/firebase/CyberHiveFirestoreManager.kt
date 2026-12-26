package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.local.dao.CyberHiveDao
import com.example.data.local.entity.ApiaryEntity
import com.example.data.local.entity.HiveEntity
import com.example.data.local.entity.InspectionEntity
import com.example.data.local.entity.TreatmentEntity
import com.example.data.local.entity.HarvestEntity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class AuthUserState(
    val isAuthenticated: Boolean = false,
    val user: FirebaseUser? = null,
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncMessage: String? = null
)

class CyberHiveFirestoreManager(private val context: Context) {

    companion object {
        private const val TAG = "FirestoreManager"
    }

    private val auth: FirebaseAuth by lazy { Firebase.auth }
    private val credentialManager by lazy { CredentialManager.create(context) }

    private val firestore: FirebaseFirestore by lazy {
        val dbId = context.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(dbId)
    }

    private val _authState = MutableStateFlow(
        AuthUserState(
            isAuthenticated = auth.currentUser != null,
            user = auth.currentUser,
            email = auth.currentUser?.email.orEmpty(),
            displayName = auth.currentUser?.displayName.orEmpty(),
            photoUrl = auth.currentUser?.photoUrl?.toString().orEmpty()
        )
    )
    val authState: StateFlow<AuthUserState> = _authState.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val u = firebaseAuth.currentUser
            _authState.value = _authState.value.copy(
                isAuthenticated = u != null,
                user = u,
                email = u?.email.orEmpty(),
                displayName = u?.displayName.orEmpty(),
                photoUrl = u?.photoUrl?.toString().orEmpty(),
                isLoading = false
            )
        }
    }

    /**
     * Silent auto sign-in with GetGoogleIdOption (1 option per request)
     */
    fun attemptSilentAutoSignIn(scope: CoroutineScope) {
        if (auth.currentUser != null) return
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (e: Exception) {
            return
        }
        if (clientId.isBlank()) return

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        scope.launch(Dispatchers.IO) {
            try {
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential
                if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                    auth.signInWithCredential(authCredential).await()
                    Log.d(TAG, "Silent Google Sign-In succeeded for ${auth.currentUser?.email}")
                }
            } catch (e: NoCredentialException) {
                // Expected when user has not yet signed in interactively
                Log.d(TAG, "No cached credentials for silent sign-in")
            } catch (e: Exception) {
                Log.d(TAG, "Silent sign-in skipped: ${e.message}")
            }
        }
    }

    /**
     * Interactive Google Sign-In with GetSignInWithGoogleOption
     */
    fun signInWithGoogle(
        activity: Activity,
        scope: CoroutineScope,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (e: Exception) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                errorMessage = "Configurazione default_web_client_id mancante."
            )
            onError("Configurazione default_web_client_id mancante.")
            return
        }

        _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)

        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        scope.launch {
            try {
                val result = credentialManager.getCredential(activity, request)
                val credential = result.credential
                if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                    auth.signInWithCredential(authCredential).await()
                    _authState.value = _authState.value.copy(isLoading = false, errorMessage = null)
                    Log.i(TAG, "Google Sign-In successful: ${auth.currentUser?.email}")
                    onSuccess()
                } else {
                    _authState.value = _authState.value.copy(isLoading = false, errorMessage = "Tipo di credenziale non previsto.")
                    onError("Tipo di credenziale non previsto.")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w(TAG, "Google Sign-In flow cancelled: ${e.message}", e)
                _authState.value = _authState.value.copy(isLoading = false)
            } catch (e: Exception) {
                Log.e(TAG, "Google Sign-In error", e)
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Autenticazione fallita"
                )
                onError(e.localizedMessage ?: "Autenticazione fallita")
            }
        }
    }

    /**
     * Sign out of Firebase and clear Credential Manager state
     */
    fun signOut(scope: CoroutineScope, onComplete: () -> Unit = {}) {
        auth.signOut()
        scope.launch {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.e(TAG, "Failed to clear credential state", e)
            } finally {
                _authState.value = AuthUserState(isAuthenticated = false)
                onComplete()
            }
        }
    }

    /**
     * Synchronize all local beekeeping data to Cloud Firestore under /users/{userId}/...
     */
    suspend fun syncAllDataToFirestore(dao: CyberHiveDao): Result<String> = withContext(Dispatchers.IO) {
        val user = auth.currentUser
        if (user == null) {
            return@withContext Result.failure(IllegalStateException("Devi effettuare l'accesso con Google prima di sincronizzare con Firestore."))
        }

        _authState.value = _authState.value.copy(isSyncing = true, lastSyncMessage = "Sincronizzazione in corso...")

        try {
            val uid = user.uid
            val userDoc = firestore.collection("users").document(uid)

            // Save user profile metadata
            userDoc.set(
                mapOf(
                    "userId" to uid,
                    "email" to (user.email ?: ""),
                    "displayName" to (user.displayName ?: ""),
                    "lastSyncAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()

            // 1. Apiaries
            val apiaries = dao.getAllApiariesList()
            val apiariesBatch = firestore.batch()
            for (a in apiaries) {
                val doc = userDoc.collection("apiaries").document("apiary_${a.id}")
                val data = hashMapOf<String, Any>(
                    "userId" to uid,
                    "id" to a.id.toString(),
                    "name" to a.name,
                    "zone" to a.zone,
                    "location" to a.location,
                    "foragingRadiusKm" to a.foragingRadiusKm,
                    "latitude" to a.latitude,
                    "longitude" to a.longitude,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                apiariesBatch.set(doc, data, SetOptions.merge())
            }
            apiariesBatch.commit().await()

            // 2. Hives
            val hives = dao.getAllHivesList()
            val hivesBatch = firestore.batch()
            for (h in hives) {
                val doc = userDoc.collection("hives").document("hive_${h.id}")
                val data = hashMapOf<String, Any>(
                    "userId" to uid,
                    "id" to h.id.toString(),
                    "apiaryId" to h.apiaryId.toString(),
                    "code" to h.qrCode,
                    "name" to h.name,
                    "queenColor" to h.queenColor,
                    "queenYear" to h.queenYear,
                    "queenBreed" to h.queenOrigin,
                    "honeySupersCount" to 0,
                    "healthScore" to if (h.status == "OK") 100 else if (h.status == "WARNING") 70 else 40,
                    "status" to h.status,
                    "notes" to h.nextActionNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                hivesBatch.set(doc, data, SetOptions.merge())
            }
            hivesBatch.commit().await()

            // 3. Inspections
            val inspections = dao.getRecentInspectionsList()
            val inspBatch = firestore.batch()
            for (ins in inspections) {
                val doc = userDoc.collection("inspections").document("inspection_${ins.id}")
                val data = hashMapOf<String, Any>(
                    "userId" to uid,
                    "id" to ins.id.toString(),
                    "hiveId" to ins.hiveId.toString(),
                    "date" to ins.date.toString(),
                    "queenSeen" to ins.queenSeen,
                    "eggsSeen" to ins.eggsPresent,
                    "larvaeSeen" to ins.eggsPresent,
                    "honeyFrames" to ins.honeyStoresPercent,
                    "pollenFrames" to ins.pollenStoresPercent,
                    "broodFrames" to ins.spaceAvailablePercent,
                    "temperament" to ins.temperament,
                    "diseaseSuspected" to if (ins.diseaseFoulbrood) "Peste" else if (ins.diseaseNosema) "Nosema" else "Nessuna",
                    "notes" to ins.notes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                inspBatch.set(doc, data, SetOptions.merge())
            }
            inspBatch.commit().await()

            // 4. Treatments
            val treatments = dao.getAllTreatmentsList()
            val treatBatch = firestore.batch()
            for (t in treatments) {
                val doc = userDoc.collection("treatments").document("treatment_${t.id}")
                val data = hashMapOf<String, Any>(
                    "userId" to uid,
                    "id" to t.id.toString(),
                    "hiveId" to (t.hiveId?.toString() ?: ""),
                    "product" to t.productName,
                    "activeIngredient" to t.activeIngredient,
                    "startDate" to t.startDate.toString(),
                    "endDate" to "",
                    "dosage" to t.dose,
                    "completed" to t.isCompleted,
                    "notes" to t.notes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                treatBatch.set(doc, data, SetOptions.merge())
            }
            treatBatch.commit().await()

            // 5. Harvests
            val harvests = dao.getAllHarvestsList()
            val harvBatch = firestore.batch()
            for (hv in harvests) {
                val doc = userDoc.collection("harvests").document("harvest_${hv.id}")
                val data = hashMapOf<String, Any>(
                    "userId" to uid,
                    "id" to hv.id.toString(),
                    "apiaryId" to hv.apiaryId.toString(),
                    "hiveId" to (hv.hiveId?.toString() ?: ""),
                    "date" to hv.date.toString(),
                    "honeyType" to hv.honeyType,
                    "weightKg" to hv.kg,
                    "supersHarvested" to 1,
                    "notes" to (hv.notes ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                harvBatch.set(doc, data, SetOptions.merge())
            }
            harvBatch.commit().await()

            val successMsg = "✅ Sincronizzazione completata: ${apiaries.size} apiari, ${hives.size} arnie, ${inspections.size} visite e ${treatments.size} trattamenti sincronizzati su Firestore!"
            _authState.value = _authState.value.copy(
                isSyncing = false,
                lastSyncMessage = successMsg
            )
            Result.success(successMsg)
        } catch (e: Exception) {
            Log.e(TAG, "Firestore sync failed", e)
            val err = "Errore sincronizzazione Firestore: ${e.localizedMessage}"
            _authState.value = _authState.value.copy(
                isSyncing = false,
                lastSyncMessage = err
            )
            Result.failure(e)
        }
    }
}
