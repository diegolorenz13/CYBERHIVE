package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.database.CyberHiveDatabase
import com.example.data.local.entity.*
import com.example.data.local.repository.CyberHiveRepository
import com.example.util.AppPrefs
import com.example.util.ReminderNotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

import com.example.data.firebase.CyberHiveFirestoreManager
import com.example.data.firebase.AuthUserState

class CyberHiveViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CyberHiveRepository
    val firestoreManager: CyberHiveFirestoreManager = CyberHiveFirestoreManager(application)
    val authUserState: StateFlow<AuthUserState> = firestoreManager.authState

    init {
        val dao = CyberHiveDatabase.getDatabase(application).cyberHiveDao()
        repository = CyberHiveRepository(dao)

        // Auto silent sign in with Google
        firestoreManager.attemptSilentAutoSignIn(viewModelScope)
    }


    // DATA STREAMS
    val allApiaries: StateFlow<List<ApiaryEntity>> = repository.allApiaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHives: StateFlow<List<HiveEntity>> = repository.allHives
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSplits: StateFlow<List<ColonySplitEntity>> = repository.allSplits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTodos: StateFlow<List<TodoEntity>> = repository.allTodos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fieldReminders: StateFlow<List<TodoEntity>> = repository.fieldReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homeTasks: StateFlow<List<TodoEntity>> = repository.homeTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTreatments: StateFlow<List<TreatmentEntity>> = repository.allTreatments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVarroa: StateFlow<List<VarroaEntity>> = repository.allVarroa
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHarvests: StateFlow<List<HarvestEntity>> = repository.allHarvests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInventory: StateFlow<List<InventoryEntity>> = repository.allInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDiaryEntries: StateFlow<List<DiaryEntity>> = repository.allDiaryEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSwarmTraps: StateFlow<List<SwarmTrapEntity>> = repository.allSwarmTraps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentInspections: StateFlow<List<InspectionEntity>> = repository.recentInspections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // NAVIGATION & SELECTION STATE
    private val _currentScreen = MutableStateFlow("HOME")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _selectedApiaryId = MutableStateFlow<Long?>(null)
    val selectedApiaryId: StateFlow<Long?> = _selectedApiaryId.asStateFlow()

    private val _selectedHiveId = MutableStateFlow<Long?>(null)
    val selectedHiveId: StateFlow<Long?> = _selectedHiveId.asStateFlow()

    private val _isTextSizeEnlarged = MutableStateFlow(AppPrefs.isTextEnlarged(application))
    val isTextSizeEnlarged: StateFlow<Boolean> = _isTextSizeEnlarged.asStateFlow()

    private val _isOnboardingCompleted = MutableStateFlow(AppPrefs.isOnboardingCompleted(application))
    val isOnboardingCompleted: StateFlow<Boolean> = _isOnboardingCompleted.asStateFlow()

    private val _userProfile = MutableStateFlow(AppPrefs.getUserProfile(application))
    val userProfile: StateFlow<String> = _userProfile.asStateFlow()

    private val _lastSavedAt = MutableStateFlow(AppPrefs.getLastSavedAt(application))
    val lastSavedAt: StateFlow<Long> = _lastSavedAt.asStateFlow()

    private val _lastSavedAction = MutableStateFlow(AppPrefs.getLastSavedAction(application))
    val lastSavedAction: StateFlow<String> = _lastSavedAction.asStateFlow()

    private fun markSaved(action: String) {
        AppPrefs.recordAutoSave(getApplication(), action)
        _lastSavedAt.value = AppPrefs.getLastSavedAt(getApplication())
        _lastSavedAction.value = action
    }

    fun updateUserProfile(name: String) {
        _userProfile.value = name
        AppPrefs.setUserProfile(getApplication(), name)
        _lastSavedAt.value = AppPrefs.getLastSavedAt(getApplication())
        _lastSavedAction.value = AppPrefs.getLastSavedAction(getApplication())
    }

    // Active Entities Helpers
    val activeApiary: StateFlow<ApiaryEntity?> = combine(allApiaries, _selectedApiaryId) { apiaries, id ->
        if (id != null) apiaries.firstOrNull { it.id == id } else apiaries.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeHive: StateFlow<HiveEntity?> = combine(allHives, _selectedHiveId) { hives, id ->
        hives.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Navigation setters
    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun selectApiary(id: Long) {
        _selectedApiaryId.value = id
    }

    fun selectHive(id: Long) {
        _selectedHiveId.value = id
        _currentScreen.value = "HIVE_DETAIL"
    }

    fun openHiveFolder(hiveId: Long) {
        _selectedHiveId.value = hiveId
        _currentScreen.value = "HIVE_FOLDER"
    }

    fun toggleTextSize() {
        val next = !_isTextSizeEnlarged.value
        _isTextSizeEnlarged.value = next
        AppPrefs.setTextEnlarged(getApplication(), next)
        markSaved("Preferenza testo salvata")
    }

    fun setOnboardingCompleted(completed: Boolean) {
        _isOnboardingCompleted.value = completed
        AppPrefs.setOnboardingCompleted(getApplication(), completed)
    }

    // ACTIONS
    fun createApiary(
        name: String,
        zone: String,
        location: String,
        foragingRadiusKm: Float = 3.0f,
        notes: String = "",
        latitude: Double = 44.4949,
        longitude: Double = 11.3426
    ) {
        viewModelScope.launch {
            val id = repository.insertApiary(
                ApiaryEntity(
                    name = name,
                    zone = zone,
                    location = location,
                    latitude = latitude,
                    longitude = longitude,
                    foragingRadiusKm = foragingRadiusKm,
                    notes = notes
                )
            )
            _selectedApiaryId.value = id
            markSaved("Apiario creato")
        }
    }

    fun createApiaryWithFirstHive(
        apiaryName: String,
        zone: String,
        location: String,
        latitude: Double,
        longitude: Double,
        hiveName: String,
        colorHex: String
    ) {
        viewModelScope.launch {
            val apiaryId = repository.insertApiary(
                ApiaryEntity(
                    name = apiaryName,
                    zone = zone,
                    location = location,
                    latitude = latitude,
                    longitude = longitude,
                    foragingRadiusKm = 3.0f,
                    notes = ""
                )
            )
            _selectedApiaryId.value = apiaryId
            if (hiveName.isNotBlank()) {
                repository.insertHive(
                    HiveEntity(
                        apiaryId = apiaryId,
                        name = hiveName,
                        colorHex = colorHex,
                        status = "OK"
                    )
                )
            }
            markSaved("Apiario e arnia salvati")
        }
    }

    fun updateApiary(apiary: ApiaryEntity) {
        viewModelScope.launch {
            repository.updateApiary(apiary)
            markSaved("Apiario aggiornato")
        }
    }

    fun deleteApiary(apiary: ApiaryEntity) {
        viewModelScope.launch {
            repository.deleteApiary(apiary)
            if (_selectedApiaryId.value == apiary.id) {
                _selectedApiaryId.value = allApiaries.value.firstOrNull { it.id != apiary.id }?.id
            }
            markSaved("Apiario eliminato")
        }
    }

    fun createHive(apiaryId: Long, name: String, colorHex: String = "#00B8A9") {
        viewModelScope.launch {
            repository.insertHive(
                HiveEntity(
                    apiaryId = apiaryId,
                    name = name,
                    colorHex = colorHex,
                    status = "OK"
                )
            )
            markSaved("Arnia creata")
        }
    }

    fun updateHive(hive: HiveEntity) {
        viewModelScope.launch {
            repository.updateHive(hive)
            markSaved("Arnia aggiornata")
        }
    }

    fun deleteHive(hive: HiveEntity) {
        viewModelScope.launch {
            repository.deleteHive(hive)
            if (_selectedHiveId.value == hive.id) {
                _selectedHiveId.value = null
                _currentScreen.value = "APIARIES"
            }
            markSaved("Arnia eliminata")
        }
    }

    fun saveInspection(
        hiveId: Long,
        temperament: String,
        strength: String,
        queenSeen: Boolean,
        eggsPresent: Boolean,
        broodState: String,
        queenCellsCount: Int,
        queenCellsType: String,
        varroaCount: Int,
        diseaseSacBrood: Boolean,
        diseaseFoulbrood: Boolean,
        diseaseDeformedWing: Boolean,
        diseaseNosema: Boolean,
        pestWaxMoth: Boolean,
        pestAnts: Boolean,
        pestWasps: Boolean,
        honeyStoresPercent: Int,
        pollenStoresPercent: Int,
        spaceAvailablePercent: Int,
        feedingNeeded: Boolean,
        notes: String,
        photoUri: String?,
        nextCheckPlan: String
    ) {
        viewModelScope.launch {
            val inspection = InspectionEntity(
                hiveId = hiveId,
                date = System.currentTimeMillis(),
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
                nextCheckPlan = nextCheckPlan
            )
            repository.insertInspection(inspection)

            // Also record varroa if count > 0
            if (varroaCount > 0) {
                repository.insertVarroa(
                    VarroaEntity(
                        hiveId = hiveId,
                        date = System.currentTimeMillis(),
                        miteCount = varroaCount,
                        method = "Ispezione visiva / Fondo"
                    )
                )
            }

            // Determine status
            val newStatus = when {
                diseaseFoulbrood || (queenCellsCount > 0 && (queenCellsType == "Sciamatura" || queenCellsType == "Emergenza")) || varroaCount >= 8 -> "ALERT"
                varroaCount >= 3 || broodState == "Sparsa" || strength == "Scarsa" || feedingNeeded -> "WARNING"
                else -> "OK"
            }

            val alertMsg = when {
                diseaseFoulbrood -> "Sospetta peste! Isolare e verificare"
                queenCellsCount > 0 && queenCellsType == "Sciamatura" -> "$queenCellsCount celle reali di sciamatura!"
                queenCellsCount > 0 && queenCellsType == "Emergenza" -> "Celle di emergenza: regina assente?"
                varroaCount >= 8 -> "Varroa critica: $varroaCount acari"
                varroaCount >= 3 -> "Varroa da monitorare: $varroaCount acari"
                feedingNeeded -> "Scorte basse: necessità nutrimento"
                else -> null
            }

            // Update Hive
            val currentH = repository.getHiveById(hiveId)
            if (currentH != null) {
                repository.updateHive(
                    currentH.copy(
                        status = newStatus,
                        lastInspectionDate = System.currentTimeMillis(),
                        alertMessage = alertMsg,
                        colonyStrength = strength,
                        nextActionNote = if (nextCheckPlan.isNotBlank()) nextCheckPlan else currentH.nextActionNote,
                        queenLastSeenDate = if (queenSeen) System.currentTimeMillis() else currentH.queenLastSeenDate
                    )
                )
            }
            markSaved("Ispezione salvata")
        }
    }

    private val inspectionSaveMutex = kotlinx.coroutines.sync.Mutex()
    private val inspectionSessionIds = mutableMapOf<Long, Long>()

    fun autoSaveInspectionAsync(
        sessionKey: Long,
        hiveId: Long,
        inspectionDate: Long,
        temperament: String,
        strength: String,
        queenSeen: Boolean,
        eggsPresent: Boolean,
        broodState: String,
        queenCellsCount: Int,
        queenCellsType: String,
        varroaCount: Int,
        diseaseSacBrood: Boolean,
        diseaseFoulbrood: Boolean,
        diseaseDeformedWing: Boolean,
        diseaseNosema: Boolean,
        pestWaxMoth: Boolean,
        pestAnts: Boolean,
        pestWasps: Boolean,
        honeyStoresPercent: Int,
        pollenStoresPercent: Int,
        spaceAvailablePercent: Int,
        feedingNeeded: Boolean,
        notes: String,
        photoUri: String?,
        nextCheckPlan: String,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val savedId = upsertInspection(
                sessionKey = sessionKey,
                existingId = null,
                hiveId = hiveId,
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
                nextCheckPlan = nextCheckPlan
            )
            if (savedId > 0L) {
                onSaved(savedId)
            }
        }
    }

    suspend fun upsertInspection(
        sessionKey: Long = 0L,
        existingId: Long?,
        hiveId: Long,
        inspectionDate: Long,
        temperament: String,
        strength: String,
        queenSeen: Boolean,
        eggsPresent: Boolean,
        broodState: String,
        queenCellsCount: Int,
        queenCellsType: String,
        varroaCount: Int,
        diseaseSacBrood: Boolean,
        diseaseFoulbrood: Boolean,
        diseaseDeformedWing: Boolean,
        diseaseNosema: Boolean,
        pestWaxMoth: Boolean,
        pestAnts: Boolean,
        pestWasps: Boolean,
        honeyStoresPercent: Int,
        pollenStoresPercent: Int,
        spaceAvailablePercent: Int,
        feedingNeeded: Boolean,
        notes: String,
        photoUri: String?,
        nextCheckPlan: String
    ): Long {
        inspectionSaveMutex.lock()
        return try {
            val resolvedId = existingId?.takeIf { it > 0L }
                ?: if (sessionKey != 0L) inspectionSessionIds[sessionKey] else null

            val inspection = InspectionEntity(
                id = resolvedId ?: 0L,
                hiveId = hiveId,
                date = inspectionDate,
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
                nextCheckPlan = nextCheckPlan
            )
            val savedId = if (resolvedId == null || resolvedId == 0L) {
                repository.insertInspection(inspection)
            } else {
                repository.updateInspection(inspection)
                resolvedId
            }
            if (sessionKey != 0L && savedId > 0L) {
                inspectionSessionIds[sessionKey] = savedId
            }

            val newStatus = when {
                diseaseFoulbrood || (queenCellsCount > 0 && (queenCellsType == "Sciamatura" || queenCellsType == "Emergenza")) || varroaCount >= 8 -> "ALERT"
                varroaCount >= 3 || broodState == "Sparsa" || strength == "Scarsa" || feedingNeeded -> "WARNING"
                else -> "OK"
            }

            val alertMsg = when {
                diseaseFoulbrood -> "Sospetta peste! Isolare e verificare"
                queenCellsCount > 0 && queenCellsType == "Sciamatura" -> "$queenCellsCount celle reali di sciamatura!"
                queenCellsCount > 0 && queenCellsType == "Emergenza" -> "Celle di emergenza: regina assente?"
                varroaCount >= 8 -> "Varroa critica: $varroaCount acari"
                varroaCount >= 3 -> "Varroa da monitorare: $varroaCount acari"
                feedingNeeded -> "Scorte basse: necessità nutrimento"
                else -> null
            }

            val currentH = repository.getHiveById(hiveId)
            if (currentH != null) {
                repository.updateHive(
                    currentH.copy(
                        status = newStatus,
                        lastInspectionDate = inspectionDate,
                        alertMessage = alertMsg,
                        colonyStrength = strength,
                        nextActionNote = if (nextCheckPlan.isNotBlank()) nextCheckPlan else currentH.nextActionNote,
                        queenLastSeenDate = if (queenSeen) inspectionDate else currentH.queenLastSeenDate
                    )
                )
            }
            markSaved("Ispezione salvata automaticamente")
            savedId
        } catch (_: Exception) {
            0L
        } finally {
            inspectionSaveMutex.unlock()
        }
    }

    fun deleteInspectionById(inspectionId: Long, sessionKey: Long = 0L) {
        viewModelScope.launch {
            try {
                inspectionSaveMutex.lock()
                try {
                    val targetId = if (inspectionId > 0L) inspectionId else inspectionSessionIds[sessionKey] ?: 0L
                    if (sessionKey != 0L) {
                        inspectionSessionIds.remove(sessionKey)
                    }
                    if (targetId > 0L) {
                        val existing = repository.getInspectionById(targetId)
                        if (existing != null) {
                            repository.deleteInspection(existing)
                            markSaved("Ispezione scartata")
                        }
                    }
                } finally {
                    inspectionSaveMutex.unlock()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun saveFrameMaps(hiveId: Long, snapshotDate: Long, frames: List<FrameMapEntity>) {
        viewModelScope.launch {
            repository.saveFrameMapSnapshot(hiveId, snapshotDate, frames)
            // If queen seen on any frame, update hive queen seen date
            val queenSeenInFrames = frames.any { it.queenSeen }
            if (queenSeenInFrames) {
                val hive = repository.getHiveById(hiveId)
                if (hive != null && (hive.queenLastSeenDate == null || System.currentTimeMillis() - hive.queenLastSeenDate > 60_000L)) {
                    repository.updateHive(hive.copy(queenLastSeenDate = System.currentTimeMillis()))
                }
            }
            markSaved("Mappa telaini salvata")
        }
    }

    fun getInspectionsForHive(hiveId: Long): Flow<List<InspectionEntity>> = repository.getInspectionsForHive(hiveId)

    fun getFrameMapsForHive(hiveId: Long): Flow<List<FrameMapEntity>> = repository.getFrameMapsForHive(hiveId)

    fun getLatestFrameMapForHive(hiveId: Long): Flow<List<FrameMapEntity>> = repository.getLatestFrameMapForHive(hiveId)

    fun saveTreatment(
        apiaryId: Long,
        hiveId: Long?,
        productName: String,
        activeIngredient: String,
        dose: String,
        withdrawalDays: Int,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insertTreatment(
                TreatmentEntity(
                    apiaryId = apiaryId,
                    hiveId = hiveId,
                    productName = productName,
                    activeIngredient = activeIngredient,
                    startDate = System.currentTimeMillis(),
                    dose = dose,
                    withdrawalDays = withdrawalDays,
                    notes = notes,
                    isCompleted = false
                )
            )
            markSaved("Trattamento salvato")
        }
    }

    fun deleteTreatment(treatment: TreatmentEntity) {
        viewModelScope.launch {
            repository.deleteTreatment(treatment)
            markSaved("Trattamento eliminato")
        }
    }

    fun saveVarroaRecord(hiveId: Long, count: Int, method: String, notes: String? = null) {
        viewModelScope.launch {
            repository.insertVarroa(
                VarroaEntity(
                    hiveId = hiveId,
                    date = System.currentTimeMillis(),
                    miteCount = count,
                    method = method,
                    notes = notes
                )
            )
            // Update Hive status if threshold exceeded
            val hive = repository.getHiveById(hiveId)
            if (hive != null) {
                val status = if (count >= 8) "ALERT" else if (count >= 3) "WARNING" else hive.status
                val alert = if (count >= 8) "Varroa elevata: $count acari" else if (count >= 3) "Varroa moderata: $count acari" else hive.alertMessage
                repository.updateHive(hive.copy(status = status, alertMessage = alert))
            }
            markSaved("Conteggio varroa salvato")
        }
    }

    fun deleteVarroa(varroa: VarroaEntity) {
        viewModelScope.launch {
            repository.deleteVarroa(varroa)
            markSaved("Conteggio varroa eliminato")
        }
    }

    fun saveHarvest(
        apiaryId: Long,
        hiveId: Long?,
        kg: Double,
        honeyType: String,
        notes: String? = null,
        moisturePercent: Double? = 17.5,
        lotNumber: String = ""
    ) {
        viewModelScope.launch {
            repository.insertHarvest(
                HarvestEntity(
                    apiaryId = apiaryId,
                    hiveId = hiveId,
                    date = System.currentTimeMillis(),
                    kg = kg,
                    honeyType = honeyType,
                    moisturePercent = moisturePercent,
                    lotNumber = if (lotNumber.isNotBlank()) lotNumber else "L-${java.text.SimpleDateFormat("yyyy/MM", java.util.Locale.getDefault()).format(java.util.Date())}",
                    notes = notes
                )
            )
            markSaved("Raccolto salvato")
        }
    }

    fun deleteHarvest(harvest: HarvestEntity) {
        viewModelScope.launch {
            repository.deleteHarvest(harvest)
            markSaved("Raccolto eliminato")
        }
    }

    // COLONY SPLITS & APIDEAS (NUCLEI, SCISSIONI, APIDEE)
    fun saveColonySplit(
        name: String,
        splitType: String = "NUCLEO",
        targetApiaryId: Long,
        donorHive1Name: String = "",
        donorHive1BroodFrames: Int = 0,
        donorHive1StoreFrames: Int = 0,
        donorHive2Name: String = "",
        donorHive2BroodFrames: Int = 0,
        donorHive2StoreFrames: Int = 0,
        shakenBeesNotes: String = "",
        queenType: String = "CELLA_REALE",
        queenDetails: String = "",
        notes: String = "",
        createAsHiveEntity: Boolean = true
    ) {
        viewModelScope.launch {
            var createdHiveId: Long? = null
            if (createAsHiveEntity) {
                val colorHex = when (splitType) {
                    "APIDEA" -> "#F59E0B"
                    "SCISSIONE_TOTALE" -> "#6366F1"
                    "PACCO_D_API" -> "#EC4899"
                    else -> "#00B8A9"
                }
                createdHiveId = repository.insertHive(
                    HiveEntity(
                        apiaryId = targetApiaryId,
                        name = name,
                        colorHex = colorHex,
                        status = "OK",
                        colonyStrength = if (splitType == "APIDEA") "Scarsa" else "Media",
                        queenYear = 2026,
                        queenOrigin = when (queenType) {
                            "CELLA_REALE" -> "Cella reale inserita da scissione"
                            "REGINA_VERGINE" -> "Regina vergine introdotta"
                            "REGINA_FECONDATA" -> "Regina fecondata"
                            "REGINA_MADRE_VECCHIA" -> "Regina madre trasferita da $donorHive1Name"
                            else -> "Allevamento naturale d'emergenza"
                        },
                        queenMotherHive = if (donorHive1Name.isNotBlank()) donorHive1Name else "Allevamento aziendale",
                        nextActionNote = if (splitType == "APIDEA") "Controllo volo di fecondazione e inizio deposizione (14 gg)" else "Controllo accettazione regina e sviluppo covata",
                        nextActionDate = System.currentTimeMillis() + 86400000L * 14
                    )
                )
            }

            repository.insertSplit(
                ColonySplitEntity(
                    name = name,
                    splitType = splitType,
                    date = System.currentTimeMillis(),
                    targetApiaryId = targetApiaryId,
                    targetHiveId = createdHiveId,
                    donorHive1Name = donorHive1Name,
                    donorHive1BroodFrames = donorHive1BroodFrames,
                    donorHive1StoreFrames = donorHive1StoreFrames,
                    donorHive2Name = donorHive2Name,
                    donorHive2BroodFrames = donorHive2BroodFrames,
                    donorHive2StoreFrames = donorHive2StoreFrames,
                    shakenBeesNotes = shakenBeesNotes,
                    queenType = queenType,
                    queenDetails = queenDetails,
                    status = "ATTESA_FECONDAZIONE",
                    notes = notes,
                    nextInspectionDate = System.currentTimeMillis() + 86400000L * 14
                )
            )

            // Also add a reminder in the schedule for 14 days later (Queen check)
            saveTodo(
                title = "Verifica fecondazione $name",
                description = "Controllo presenza uova e covata fresca per il nuovo $splitType creato da $donorHive1Name",
                isAtHome = false,
                priority = "HIGH",
                apiaryId = targetApiaryId,
                daysFromNow = 14
            )
            markSaved("Nucleo/scissione salvati")
        }
    }

    fun updateColonySplit(split: ColonySplitEntity) {
        viewModelScope.launch {
            repository.updateSplit(split)
            markSaved("Nucleo aggiornato")
        }
    }

    fun deleteColonySplit(split: ColonySplitEntity) {
        viewModelScope.launch {
            repository.deleteSplit(split)
            markSaved("Nucleo eliminato")
        }
    }

    fun saveTodo(
        title: String,
        description: String? = null,
        isAtHome: Boolean = false,
        priority: String = "MEDIUM",
        apiaryId: Long? = null,
        hiveId: Long? = null,
        season: String? = null,
        daysFromNow: Int = 3,
        dueDate: Long? = null,
        enableNotification: Boolean = true
    ) {
        viewModelScope.launch {
            val targetTime = dueDate ?: (System.currentTimeMillis() + 86400000L * daysFromNow)
            val newId = repository.insertTodo(
                TodoEntity(
                    title = title,
                    description = description,
                    dueDate = targetTime,
                    isAtHomeTask = isAtHome,
                    priority = priority,
                    apiaryId = apiaryId,
                    hiveId = hiveId,
                    season = season
                )
            )
            if (enableNotification) {
                ReminderNotificationHelper.scheduleReminder(
                    context = getApplication(),
                    todoId = newId,
                    title = title,
                    body = description,
                    triggerAtMillis = targetTime
                )
            }
            markSaved("Promemoria salvato")
        }
    }

    fun toggleTodoCompleted(todo: TodoEntity) {
        viewModelScope.launch {
            val updated = todo.copy(isCompleted = !todo.isCompleted)
            repository.updateTodo(updated)
            if (updated.isCompleted) {
                ReminderNotificationHelper.cancelReminder(getApplication(), todo.id)
            } else {
                val targetTime = updated.dueDate
                if (targetTime != null && targetTime > System.currentTimeMillis()) {
                    ReminderNotificationHelper.scheduleReminder(
                        context = getApplication(),
                        todoId = updated.id,
                        title = updated.title,
                        body = updated.description,
                        triggerAtMillis = targetTime
                    )
                }
            }
            markSaved("Promemoria aggiornato")
        }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch {
            ReminderNotificationHelper.cancelReminder(getApplication(), todo.id)
            repository.deleteTodo(todo)
            markSaved("Promemoria eliminato")
        }
    }

    fun saveInventoryItem(name: String, category: String, quantity: Int, minThreshold: Int, unit: String) {
        viewModelScope.launch {
            repository.insertInventory(
                InventoryEntity(
                    name = name,
                    category = category,
                    quantity = quantity,
                    minThreshold = minThreshold,
                    unit = unit
                )
            )
            markSaved("Magazzino aggiornato")
        }
    }

    fun updateInventoryQuantity(item: InventoryEntity, delta: Int) {
        viewModelScope.launch {
            val newQty = (item.quantity + delta).coerceAtLeast(0)
            repository.updateInventory(item.copy(quantity = newQty))
            markSaved("Quantità aggiornata")
        }
    }

    fun deleteInventory(item: InventoryEntity) {
        viewModelScope.launch {
            repository.deleteInventory(item)
            markSaved("Voce magazzino eliminata")
        }
    }

    fun saveDiaryEntry(title: String, content: String, apiaryId: Long? = null, hiveId: Long? = null, weather: String? = "Soleggiato", temp: String? = "22°C", photoUri: String? = null) {
        viewModelScope.launch {
            repository.insertDiaryEntry(
                DiaryEntity(
                    title = title,
                    content = content,
                    apiaryId = apiaryId,
                    hiveId = hiveId,
                    weather = weather,
                    temperature = temp,
                    photoUri = photoUri
                )
            )
            markSaved("Nota diario salvata")
        }
    }

    fun deleteDiaryEntry(entry: DiaryEntity) {
        viewModelScope.launch {
            repository.deleteDiaryEntry(entry)
            markSaved("Nota diario eliminata")
        }
    }

    fun saveSwarmTrap(name: String, location: String, apiaryId: Long? = null, notes: String? = null) {
        viewModelScope.launch {
            repository.insertSwarmTrap(
                SwarmTrapEntity(
                    name = name,
                    location = location,
                    apiaryId = apiaryId,
                    notes = notes
                )
            )
            markSaved("Trappola salvata")
        }
    }

    fun convertSwarmTrapToHive(trap: SwarmTrapEntity, targetApiaryId: Long, hiveName: String) {
        viewModelScope.launch {
            // 1. Update trap status
            repository.updateSwarmTrap(trap.copy(status = "Occupata", dateCaptured = System.currentTimeMillis()))
            // 2. Create new productive Hive
            repository.insertHive(
                HiveEntity(
                    apiaryId = targetApiaryId,
                    name = hiveName,
                    colorHex = "#10B981",
                    status = "OK",
                    queenOrigin = "Sciame catturato da esca: ${trap.name}",
                    queenMotherHive = "Sciame naturale",
                    queenYear = 2026,
                    nextActionNote = "Controllo covata e posa primo melario"
                )
            )
            markSaved("Sciame convertito in arnia")
        }
    }

    fun deleteSwarmTrap(trap: SwarmTrapEntity) {
        viewModelScope.launch {
            repository.deleteSwarmTrap(trap)
            markSaved("Trappola eliminata")
        }
    }

    fun reloadDemoData() {
        viewModelScope.launch {
            repository.resetAllData()
            repository.seedDemoData()
            markSaved("Dati demo ripristinati")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            markSaved("Archivio locale svuotato")
        }
    }

    suspend fun getExportJson(): String = repository.exportDataAsJson()

    suspend fun getTreatmentsReport(): String = repository.exportTreatmentsAsText()

    fun syncWithFirestore() {
        viewModelScope.launch {
            val dao = CyberHiveDatabase.getDatabase(getApplication()).cyberHiveDao()
            firestoreManager.syncAllDataToFirestore(dao)
        }
    }
}
