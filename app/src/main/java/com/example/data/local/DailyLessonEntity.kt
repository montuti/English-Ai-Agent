package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_lessons")
data class DailyLessonEntity(
    @PrimaryKey val id: Long = 1,
    val title: String,
    val conceptType: String, // Grammar / Vocabulary / Idiom / Common Mistake
    val explanation: String,
    val relatableExample: String, // Bollywood / Cricket / Daily Life
    val quizQuestion: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val correctAnswerIndex: Int,
    val explanationHint: String,
    val isCompleted: Boolean = false
)
