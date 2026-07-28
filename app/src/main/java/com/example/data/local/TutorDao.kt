package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TutorDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearMessages()

    @Query("SELECT * FROM learned_words ORDER BY dateAdded DESC")
    fun getLearnedWords(): Flow<List<LearnedWordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearnedWord(word: LearnedWordEntity)

    @Query("SELECT * FROM mistake_patterns ORDER BY occurrenceCount DESC")
    fun getMistakePatterns(): Flow<List<MistakePatternEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistakePattern(pattern: MistakePatternEntity)

    @Query("SELECT * FROM daily_lessons WHERE id = 1 LIMIT 1")
    fun getDailyLesson(): Flow<DailyLessonEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLesson(lesson: DailyLessonEntity)
}
