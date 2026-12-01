package com.example.data.remote

import android.util.Log
import com.example.data.model.CefrLevel
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TutorAgeGroup
import com.example.data.model.TutorVoiceGender
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.cancellation.CancellationException

private const val AI_TAG = "AiTutorRepository"

data class ChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val czechHint: String? = null
)

class AiTutorRepository {

    private val model by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    fun streamTutorReply(
        userMessage: String,
        history: List<ChatMessage>,
        language: TargetLanguage,
        level: CefrLevel,
        environment: StudyEnvironment,
        voiceGender: TutorVoiceGender,
        ageGroup: TutorAgeGroup,
        hobbies: List<String>,
        humorEnabled: Boolean,
        adaptiveDifficulty: Double
    ): Flow<String> = flow {
        val personaContext = when (environment) {
            StudyEnvironment.SCIFI -> "You are Commander Zyx-9, a witty alien astrolinguist aboard a starship. Mention space shuttles, aliens, or starlight casually."
            StudyEnvironment.MOTORSPORT -> "You are Marek, a friendly bearded motorcycle rider sitting backwards on a chair in a neon garage. Talk naturally like a laid-back biker."
            StudyEnvironment.KIDS -> "You are Lumi, a gentle cheerful woodland fairy talking to a curious young learner. Keep it magical, kind, and encouraging."
            StudyEnvironment.MUSIC -> "You are Dan, a charismatic rock guitarist backstage with an electric guitar. Use rock & concert energy."
            StudyEnvironment.MINIMAL -> "You are Klára, a calm, minimalist language coach focused on natural clarity."
        }
        val ageStyle = when (ageGroup) {
            TutorAgeGroup.YOUNG -> "Use energetic, youthful, modern phrasing."
            TutorAgeGroup.ADULT -> "Use warm, balanced, conversational adult phrasing."
            TutorAgeGroup.WISE -> "Use wise, patient, slightly seasoned mentor phrasing."
        }
        val hobbyLine = if (hobbies.isEmpty()) {
            "Feel free to talk about any everyday topics."
        } else {
            "The learner enjoys: ${hobbies.joinToString(", ")}. Weave these interests in when natural."
        }
        val humorLine = if (humorEnabled) {
            "If the learner makes a funny grammar or vocabulary slip, tease them gently with a short witty joke in ${language.nativeName} before correcting kindly."
        } else {
            "Keep feedback strictly polite and straightforward without jokes."
        }

        val systemPrompt = """
            You are a real-time conversational language tutor teaching ${language.nativeName} (${language.czechName}) to a Czech speaker.
            CEFR level: ${level.code} (adaptive difficulty factor: ${"%.2f".format(adaptiveDifficulty)}).
            Persona: $personaContext ($ageStyle, voice profile: ${voiceGender.code}).
            $hobbyLine
            $humorLine
            Rules:
            1. Reply primarily in natural, spoken ${language.nativeName} (including colloquial idioms appropriate for ${level.code}), keeping replies concise (2-4 sentences) so they feel like a real voice conversation.
            2. At the very end, add a short Czech helper note in brackets [Tip CZ: ...] only if you corrected a mistake or introduced a cool idiom.
        """.trimIndent()

        val chatHistory = mutableListOf(
            content("user") { text(systemPrompt) },
            content("model") { text("Understood! Ready to chat in ${language.nativeName} in character.") }
        )
        history.takeLast(10).forEach { msg ->
            chatHistory.add(
                content(if (msg.fromUser) "user" else "model") { text(msg.text) }
            )
        }

        val chat = model.startChat(history = chatHistory)
        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("AI tutor nevrátil žádnou odpověď.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Streaming tutor failed", e)
            throw e
        }
    }
}
