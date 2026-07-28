package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.repository.TutorRepository
import com.example.ui.screens.GameType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GameCategory(val displayName: String, val icon: String) {
    ALL("All Games", "🎮"),
    VOCABULARY("Vocabulary", "📚"),
    GRAMMAR("Grammar", "✍️"),
    RAPID_FIRE("Rapid Fire", "⚡")
}

data class GameInfo(
    val gameType: GameType,
    val category: GameCategory,
    val difficulty: String = "Medium"
)

typealias GameManager = GameManagerViewModel

class GameManagerViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = TutorRepository(db.tutorDao())

    private val _selectedGame = MutableStateFlow<GameType?>(null)
    val selectedGame: StateFlow<GameType?> = _selectedGame.asStateFlow()

    private val _sessionScore = MutableStateFlow(0)
    val sessionScore: StateFlow<Int> = _sessionScore.asStateFlow()

    private val _selectedCategory = MutableStateFlow(GameCategory.ALL)
    val selectedCategory: StateFlow<GameCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val userProfile = repository.userProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val gameCatalog = listOf(
        GameInfo(GameType.WORD_GUESS, GameCategory.VOCABULARY, "Medium"),
        GameInfo(GameType.SENTENCE_SCRAMBLE, GameCategory.GRAMMAR, "Easy"),
        GameInfo(GameType.SPEED_TRANSLATION, GameCategory.RAPID_FIRE, "Medium"),
        GameInfo(GameType.ODD_ONE_OUT, GameCategory.VOCABULARY, "Easy"),
        GameInfo(GameType.STORY_BUILDER, GameCategory.GRAMMAR, "Hard"),
        GameInfo(GameType.EMOJI_RIDDLE, GameCategory.VOCABULARY, "Medium"),
        GameInfo(GameType.SNAKE_LADDER, GameCategory.GRAMMAR, "Medium"),
        GameInfo(GameType.STREAK_CHALLENGE, GameCategory.RAPID_FIRE, "Hard")
    )

    fun selectGame(game: GameType?) {
        _selectedGame.value = game
    }

    fun setCategoryFilter(category: GameCategory) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addScore(points: Int) {
        _sessionScore.value += points
        viewModelScope.launch {
            repository.addGameScore(points)
        }
    }

    fun resetSessionScore() {
        _sessionScore.value = 0
    }

    fun getBadgeTitle(score: Int): String {
        return when {
            score >= 500 -> "Fluent Fighter 🔥"
            score >= 200 -> "English Warrior 🏆"
            score >= 50 -> "Rising Star 🌟"
            else -> "Beginner Learner 🚀"
        }
    }

    fun getFilteredGames(): List<GameInfo> {
        val cat = _selectedCategory.value
        val query = _searchQuery.value.trim().lowercase()

        return gameCatalog.filter { game ->
            val matchesCategory = (cat == GameCategory.ALL || game.category == cat)
            val matchesSearch = query.isEmpty() ||
                    game.gameType.title.lowercase().contains(query) ||
                    game.gameType.desc.lowercase().contains(query)
            matchesCategory && matchesSearch
        }
    }
}
