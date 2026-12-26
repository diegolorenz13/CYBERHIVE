package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.CyberHiveDao
import com.example.data.local.entity.*

@Database(
    entities = [
        ApiaryEntity::class,
        HiveEntity::class,
        InspectionEntity::class,
        FrameMapEntity::class,
        TreatmentEntity::class,
        VarroaEntity::class,
        HarvestEntity::class,
        TodoEntity::class,
        InventoryEntity::class,
        DiaryEntity::class,
        SwarmTrapEntity::class,
        ColonySplitEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CyberHiveDatabase : RoomDatabase() {
    abstract fun cyberHiveDao(): CyberHiveDao

    companion object {
        @Volatile
        private var INSTANCE: CyberHiveDatabase? = null

        fun getDatabase(context: Context): CyberHiveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CyberHiveDatabase::class.java,
                    "cyberhive_database.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
