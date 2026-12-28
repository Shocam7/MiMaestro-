package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConceptExplanationDao {
    @Query("SELECT * FROM concept_explanations ORDER BY generated_at_millis DESC")
    fun observeAll(): Flow<List<ConceptExplanationEntity>>

    @Query("SELECT * FROM concept_explanations WHERE concept_id = :conceptId LIMIT 1")
    fun observeById(conceptId: String): Flow<ConceptExplanationEntity?>

    @Query("SELECT * FROM concept_explanations WHERE concept_id = :conceptId LIMIT 1")
    suspend fun getById(conceptId: String): ConceptExplanationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ConceptExplanationEntity)

    @Query("DELETE FROM concept_explanations WHERE concept_id = :conceptId")
    suspend fun deleteById(conceptId: String)

    @Query("DELETE FROM concept_explanations")
    suspend fun clearAll()
}
