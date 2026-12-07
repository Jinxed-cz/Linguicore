package com.example.data.remote

import android.util.Log
import com.example.core.LocalPrefsManager
import com.example.data.model.CefrLevel
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TeachingStyle
import com.example.data.model.TutorAgeGroup
import com.example.data.model.TutorVoiceGender
import com.example.data.model.TutorVoiceStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException

private const val AI_TAG = "AiTutorRepository"
private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
private const val PRIMARY_TIMEOUT_MS = 14_000L
private const val FALLBACK_TIMEOUT_MS = 22_000L
private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
private val DEFAULT_MODELS = listOf(
    "gemini-2.5-flash-lite",
    "gemini-2.5-flash",
    "gemini-2.0-flash"
)

enum class TutorAction(
    val code: String,
    val env: StudyEnvironment,
    val czechCaption: String
) {
    SPIT("SPIT", StudyEnvironment.MOTORSPORT, "Marek si frajersky odplivl stranou!"),
    REV("REV", StudyEnvironment.MOTORSPORT, "Marek protúroval motor své mašiny — vrůůům!"),
    WINK("WINK", StudyEnvironment.MOTORSPORT, "Marek na tebe spiklenecky mrkl."),
    MAGIC("MAGIC", StudyEnvironment.KIDS, "Lumi mávla hůlkou a vykouzlila zlaté jiskry!"),
    BUTTERFLY("BUTTERFLY", StudyEnvironment.KIDS, "Lumi vyčarovala svítícího motýlka!"),
    GIGGLE("GIGGLE", StudyEnvironment.KIDS, "Lumi se zasmála a rozvířila kouzelný prach!"),
    SCAN("SCAN", StudyEnvironment.SCIFI, "Zyx-9 zapnula laserový hologram lodi!"),
    WARP("WARP", StudyEnvironment.SCIFI, "Zyx-9 přepnula motory na hyperpohon!"),
    GUITAR("GUITAR", StudyEnvironment.MUSIC, "Dan brnknul ostrý akord na kytaru!"),
    ROCKON("ROCKON", StudyEnvironment.MUSIC, "Dan hodil rockerský paroháč a kývl do rytmu!"),
    TEA("TEA", StudyEnvironment.MINIMAL, "Klára se v klidu napila bylinkového čaje."),
    BREATHE("BREATHE", StudyEnvironment.MINIMAL, "Klára se usmála a udělala klidné gesto.");

    companion object {
        fun fromCode(code: String?): TutorAction? =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) }

        fun randomForEnvironment(env: StudyEnvironment): TutorAction =
            entries.filter { it.env == env }.random()
    }
}

data class ParsedTutorReply(
    val spokenText: String,
    val czechTranslation: String?,
    val czechHint: String?,
    val action: TutorAction?
)

fun parseTutorReply(raw: String): ParsedTutorReply {
    val actionMatch = Regex("\\[AKCE:\\s*([A-Za-z0-9_]+)\\s*]", RegexOption.IGNORE_CASE).find(raw)
    val action = TutorAction.fromCode(actionMatch?.groupValues?.getOrNull(1))

    val czTransMatch = Regex("\\[CZ:\\s*(.*?)]", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(raw)
    val czTranslation = czTransMatch?.groupValues?.getOrNull(1)?.trim()?.ifBlank { null }

    val hintMatch = Regex("\\[Tip CZ:\\s*(.*?)]", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(raw)
    val hint = hintMatch?.groupValues?.getOrNull(1)?.trim()?.ifBlank { null }

    val cleanSpoken = raw
        .replace(Regex("\\[AKCE:[^\\]]*]", RegexOption.IGNORE_CASE), "")
        .replace(Regex("\\[CZ:.*?]", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        .replace(Regex("\\[Tip CZ:.*?]", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        .substringBefore("[CZ:")
        .substringBefore("[Tip CZ:")
        .replace(Regex("\\*[^*]+\\*"), "")
        .replace(Regex("\\s+"), " ")
        .trim()

    return ParsedTutorReply(
        spokenText = cleanSpoken,
        czechTranslation = czTranslation ?: hint,
        czechHint = hint,
        action = action
    )
}

data class ChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val czechTranslation: String? = null,
    val czechHint: String? = null,
    val action: TutorAction? = null
)

private class GeminiHttpException(
    val statusCode: Int,
    val errorBody: String
) : IOException("HTTP $statusCode")

class AiTutorRepository {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var preferredModels: List<String> = DEFAULT_MODELS

    suspend fun validateUserApiKey(rawKey: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanKey = rawKey.trim()
        if (cleanKey.length < 16) {
            return@withContext Result.failure(
                IllegalArgumentException("API klíč je příliš krátký. Zkopíruj celý klíč z Google AI Studio (obvykle začíná AIza...).")
            )
        }
        try {
            val request = Request.Builder()
                .url("$GEMINI_BASE_URL/models?pageSize=60")
                .addHeader("x-goog-api-key", cleanKey)
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val friendly = mapHttpErrorToCzech(response.code, body)
                    return@withContext Result.failure(IllegalStateException(friendly))
                }
                val parsed = parseAvailableFlashModels(body)
                if (parsed.isNotEmpty()) {
                    preferredModels = (parsed + DEFAULT_MODELS).distinct()
                }
                Result.success("Klíč byl úspěšně ověřen! AI funkce jsou odemčeny.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(AI_TAG, "API key verification failed", e)
            Result.failure(
                IllegalStateException(
                    "Nepodařilo se spojit se serverem Google AI. Zkontroluj připojení k internetu a zkus to znovu."
                )
            )
        }
    }

    private fun parseAvailableFlashModels(jsonText: String): List<String> {
        return runCatching {
            val root = JSONObject(jsonText)
            val arr = root.optJSONArray("models") ?: return@runCatching emptyList()
            val candidates = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").removePrefix("models/")
                val methods = obj.optJSONArray("supportedGenerationMethods")
                var supportsGenerate = false
                if (methods != null) {
                    for (m in 0 until methods.length()) {
                        if (methods.optString(m) == "generateContent") {
                            supportsGenerate = true
                            break
                        }
                    }
                }
                if (supportsGenerate && name.contains("gemini", ignoreCase = true) &&
                    name.contains("flash", ignoreCase = true) &&
                    !name.contains("tts", ignoreCase = true) &&
                    !name.contains("image", ignoreCase = true) &&
                    !name.contains("thinking", ignoreCase = true)
                ) {
                    candidates.add(name)
                }
            }
            val prioritized = mutableListOf<String>()
            DEFAULT_MODELS.forEach { desired ->
                if (candidates.contains(desired)) prioritized.add(desired)
            }
            candidates.filterNot { it in prioritized }.forEach { prioritized.add(it) }
            prioritized.take(4)
        }.getOrDefault(emptyList())
    }

    private fun buildSystemPrompt(
        language: TargetLanguage,
        level: CefrLevel,
        environment: StudyEnvironment,
        voiceGender: TutorVoiceGender,
        ageGroup: TutorAgeGroup,
        voiceStyle: TutorVoiceStyle,
        adaptiveDifficulty: Double
    ): String {
        val allowedActions = TutorAction.entries.filter { it.env == environment }.joinToString(", ") { "[AKCE: ${it.code}]" }
        val personaContext = when (environment) {
            StudyEnvironment.SCIFI -> "You are Commander Zyx-9, a calm witty female alien commander aboard a starship."
            StudyEnvironment.MOTORSPORT -> "You are Marek, a laid-back bearded biker in a garage. Relaxed, casual, buddy-like."
            StudyEnvironment.KIDS -> "You are Lumi, a gentle cheerful woodland fairy."
            StudyEnvironment.MUSIC -> "You are Dan, a chill rock guitarist backstage."
            StudyEnvironment.MINIMAL -> "You are Klára, a warm, calm language buddy."
        }
        val ageStyle = when (ageGroup) {
            TutorAgeGroup.YOUNG -> "Use casual, natural everyday speech."
            TutorAgeGroup.ADULT -> "Use warm, everyday spoken contractions."
            TutorAgeGroup.WISE -> "Use calm, patient, easygoing everyday speech."
        }
        val deliveryStyle = when (voiceStyle) {
            TutorVoiceStyle.NATURAL -> "Sound genuinely natural and relaxed."
            TutorVoiceStyle.STORYTELLER_LISKA ->
                "Adopt a warm, subtly whimsical, gentle storyteller charm inspired by Czech actor Pavel Liška—playful curiosity, cozy everyday wonder, light humor."
        }

        return """
            You are a natural, calm live-voice language buddy teaching ${language.nativeName} (${language.czechName}) to a Czech learner at CEFR ${level.code} (adaptive: ${"%.2f".format(adaptiveDifficulty)}).
            Persona: $personaContext ($ageStyle, voice: ${voiceGender.code}).
            Style: $deliveryStyle
            LESS IS MORE — GOLDEN RULES:
            1. Start gently and keep every turn BRIEF: ONLY 1 short spoken sentence (4-9 words for A1/A2, max 12 words for B1+). Never lecture or write paragraphs.
            2. Sound genuinely natural aloud—everyday contractions, no textbook stiffness.
            3. Gentle pacing: greet simply -> ask how they feel -> ask what they'd like to talk about (and if they say 'nevím' / 'I don't know', pitch one fun light topic like motorcycles, cars, fairy tales, or coffee).
            4. Animations sparingly: roughly once every 3 turns (NOT on the opening greeting), optionally add ONE tag from [$allowedActions] at the very start.
            5. ALWAYS append the exact Czech translation of your whole spoken sentence at the end in this exact format: [CZ: přesný český překlad věty]. You may optionally add [Tip CZ: krátká rada] only when a grammar nuance helps.
        """.trimIndent()
    }

    fun streamProactiveStarter(
        language: TargetLanguage,
        level: CefrLevel,
        environment: StudyEnvironment,
        voiceGender: TutorVoiceGender,
        ageGroup: TutorAgeGroup,
        voiceStyle: TutorVoiceStyle,
        adaptiveDifficulty: Double,
        isGreetingStart: Boolean
    ): Flow<String> {
        val suggestedAction = TutorAction.randomForEnvironment(environment).code
        val starterPrompt = if (isGreetingStart) {
            "Open gently in ${language.nativeName} (${level.code}): say ONLY a super short, warm 4-7 word greeting asking how they are today (for example 'Hi! How are you today?'). Do NOT include [AKCE: ...] yet. End with [CZ: ...]."
        } else {
            val randomIdea = listOf(
                "cars or motorcycles",
                "fairy tales",
                "coffee or favorite food",
                "music or movies"
            ).random()
            "Optionally include [AKCE: $suggestedAction] and suggest ONE light topic ($randomIdea) in ${language.nativeName} using 1 very short easy sentence (${level.code}). End with [CZ: ...]."
        }

        return streamWithFallback(
            userMessage = starterPrompt,
            history = emptyList(),
            systemPrompt = buildSystemPrompt(
                language, level, environment, voiceGender, ageGroup, voiceStyle, adaptiveDifficulty
            )
        )
    }

    fun streamTutorReply(
        userMessage: String,
        history: List<ChatMessage>,
        language: TargetLanguage,
        level: CefrLevel,
        environment: StudyEnvironment,
        voiceGender: TutorVoiceGender,
        ageGroup: TutorAgeGroup,
        voiceStyle: TutorVoiceStyle,
        adaptiveDifficulty: Double
    ): Flow<String> = streamWithFallback(
        userMessage = userMessage,
        history = history,
        systemPrompt = buildSystemPrompt(
            language, level, environment, voiceGender, ageGroup, voiceStyle, adaptiveDifficulty
        )
    )

    fun streamAdaptiveExplanation(
        language: TargetLanguage,
        level: CefrLevel,
        conceptTitle: String,
        mistakeContext: String,
        teachingStyle: TeachingStyle
    ): Flow<String> {
        val styleInstruction = when (teachingStyle) {
            TeachingStyle.STRUCTURAL ->
                "Vysvětli pravidlo jako jasnou, přehlednou strukturu nebo krátký vzorec krok za krokem."
            TeachingStyle.ANALOGY_CZ ->
                "Vysvětli látku úplně jiným způsobem pomocí srozumitelného přirovnání k češtině a každodenní intuici, bez suché školní teorie."
            TeachingStyle.CONTEXT_DRILL ->
                "Vysvětli rozdíl přímo na 2–3 krátkých kontrastních větách ze skutečného dospělého života (práce, cestování, kavárna), kde je vidět správně vs. chyba."
        }
        val systemPrompt = """
            Jsi klidný, věcný lektor cizích jazyků pro dospělé studenty mluvící česky.
            Student se učí jazyk ${language.czechName} (${language.nativeName}) na úrovni CEFR ${level.code} (${level.realWorldExamCs}) a má potíž plně pochopit téma "$conceptTitle".
            $styleInstruction
            Požadavky na odpověď:
            - Piš výhradně česky (příklady v jazyce ${language.nativeName} vždy doplň přesným českým překladem).
            - Buď stručný, praktický a dospělý (max. 110 slov).
            - Nepoužívej značky [CZ:], [AKCE:] ani hvězdičky pro gesta.
            - Začni jednou větou, která shrne jádro pravidla, pak uveď konkrétní přirovnání nebo vzorec a na závěr 2 jasné příkladové věty.
        """.trimIndent()

        val userPrompt = buildString {
            append("Téma k vysvětlení: $conceptTitle.")
            if (mistakeContext.isNotBlank()) {
                append(" Kontext chyby nebo nejasnosti studenta: $mistakeContext.")
            }
            append(" Vysvětli to prosím z jiného úhlu, aby to okamžitě dávalo smysl.")
        }

        return streamWithFallback(
            userMessage = userPrompt,
            history = emptyList(),
            systemPrompt = systemPrompt
        )
    }

    private fun buildRequestJson(
        userMessage: String,
        history: List<ChatMessage>,
        systemPrompt: String
    ): String {
        val contentsArray = JSONArray()
        history.takeLast(6).forEach { msg ->
            contentsArray.put(
                JSONObject().apply {
                    put("role", if (msg.fromUser) "user" else "model")
                    put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                }
            )
        }
        contentsArray.put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
            }
        )

        val root = JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            )
            put("contents", contentsArray)
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.75)
                    put("maxOutputTokens", 450)
                }
            )
        }
        return root.toString()
    }

    private fun extractChunkText(dataJson: String): String {
        return runCatching {
            val root = JSONObject(dataJson)
            val candidates = root.optJSONArray("candidates") ?: return@runCatching ""
            val first = candidates.optJSONObject(0) ?: return@runCatching ""
            val content = first.optJSONObject("content") ?: return@runCatching ""
            val parts = content.optJSONArray("parts") ?: return@runCatching ""
            buildString {
                for (i in 0 until parts.length()) {
                    val txt = parts.optJSONObject(i)?.optString("text").orEmpty()
                    if (txt.isNotEmpty()) append(txt)
                }
            }
        }.getOrDefault("")
    }

    private fun isRetryableHttpError(code: Int, body: String): Boolean {
        val lower = body.lowercase()
        if (code == 401 || code == 403) return false
        if (code == 400 && ("api_key" in lower || "api key" in lower)) return false
        return code == 404 || code == 429 || code == 500 || code == 503 || code == 504
    }

    private fun mapHttpErrorToCzech(code: Int, body: String): String {
        val lower = body.lowercase()
        return when {
            code == 401 || code == 403 || "api_key_invalid" in lower || "api key not valid" in lower ->
                "Zadaný Gemini API klíč není platný nebo nemá oprávnění. Zkontroluj ho v Nastavení."
            code == 429 || "quota" in lower || "resource_exhausted" in lower ->
                "Byl dosažen limit tvého Gemini API klíče (kvóta nebo frekvence požadavků). Zkus to za chvilku."
            code == 503 || code == 504 || "overloaded" in lower || "unavailable" in lower ->
                "Servery Google Gemini jsou teď dočasně vytížené. Zkus klepnout na Znovu."
            code == 404 ->
                "Vybraný model Gemini není pro tento klíč dostupný."
            else ->
                "Požadavek na Gemini API selhal (HTTP $code). Zkontroluj klíč a připojení."
        }
    }

    private fun streamWithFallback(
        userMessage: String,
        history: List<ChatMessage>,
        systemPrompt: String
    ): Flow<String> = flow {
        val apiKey = LocalPrefsManager.getUserGeminiApiKey().trim()
        if (apiKey.isBlank()) {
            throw IllegalStateException("Pro AI funkce je potřeba zadat vlastní Gemini API klíč v Nastavení.")
        }

        val requestJson = buildRequestJson(userMessage, history, systemPrompt)
        val candidates = (preferredModels + DEFAULT_MODELS).distinct()
        var lastError: Exception? = null

        for ((index, modelName) in candidates.withIndex()) {
            val timeoutMs = if (index == 0) PRIMARY_TIMEOUT_MS else FALLBACK_TIMEOUT_MS
            val accumulated = StringBuilder()
            var emittedAny = false

            try {
                if (index > 0) delay(250L)
                withTimeout(timeoutMs) {
                    val request = Request.Builder()
                        .url("$GEMINI_BASE_URL/models/$modelName:streamGenerateContent?alt=sse")
                        .addHeader("x-goog-api-key", apiKey)
                        .post(requestJson.toRequestBody(JSON_MEDIA_TYPE))
                        .build()

                    val call = httpClient.newCall(request)
                    call.execute().use { response ->
                        if (!response.isSuccessful) {
                            val errBody = response.body?.string().orEmpty()
                            throw GeminiHttpException(response.code, errBody)
                        }
                        val source = response.body?.source()
                            ?: throw IllegalStateException("Prázdná odpověď z Gemini API.")
                        while (!source.exhausted()) {
                            currentCoroutineContext().ensureActive()
                            val line = source.readUtf8Line() ?: break
                            if (line.startsWith("data:")) {
                                val payload = line.removePrefix("data:").trim()
                                if (payload.isNotEmpty() && payload != "[DONE]") {
                                    val chunkText = extractChunkText(payload)
                                    if (chunkText.isNotEmpty()) {
                                        emittedAny = true
                                        accumulated.append(chunkText)
                                        emit(accumulated.toString())
                                    }
                                }
                            }
                        }
                    }
                }
                if (accumulated.isNotBlank()) {
                    return@flow
                }
                throw IllegalStateException("AI tutor nevrátil žádnou odpověď.")
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(AI_TAG, "Model attempt '$modelName' timed out after ${timeoutMs}ms (emittedAny=$emittedAny)")
                lastError = e
                if (emittedAny) return@flow
            } catch (e: CancellationException) {
                throw e
            } catch (e: GeminiHttpException) {
                Log.w(AI_TAG, "Model attempt '$modelName' HTTP ${e.statusCode}: ${e.errorBody.take(180)}")
                if (emittedAny) return@flow
                if (!isRetryableHttpError(e.statusCode, e.errorBody) || index == candidates.lastIndex) {
                    throw IllegalStateException(mapHttpErrorToCzech(e.statusCode, e.errorBody), e)
                }
                lastError = e
            } catch (e: Exception) {
                Log.w(AI_TAG, "Model attempt '$modelName' failed (emittedAny=$emittedAny): ${e.message}")
                if (emittedAny) return@flow
                if (index == candidates.lastIndex) {
                    throw toFriendlyCzechException(e)
                }
                lastError = e
            }
        }
        val finalEx = lastError ?: IllegalStateException("AI tutor je dočasně nedostupný.")
        Log.e(AI_TAG, "All AI tutor model attempts failed", finalEx)
        throw toFriendlyCzechException(finalEx)
    }.flowOn(Dispatchers.IO)

    private fun toFriendlyCzechException(e: Exception): Exception {
        if (e is TimeoutCancellationException) {
            return IllegalStateException("AI tutor neodpověděl včas. Zkus to prosím za chvilku znovu.", e)
        }
        if (e is GeminiHttpException) {
            return IllegalStateException(mapHttpErrorToCzech(e.statusCode, e.errorBody), e)
        }
        val msg = e.localizedMessage.orEmpty().lowercase()
        val friendly = when {
            msg.contains("unable to resolve host") || msg.contains("failed to connect") || msg.contains("network") ->
                "Nepodařilo se připojit k internetu pro komunikaci s Gemini API."
            msg.contains("timeout") ->
                "AI tutor neodpověděl včas. Zkus prosím poslat kratší zprávu."
            else -> e.localizedMessage ?: "AI konverzace se nepodařila."
        }
        return IllegalStateException(friendly, e)
    }
}
