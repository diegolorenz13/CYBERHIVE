package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apiaries")
data class ApiaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val zone: String, // "Collina", "Pianura", "Montagna", "Costa", "Giardino / Urbano"
    val location: String,
    val latitude: Double = 44.4949,
    val longitude: Double = 11.3426,
    val foragingRadiusKm: Float = 3.0f,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hives")
data class HiveEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apiaryId: Long,
    val name: String,
    val colorHex: String = "#00B8A9",
    val status: String = "OK", // "OK", "WARNING", "ALERT"
    val lastInspectionDate: Long = 0,
    val alertMessage: String? = null,
    val nextActionNote: String = "Controllo di routine e verifica scorte",
    val nextActionDate: Long? = null,
    val queenYear: Int = 2025,
    val queenMarked: Boolean = true,
    val queenColor: String = "Blu", // 2025: Blu, 2026: Bianco, 2027: Giallo, 2028: Rosso, 2029: Verde
    val queenOrigin: String = "Allevamento locale",
    val queenMotherHive: String = "Arnia 1",
    val queenLastSeenDate: Long? = null,
    val colonyStrength: String = "Forte", // "Forte", "Media", "Scarsa"
    val qrCode: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "inspections")
data class InspectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hiveId: Long,
    val date: Long = System.currentTimeMillis(),
    val temperament: String = "Docile", // "Docile", "Nervosa", "Aggressiva"
    val strength: String = "Forte", // "Forte", "Media", "Scarsa"
    val queenSeen: Boolean = true,
    val eggsPresent: Boolean = true,
    val broodState: String = "Buona", // "Buona", "Sparsa", "Assente"
    val queenCellsCount: Int = 0,
    val queenCellsType: String = "Nessuna", // "Nessuna", "Sostituzione tranquilla", "Sciamatura", "Emergenza"
    val varroaCount: Int = 0,
    val diseaseSacBrood: Boolean = false,
    val diseaseFoulbrood: Boolean = false,
    val diseaseDeformedWing: Boolean = false,
    val diseaseNosema: Boolean = false,
    val pestWaxMoth: Boolean = false,
    val pestAnts: Boolean = false,
    val pestWasps: Boolean = false,
    val honeyStoresPercent: Int = 75,
    val pollenStoresPercent: Int = 60,
    val spaceAvailablePercent: Int = 40,
    val feedingNeeded: Boolean = false,
    val notes: String = "",
    val photoUri: String? = null,
    val nextCheckPlan: String = ""
)

@Entity(tableName = "frame_maps")
data class FrameMapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hiveId: Long,
    val inspectionId: Long? = null,
    val date: Long = System.currentTimeMillis(),
    val frameNumber: Int, // 1 to 10
    val leftContent: String = "Miele opercolato",
    val rightContent: String = "Covata opercolata",
    val broodQuality: String = "Buona",
    val queenSeen: Boolean = false,
    val photoUri: String? = null,
    val notes: String? = null
)

@Entity(tableName = "treatments")
data class TreatmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hiveId: Long? = null, // null se applicato all'intero apiario
    val apiaryId: Long,
    val productName: String,
    val activeIngredient: String,
    val startDate: Long = System.currentTimeMillis(),
    val dose: String = "5 ml per interfavo",
    val notes: String = "",
    val withdrawalDays: Int = 0,
    val isCompleted: Boolean = false
)

@Entity(tableName = "varroa_records")
data class VarroaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hiveId: Long,
    val date: Long = System.currentTimeMillis(),
    val miteCount: Int,
    val method: String = "Fondo / Cassetto", // "Fondo / Cassetto", "Zucchero a velo", "Alcool wash", "CO2"
    val notes: String? = null
)

@Entity(tableName = "harvests")
data class HarvestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apiaryId: Long,
    val hiveId: Long? = null,
    val date: Long = System.currentTimeMillis(),
    val kg: Double,
    val honeyType: String = "Millefiori",
    val moisturePercent: Double? = 17.5, // Umidità % (es. rifrattometro 17.5%)
    val lotNumber: String = "", // es. L-2026/01
    val notes: String? = null
)

@Entity(tableName = "colony_splits")
data class ColonySplitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, // es. "Nucleo N1", "Apidea A1", "Sdoppiamento Arnia 2"
    val splitType: String = "NUCLEO", // "NUCLEO", "APIDEA", "SCISSIONE_TOTALE", "PACCO_D_API"
    val date: Long = System.currentTimeMillis(),
    val targetApiaryId: Long,
    val targetHiveId: Long? = null, // ID dell'arnia creata nel database
    val donorHive1Name: String = "", // es. "Arnia 1"
    val donorHive1BroodFrames: Int = 0, // Telaini di covata opercolata/fresca
    val donorHive1StoreFrames: Int = 0, // Telaini di scorte (miele/polline)
    val donorHive2Name: String = "", // es. "Arnia 2" (opzionale)
    val donorHive2BroodFrames: Int = 0,
    val donorHive2StoreFrames: Int = 0,
    val shakenBeesNotes: String = "", // es. "Scrollate api da 2 telaini di Arnia 3"
    val queenType: String = "CELLA_REALE", // "CELLA_REALE", "REGINA_VERGINE", "REGINA_FECONDATA", "REGINA_MADRE_VECCHIA", "EMERGENZA"
    val queenDetails: String = "", // Note regina o provenienza
    val status: String = "ATTESA_FECONDAZIONE", // "ATTESA_FECONDAZIONE", "FECONDATA_ATTIVA", "FALLITO", "CONVERTITO_IN_ARNIA"
    val notes: String = "",
    val nextInspectionDate: Long? = null
)

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String? = null,
    val dueDate: Long? = null,
    val isAtHomeTask: Boolean = false,
    val isCompleted: Boolean = false,
    val priority: String = "MEDIUM", // "HIGH", "MEDIUM", "LOW"
    val apiaryId: Long? = null,
    val hiveId: Long? = null,
    val season: String? = null
)

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "Attrezzi",
    val quantity: Int = 0,
    val minThreshold: Int = 2,
    val unit: String = "pezzi"
)

@Entity(tableName = "diaries")
data class DiaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val title: String,
    val content: String,
    val photoUri: String? = null,
    val apiaryId: Long? = null,
    val hiveId: Long? = null,
    val weather: String? = "Soleggiato",
    val temperature: String? = "24°C"
)

@Entity(tableName = "swarm_traps")
data class SwarmTrapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val apiaryId: Long? = null,
    val location: String,
    val datePlaced: Long = System.currentTimeMillis(),
    val status: String = "In attesa", // "In attesa", "Occupata", "Ritirata"
    val dateCaptured: Long? = null,
    val notes: String? = null
)
