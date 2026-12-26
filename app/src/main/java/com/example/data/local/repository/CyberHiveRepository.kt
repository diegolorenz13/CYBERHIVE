package com.example.data.local.repository

import android.content.Context
import com.example.data.local.dao.CyberHiveDao
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CyberHiveRepository(private val dao: CyberHiveDao) {

    // APIARIES
    val allApiaries: Flow<List<ApiaryEntity>> = dao.getAllApiaries()
    suspend fun getApiaryById(id: Long) = dao.getApiaryById(id)
    suspend fun insertApiary(apiary: ApiaryEntity) = dao.insertApiary(apiary)
    suspend fun updateApiary(apiary: ApiaryEntity) = dao.updateApiary(apiary)
    suspend fun deleteApiary(apiary: ApiaryEntity) = dao.deleteApiary(apiary)

    // HIVES
    val allHives: Flow<List<HiveEntity>> = dao.getAllHives()
    fun getHivesByApiary(apiaryId: Long) = dao.getHivesByApiary(apiaryId)
    suspend fun getHiveById(id: Long) = dao.getHiveById(id)
    fun getHiveFlowById(id: Long) = dao.getHiveFlowById(id)
    suspend fun getHiveByQr(qr: String) = dao.getHiveByQr(qr)
    suspend fun insertHive(hive: HiveEntity) = dao.insertHive(hive)
    suspend fun updateHive(hive: HiveEntity) = dao.updateHive(hive)
    suspend fun deleteHive(hive: HiveEntity) = dao.deleteHive(hive)

    // INSPECTIONS
    fun getInspectionsForHive(hiveId: Long) = dao.getInspectionsForHive(hiveId)
    val recentInspections: Flow<List<InspectionEntity>> = dao.getRecentInspections()
    suspend fun getInspectionById(id: Long) = dao.getInspectionById(id)
    suspend fun insertInspection(inspection: InspectionEntity) = dao.insertInspection(inspection)
    suspend fun updateInspection(inspection: InspectionEntity) = dao.updateInspection(inspection)
    suspend fun deleteInspection(inspection: InspectionEntity) = dao.deleteInspection(inspection)

    // FRAME MAPS
    fun getFrameMapsForHive(hiveId: Long) = dao.getFrameMapsForHive(hiveId)
    fun getLatestFrameMapForHive(hiveId: Long) = dao.getLatestFrameMapForHive(hiveId)
    suspend fun insertFrameMaps(frames: List<FrameMapEntity>) = dao.insertFrameMaps(frames)
    suspend fun insertFrameMap(frame: FrameMapEntity) = dao.insertFrameMap(frame)
    suspend fun saveFrameMapSnapshot(hiveId: Long, snapshotDate: Long, frames: List<FrameMapEntity>) {
        dao.deleteFrameMapByDate(hiveId, snapshotDate)
        dao.insertFrameMaps(
            frames.map { frame ->
                frame.copy(id = 0, hiveId = hiveId, date = snapshotDate)
            }
        )
    }

    // TREATMENTS
    val allTreatments: Flow<List<TreatmentEntity>> = dao.getAllTreatments()
    fun getTreatmentsForHiveOrApiary(hiveId: Long, apiaryId: Long) = dao.getTreatmentsForHiveOrApiary(hiveId, apiaryId)
    suspend fun insertTreatment(treatment: TreatmentEntity) = dao.insertTreatment(treatment)
    suspend fun updateTreatment(treatment: TreatmentEntity) = dao.updateTreatment(treatment)
    suspend fun deleteTreatment(treatment: TreatmentEntity) = dao.deleteTreatment(treatment)

    // VARROA
    fun getVarroaForHive(hiveId: Long) = dao.getVarroaForHive(hiveId)
    val allVarroa: Flow<List<VarroaEntity>> = dao.getAllVarroaRecords()
    suspend fun insertVarroa(varroa: VarroaEntity) = dao.insertVarroa(varroa)
    suspend fun deleteVarroa(varroa: VarroaEntity) = dao.deleteVarroa(varroa)

    // HARVESTS
    val allHarvests: Flow<List<HarvestEntity>> = dao.getAllHarvests()
    fun getHarvestsByApiary(apiaryId: Long) = dao.getHarvestsByApiary(apiaryId)
    suspend fun insertHarvest(harvest: HarvestEntity) = dao.insertHarvest(harvest)
    suspend fun deleteHarvest(harvest: HarvestEntity) = dao.deleteHarvest(harvest)

    // TODOS
    val allTodos: Flow<List<TodoEntity>> = dao.getAllTodos()
    val fieldReminders: Flow<List<TodoEntity>> = dao.getFieldReminders()
    val homeTasks: Flow<List<TodoEntity>> = dao.getHomeTasks()
    suspend fun insertTodo(todo: TodoEntity) = dao.insertTodo(todo)
    suspend fun updateTodo(todo: TodoEntity) = dao.updateTodo(todo)
    suspend fun deleteTodo(todo: TodoEntity) = dao.deleteTodo(todo)

    // INVENTORY
    val allInventory: Flow<List<InventoryEntity>> = dao.getAllInventory()
    suspend fun insertInventory(item: InventoryEntity) = dao.insertInventory(item)
    suspend fun updateInventory(item: InventoryEntity) = dao.updateInventory(item)
    suspend fun deleteInventory(item: InventoryEntity) = dao.deleteInventory(item)

    // DIARY
    val allDiaryEntries: Flow<List<DiaryEntity>> = dao.getAllDiaryEntries()
    suspend fun insertDiaryEntry(entry: DiaryEntity) = dao.insertDiaryEntry(entry)
    suspend fun deleteDiaryEntry(entry: DiaryEntity) = dao.deleteDiaryEntry(entry)

    // SWARM TRAPS
    val allSwarmTraps: Flow<List<SwarmTrapEntity>> = dao.getAllSwarmTraps()
    suspend fun insertSwarmTrap(trap: SwarmTrapEntity) = dao.insertSwarmTrap(trap)
    suspend fun updateSwarmTrap(trap: SwarmTrapEntity) = dao.updateSwarmTrap(trap)
    suspend fun deleteSwarmTrap(trap: SwarmTrapEntity) = dao.deleteSwarmTrap(trap)

    // COLONY SPLITS & APIDEAS (NUCLEI, SCISSIONI & APIDEE)
    val allSplits: Flow<List<ColonySplitEntity>> = dao.getAllSplits()
    fun getSplitsByApiary(apiaryId: Long) = dao.getSplitsByApiary(apiaryId)
    suspend fun insertSplit(split: ColonySplitEntity) = dao.insertSplit(split)
    suspend fun updateSplit(split: ColonySplitEntity) = dao.updateSplit(split)
    suspend fun deleteSplit(split: ColonySplitEntity) = dao.deleteSplit(split)

    // DEMO DATA SEEDING (Only called on explicit request, NOT automatically on install)
    suspend fun seedDemoData() {
        val existingApiaries = dao.getAllApiaries().first()
        if (existingApiaries.isNotEmpty()) return

        // 1. Apiario Valle dei Pini
        val apiaryId1 = dao.insertApiary(
            ApiaryEntity(
                name = "Valle dei Pini",
                zone = "Collina",
                location = "Valle dei Pini, Bologna",
                latitude = 44.4949,
                longitude = 11.3426,
                foragingRadiusKm = 3.0f,
                notes = "Apiario principale situato in castagneto e acacia."
            )
        )

        // 2. Apiario Collina Est
        val apiaryId2 = dao.insertApiary(
            ApiaryEntity(
                name = "Collina Est",
                zone = "Collina",
                location = "Collina Est, Rastignano",
                latitude = 44.4500,
                longitude = 11.3700,
                foragingRadiusKm = 2.8f,
                notes = "Ottima esposizione a sud-est per miele primaverile di tarassaco e tiglio."
            )
        )

        // 3. Arnie in Valle dei Pini
        val hive1Id = dao.insertHive(
            HiveEntity(
                apiaryId = apiaryId1,
                name = "Arnia 1 - Regina Aurora",
                colorHex = "#00B8A9",
                status = "OK",
                lastInspectionDate = System.currentTimeMillis() - 86400000L * 3,
                alertMessage = null,
                nextActionNote = "Aggiungere secondo melario se continua il flusso d'acacia",
                nextActionDate = System.currentTimeMillis() + 86400000L * 4,
                queenYear = 2025,
                queenMarked = true,
                queenColor = "Blu",
                queenOrigin = "Ceppo Ligustica selezionato",
                queenMotherHive = "Madre A1",
                queenLastSeenDate = System.currentTimeMillis() - 86400000L * 3,
                colonyStrength = "Forte",
                qrCode = "CYBERHIVE-HIVE-1"
            )
        )

        val hive2Id = dao.insertHive(
            HiveEntity(
                apiaryId = apiaryId1,
                name = "Arnia 2 - Nucleo Primavera",
                colorHex = "#FFC94A",
                status = "OK",
                lastInspectionDate = System.currentTimeMillis() - 86400000L * 5,
                alertMessage = null,
                nextActionNote = "Controllare espansione nido e posa foglio cereo",
                nextActionDate = System.currentTimeMillis() + 86400000L * 2,
                queenYear = 2026,
                queenMarked = true,
                queenColor = "Bianco",
                queenOrigin = "Nucleo sciamatura naturale",
                queenMotherHive = "Arnia 1",
                queenLastSeenDate = System.currentTimeMillis() - 86400000L * 5,
                colonyStrength = "Media",
                qrCode = "CYBERHIVE-HIVE-2"
            )
        )

        val hive3Id = dao.insertHive(
            HiveEntity(
                apiaryId = apiaryId1,
                name = "Arnia 3 - Torre del Sole",
                colorHex = "#EF4444",
                status = "WARNING",
                lastInspectionDate = System.currentTimeMillis() - 86400000L * 8,
                alertMessage = "Presenza di 3 celle reali di sciamatura",
                nextActionNote = "URGENTE: Verificare spazio e rompere celle reali o fare divisione",
                nextActionDate = System.currentTimeMillis() + 86400000L,
                queenYear = 2024,
                queenMarked = true,
                queenColor = "Verde",
                queenOrigin = "Arnia d'acquisto",
                queenMotherHive = "Origine Alpi",
                queenLastSeenDate = System.currentTimeMillis() - 86400000L * 8,
                colonyStrength = "Forte",
                qrCode = "CYBERHIVE-HIVE-3"
            )
        )

        val hive4Id = dao.insertHive(
            HiveEntity(
                apiaryId = apiaryId1,
                name = "Arnia 4 - Bosco",
                colorHex = "#3B82F6",
                status = "ALERT",
                lastInspectionDate = System.currentTimeMillis() - 86400000L * 2,
                alertMessage = "Varroa elevata (>7 acari/giorno) e ali leggermente deformi",
                nextActionNote = "Applicare trattamento tampone consentito e monitorare caduta",
                nextActionDate = System.currentTimeMillis() + 86400000L * 1,
                queenYear = 2025,
                queenMarked = false,
                queenColor = "Blu",
                queenOrigin = "Cattura sciame",
                queenMotherHive = "Selvatica",
                queenLastSeenDate = System.currentTimeMillis() - 86400000L * 2,
                colonyStrength = "Scarsa",
                qrCode = "CYBERHIVE-HIVE-4"
            )
        )

        // Arnie in Collina Est
        dao.insertHive(
            HiveEntity(
                apiaryId = apiaryId2,
                name = "Arnia Est 1",
                colorHex = "#10B981",
                status = "OK",
                lastInspectionDate = System.currentTimeMillis() - 86400000L * 4,
                alertMessage = null,
                nextActionNote = "Controllo covata e scorte di miele",
                nextActionDate = System.currentTimeMillis() + 86400000L * 5,
                queenYear = 2025,
                queenMarked = true,
                queenColor = "Blu",
                queenOrigin = "Regina F1 Buckfast",
                queenMotherHive = "Collina 1",
                queenLastSeenDate = System.currentTimeMillis() - 86400000L * 4,
                colonyStrength = "Forte",
                qrCode = "CYBERHIVE-HIVE-5"
            )
        )

        // 4. Inserimento Ispezioni di esempio
        dao.insertInspection(
            InspectionEntity(
                hiveId = hive1Id,
                date = System.currentTimeMillis() - 86400000L * 3,
                temperament = "Docile",
                strength = "Forte",
                queenSeen = true,
                eggsPresent = true,
                broodState = "Buona",
                queenCellsCount = 0,
                queenCellsType = "Nessuna",
                varroaCount = 1,
                honeyStoresPercent = 80,
                pollenStoresPercent = 70,
                spaceAvailablePercent = 30,
                feedingNeeded = false,
                notes = "Famiglia in eccellente salute, melario quasi colmo di acacia.",
                nextCheckPlan = "Inserire melario supplementare"
            )
        )

        dao.insertInspection(
            InspectionEntity(
                hiveId = hive3Id,
                date = System.currentTimeMillis() - 86400000L * 8,
                temperament = "Nervosa",
                strength = "Forte",
                queenSeen = true,
                eggsPresent = true,
                broodState = "Buona",
                queenCellsCount = 3,
                queenCellsType = "Sciamatura",
                varroaCount = 2,
                honeyStoresPercent = 90,
                pollenStoresPercent = 85,
                spaceAvailablePercent = 10,
                feedingNeeded = false,
                notes = "Trovate 3 celle reali sul bordo inferiore dei telaini centrali!",
                nextCheckPlan = "Rompere celle o creare nucleo cieco"
            )
        )

        // 5. Inizializzazione Mappe Telaino per Arnia 1
        val framesList = listOf(
            FrameMapEntity(hiveId = hive1Id, frameNumber = 1, leftContent = "Miele opercolato", rightContent = "Miele opercolato", broodQuality = "Assente", queenSeen = false),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 2, leftContent = "Polline", rightContent = "Miele opercolato", broodQuality = "Assente", queenSeen = false),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 3, leftContent = "Covata opercolata", rightContent = "Polline", broodQuality = "Buona", queenSeen = false),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 4, leftContent = "Covata opercolata", rightContent = "Covata aperta", broodQuality = "Buona", queenSeen = false),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 5, leftContent = "Covata aperta", rightContent = "Covata opercolata", broodQuality = "Buona", queenSeen = true),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 6, leftContent = "Covata aperta", rightContent = "Covata opercolata", broodQuality = "Buona", queenSeen = false),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 7, leftContent = "Covata opercolata", rightContent = "Covata opercolata", broodQuality = "Buona", queenSeen = false),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 8, leftContent = "Polline", rightContent = "Covata opercolata", broodQuality = "Buona", queenSeen = false),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 9, leftContent = "Miele opercolato", rightContent = "Polline", broodQuality = "Assente", queenSeen = false),
            FrameMapEntity(hiveId = hive1Id, frameNumber = 10, leftContent = "Miele opercolato", rightContent = "Miele opercolato", broodQuality = "Assente", queenSeen = false)
        )
        dao.insertFrameMaps(framesList)

        // 6. Trattamenti di esempio
        dao.insertTreatment(
            TreatmentEntity(
                apiaryId = apiaryId1,
                hiveId = hive4Id,
                productName = "Apibioxal gocciolato",
                activeIngredient = "Acido Ossalico",
                startDate = System.currentTimeMillis() - 86400000L * 10,
                dose = "5ml per favo occupato",
                notes = "Trattamento estivo con blocco di covata",
                withdrawalDays = 0,
                isCompleted = true
            )
        )

        dao.insertTreatment(
            TreatmentEntity(
                apiaryId = apiaryId1,
                hiveId = null,
                productName = "FormicPro",
                activeIngredient = "Acido Formico",
                startDate = System.currentTimeMillis() - 86400000L * 2,
                dose = "2 strisce per arnia",
                notes = "Trattamento apiario Valle dei Pini in corso",
                withdrawalDays = 14,
                isCompleted = false
            )
        )

        // 7. Varroa records
        dao.insertVarroa(VarroaEntity(hiveId = hive1Id, date = System.currentTimeMillis() - 86400000L * 15, miteCount = 1, method = "Fondo / Cassetto"))
        dao.insertVarroa(VarroaEntity(hiveId = hive1Id, date = System.currentTimeMillis() - 86400000L * 3, miteCount = 2, method = "Fondo / Cassetto"))
        dao.insertVarroa(VarroaEntity(hiveId = hive4Id, date = System.currentTimeMillis() - 86400000L * 10, miteCount = 9, method = "Fondo / Cassetto"))
        dao.insertVarroa(VarroaEntity(hiveId = hive4Id, date = System.currentTimeMillis() - 86400000L * 2, miteCount = 8, method = "Zucchero a velo"))

        // 8. Raccolti passati e attuali
        dao.insertHarvest(HarvestEntity(apiaryId = apiaryId1, hiveId = hive1Id, date = System.currentTimeMillis() - 86400000L * 40, kg = 24.5, honeyType = "Acacia", notes = "Ottima annata, limpido"))
        dao.insertHarvest(HarvestEntity(apiaryId = apiaryId1, hiveId = hive2Id, date = System.currentTimeMillis() - 86400000L * 38, kg = 18.0, honeyType = "Acacia", notes = "Primo melario riempito"))
        dao.insertHarvest(HarvestEntity(apiaryId = apiaryId2, hiveId = null, date = System.currentTimeMillis() - 86400000L * 20, kg = 52.0, honeyType = "Millefiori", notes = "Millefiori primaverile"))

        // 9. Promemoria da fare
        dao.insertTodo(
            TodoEntity(
                title = "Arnia 4 — controllare caduta varroa post-trattamento",
                description = "Pulire il fondo diagnostico e contare gli acari caduti in 24h",
                dueDate = System.currentTimeMillis() + 86400000L * 1,
                isAtHomeTask = false,
                isCompleted = false,
                priority = "HIGH",
                apiaryId = apiaryId1,
                hiveId = hive4Id
            )
        )
        dao.insertTodo(
            TodoEntity(
                title = "Arnia 3 — rompere celle reali o formare nucleo",
                description = "Trovate celle reali pronte per sciamatura, agire entro 48 ore",
                dueDate = System.currentTimeMillis() + 86400000L * 2,
                isAtHomeTask = false,
                isCompleted = false,
                priority = "HIGH",
                apiaryId = apiaryId1,
                hiveId = hive3Id
            )
        )
        dao.insertTodo(
            TodoEntity(
                title = "Trattamento FormicPro — verifica scadenza 14 giorni",
                description = "Rimuovere strisce FormicPro dall'apiario Valle dei Pini",
                dueDate = System.currentTimeMillis() + 86400000L * 12,
                isAtHomeTask = false,
                isCompleted = false,
                priority = "MEDIUM",
                apiaryId = apiaryId1,
                hiveId = null
            )
        )

        // Quaderno da fare a casa
        dao.insertTodo(
            TodoEntity(
                title = "Inchiodare e infilare 20 telaini da melario",
                description = "Preparare filo inox e tendifilo per la fioritura del castagno",
                dueDate = System.currentTimeMillis() + 86400000L * 7,
                isAtHomeTask = true,
                isCompleted = false,
                priority = "MEDIUM",
                season = "Primavera"
            )
        )
        dao.insertTodo(
            TodoEntity(
                title = "Ordinare 5 kg di fogli cerei certificati biologici",
                description = "Acquisto per il rinnovo telaini dell'anno",
                dueDate = System.currentTimeMillis() + 86400000L * 14,
                isAtHomeTask = true,
                isCompleted = false,
                priority = "LOW",
                season = "Primavera"
            )
        )

        // 10. Inventario
        dao.insertInventory(InventoryEntity(name = "Melari D.B. con telaini costruiti", category = "Legname/Arnie", quantity = 8, minThreshold = 3, unit = "pezzi"))
        dao.insertInventory(InventoryEntity(name = "Telaini da nido con foglio cereo", category = "Telaini e Cera", quantity = 15, minThreshold = 5, unit = "pezzi"))
        dao.insertInventory(InventoryEntity(name = "Fogli cerei da nido", category = "Telaini e Cera", quantity = 6, minThreshold = 2, unit = "kg"))
        dao.insertInventory(InventoryEntity(name = "Nutritori a tasca", category = "Nutrizione", quantity = 6, minThreshold = 2, unit = "pezzi"))
        dao.insertInventory(InventoryEntity(name = "Candito zuccherino", category = "Nutrizione", quantity = 12, minThreshold = 5, unit = "kg"))
        dao.insertInventory(InventoryEntity(name = "Escludi-regina a griglia", category = "Attrezzi", quantity = 5, minThreshold = 2, unit = "pezzi"))
        dao.insertInventory(InventoryEntity(name = "Gabbiette di introduzione regina", category = "Attrezzi", quantity = 4, minThreshold = 1, unit = "pezzi"))

        // 11. Diario
        dao.insertDiaryEntry(
            DiaryEntity(
                date = System.currentTimeMillis() - 86400000L * 3,
                title = "Inizio fioritura acacia in Valle",
                content = "Le api lavorano a ritmo serrato dalle prime ore del mattino. Temperatura ottimale 24°C senza vento. Melari posizionati su tutte le famiglie forti.",
                apiaryId = apiaryId1,
                weather = "Soleggiato",
                temperature = "24°C"
            )
        )

        // 12. Arnie Esca
        dao.insertSwarmTrap(
            SwarmTrapEntity(
                name = "Esca Bordo Bosco Querce",
                apiaryId = apiaryId1,
                location = "Quercia grande a 4 metri di altezza",
                datePlaced = System.currentTimeMillis() - 86400000L * 25,
                status = "In attesa",
                notes = "Posizionata con un telaino vecchio profumato e propoli."
            )
        )
    }

    suspend fun resetAllData() {
        dao.clearApiaries()
        dao.clearHives()
        dao.clearInspections()
        dao.clearFrameMaps()
        dao.clearTreatments()
        dao.clearVarroa()
        dao.clearHarvests()
        dao.clearTodos()
        dao.clearInventory()
        dao.clearDiaries()
        dao.clearSwarmTraps()
        dao.clearSplits()
    }

    suspend fun exportDataAsJson(): String {
        val root = JSONObject()
        val apiaries = dao.getAllApiaries().first()
        val hives = dao.getAllHives().first()
        val treatments = dao.getAllTreatments().first()
        val harvests = dao.getAllHarvests().first()
        val varroas = dao.getAllVarroaRecords().first()
        val inventory = dao.getAllInventory().first()
        val diaries = dao.getAllDiaryEntries().first()
        val splits = dao.getAllSplits().first()

        root.put("exportDate", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ITALIAN).format(Date()))
        root.put("appName", "CYBERHIVE")
        root.put("totalApiaries", apiaries.size)
        root.put("totalHives", hives.size)
        root.put("totalSplits", splits.size)
        root.put("totalHarvests", harvests.size)

        val apiariesArray = JSONArray()
        for (a in apiaries) {
            val obj = JSONObject()
            obj.put("id", a.id)
            obj.put("name", a.name)
            obj.put("zone", a.zone)
            obj.put("location", a.location)
            apiariesArray.put(obj)
        }
        root.put("apiaries", apiariesArray)

        val hivesArray = JSONArray()
        for (h in hives) {
            val obj = JSONObject()
            obj.put("id", h.id)
            obj.put("name", h.name)
            obj.put("status", h.status)
            obj.put("queenYear", h.queenYear)
            obj.put("queenColor", h.queenColor)
            obj.put("colonyStrength", h.colonyStrength)
            hivesArray.put(obj)
        }
        root.put("hives", hivesArray)

        val treatmentsArray = JSONArray()
        for (t in treatments) {
            val obj = JSONObject()
            obj.put("product", t.productName)
            obj.put("activeIngredient", t.activeIngredient)
            obj.put("dose", t.dose)
            obj.put("date", SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN).format(Date(t.startDate)))
            treatmentsArray.put(obj)
        }
        root.put("treatments", treatmentsArray)

        return root.toString(2)
    }

    suspend fun exportTreatmentsAsText(): String {
        val treatments = dao.getAllTreatments().first()
        val apiaries = dao.getAllApiaries().first().associateBy { it.id }
        val hives = dao.getAllHives().first().associateBy { it.id }
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN)

        val sb = StringBuilder()
        sb.append("═══════════════════════════════════════════════════\n")
        sb.append("        CYBERHIVE - REGISTRO DEI TRATTAMENTI SANITARI\n")
        sb.append("═══════════════════════════════════════════════════\n")
        sb.append("Data Esportazione: ${sdf.format(Date())}\n")
        sb.append("Nota: Documento ufficiale per autocontrollo apistico aziendale.\n\n")

        if (treatments.isEmpty()) {
            sb.append("Nessun trattamento registrato.\n")
        } else {
            treatments.forEachIndexed { index, t ->
                val apiaryName = apiaries[t.apiaryId]?.name ?: "Apiario #${t.apiaryId}"
                val targetName = if (t.hiveId != null) hives[t.hiveId]?.name ?: "Arnia #${t.hiveId}" else "TUTTO L'APIARIO"
                sb.append("${index + 1}. DATA: ${sdf.format(Date(t.startDate))}\n")
                sb.append("   PRODOTTO: ${t.productName}\n")
                sb.append("   PRINCIPIO ATTIVO: ${t.activeIngredient}\n")
                sb.append("   DESTINAZIONE: $apiaryName -> $targetName\n")
                sb.append("   DOSE/POSOLOGIA: ${t.dose}\n")
                sb.append("   TEMPO SOSPENSIONE: ${t.withdrawalDays} giorni\n")
                sb.append("   STATO: ${if (t.isCompleted) "Completato" else "In corso"}\n")
                if (t.notes.isNotBlank()) sb.append("   NOTE: ${t.notes}\n")
                sb.append("───────────────────────────────────────────────────\n")
            }
        }
        sb.append("\nDisclaimer: L'uso dei medicinali veterinari deve essere conforme alle autorizzazioni ministeriali.\n")
        return sb.toString()
    }
}
