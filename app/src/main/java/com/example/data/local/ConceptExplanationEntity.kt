package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "concept_explanations")
data class ConceptExplanationEntity(
    @PrimaryKey
    @ColumnInfo(name = "concept_id")
    val conceptId: String,
    @ColumnInfo(name = "explanation_text")
    val explanationText: String,
    @ColumnInfo(name = "model_used")
    val modelUsed: String,
    @ColumnInfo(name = "generated_at_millis")
    val generatedAtMillis: Long
)
