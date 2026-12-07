package com.example.core

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.data.model.TeachingStyle
import com.example.data.model.TutorVoiceStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class LessonCheckpoint(
    val unitId: String,
    val stageName: String,
    val wordIndex: Int,
    val sentenceIndex: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

object LocalPrefsManager {
    private const val PREFS_NAME = "linguicore_prefs"
    private const val KEY_LOCAL_MODE = "is_local_mode"
    private const val KEY_VOICE_STYLE = "tutor_voice_style"
    private const val KEY_TEACHING_STYLE = "preferred_teaching_style"
    private const val KEY_COMPLETED_PLACEMENTS = "completed_placements"
    private const val KEY_CHECKPOINT_PREFIX = "lesson_cp_"
    private const val KEY_USER_GEMINI_API_KEY_ENC = "user_gemini_api_key_enc"
    private const val KEY_USER_GEMINI_API_KEY_FALLBACK = "user_gemini_api_key_priv"
    private const val KEYSTORE_ALIAS = "linguicore_user_api_aes"
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    const val LOCAL_USER_ID = "local_device_user"

    private val _isLocalMode = MutableStateFlow(false)
    val isLocalMode: StateFlow<Boolean> = _isLocalMode.asStateFlow()

    private val _voiceStyle = MutableStateFlow(TutorVoiceStyle.NATURAL)
    val voiceStyle: StateFlow<TutorVoiceStyle> = _voiceStyle.asStateFlow()

    private val _teachingStyle = MutableStateFlow(TeachingStyle.STRUCTURAL)
    val teachingStyle: StateFlow<TeachingStyle> = _teachingStyle.asStateFlow()

    private val _completedPlacements = MutableStateFlow<Set<String>>(emptySet())
    val completedPlacements: StateFlow<Set<String>> = _completedPlacements.asStateFlow()

    private val _lessonCheckpoints = MutableStateFlow<Map<String, LessonCheckpoint>>(emptyMap())
    val lessonCheckpoints: StateFlow<Map<String, LessonCheckpoint>> = _lessonCheckpoints.asStateFlow()

    private val _userGeminiApiKey = MutableStateFlow("")
    val userGeminiApiKey: StateFlow<String> = _userGeminiApiKey.asStateFlow()

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _isLocalMode.value = prefs.getBoolean(KEY_LOCAL_MODE, false)
        _voiceStyle.value = TutorVoiceStyle.fromCode(prefs.getString(KEY_VOICE_STYLE, TutorVoiceStyle.NATURAL.code))
        _teachingStyle.value = TeachingStyle.fromCode(prefs.getString(KEY_TEACHING_STYLE, TeachingStyle.STRUCTURAL.code))
        _completedPlacements.value = prefs.getStringSet(KEY_COMPLETED_PLACEMENTS, emptySet())?.toSet() ?: emptySet()
        _lessonCheckpoints.value = loadAllCheckpoints(prefs)
        _userGeminiApiKey.value = loadStoredApiKey(prefs)
        initialized = true
    }

    fun getUserGeminiApiKey(): String = _userGeminiApiKey.value

    fun hasUserGeminiApiKey(): Boolean = _userGeminiApiKey.value.isNotBlank()

    fun maskedApiKey(key: String = _userGeminiApiKey.value): String {
        val trimmed = key.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.length >= 10) {
            "${trimmed.take(6)}••••••${trimmed.takeLast(4)}"
        } else {
            "••••••••"
        }
    }

    fun saveUserGeminiApiKey(context: Context, rawKey: String) {
        val cleanKey = rawKey.trim()
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (cleanKey.isEmpty()) {
            clearUserGeminiApiKey(context)
            return
        }
        val encrypted = encryptWithKeystore(cleanKey)
        val editor = prefs.edit()
        if (encrypted != null) {
            editor.putString(KEY_USER_GEMINI_API_KEY_ENC, encrypted)
            editor.remove(KEY_USER_GEMINI_API_KEY_FALLBACK)
        } else {
            editor.putString(KEY_USER_GEMINI_API_KEY_FALLBACK, Base64.encodeToString(cleanKey.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP))
            editor.remove(KEY_USER_GEMINI_API_KEY_ENC)
        }
        editor.apply()
        _userGeminiApiKey.value = cleanKey
    }

    fun clearUserGeminiApiKey(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .remove(KEY_USER_GEMINI_API_KEY_ENC)
            .remove(KEY_USER_GEMINI_API_KEY_FALLBACK)
            .apply()
        _userGeminiApiKey.value = ""
    }

    private fun loadStoredApiKey(prefs: android.content.SharedPreferences): String {
        val enc = prefs.getString(KEY_USER_GEMINI_API_KEY_ENC, null)
        if (!enc.isNullOrBlank()) {
            val dec = decryptWithKeystore(enc)
            if (!dec.isNullOrBlank()) return dec.trim()
        }
        val fallback = prefs.getString(KEY_USER_GEMINI_API_KEY_FALLBACK, null)
        if (!fallback.isNullOrBlank()) {
            return runCatching {
                String(Base64.decode(fallback, Base64.NO_WRAP), StandardCharsets.UTF_8).trim()
            }.getOrDefault("")
        }
        return ""
    }

    private fun getOrCreateKeystoreSecretKey(): SecretKey? {
        return runCatching {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val existing = keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey
            if (existing != null) return@runCatching existing

            val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
            val spec = KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGen.init(spec)
            keyGen.generateKey()
        }.getOrNull()
    }

    private fun encryptWithKeystore(plainText: String): String? {
        return runCatching {
            val secretKey = getOrCreateKeystoreSecretKey() ?: return null
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val cipherBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            val combined = ByteArray(1 + iv.size + cipherBytes.size)
            combined[0] = iv.size.toByte()
            System.arraycopy(iv, 0, combined, 1, iv.size)
            System.arraycopy(cipherBytes, 0, combined, 1 + iv.size, cipherBytes.size)
            Base64.encodeToString(combined, Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun decryptWithKeystore(encoded: String): String? {
        return runCatching {
            val secretKey = getOrCreateKeystoreSecretKey() ?: return null
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            if (combined.size < 2) return null
            val ivLen = combined[0].toInt() and 0xFF
            if (combined.size <= 1 + ivLen) return null
            val iv = combined.copyOfRange(1, 1 + ivLen)
            val cipherBytes = combined.copyOfRange(1 + ivLen, combined.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8)
        }.getOrNull()
    }

    private fun loadAllCheckpoints(prefs: android.content.SharedPreferences): Map<String, LessonCheckpoint> {
        val result = mutableMapOf<String, LessonCheckpoint>()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith(KEY_CHECKPOINT_PREFIX) && value is String) {
                val cp = decodeCheckpoint(value) ?: return@forEach
                result[key.removePrefix(KEY_CHECKPOINT_PREFIX)] = cp
            }
        }
        return result
    }

    private fun decodeCheckpoint(raw: String): LessonCheckpoint? {
        val parts = raw.split("|")
        if (parts.size < 4 || parts[0].isBlank()) return null
        return LessonCheckpoint(
            unitId = parts[0],
            stageName = parts[1],
            wordIndex = parts[2].toIntOrNull() ?: 0,
            sentenceIndex = parts[3].toIntOrNull() ?: 0,
            updatedAtMillis = parts.getOrNull(4)?.toLongOrNull() ?: 0L
        )
    }

    private fun encodeCheckpoint(cp: LessonCheckpoint): String =
        "${cp.unitId}|${cp.stageName}|${cp.wordIndex}|${cp.sentenceIndex}|${cp.updatedAtMillis}"

    fun placementKey(userId: String, langCode: String): String = "${userId}_$langCode"

    fun setPlacementCompleted(context: Context, userId: String, langCode: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val updated = (_completedPlacements.value + placementKey(userId, langCode)).toSet()
        prefs.edit().putStringSet(KEY_COMPLETED_PLACEMENTS, updated).apply()
        _completedPlacements.value = updated
    }

    fun clearPlacementsForUser(context: Context, userId: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prefix = "${userId}_"
        val updatedPlacements = _completedPlacements.value.filterNot { it.startsWith(prefix) }.toSet()
        val editor = prefs.edit().putStringSet(KEY_COMPLETED_PLACEMENTS, updatedPlacements)
        val remainingCheckpoints = _lessonCheckpoints.value.toMutableMap()
        _lessonCheckpoints.value.keys.filter { it.startsWith(prefix) }.forEach { cpKey ->
            editor.remove("$KEY_CHECKPOINT_PREFIX$cpKey")
            remainingCheckpoints.remove(cpKey)
        }
        editor.apply()
        _completedPlacements.value = updatedPlacements
        _lessonCheckpoints.value = remainingCheckpoints
    }

    fun saveLessonCheckpoint(
        context: Context,
        userId: String,
        langCode: String,
        checkpoint: LessonCheckpoint
    ) {
        val cpKey = placementKey(userId, langCode)
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("$KEY_CHECKPOINT_PREFIX$cpKey", encodeCheckpoint(checkpoint)).apply()
        _lessonCheckpoints.value = _lessonCheckpoints.value + (cpKey to checkpoint)
    }

    fun clearLessonCheckpoint(context: Context, userId: String, langCode: String) {
        val cpKey = placementKey(userId, langCode)
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove("$KEY_CHECKPOINT_PREFIX$cpKey").apply()
        _lessonCheckpoints.value = _lessonCheckpoints.value - cpKey
    }

    fun setLocalMode(context: Context, enabled: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_LOCAL_MODE, enabled).commit()
        _isLocalMode.value = enabled
    }

    fun setVoiceStyle(context: Context, style: TutorVoiceStyle) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_VOICE_STYLE, style.code).apply()
        _voiceStyle.value = style
    }

    fun setTeachingStyle(context: Context, style: TeachingStyle) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_TEACHING_STYLE, style.code).apply()
        _teachingStyle.value = style
    }
}
