package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.TutorViewModel
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PsychologyAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.testTag

data class RoleplayScenario(
    val title: String,
    val emoji: String,
    val difficulty: String, // Beginner / Intermediate
    val description: String,
    val exampleOpener: String
)

@Composable
fun ScenariosScreen(viewModel: TutorViewModel) {
    val scenarios = listOf(
        RoleplayScenario(
            title = "Job Interview Practice",
            emoji = "💼",
            difficulty = "Intermediate",
            description = "Practice answering questions like 'Tell me about yourself' and 'What are your strengths?'.",
            exampleOpener = "Ellie will act as HR Manager at a top tech company."
        ),
        RoleplayScenario(
            title = "Ordering Food at a Restaurant",
            emoji = "🍕",
            difficulty = "Beginner",
            description = "Learn how to ask for the menu, place orders, modify ingredients, and pay the bill.",
            exampleOpener = "Ellie will act as a friendly waiter at a cafe."
        ),
        RoleplayScenario(
            title = "Asking for Directions",
            emoji = "🗺️",
            difficulty = "Beginner",
            description = "Practice asking strangers or security guards where the metro station or hotel is located.",
            exampleOpener = "Ellie will act as a local passerby in Mumbai or London."
        ),
        RoleplayScenario(
            title = "Phone Call with Customer Service",
            emoji = "📞",
            difficulty = "Intermediate",
            description = "Practice explaining a issue with a package delivery or internet service politely.",
            exampleOpener = "Ellie will act as customer service support representative."
        ),
        RoleplayScenario(
            title = "Introducing Yourself at a Networking Event",
            emoji = "🤝",
            difficulty = "Intermediate",
            description = "Master your 30-second elevator pitch and small talk with new professional connections.",
            exampleOpener = "Ellie will act as a conference attendee."
        ),
        RoleplayScenario(
            title = "Small Talk with a Stranger",
            emoji = "☕",
            difficulty = "Beginner",
            description = "Casual conversation about weather, hobbies, favorite movies, and weekend plans.",
            exampleOpener = "Ellie will act as a friendly co-passanger on a train."
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        item {
            // Hero Image
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_roleplay_banner_1785224924908),
                        contentDescription = "Roleplay Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            Text(
                                text = "Interactive Roleplay Scenarios 🎭",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Speak in real-world situations with zero fear of judgment!",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Expansion Practice Modes
        item {
            Text(
                text = "Special Practice Modes ⚡",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 10.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                item {
                    // Voice Journal
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { viewModel.startVoiceJournalMode() }
                            .testTag("mode_voice_journal")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "🎙️ Voice Journal", fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Speak 1 min daily on a fun prompt & get fluency analysis",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF1E3A8A), fontSize = 11.sp)
                            )
                        }
                    }
                }

                item {
                    // Mock Interview
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { viewModel.startMockInterviewMode("IT & Tech") }
                            .testTag("mode_mock_interview")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "🎯 Mock Interview", fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Realistic 5-question interview simulation (IT / Sales / General)",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF064E3B), fontSize = 11.sp)
                            )
                        }
                    }
                }

                item {
                    // Business English
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { viewModel.startBusinessEnglishTrack() }
                            .testTag("mode_business_english")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "💼 Corporate English", fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Emails, meeting phrases, presentations & negotiation",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF7F1D1D), fontSize = 11.sp)
                            )
                        }
                    }
                }

                item {
                    // News Digest
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { viewModel.startNewsDigestMode() }
                            .testTag("mode_news_digest")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "📰 Daily News Digest", fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Simple English news headline + 3 new vocab words",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF78350F), fontSize = 11.sp)
                            )
                        }
                    }
                }

                item {
                    // Weak Area Focus
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E8FF)),
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { viewModel.startWeakAreaPractice() }
                            .testTag("mode_weak_area")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "🎯 Weak-Area Focus", fontWeight = FontWeight.Bold, color = Color(0xFF6B21A8))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Targeted practice questions for your recurring mistakes",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF581C87), fontSize = 11.sp)
                            )
                        }
                    }
                }
            }
        }

        items(scenarios) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = item.emoji, fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.difficulty,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "💡 ${item.exampleOpener}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.startScenario(item.title) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Practice Roleplay")
                    }
                }
            }
        }
    }
}
