package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learned_words")
data class LearnedWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val pronunciationHint: String,
    val meaningHindi: String,
    val exampleSentence: String,
    val dateAdded: Long = System.currentTimeMillis()
)
