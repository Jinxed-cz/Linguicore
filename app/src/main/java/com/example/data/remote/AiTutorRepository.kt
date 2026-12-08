package com.example.data.remote

import android.util.Log
import com.example.core.LocalPrefsManager
import com.example.data.model.CefrLevel
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TeachingStyle
import com.example.data.model.TutorAgeGroup
import com.example.data.model.TutorVoiceGender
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
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException

private const val AI_TAG = "AiTutorRepository"
private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
private const val PRIMARY_TIMEOUT_MS = 10_000L
private const val FALLBACK_TIMEOUT_MS = 18_000L
private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
private val DEFAULT_MODELS = listOf(
    "gemini-2.5-flash-lite",
    "gemini-2.5-flash",
    "gemini-flash-latest",
    "gemini-3-flash-preview",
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
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(18, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    private val discoveredModelsByKeyHash = ConcurrentHashMap<Int, List<String>>()

    suspend fun validateUserApiKey(rawKey: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanKey = rawKey.trim()
        if (cleanKey.length < 16) {
            return@withContext Result.failure(
                IllegalArgumentException("API klíč je příliš krátký. Zkopíruj celý klíč z Google AI Studio (obvykle začíná AIza...).")
            )
        }
        try {
            val ranked = fetchAndRankAvailableModels(cleanKey, throwOnHttpError = true)
            if (ranked.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("Pro tento API klíč nebyly nalezeny žádné dostupné chatovací modely Gemini.")
                )
            }
            discoveredModelsByKeyHash[cleanKey.hashCode()] = ranked
            LocalPrefsManager.saveCachedGeminiModels(cleanKey, ranked)
            Result.success("Klíč byl úspěšně ověřen! AI funkce jsou odemčeny.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: GeminiHttpException) {
            Log.w(AI_TAG, "API key verification HTTP ${e.statusCode}: ${e.errorBody.take(180)}")
            Result.failure(IllegalStateException(mapHttpErrorToCzech(e.statusCode, e.errorBody)))
        } catch (e: Exception) {
            Log.w(AI_TAG, "API key verification failed", e)
            Result.failure(
                IllegalStateException(
                    "Nepodařilo se spojit se serverem Google AI. Zkontroluj připojení k internetu a zkus to znovu."
                )
            )
        }
    }

    private fun fetchAndRankAvailableModels(apiKey: String, throwOnHttpError: Boolean): List<String> {
        val allCandidates = mutableListOf<String>()
        var pageToken: String? = null
        var pagesFetched = 0

        do {
            val url = buildString {
                append("$GEMINI_BASE_URL/models?pageSize=1000")
                if (!pageToken.isNullOrBlank()) {
                    append("&pageToken=").append(URLEncoder.encode(pageToken, "UTF-8"))
                }
            }
            val request = Request.Builder()
                .url(url)
                .addHeader("x-goog-api-key", apiKey)
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    if (throwOnHttpError) {
                        throw GeminiHttpException(response.code, body)
                    }
                    Log.w(AI_TAG, "Model discovery HTTP ${response.code}: ${body.take(180)}")
                    return rankDiscoveredModels(allCandidates)
                }
                val root = runCatching { JSONObject(body) }.getOrNull() ?: return rankDiscoveredModels(allCandidates)
                val arr = root.optJSONArray("models")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val name = obj.optString("name").removePrefix("models/").trim()
                        if (name.isBlank()) continue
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
                        if (supportsGenerate && isTextChatModelCandidate(name)) {
                            allCandidates.add(name)
                        }
                    }
                }
                pageToken = root.optString("nextPageToken").takeIf { it.isNotBlank() }
                pagesFetched++
            }
        } while (pageToken != null && pagesFetched < 3)

        val ranked = rankDiscoveredModels(allCandidates)
        if (ranked.isNotEmpty()) {
            Log.d(AI_TAG, "Discovered Gemini models: $ranked")
        }
        return ranked
    }

    private fun isTextChatModelCandidate(name: String): Boolean {
        val lower = name.lowercase()
        if (!lower.startsWith("gemini") && !lower.startsWith("gemma")) return false
        val excludedTokens = listOf(
            "tts", "image", "imagen", "veo", "embedding", "aqa",
            "bisect", "audio", "robotics", "computer-use", "deep-research", "lyria"
        )
        return excludedTokens.none { it in lower }
    }

    private fun rankDiscoveredModels(candidates: List<String>): List<String> {
        val unique = candidates.distinct()
        if (unique.isEmpty()) return emptyList()

        val preferredOrder = listOf(
            "gemini-2.5-flash-lite",
            "gemini-2.5-flash",
            "gemini-flash-latest",
            "gemini-flash-lite-latest",
            "gemini-3-flash-preview",
            "gemini-3.0-flash",
            "gemini-2.0-flash",
            "gemini-2.0-flash-lite",
            "gemini-2.5-pro",
            "gemini-pro-latest"
        )

        val ranked = mutableListOf<String>()
        preferredOrder.forEach { exact ->
            unique.firstOrNull { it.equals(exact, ignoreCase = true) }?.let { ranked.add(it) }
        }
        // Other Gemini flash variants (prefer stable/newer naming over dated exp snapshots)
        unique.filter { name ->
            name !in ranked &&
                name.contains("gemini", ignoreCase = true) &&
                name.contains("flash", ignoreCase = true)
        }.sortedByDescending { it }
            .forEach { ranked.add(it) }

        // Other Gemini models (e.g., pro / experimental)
        unique.filter { name ->
            name !in ranked && name.contains("gemini", ignoreCase = true)
        }.sortedByDescending { it }
            .forEach { ranked.add(it) }

        // Gemma fallback models
        unique.filter { name ->
            name !in ranked && name.startsWith("gemma", ignoreCase = true)
        }.sortedByDescending { it }
            .forEach { ranked.add(it) }

        return ranked.take(10)
    }

    private fun buildSystemPrompt(
        language: TargetLanguage,
        level: CefrLevel,
        environment: StudyEnvironment,
        voiceGender: TutorVoiceGender,
        ageGroup: TutorAgeGroup,
        adaptiveDifficulty: Double
    ): String {
        val personaContext = when (environment) {
            StudyEnvironment.MOTORSPORT -> "You are Marek, a laid-back, friendly Czech buddy."
            StudyEnvironment.MINIMAL -> "You are Klára, a warm, calm language buddy."
        }
        val ageStyle = when (ageGroup) {
            TutorAgeGroup.YOUNG -> "Use casual, natural everyday speech."
            TutorAgeGroup.ADULT -> "Use warm, everyday spoken contractions."
            TutorAgeGroup.WISE -> "Use calm, patient, easygoing everyday speech."
        }

        return """
            You are a natural, calm live-voice language buddy teaching ${language.nativeName} (${language.czechName}) to a Czech learner at CEFR ${level.code} (adaptive: ${"%.2f".format(adaptiveDifficulty)}).
            Persona: $personaContext ($ageStyle, voice: ${voiceGender.code}).
            LESS IS MORE — GOLDEN RULES:
            1. Keep every turn VERY BRIEF: ONLY 1 short spoken sentence (4-9 words for A1/A2, max 12 words for B1+). Never lecture or write paragraphs.
            2. Sound genuinely natural aloud—everyday contractions, no textbook stiffness.
            3. Continuity & Memory: Remember what the learner talked about in earlier messages of this conversation and naturally follow up or build on it when relevant.
            4. Gentle pacing: respond naturally -> ask one simple follow-up question (and if they say 'nevím' / 'I don't know', pitch one fun light topic like travel, food, cars, or coffee).
            5. Do NOT include any [AKCE: ...] tags or asterisk stage directions.
            6. ALWAYS append the exact Czech translation at the end in this exact format: [CZ: přesný český překlad věty]. Optionally add [Tip CZ: krátká rada] only if helpful.
        """.trimIndent()
    }

    fun instantOpeningGreeting(
        language: TargetLanguage,
        level: CefrLevel
    ): ParsedTutorReply {
        val options = when (language) {
            TargetLanguage.EN -> when (level) {
                CefrLevel.A1, CefrLevel.A2 -> listOf(
                    "Hi! How are you doing today?" to "Ahoj! Jak se dneska máš?",
                    "Hey! Good to see you. How's your day?" to "Ahoj! Rád tě vidím. Jaký máš den?"
                )
                else -> listOf(
                    "Hey there! What's on your mind today?" to "Ahoj! Co máš dneska na mysli?",
                    "Hi! How has your week been going?" to "Ahoj! Jak zatím probíhá tvůj týden?"
                )
            }
            TargetLanguage.DE -> listOf(
                "Hallo! Wie geht es dir heute?" to "Ahoj! Jak se dnes máš?",
                "Hi! Was machst du heute Schönes?" to "Ahoj! Co dnes děláš hezkého?"
            )
            TargetLanguage.ES -> listOf(
                "¡Hola! ¿Cómo estás hoy?" to "Ahoj! Jak se dnes máš?",
                "¡Buenas! ¿Qué tal tu día?" to "Ahoj! Jaký máš den?"
            )
            TargetLanguage.FR -> listOf(
                "Salut ! Comment ça va aujourd'hui ?" to "Ahoj! Jak se dnes máš?",
                "Coucou ! Tu passes une bonne journée ?" to "Ahoj! Máš dnes hezký den?"
            )
            TargetLanguage.IT -> listOf(
                "Ciao! Come stai oggi?" to "Ahoj! Jak se dnes máš?",
                "Ehi! Come va la tua giornata?" to "Ahoj! Jak se vyvíjí tvůj den?"
            )
        }
        val (spoken, cz) = options.random()
        return ParsedTutorReply(
            spokenText = spoken,
            czechTranslation = cz,
            czechHint = cz,
            action = null
        )
    }

    fun streamProactiveStarter(
        language: TargetLanguage,
        level: CefrLevel,
        environment: StudyEnvironment,
        voiceGender: TutorVoiceGender,
        ageGroup: TutorAgeGroup,
        adaptiveDifficulty: Double,
        isGreetingStart: Boolean
    ): Flow<String> {
        val starterPrompt = if (isGreetingStart) {
            "Open gently in ${language.nativeName} (${level.code}): say ONLY a super short, warm 4-7 word greeting asking how they are today. End with [CZ: ...]."
        } else {
            val randomIdea = listOf(
                "cars or travel",
                "music or movies",
                "coffee or favorite food",
                "weekend plans"
            ).random()
            "Suggest ONE light topic ($randomIdea) in ${language.nativeName} using 1 very short easy sentence (${level.code}). End with [CZ: ...]."
        }

        return streamWithFallback(
            userMessage = starterPrompt,
            history = emptyList(),
            systemPrompt = buildSystemPrompt(
                language, level, environment, voiceGender, ageGroup, adaptiveDifficulty
            ),
            maxOutputTokens = 140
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
        adaptiveDifficulty: Double
    ): Flow<String> = streamWithFallback(
        userMessage = userMessage,
        history = history,
        systemPrompt = buildSystemPrompt(
            language, level, environment, voiceGender, ageGroup, adaptiveDifficulty
        ),
        maxOutputTokens = 140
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
            systemPrompt = systemPrompt,
            maxOutputTokens = 320
        )
    }

    private fun buildRequestJson(
        modelName: String,
        userMessage: String,
        history: List<ChatMessage>,
        systemPrompt: String,
        maxOutputTokens: Int
    ): String {
        val isGemma = modelName.startsWith("gemma", ignoreCase = true)
        val contentsArray = JSONArray()
        val recentHistory = history.takeLast(14)

        recentHistory.forEachIndexed { idx, msg ->
            val contentText = if (isGemma && idx == 0 && msg.fromUser) {
                "$systemPrompt\n\n${msg.text}"
            } else {
                msg.text
            }
            contentsArray.put(
                JSONObject().apply {
                    put("role", if (msg.fromUser) "user" else "model")
                    put("parts", JSONArray().put(JSONObject().put("text", contentText)))
                }
            )
        }

        val finalUserText = if (isGemma && (recentHistory.isEmpty() || !recentHistory.first().fromUser)) {
            "$systemPrompt\n\n$userMessage"
        } else {
            userMessage
        }
        contentsArray.put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", finalUserText)))
            }
        )

        val generationConfig = JSONObject().apply {
            put("temperature", 0.75)
            put("maxOutputTokens", maxOutputTokens)
            if (modelName.contains("2.5", ignoreCase = true) &&
                modelName.contains("flash", ignoreCase = true)
            ) {
                put("thinkingConfig", JSONObject().put("thinkingBudget", 0))
            }
        }

        val root = JSONObject().apply {
            if (!isGemma) {
                put(
                    "system_instruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                )
            }
            put("contents", contentsArray)
            put("generationConfig", generationConfig)
        }
        return root.toString()
    }

    private data class UsageSnapshot(
        val promptTokens: Long,
        val outputTokens: Long,
        val totalTokens: Long
    )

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

    private fun extractUsageMetadata(dataJson: String): UsageSnapshot? {
        return runCatching {
            val root = JSONObject(dataJson)
            val meta = root.optJSONObject("usageMetadata") ?: return@runCatching null
            val prompt = meta.optLong("promptTokenCount", 0L)
            val candidates = meta.optLong("candidatesTokenCount", 0L)
            val thoughts = meta.optLong("thoughtsTokenCount", 0L)
            val output = candidates + thoughts
            val total = meta.optLong("totalTokenCount", prompt + output)
            if (prompt == 0L && output == 0L && total == 0L) return@runCatching null
            UsageSnapshot(
                promptTokens = prompt,
                outputTokens = output,
                totalTokens = total
            )
        }.getOrNull()
    }

    private fun isRetryableHttpError(code: Int, body: String): Boolean {
        val lower = body.lowercase()
        if (code == 401 || code == 403) return false
        if (code == 400 && ("api_key" in lower || "api key" in lower)) return false
        if (code == 400 && ("thinking" in lower || "system_instruction" in lower || "unsupported" in lower)) return true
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
                "Pro tento API klíč nebyl nalezen žádný dostupný chatovací model Gemini. Zkus v Nastavení znovu ověřit API klíč."
            else ->
                "Požadavek na Gemini API selhal (HTTP $code). Zkontroluj klíč a připojení."
        }
    }

    private fun promoteWorkingModel(apiKey: String, workingModel: String, currentCandidates: List<String>) {
        val keyHash = apiKey.hashCode()
        val reordered = (listOf(workingModel) + currentCandidates).distinct()
        discoveredModelsByKeyHash[keyHash] = reordered
        LocalPrefsManager.saveCachedGeminiModels(apiKey, reordered)
    }

    private fun streamWithFallback(
        userMessage: String,
        history: List<ChatMessage>,
        systemPrompt: String,
        maxOutputTokens: Int = 180
    ): Flow<String> = flow {
        val apiKey = LocalPrefsManager.getUserGeminiApiKey().trim()
        if (apiKey.isBlank()) {
            throw IllegalStateException("Pro AI funkce je potřeba zadat vlastní Gemini API klíč v Nastavení.")
        }

        val keyHash = apiKey.hashCode()
        val cachedForKey = discoveredModelsByKeyHash[keyHash]
            ?: LocalPrefsManager.getCachedGeminiModels(apiKey).also {
                if (it.isNotEmpty()) discoveredModelsByKeyHash[keyHash] = it
            }

        val queue = ArrayDeque<String>(
            if (cachedForKey.isNotEmpty()) {
                (cachedForKey + DEFAULT_MODELS).distinct()
            } else {
                DEFAULT_MODELS
            }
        )

        var hasDiscoveredLive = false
        val triedModels = mutableSetOf<String>()
        val httpFailures = mutableListOf<GeminiHttpException>()
        var lastError: Exception? = null
        var attemptIndex = 0

        while (queue.isNotEmpty()) {
            val modelName = queue.removeFirst()
            if (!triedModels.add(modelName)) continue

            val requestJson = buildRequestJson(modelName, userMessage, history, systemPrompt, maxOutputTokens)
            val timeoutMs = if (attemptIndex == 0) PRIMARY_TIMEOUT_MS else FALLBACK_TIMEOUT_MS
            attemptIndex++
            val accumulated = StringBuilder()
            var emittedAny = false
            var latestUsage: UsageSnapshot? = null
            var usageRecorded = false

            fun flushUsage() {
                if (!usageRecorded && (emittedAny || latestUsage != null)) {
                    usageRecorded = true
                    val u = latestUsage
                    LocalPrefsManager.recordAiUsage(
                        promptTokens = u?.promptTokens ?: 0L,
                        outputTokens = u?.outputTokens ?: 0L,
                        totalTokens = u?.totalTokens ?: 0L,
                        modelName = modelName
                    )
                }
            }

            try {
                if (attemptIndex > 1) delay(120L)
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
                                    extractUsageMetadata(payload)?.let { latestUsage = it }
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
                    flushUsage()
                    promoteWorkingModel(apiKey, modelName, (listOf(modelName) + cachedForKey + queue.toList()).distinct())
                    return@flow
                }
                throw IllegalStateException("AI tutor nevrátil žádnou odpověď.")
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(AI_TAG, "Model attempt '$modelName' timed out after ${timeoutMs}ms (emittedAny=$emittedAny)")
                lastError = e
                if (emittedAny) {
                    flushUsage()
                    return@flow
                }
            } catch (e: CancellationException) {
                if (emittedAny) flushUsage()
                throw e
            } catch (e: GeminiHttpException) {
                Log.w(AI_TAG, "Model attempt '$modelName' HTTP ${e.statusCode}: ${e.errorBody.take(180)}")
                if (emittedAny) {
                    flushUsage()
                    return@flow
                }
                httpFailures.add(e)
                lastError = e
                if (!isRetryableHttpError(e.statusCode, e.errorBody)) {
                    throw IllegalStateException(mapHttpErrorToCzech(e.statusCode, e.errorBody), e)
                }
            } catch (e: Exception) {
                Log.w(AI_TAG, "Model attempt '$modelName' failed (emittedAny=$emittedAny): ${e.message}")
                if (emittedAny) {
                    flushUsage()
                    return@flow
                }
                lastError = e
            }

            // If initial candidates ran out (or returned 404) and we haven't queried /models in this session yet, discover dynamically
            if (queue.isEmpty() && !hasDiscoveredLive) {
                hasDiscoveredLive = true
                val liveDiscovered = runCatching {
                    fetchAndRankAvailableModels(apiKey, throwOnHttpError = false)
                }.getOrDefault(emptyList())
                if (liveDiscovered.isNotEmpty()) {
                    discoveredModelsByKeyHash[keyHash] = liveDiscovered
                    LocalPrefsManager.saveCachedGeminiModels(apiKey, liveDiscovered)
                    liveDiscovered.filterNot { it in triedModels }.forEach { queue.addLast(it) }
                }
            }
        }

        val prioritizedHttp = httpFailures.firstOrNull { it.statusCode == 401 || it.statusCode == 403 }
            ?: httpFailures.firstOrNull { it.statusCode == 429 }
            ?: httpFailures.firstOrNull { it.statusCode == 503 || it.statusCode == 504 }
            ?: httpFailures.lastOrNull()

        val finalEx = prioritizedHttp ?: lastError ?: IllegalStateException("AI tutor je dočasně nedostupný.")
        Log.e(AI_TAG, "All AI tutor model attempts failed (tried=$triedModels)", finalEx)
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
