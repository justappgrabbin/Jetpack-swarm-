package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "journal_records")
data class JournalRecordEntity(
    @PrimaryKey val id: String = "current",
    val purposeName: String,
    val customPurpose: String,
    val journalJson: String,
    val eventCount: Int,
    val updatedAtMs: Long,
)

@Entity(tableName = "codex_evaluations")
data class CodexEvaluationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestampMs: Long,
    val universeTitle: String,
    val accepted: Boolean,
    val overallScore: Float,
    val stlRobustness: Float,
    val summary: String,
)

/**
 * Local-only Ontological Address Recipe record.
 * When heavy source files/builds are deleted ("dormant / low-space mode"),
 * cachedPayload becomes null while recipeJson retains the compact Ontological Address
 * & Swarm reconstitution recipe.
 */
@Entity(tableName = "address_recipes")
data class AddressRecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val sourceKind: String,
    val sha256: String,
    val packedAddressHex: String,
    val compactCode: String,
    val originalBytes: Int,
    val recipeBytes: Int,
    val recipeJson: String,
    val cachedPayload: String?,
    val isDormant: Boolean,
    val updatedAtMs: Long,
)

@Dao
interface SwarmDao {
    @Query("SELECT * FROM journal_records WHERE id = 'current' LIMIT 1")
    fun observeCurrentJournal(): Flow<JournalRecordEntity?>

    @Query("SELECT * FROM journal_records WHERE id = 'current' LIMIT 1")
    suspend fun getCurrentJournal(): JournalRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveJournal(record: JournalRecordEntity)

    @Query("DELETE FROM journal_records")
    suspend fun clearJournals()

    @Query("SELECT * FROM codex_evaluations ORDER BY timestampMs DESC LIMIT 20")
    fun observeEvaluations(): Flow<List<CodexEvaluationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvaluation(entry: CodexEvaluationEntity)

    @Query("SELECT * FROM address_recipes ORDER BY updatedAtMs DESC")
    fun observeRecipes(): Flow<List<AddressRecipeEntity>>

    @Query("SELECT * FROM address_recipes WHERE id = :id LIMIT 1")
    suspend fun getRecipeById(id: String): AddressRecipeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecipe(entity: AddressRecipeEntity)

    @Query("UPDATE address_recipes SET cachedPayload = NULL, isDormant = 1, updatedAtMs = :now WHERE id = :id")
    suspend fun evictPayload(id: String, now: Long)

    @Query("UPDATE address_recipes SET cachedPayload = NULL, isDormant = 1, updatedAtMs = :now")
    suspend fun evictAllPayloads(now: Long)

    @Query("UPDATE address_recipes SET isDormant = 0, updatedAtMs = :now WHERE id = :id")
    suspend fun markMaterialized(id: String, now: Long)

    @Query("DELETE FROM address_recipes WHERE id = :id")
    suspend fun deleteRecipe(id: String)
}

@Database(
    entities = [
        JournalRecordEntity::class,
        CodexEvaluationEntity::class,
        AddressRecipeEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class SwarmDatabase : RoomDatabase() {
    abstract fun swarmDao(): SwarmDao

    companion object {
        @Volatile
        private var instance: SwarmDatabase? = null

        fun getInstance(context: Context): SwarmDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SwarmDatabase::class.java,
                    "synthia_swarm.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}

class SwarmRepository(private val dao: SwarmDao) {
    val currentJournal: Flow<JournalRecordEntity?> = dao.observeCurrentJournal()
    val evaluations: Flow<List<CodexEvaluationEntity>> = dao.observeEvaluations()
    val recipes: Flow<List<AddressRecipeEntity>> = dao.observeRecipes()

    suspend fun loadCurrentJournal(): JournalRecordEntity? = dao.getCurrentJournal()

    suspend fun saveJournal(record: JournalRecordEntity) = dao.saveJournal(record)

    suspend fun clearJournals() = dao.clearJournals()

    suspend fun recordEvaluation(entry: CodexEvaluationEntity) = dao.insertEvaluation(entry)

    suspend fun saveRecipe(entity: AddressRecipeEntity) = dao.upsertRecipe(entity)

    suspend fun getRecipeById(id: String): AddressRecipeEntity? = dao.getRecipeById(id)

    suspend fun evictRecipePayload(id: String) = dao.evictPayload(id, System.currentTimeMillis())

    suspend fun evictAllPayloads() = dao.evictAllPayloads(System.currentTimeMillis())

    suspend fun markMaterialized(id: String) = dao.markMaterialized(id, System.currentTimeMillis())

    suspend fun deleteRecipe(id: String) = dao.deleteRecipe(id)
}
