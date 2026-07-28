package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TutorViewModel

enum class GameType(val title: String, val icon: String, val desc: String, val pointsReward: Int) {
    WORD_GUESS("Word Guess", "🎯", "Hangman style with 6 chances", 15),
    SENTENCE_SCRAMBLE("Sentence Scramble", "🧩", "Build SVO grammar order", 10),
    SPEED_TRANSLATION("Speed Translation", "⚡", "Hindi to English rapid fire", 10),
    ODD_ONE_OUT("Odd One Out", "🔍", "Find the unrelated word", 10),
    STORY_BUILDER("Story Builder", "📖", "Collaborate with Ellie", 20),
    EMOJI_RIDDLE("Emoji Riddle", "🧩", "Guess English idioms from emojis", 15),
    SNAKE_LADDER("Grammar Snake & Ladder", "🐍", "10-square grammar board game", 25),
    STREAK_CHALLENGE("60s Streak Challenge", "🔥", "Rapid-fire mixed trivia", 30)
}

@Composable
fun QuizGamesScreen(
    viewModel: TutorViewModel,
    gameManager: com.example.ui.viewmodel.GameManagerViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    GameSelector(gameManager = gameManager)
}

@Composable
fun GameCardItem(game: GameType, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = game.icon,
                fontSize = 28.sp,
                modifier = Modifier.padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
                Text(
                    text = game.desc,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFEF3C7)
            ) {
                Text(
                    text = "+${game.pointsReward} pts",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFFB45309),
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// 1. Word Guess Game
@Composable
fun WordGuessGame(onScore: (Int) -> Unit) {
    val word = "HESITATE"
    val hint = "Hint: Pause before saying or doing something (हिचकिचाना)"
    var guessedLetters by remember { mutableStateOf(setOf('H', 'E', 'T')) }
    var chancesLeft by remember { mutableIntStateOf(6) }
    var wordInput by remember { mutableStateOf("") }
    var gameFinished by remember { mutableStateOf(false) }
    var won by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Lives: " + "🎯".repeat(chancesLeft.coerceAtLeast(0)),
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp)
                )
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE0F2FE)) {
                    Text(
                        text = "Category: Emotion",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF0369A1)),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Mystery Word Display
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                word.forEach { char ->
                    val isRevealed = gameFinished || guessedLetters.contains(char)
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isRevealed) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isRevealed) "$char" else "_",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isRevealed) MaterialTheme.colorScheme.primary else Color.Gray
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!gameFinished) {
                // Letter buttons A-Z
                val alphabet = ('A'..'Z').toList()
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(alphabet) { letter ->
                        val isUsed = guessedLetters.contains(letter)
                        Button(
                            onClick = {
                                guessedLetters = guessedLetters + letter
                                if (!word.contains(letter)) {
                                    chancesLeft--
                                    if (chancesLeft <= 0) {
                                        gameFinished = true
                                        won = false
                                    }
                                } else {
                                    if (word.all { guessedLetters.contains(it) }) {
                                        gameFinished = true
                                        won = true
                                        onScore(15)
                                    }
                                }
                            },
                            enabled = !isUsed,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isUsed) Color.LightGray else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.size(36.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            Text(text = "$letter", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = wordInput,
                        onValueChange = { wordInput = it.uppercase() },
                        placeholder = { Text("Guess full word...") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (wordInput.trim() == word) {
                                gameFinished = true
                                won = true
                                onScore(20)
                            } else {
                                chancesLeft -= 2
                                if (chancesLeft <= 0) {
                                    gameFinished = true
                                    won = false
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guess")
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (won) Color(0xFFD1FAE5) else Color(0xFFFEE2E2)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (won) "🎉 Correct! You won +15 points!" else "❌ Out of lives! The word was: $word",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (won) Color(0xFF047857) else Color(0xFFB91C1C),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Example: 'Do not hesitate to express your thoughts in English.'",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.DarkGray)
                        )
                    }
                }
            }
        }
    }
}

// 2. Sentence Scramble Game
@Composable
fun SentenceScrambleGame(onScore: (Int) -> Unit) {
    val originalWords = listOf("I", "went", "to", "school", "yesterday")
    val scrambledWords = remember { listOf("school", "went", "I", "yesterday", "to") }
    val userOrder = remember { mutableStateListOf<String>() }
    var submitted by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Arrange the words into a correct English sentence:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // User assembled sentence display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (userOrder.isEmpty()) {
                    Text("Tap words below to arrange...", color = Color.Gray, fontSize = 14.sp)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        userOrder.forEach { w ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.clickable { if (!submitted) userOrder.remove(w) }
                            ) {
                                Text(
                                    text = w,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Available scramble blocks
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                scrambledWords.forEach { word ->
                    val isUsed = userOrder.contains(word)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUsed) Color.LightGray else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable(enabled = !isUsed && !submitted) {
                            userOrder.add(word)
                        }
                    ) {
                        Text(
                            text = word,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isUsed) Color.Gray else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!submitted) {
                Row {
                    Button(
                        onClick = {
                            submitted = true
                            isCorrect = userOrder == originalWords
                            if (isCorrect) onScore(10)
                        },
                        enabled = userOrder.size == originalWords.size,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Check Sentence")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { userOrder.clear() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset", color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCorrect) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isCorrect) "Waah! Sahi order! +10 pts 🔥" else "Mistake! Correct order: 'I went to school yesterday'",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (isCorrect) Color(0xFF047857) else Color(0xFFB91C1C),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "SVO Rule: Subject (I) + Verb (went) + Object/Place (to school) + Time (yesterday).",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

// 3. Speed Translation Game
@Composable
fun SpeedTranslationGame(onScore: (Int) -> Unit) {
    var qIndex by remember { mutableIntStateOf(0) }
    var scoreEarned by remember { mutableIntStateOf(0) }
    val questions = listOf(
        Triple("मुझे भूख लगी है", listOf("I am hungry", "I am tired", "I am going"), 0),
        Triple("क्या चल रहा है?", listOf("What is going?", "What's up?", "How is going?"), 1),
        Triple("मुझे यह पसंद है", listOf("I like this", "I wanting this", "I will like"), 0),
        Triple("कल मिलते हैं", listOf("See you tomorrow", "Meet yesterday", "Will see later"), 0),
        Triple("कमाल कर दिया!", listOf("Awesome job!", "Making hard!", "Did good done"), 0)
    )

    val currentQ = questions.getOrNull(qIndex)
    var selectedOpt by remember { mutableStateOf<Int?>(null) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (currentQ != null) {
                Text(
                    text = "Question ${qIndex + 1} of 5 ⚡",
                    style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Translate to English: \"${currentQ.first}\"",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(16.dp))

                currentQ.second.forEachIndexed { idx, option ->
                    val isCorrect = idx == currentQ.third
                    val isChosen = selectedOpt == idx

                    val bg = when {
                        selectedOpt == null -> MaterialTheme.colorScheme.surfaceVariant
                        isChosen && isCorrect -> Color(0xFFD1FAE5)
                        isChosen && !isCorrect -> Color(0xFFFEE2E2)
                        isCorrect && selectedOpt != null -> Color(0xFFD1FAE5)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = bg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable(enabled = selectedOpt == null) {
                                selectedOpt = idx
                                if (idx == currentQ.third) {
                                    scoreEarned += 10
                                    onScore(10)
                                }
                            }
                    ) {
                        Text(
                            text = option,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                if (selectedOpt != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            selectedOpt = null
                            qIndex++
                        },
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (qIndex < 4) "Next Question ➡️" else "Finish Round 🎉")
                    }
                }
            } else {
                Text(
                    text = "Speed Translation Complete! 🎉",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Total Points Earned: +$scoreEarned Pts!",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

// 4. Odd One Out Game
@Composable
fun OddOneOutGame(onScore: (Int) -> Unit) {
    val words = listOf("Fluent", "Articulate", "Eloquent", "Submarine")
    val correctIndex = 3
    var chosenIndex by remember { mutableStateOf<Int?>(null) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Find the word that does NOT belong:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                words.forEachIndexed { index, word ->
                    val isChosen = chosenIndex == index
                    val isCorrect = index == correctIndex

                    val bg = when {
                        chosenIndex == null -> MaterialTheme.colorScheme.surfaceVariant
                        isChosen && isCorrect -> Color(0xFFD1FAE5)
                        isChosen && !isCorrect -> Color(0xFFFEE2E2)
                        isCorrect && chosenIndex != null -> Color(0xFFD1FAE5)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = bg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = chosenIndex == null) {
                                chosenIndex = index
                                if (index == correctIndex) onScore(10)
                            }
                    ) {
                        Text(
                            text = word,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (chosenIndex != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (chosenIndex == correctIndex)
                        "Correct! 'Submarine' is an underwater ship, while Fluent, Articulate, and Eloquent describe good speech skills!"
                    else
                        "Try again! 'Submarine' is an underwater ship, not related to speech.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (chosenIndex == correctIndex) Color(0xFF047857) else Color(0xFFB91C1C),
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

// 5. Story Builder Game
@Composable
fun StoryBuilderGame(onScore: (Int) -> Unit) {
    val storyTurns = remember {
        mutableStateListOf(
            "Ellie: Once upon a time in Delhi, Rohan decided to speak English without any fear."
        )
    }
    var userSentence by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Collaborative Story Builder 📖",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Add one sentence at a time to build a story with Ellie!",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(10.dp)
            ) {
                storyTurns.forEach { turn ->
                    Text(
                        text = turn,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (turn.startsWith("Rohan")) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = userSentence,
                    onValueChange = { userSentence = it },
                    placeholder = { Text("Your next sentence...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (userSentence.isNotBlank()) {
                            storyTurns.add("Rohan: ${userSentence.trim()}")
                            storyTurns.add("Ellie: Every day, Rohan practiced with Ellie and felt more fluent and confident!")
                            userSentence = ""
                            onScore(20)
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Add")
                }
            }
        }
    }
}

// 6. Emoji Riddle Game
@Composable
fun EmojiRiddleGame(onScore: (Int) -> Unit) {
    val riddles = listOf(
        Triple("🌧️ + 🐱 + 🐶", "Raining cats and dogs", "Heavy rain"),
        Triple("🧠 + 🌩️", "Brainstorm", "Think of ideas"),
        Triple("🧊 + 🔨", "Break the ice", "Start a conversation"),
        Triple("🍰", "Piece of cake", "Very easy task")
    )
    var rIndex by remember { mutableIntStateOf(0) }
    var userGuess by remember { mutableStateOf("") }
    var revealed by remember { mutableStateOf(false) }

    val currentR = riddles[rIndex]

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Guess the English Idiom:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = currentR.first, fontSize = 38.sp)

            Spacer(modifier = Modifier.height(16.dp))

            if (!revealed) {
                OutlinedTextField(
                    value = userGuess,
                    onValueChange = { userGuess = it },
                    placeholder = { Text("Type idiom name...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        revealed = true
                        if (userGuess.trim().lowercase() == currentR.second.lowercase()) {
                            onScore(15)
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Reveal Answer")
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFD1FAE5),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Idiom: \"${currentR.second}\"",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                        )
                        Text(
                            text = "Meaning: ${currentR.third}",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF065F46))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        rIndex = (rIndex + 1) % riddles.size
                        revealed = false
                        userGuess = ""
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Next Riddle ➡️")
                }
            }
        }
    }
}

// 7. Grammar Snake & Ladder
@Composable
fun SnakeLadderGame(onScore: (Int) -> Unit) {
    var squarePosition by remember { mutableIntStateOf(1) }
    var feedbackText by remember { mutableStateOf("Start at Square 1! Answer correctly to climb ladders 🪜") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "10-Square Grammar Board 🐍🪜",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Board representation
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                (1..10).forEach { sq ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (squarePosition == sq) Color(0xFF2563EB)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$sq",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (squarePosition == sq) Color.White else Color.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Question at Square $squarePosition:",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Fill in: She ___ (speak / speaks) English fluently.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        feedbackText = "Wrong! Snake drop 🐍 -1 square"
                        squarePosition = (squarePosition - 1).coerceAtLeast(1)
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("speak")
                }
                Button(
                    onClick = {
                        feedbackText = "Ladder Jump! 🪜 +2 squares! Great job!"
                        squarePosition = (squarePosition + 2).coerceAtMost(10)
                        onScore(25)
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("speaks")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feedbackText,
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            )
        }
    }
}

// 8. Daily Streak Challenge
@Composable
fun StreakChallengeGame(onScore: (Int) -> Unit) {
    var challengeDone by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = Color(0xFFEA580C),
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "60-Second Daily Challenge",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Maintain your practice streak and earn bonus points!",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (!challengeDone) {
                Button(
                    onClick = {
                        challengeDone = true
                        onScore(30)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Complete Today's Challenge 🔥", color = Color.White)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF3ED),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "🎉 Challenge Completed! +30 Points Earned!",
                            style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFEA580C), fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Your daily streak is safe! Keep coming back tomorrow.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF9A3412))
                        )
                    }
                }
            }
        }
    }
}
