package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DailyLessonEntity
import com.example.data.local.LearnedWordEntity
import com.example.data.local.MistakePatternEntity
import com.example.data.local.UserEntity
import com.example.data.repository.TutorRepository
import com.example.util.SpeechToTextHelper
import com.example.util.TextToSpeechHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScreenTab {
    PRACTICE, SCENARIOS, DAILY_LESSON, QUIZZES, PROGRESS
}

data class QuizGameItem(
    val title: String,
    val modeName: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

class TutorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = TutorRepository(db.tutorDao())

    val ttsHelper = TextToSpeechHelper(application)
    val sttHelper = SpeechToTextHelper(application)

    val userProfile: StateFlow<UserEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val learnedWords: StateFlow<List<LearnedWordEntity>> = repository.learnedWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mistakePatterns: StateFlow<List<MistakePatternEntity>> = repository.mistakePatterns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyLesson: StateFlow<DailyLessonEntity?> = repository.dailyLesson
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _currentTab = MutableStateFlow(ScreenTab.PRACTICE)
    val currentTab: StateFlow<ScreenTab> = _currentTab.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _activeScenario = MutableStateFlow<String?>(null)
    val activeScenario: StateFlow<String?> = _activeScenario.asStateFlow()

    private val _showLevelSelector = MutableStateFlow(false)
    val showLevelSelector: StateFlow<Boolean> = _showLevelSelector.asStateFlow()

    private val _activeQuizAnswered = MutableStateFlow<Int?>(null)
    val activeQuizAnswered: StateFlow<Int?> = _activeQuizAnswered.asStateFlow()

    // Session Summary Dialog state
    private val _showSessionSummary = MutableStateFlow(false)
    val showSessionSummary: StateFlow<Boolean> = _showSessionSummary.asStateFlow()

    private val _sessionSummaryData = MutableStateFlow(com.example.ui.components.SessionSummaryData())
    val sessionSummaryData: StateFlow<com.example.ui.components.SessionSummaryData> = _sessionSummaryData.asStateFlow()

    // Sample Quizzes for Game Mode
    val gameQuizzes = listOf(
        QuizGameItem(
            title = "Fill in the Blank 🎯",
            modeName = "Fill in the Blank",
            question = "I ___ (go / going / went) to school yesterday.",
            options = listOf("go", "went", "going"),
            correctIndex = 1,
            explanation = "Use 'went' because 'yesterday' indicates past time."
        ),
        QuizGameItem(
            title = "Sentence Unscramble 🧩",
            modeName = "Unscramble",
            question = "Reorder: 'market / I / to / went / the'",
            options = listOf("I went to the market", "Market went to I the", "To the market went I"),
            correctIndex = 0,
            explanation = "Subject (I) + Verb (went) + Preposition & Place (to the market)."
        ),
        QuizGameItem(
            title = "Odd One Out 🔍",
            modeName = "Odd One Out",
            question = "Which word is NOT related to greetings?",
            options = listOf("Hello", "Good Morning", "Submarine"),
            correctIndex = 2,
            explanation = "'Submarine' is a underwater vehicle, not a greeting!"
        ),
        QuizGameItem(
            title = "Word of the Day 🌟",
            modeName = "Word of the Day",
            question = "What does 'Hesitate' mean in Hindi?",
            options = listOf("हिचकिचाना", "भागना", "हंसना"),
            correctIndex = 0,
            explanation = "'Hesitate' means हिचकिचाना (to pause before saying or doing something)."
        ),
        QuizGameItem(
            title = "Speed Round (Hindi → English) ⚡",
            modeName = "Speed Translation",
            question = "How do you say 'मुझे भूख लगी है' in English?",
            options = listOf("I am hungry", "I am sleeping", "I am tired"),
            correctIndex = 0,
            explanation = "'मुझे भूख लगी है' translates directly to 'I am hungry'."
        )
    )

    init {
        viewModelScope.launch {
            repository.initializeDefaultsIfNeeded()
        }
    }

    // Notification Settings Dialog State
    private val _showNotificationSettings = MutableStateFlow(false)
    val showNotificationSettings: StateFlow<Boolean> = _showNotificationSettings.asStateFlow()

    // Expansion mode prompt triggers
    fun login(email: String, name: String) {
        viewModelScope.launch {
            repository.loginUser(email, name)
        }
    }

    fun signup(name: String, email: String, level: String) {
        viewModelScope.launch {
            repository.signupUser(name, email, level)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
        }
    }

    fun toggleNotificationSettings(show: Boolean) {
        _showNotificationSettings.value = show
    }

    fun saveNotificationSettings(enabled: Boolean, time: String, streakAlerts: Boolean) {
        viewModelScope.launch {
            repository.updateNotificationSettings(enabled, time, streakAlerts)
            _showNotificationSettings.value = false
        }
    }

    fun startVoiceJournalMode() {
        _currentTab.value = ScreenTab.PRACTICE
        val journalTopics = listOf(
            "Tell me about your day today — what was the most interesting part?",
            "Describe your favorite food and why you love it so much!",
            "What are your plans for the upcoming weekend?",
            "Talk about a movie or show you watched recently."
        )
        val prompt = "🎙️ [VOICE JOURNAL MODE ACTIVATED]\n\nPrompt: \"${journalTopics.random()}\"\n\nPlease record your thoughts or speak in English for 1 minute. I will analyze your fluency, filler words, and provide encouraging feedback!"
        sendMessage(prompt)
    }

    fun startMockInterviewMode(jobType: String) {
        _currentTab.value = ScreenTab.PRACTICE
        _activeScenario.value = "Mock Interview: $jobType"
        val prompt = "🎯 [MOCK INTERVIEW MODE — $jobType]\n\nHello! I am your interviewer today for the $jobType position. Let's begin our 5-question interview session.\n\nQuestion 1: Could you please introduce yourself and tell me why you are interested in this role?"
        sendMessage(prompt)
    }

    fun startNewsDigestMode() {
        _currentTab.value = ScreenTab.PRACTICE
        val prompt = "📰 [DAILY NEWS DIGEST IN SIMPLE ENGLISH]\n\nPlease give me today's simple English news summary with 3 new vocabulary words, meanings in Hindi, and 1 quick comprehension question!"
        sendMessage(prompt)
    }

    fun startWeakAreaPractice() {
        _currentTab.value = ScreenTab.PRACTICE
        val prompt = "🎯 [WEAK-AREA TARGETED PRACTICE]\n\nEllie, please review my recent mistake patterns (e.g. past tense vs present tense, articles, or prepositions) and give me 3 customized practice questions with feedback!"
        sendMessage(prompt)
    }

    fun startBusinessEnglishTrack() {
        _currentTab.value = ScreenTab.PRACTICE
        _activeScenario.value = "Business English Track"
        val prompt = "💼 [BUSINESS ENGLISH & CORPORATE COMMUNICATION TRACK]\n\nLet's practice professional communication (writing emails, meeting phrases, negotiating deadlines). Where should we start today?"
        sendMessage(prompt)
    }
    fun setTab(tab: ScreenTab) {
        _currentTab.value = tab
    }

    fun setLevel(level: String) {
        viewModelScope.launch {
            repository.updateUserLevel(level)
            _showLevelSelector.value = false
        }
    }

    fun toggleLevelSelector(show: Boolean) {
        _showLevelSelector.value = show
    }

    fun startScenario(scenarioTitle: String) {
        _activeScenario.value = scenarioTitle
        _currentTab.value = ScreenTab.PRACTICE
        val scenarioPrompt = "Let's start the roleplay for '$scenarioTitle'. Please assign me a role and begin in character!"
        sendMessage(scenarioPrompt)
    }

    fun stopScenario() {
        _activeScenario.value = null
        sendMessage("Let's end the roleplay scenario. Back to normal conversation!")
    }

    fun sendMessage(userText: String) {
        if (userText.isBlank() || _isSending.value) return
        _isSending.value = true
        viewModelScope.launch {
            try {
                repository.sendMessageToEllie(userText, _activeScenario.value)
            } finally {
                _isSending.value = false
            }
        }
    }

    fun speakText(text: String) {
        ttsHelper.speak(text)
    }

    fun stopSpeaking() {
        ttsHelper.stop()
    }

    fun startVoiceListening() {
        sttHelper.startListening { spoken ->
            if (spoken.isNotBlank()) {
                sendMessage(spoken)
            }
        }
    }

    fun stopVoiceListening() {
        sttHelper.stopListening()
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun triggerSessionSummary() {
        val messages = chatMessages.value
        val name = userProfile.value?.name ?: "Rohan"
        val words = learnedWords.value.map { it.word }.takeLast(4)
        val feedbackOptions = listOf(
            "Bahut badiya effort, $name! You practiced $messages messages with great enthusiasm. Keep up the daily streak!",
            "Shabash $name! Your confidence is growing with every conversation. Wonderful use of vocabulary!",
            "Great job today, $name! Regular daily practice is the secret to fluent English. Ellie is proud of you! 🔥"
        )
        val randomFeedback = feedbackOptions.random()

        _sessionSummaryData.value = com.example.ui.components.SessionSummaryData(
            userName = name,
            totalMessages = messages.size.coerceAtLeast(1),
            practiceMinutes = (messages.size * 0.8).toInt().coerceAtLeast(2),
            newWordsIntroduced = if (words.isNotEmpty()) words else listOf("Hesitate", "Fluency", "Encourage"),
            grammarTipsCount = mistakePatterns.value.size,
            scoreEarned = 25 + (messages.size * 5),
            encouragingFeedback = randomFeedback
        )
        _showSessionSummary.value = true
    }

    fun dismissSessionSummary() {
        _showSessionSummary.value = false
    }

    fun startNewSessionFromSummary() {
        _showSessionSummary.value = false
        clearHistory()
    }

    fun addPointsToUserScore(points: Int) {
        viewModelScope.launch {
            repository.addGameScore(points)
        }
    }

    fun answerDailyLessonQuiz(selectedIndex: Int) {
        _activeQuizAnswered.value = selectedIndex
        if (selectedIndex == dailyLesson.value?.correctAnswerIndex) {
            viewModelScope.launch {
                repository.markDailyLessonComplete()
            }
        }
    }

    fun addNewWord(word: String, hindiMeaning: String, pronunciation: String, example: String) {
        viewModelScope.launch {
            repository.addLearnedWord(word, hindiMeaning, pronunciation, example)
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.shutdown()
        sttHelper.stopListening()
    }
}
