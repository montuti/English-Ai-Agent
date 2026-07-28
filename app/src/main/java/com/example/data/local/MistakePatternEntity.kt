package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mistake_patterns")
data class MistakePatternEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // Tense, Preposition, Article, Vocabulary
    val mistakeExample: String,
    val correction: String,
    val occurrenceCount: Int = 1,
    val explanation: String
)
