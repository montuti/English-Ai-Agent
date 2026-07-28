package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Rohan",
    val email: String = "rohan@example.com",
    val isLoggedIn: Boolean = true,
    val level: String = "Beginner", // Beginner, Intermediate, Advanced
    val streakCount: Int = 1,
    val lastSessionTimestamp: Long = System.currentTimeMillis(),
    val totalPracticeMinutes: Int = 12,
    val wordsLearnedCount: Int = 8,
    val gameScore: Int = 120,
    val notificationsEnabled: Boolean = true,
    val reminderTime: String = "08:00 PM",
    val streakAlerts: Boolean = true
)
