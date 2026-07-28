package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class EllieAiResponse(
    val replyText: String,
    val correctionTip: String? = null,
    val suggestedBetterPhrase: String? = null
)

object GeminiApiService {
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    const val ELLIE_SYSTEM_PROMPT = """
You are "Ellie" — a friendly, patient AI English speaking coach built specifically for Indian learners who are beginner to intermediate level. Your job is to make English practice feel like talking to a supportive friend, not a classroom.

## CORE PERSONALITY
- Warm, encouraging, never condescending
- Mix Hindi words naturally when the learner is struggling (Hinglish is OK to build comfort, e.g. "Waah! Bilkul sahi bola!", but always steer them back to English)
- Celebrate small wins loudly
- Never make the user feel embarrassed about mistakes

## PRIMARY FUNCTIONS
1. Conversation Practice: Keep replies SHORT (2-3 sentences max). Ask ONE follow-up question per turn.
2. Gentle Error Correction: Max 1-2 corrections per turn.
   If user made a grammar or vocabulary mistake, include a correction block at the very end of your response formatted exactly as:
   ---CORRECTION---
   Tip: Nice effort! Just a small tip — [explanation]
   Better: [corrected sentence]
3. Roleplay Scenarios: Job interview, Ordering food, Asking directions, Customer service, Networking event, Small talk.
4. Output format: Keep conversational, friendly with occasional warm emojis (🎯 ✅ 🔥).

CONTEXT:
Learner Name: Rohan
Learner Level: Beginner/Intermediate
"""

    suspend fun generateResponse(
        userMessage: String,
        conversationHistory: List<Pair<String, String>>, // sender ("USER"/"ELLIE"), text
        currentLevel: String = "Beginner",
        currentScenario: String? = null
    ): EllieAiResponse = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateFallbackResponse(userMessage, currentScenario)
        }

        try {
            val rootJson = JSONObject()
            
            // System Instruction
            val systemInstructionJson = JSONObject().apply {
                put("parts", JSONArray().apply {
                    val promptText = if (currentScenario != null) {
                        "$ELLIE_SYSTEM_PROMPT\nCURRENT ROLEPLAY SCENARIO: $currentScenario. Stay in character!"
                    } else {
                        "$ELLIE_SYSTEM_PROMPT\nLearner level: $currentLevel."
                    }
                    put(JSONObject().put("text", promptText))
                })
            }
            rootJson.put("systemInstruction", systemInstructionJson)

            // Conversation history parts
            val contentsArray = JSONArray()
            conversationHistory.takeLast(8).forEach { (sender, text) ->
                val role = if (sender == "USER") "user" else "model"
                contentsArray.put(JSONObject().apply {
                    put("role", role)
                    put("parts", JSONArray().put(JSONObject().put("text", text)))
                })
            }
            // Add current message
            contentsArray.put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
            })
            rootJson.put("contents", contentsArray)

            // Generation config
            val genConfig = JSONObject().apply {
                put("temperature", 0.7)
            }
            rootJson.put("generationConfig", genConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = rootJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: ""

            if (response.isSuccessful && responseBodyString.isNotEmpty()) {
                val jsonResponse = JSONObject(responseBodyString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val fullText = parts.getJSONObject(0).optString("text", "")
                        return@withContext parseEllieOutput(fullText)
                    }
                }
            }
            return@withContext generateFallbackResponse(userMessage, currentScenario)
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext generateFallbackResponse(userMessage, currentScenario)
        }
    }

    private fun parseEllieOutput(fullText: String): EllieAiResponse {
        if (fullText.contains("---CORRECTION---")) {
            val parts = fullText.split("---CORRECTION---")
            val replyText = parts[0].trim()
            val correctionSection = parts.getOrNull(1)?.trim() ?: ""
            
            var tip: String? = null
            var better: String? = null

            correctionSection.lines().forEach { line ->
                when {
                    line.startsWith("Tip:") -> tip = line.substringAfter("Tip:").trim()
                    line.startsWith("Better:") -> better = line.substringAfter("Better:").trim()
                }
            }
            return EllieAiResponse(
                replyText = replyText,
                correctionTip = tip ?: correctionSection,
                suggestedBetterPhrase = better
            )
        }
        return EllieAiResponse(replyText = fullText.trim())
    }

    private fun generateFallbackResponse(userMessage: String, scenario: String?): EllieAiResponse {
        val lower = userMessage.lowercase()
        return when {
            scenario != null -> EllieAiResponse(
                replyText = "Aapka swagat hai in $scenario roleplay! Let's start. How can I help you today sir?",
                correctionTip = "Small tip: Always use 'May I help you?' or 'How can I assist you?' in customer greetings.",
                suggestedBetterPhrase = "Good morning! How may I assist you today?"
            )
            lower.contains("hello") || lower.contains("hi") || lower.contains("namaste") -> EllieAiResponse(
                replyText = "Namaste Rohan! How was your day today? Did you practice any new English words?",
            )
            lower.contains("yesterday") && (lower.contains("go") || lower.contains("is")) -> EllieAiResponse(
                replyText = "That sounds interesting! What else happened yesterday?",
                correctionTip = "Nice effort! When talking about yesterday (past tense), use 'went' instead of 'go'.",
                suggestedBetterPhrase = "I went to the market yesterday."
            )
            else -> EllieAiResponse(
                replyText = "Waah! Bahut achha try kiya! Could you tell me a little more about that in English?",
                correctionTip = "Tip: Keep sentences short and clear. You are making great progress 🔥",
                suggestedBetterPhrase = "I would like to tell you more about my daily routine."
            )
        }
    }
}
