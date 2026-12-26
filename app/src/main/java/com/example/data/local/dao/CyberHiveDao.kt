package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CyberHiveDao {
    // APIARIES
    @Query("SELECT * FROM apiaries ORDER BY createdAt ASC")
    fun getAllApiaries(): Flow<List<ApiaryEntity>>

    @Query("SELECT * FROM apiaries ORDER BY createdAt ASC")
    suspend fun getAllApiariesList(): List<ApiaryEntity>

    @Query("SELECT * FROM apiaries WHERE id = :id")
    suspend fun getApiaryById(id: Long): ApiaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApiary(apiary: ApiaryEntity): Long

    @Update
    suspend fun updateApiary(apiary: ApiaryEntity)

    @Delete
    suspend fun deleteApiary(apiary: ApiaryEntity)

    // HIVES
    @Query("SELECT * FROM hives ORDER BY id ASC")
    fun getAllHives(): Flow<List<HiveEntity>>

    @Query("SELECT * FROM hives ORDER BY id ASC")
    suspend fun getAllHivesList(): List<HiveEntity>

    @Query("SELECT * FROM hives WHERE apiaryId = :apiaryId ORDER BY id ASC")
    fun getHivesByApiary(apiaryId: Long): Flow<List<HiveEntity>>

    @Query("SELECT * FROM hives WHERE id = :id")
    suspend fun getHiveById(id: Long): HiveEntity?

    @Query("SELECT * FROM hives WHERE id = :id")
    fun getHiveFlowById(id: Long): Flow<HiveEntity?>

    @Query("SELECT * FROM hives WHERE qrCode = :qrCode LIMIT 1")
    suspend fun getHiveByQr(qrCode: String): HiveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHive(hive: HiveEntity): Long

    @Update
    suspend fun updateHive(hive: HiveEntity)

    @Delete
    suspend fun deleteHive(hive: HiveEntity)

    // INSPECTIONS
    @Query("SELECT * FROM inspections WHERE hiveId = :hiveId ORDER BY date DESC")
    fun getInspectionsForHive(hiveId: Long): Flow<List<InspectionEntity>>

    @Query("SELECT * FROM inspections ORDER BY date DESC LIMIT 50")
    fun getRecentInspections(): Flow<List<InspectionEntity>>

    @Query("SELECT * FROM inspections ORDER BY date DESC")
    suspend fun getRecentInspectionsList(): List<InspectionEntity>

    @Query("SELECT * FROM inspections WHERE id = :id LIMIT 1")
    suspend fun getInspectionById(id: Long): InspectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspection(inspection: InspectionEntity): Long

    @Update
    suspend fun updateInspection(inspection: InspectionEntity)

    @Delete
    suspend fun deleteInspection(inspection: InspectionEntity)

    // FRAME MAPS
    @Query("SELECT * FROM frame_maps WHERE hiveId = :hiveId ORDER BY date DESC, frameNumber ASC")
    fun getFrameMapsForHive(hiveId: Long): Flow<List<FrameMapEntity>>

    @Query("SELECT * FROM frame_maps WHERE hiveId = :hiveId AND date = (SELECT MAX(date) FROM frame_maps WHERE hiveId = :hiveId) ORDER BY frameNumber ASC")
    fun getLatestFrameMapForHive(hiveId: Long): Flow<List<FrameMapEntity>>

    @Query("SELECT * FROM frame_maps ORDER BY date DESC")
    suspend fun getAllFrameMapsList(): List<FrameMapEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrameMaps(frames: List<FrameMapEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrameMap(frame: FrameMapEntity): Long

    @Query("DELETE FROM frame_maps WHERE hiveId = :hiveId AND date = :date")
    suspend fun deleteFrameMapByDate(hiveId: Long, date: Long)

    // TREATMENTS
    @Query("SELECT * FROM treatments ORDER BY startDate DESC")
    fun getAllTreatments(): Flow<List<TreatmentEntity>>

    @Query("SELECT * FROM treatments ORDER BY startDate DESC")
    suspend fun getAllTreatmentsList(): List<TreatmentEntity>

    @Query("SELECT * FROM treatments WHERE hiveId = :hiveId OR apiaryId = :apiaryId ORDER BY startDate DESC")
    fun getTreatmentsForHiveOrApiary(hiveId: Long, apiaryId: Long): Flow<List<TreatmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreatment(treatment: TreatmentEntity): Long

    @Update
    suspend fun updateTreatment(treatment: TreatmentEntity)

    @Delete
    suspend fun deleteTreatment(treatment: TreatmentEntity)

    // VARROA
    @Query("SELECT * FROM varroa_records WHERE hiveId = :hiveId ORDER BY date DESC")
    fun getVarroaForHive(hiveId: Long): Flow<List<VarroaEntity>>

    @Query("SELECT * FROM varroa_records ORDER BY date DESC")
    fun getAllVarroaRecords(): Flow<List<VarroaEntity>>

    @Query("SELECT * FROM varroa_records ORDER BY date DESC")
    suspend fun getAllVarroaList(): List<VarroaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVarroa(varroa: VarroaEntity): Long

    @Delete
    suspend fun deleteVarroa(varroa: VarroaEntity)

    // HARVESTS
    @Query("SELECT * FROM harvests ORDER BY date DESC")
    fun getAllHarvests(): Flow<List<HarvestEntity>>

    @Query("SELECT * FROM harvests ORDER BY date DESC")
    suspend fun getAllHarvestsList(): List<HarvestEntity>

    @Query("SELECT * FROM harvests WHERE apiaryId = :apiaryId ORDER BY date DESC")
    fun getHarvestsByApiary(apiaryId: Long): Flow<List<HarvestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHarvest(harvest: HarvestEntity): Long

    @Delete
    suspend fun deleteHarvest(harvest: HarvestEntity)

    // TODOS & REMINDERS
    @Query("SELECT * FROM todos WHERE isAtHomeTask = 0 ORDER BY isCompleted ASC, priority DESC, dueDate ASC")
    fun getFieldReminders(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE isAtHomeTask = 1 ORDER BY isCompleted ASC, priority DESC, id DESC")
    fun getHomeTasks(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos ORDER BY isCompleted ASC, dueDate ASC")
    fun getAllTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos ORDER BY id DESC")
    suspend fun getAllTodosList(): List<TodoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: TodoEntity): Long

    @Update
    suspend fun updateTodo(todo: TodoEntity)

    @Delete
    suspend fun deleteTodo(todo: TodoEntity)

    // INVENTORY
    @Query("SELECT * FROM inventory ORDER BY category ASC, name ASC")
    fun getAllInventory(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory ORDER BY name ASC")
    suspend fun getAllInventoryList(): List<InventoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventory(item: InventoryEntity): Long

    @Update
    suspend fun updateInventory(item: InventoryEntity)

    @Delete
    suspend fun deleteInventory(item: InventoryEntity)

    // DIARY
    @Query("SELECT * FROM diaries ORDER BY date DESC")
    fun getAllDiaryEntries(): Flow<List<DiaryEntity>>

    @Query("SELECT * FROM diaries ORDER BY date DESC")
    suspend fun getAllDiariesList(): List<DiaryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiaryEntry(entry: DiaryEntity): Long

    @Delete
    suspend fun deleteDiaryEntry(entry: DiaryEntity)

    // SWARM TRAPS
    @Query("SELECT * FROM swarm_traps ORDER BY datePlaced DESC")
    fun getAllSwarmTraps(): Flow<List<SwarmTrapEntity>>

    @Query("SELECT * FROM swarm_traps ORDER BY datePlaced DESC")
    suspend fun getAllSwarmTrapsList(): List<SwarmTrapEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwarmTrap(trap: SwarmTrapEntity): Long

    @Update
    suspend fun updateSwarmTrap(trap: SwarmTrapEntity)

    @Delete
    suspend fun deleteSwarmTrap(trap: SwarmTrapEntity)

    // COLONY SPLITS & APIDEAS (NUCLEI, SCISSIONI & APIDEE)
    @Query("SELECT * FROM colony_splits ORDER BY date DESC")
    fun getAllSplits(): Flow<List<ColonySplitEntity>>

    @Query("SELECT * FROM colony_splits WHERE targetApiaryId = :apiaryId ORDER BY date DESC")
    fun getSplitsByApiary(apiaryId: Long): Flow<List<ColonySplitEntity>>

    @Query("SELECT * FROM colony_splits ORDER BY date DESC")
    suspend fun getAllSplitsList(): List<ColonySplitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplit(split: ColonySplitEntity): Long

    @Update
    suspend fun updateSplit(split: ColonySplitEntity)

    @Delete
    suspend fun deleteSplit(split: ColonySplitEntity)

    // CLEAR ALL FOR DEMO RESET
    @Query("DELETE FROM apiaries")
    suspend fun clearApiaries()
    @Query("DELETE FROM hives")
    suspend fun clearHives()
    @Query("DELETE FROM inspections")
    suspend fun clearInspections()
    @Query("DELETE FROM frame_maps")
    suspend fun clearFrameMaps()
    @Query("DELETE FROM treatments")
    suspend fun clearTreatments()
    @Query("DELETE FROM varroa_records")
    suspend fun clearVarroa()
    @Query("DELETE FROM harvests")
    suspend fun clearHarvests()
    @Query("DELETE FROM todos")
    suspend fun clearTodos()
    @Query("DELETE FROM inventory")
    suspend fun clearInventory()
    @Query("DELETE FROM diaries")
    suspend fun clearDiaries()
    @Query("DELETE FROM swarm_traps")
    suspend fun clearSwarmTraps()
    @Query("DELETE FROM colony_splits")
    suspend fun clearSplits()
}
