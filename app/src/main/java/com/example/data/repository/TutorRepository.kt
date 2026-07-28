package com.example.data.repository

import com.example.data.local.ChatMessageEntity
import com.example.data.local.DailyLessonEntity
import com.example.data.local.LearnedWordEntity
import com.example.data.local.MistakePatternEntity
import com.example.data.local.TutorDao
import com.example.data.local.UserEntity
import com.example.data.remote.GeminiApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class TutorRepository(private val dao: TutorDao) {

    val userProfile: Flow<UserEntity?> = dao.getUserProfile()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.getAllMessages()
    val learnedWords: Flow<List<LearnedWordEntity>> = dao.getLearnedWords()
    val mistakePatterns: Flow<List<MistakePatternEntity>> = dao.getMistakePatterns()
    val dailyLesson: Flow<DailyLessonEntity?> = dao.getDailyLesson()

    suspend fun initializeDefaultsIfNeeded() {
        // Initialize User
        val existingUser = dao.getUserProfileOnce()
        if (existingUser == null) {
            dao.insertOrUpdateUser(
                UserEntity(
                    id = 1,
                    name = "Rohan",
                    level = "Beginner",
                    streakCount = 3,
                    totalPracticeMinutes = 18,
                    wordsLearnedCount = 5
                )
            )
        }

        // Initialize Chat Greeting
        val messages = dao.getAllMessages().firstOrNull()
        if (messages.isNullOrEmpty()) {
            dao.insertMessage(
                ChatMessageEntity(
                    sender = "ELLIE",
                    text = "Namaste Rohan! I'm Ellie, your AI English practice coach. 👋 What comfort level would you like to practice today — Beginner or Intermediate?",
                    timestamp = System.currentTimeMillis()
                )
            )
        }

        // Initialize Daily Micro-Lesson
        val existingLesson = dao.getDailyLesson().firstOrNull()
        if (existingLesson == null) {
            dao.insertDailyLesson(
                DailyLessonEntity(
                    id = 1,
                    title = "Past Tense vs. Present Tense",
                    conceptType = "Grammar Tip 🎯",
                    explanation = "When talking about finished events yesterday or in the past, always use the 2nd form of verb (went, ate, watched) instead of simple present.",
                    relatableExample = "🎬 Bollywood Example: Like Shah Rukh Khan in DDLJ saying 'Bade bade deshon mein...' — for yesterday we say 'I watched DDLJ yesterday', NOT 'I watch DDLJ yesterday'.",
                    quizQuestion = "Fill in the blank: 'I ___ (go) to the cricket match yesterday with my friends.'",
                    optionA = "go",
                    optionB = "went",
                    optionC = "going",
                    correctAnswerIndex = 1,
                    explanationHint = "Since it happened 'yesterday', we use past tense 'went'!"
                )
            )
        }

        // Initialize Initial Learned Words
        val words = dao.getLearnedWords().firstOrNull()
        if (words.isNullOrEmpty()) {
            listOf(
                LearnedWordEntity(word = "Hesitate", pronunciationHint = "heh-zuh-tayt", meaningHindi = "हिचकिचाना", exampleSentence = "Do not hesitate to speak in English with Ellie!"),
                LearnedWordEntity(word = "Fluency", pronunciationHint = "floo-uhn-see", meaningHindi = "धाराप्रवाह", exampleSentence = "Daily 5-minute practice builds confidence and fluency."),
                LearnedWordEntity(word = "Encourage", pronunciationHint = "en-kur-ij", meaningHindi = "प्रोत्साहित करना", exampleSentence = "Ellie will always encourage your effort!"),
                LearnedWordEntity(word = "Routine", pronunciationHint = "roo-teen", meaningHindi = "दिनचर्या", exampleSentence = "Making English part of your daily routine works best.")
            ).forEach { dao.insertLearnedWord(it) }
        }

        // Initialize Initial Mistake Patterns
        val mistakes = dao.getMistakePatterns().firstOrNull()
        if (mistakes.isNullOrEmpty()) {
            listOf(
                MistakePatternEntity(
                    category = "Tense",
                    mistakeExample = "I go to market yesterday",
                    correction = "I went to market yesterday",
                    occurrenceCount = 3,
                    explanation = "Use past tense ('went') for completed past actions."
                ),
                MistakePatternEntity(
                    category = "Article",
                    mistakeExample = "I saw an car on the road",
                    correction = "I saw a car on the road",
                    occurrenceCount = 2,
                    explanation = "Use 'a' before consonant sounds like 'c' in car."
                )
            ).forEach { dao.insertMistakePattern(it) }
        }
    }

    suspend fun updateUserLevel(newLevel: String) {
        val current = dao.getUserProfileOnce() ?: UserEntity()
        dao.insertOrUpdateUser(current.copy(level = newLevel))
    }

    suspend fun sendMessageToEllie(
        userText: String,
        currentScenario: String? = null
    ) {
        // Save User Message
        val userMsgEntity = ChatMessageEntity(
            sender = "USER",
            text = userText,
            timestamp = System.currentTimeMillis(),
            scenarioName = currentScenario
        )
        dao.insertMessage(userMsgEntity)

        // Fetch User Level & Chat History
        val userProfile = dao.getUserProfileOnce()
        val currentLevel = userProfile?.level ?: "Beginner"
        val historyList = dao.getAllMessages().firstOrNull()?.map { it.sender to it.text } ?: emptyList()

        // Call Gemini
        val aiResponse = GeminiApiService.generateResponse(
            userMessage = userText,
            conversationHistory = historyList,
            currentLevel = currentLevel,
            currentScenario = currentScenario
        )

        // Save Ellie's Response
        val ellieMsgEntity = ChatMessageEntity(
            sender = "ELLIE",
            text = aiResponse.replyText,
            timestamp = System.currentTimeMillis(),
            originalUserText = if (aiResponse.correctionTip != null) userText else null,
            correctionTip = aiResponse.correctionTip,
            suggestedBetterPhrase = aiResponse.suggestedBetterPhrase,
            scenarioName = currentScenario
        )
        dao.insertMessage(ellieMsgEntity)

        // If there's a correction tip, track mistake pattern
        if (aiResponse.correctionTip != null) {
            dao.insertMistakePattern(
                MistakePatternEntity(
                    category = "Grammar Tip",
                    mistakeExample = userText,
                    correction = aiResponse.suggestedBetterPhrase ?: "Try rephrasing with proper tense",
                    occurrenceCount = 1,
                    explanation = aiResponse.correctionTip
                )
            )
        }

        // Update user stats
        if (userProfile != null) {
            dao.insertOrUpdateUser(
                userProfile.copy(
                    totalPracticeMinutes = userProfile.totalPracticeMinutes + 1,
                    lastSessionTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun clearChatHistory() {
        dao.clearMessages()
        dao.insertMessage(
            ChatMessageEntity(
                sender = "ELLIE",
                text = "Chat reset! Let's start a fresh practice session. How can I help you today? 🔥",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun addLearnedWord(word: String, meaningHindi: String, pronunciation: String, example: String) {
        dao.insertLearnedWord(
            LearnedWordEntity(
                word = word,
                pronunciationHint = pronunciation,
                meaningHindi = meaningHindi,
                exampleSentence = example
            )
        )
        val user = dao.getUserProfileOnce()
        if (user != null) {
            dao.insertOrUpdateUser(user.copy(wordsLearnedCount = user.wordsLearnedCount + 1))
        }
    }

    suspend fun addGameScore(points: Int) {
        val user = dao.getUserProfileOnce()
        if (user != null) {
            dao.insertOrUpdateUser(user.copy(gameScore = user.gameScore + points))
        }
    }

    suspend fun loginUser(email: String, name: String) {
        val current = dao.getUserProfileOnce() ?: UserEntity()
        dao.insertOrUpdateUser(
            current.copy(
                email = email,
                name = name.ifBlank { "Learner" },
                isLoggedIn = true
            )
        )
    }

    suspend fun signupUser(name: String, email: String, level: String) {
        val current = dao.getUserProfileOnce() ?: UserEntity()
        dao.insertOrUpdateUser(
            current.copy(
                name = name.ifBlank { "Learner" },
                email = email,
                level = level,
                isLoggedIn = true
            )
        )
    }

    suspend fun logoutUser() {
        val current = dao.getUserProfileOnce() ?: UserEntity()
        dao.insertOrUpdateUser(current.copy(isLoggedIn = false))
    }

    suspend fun updateNotificationSettings(enabled: Boolean, reminderTime: String, streakAlerts: Boolean) {
        val current = dao.getUserProfileOnce() ?: UserEntity()
        dao.insertOrUpdateUser(
            current.copy(
                notificationsEnabled = enabled,
                reminderTime = reminderTime,
                streakAlerts = streakAlerts
            )
        )
    }

    suspend fun markDailyLessonComplete() {
        val current = dao.getDailyLesson().firstOrNull()
        if (current != null) {
            dao.insertDailyLesson(current.copy(isCompleted = true))
            val user = dao.getUserProfileOnce()
            if (user != null) {
                dao.insertOrUpdateUser(user.copy(streakCount = user.streakCount + 1))
            }
        }
    }
}
