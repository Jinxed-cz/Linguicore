package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SoundAndSpeechManager
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TutorAgeGroup
import com.example.data.remote.ChatMessage
import com.example.data.remote.parseTutorReply
import com.example.ui.AiChatState
import com.example.ui.DashboardUiModel
import com.example.ui.components.ApiKeyGuideDialog
import com.example.ui.components.SoftOrganicShape
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import kotlinx.coroutines.delay

import androidx.compose.foundation.layout.BoxWithConstraints
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    model: DashboardUiModel,
    messages: List<ChatMessage>,
    aiState: AiChatState,
    activeSpokenMessageId: String? = null,
    hasApiKey: Boolean = true,
    onOpenApiKeySettings: () -> Unit = {},
    speechManager: SoundAndSpeechManager,
    onSendMessage: (String, Boolean) -> Unit,
    onRequestProactiveTopic: (Boolean) -> Unit,
    onNewConversation: () -> Unit = {},
    onSelectEnvironment: (StudyEnvironment) -> Unit
) {
    val context = LocalContext.current

    if (!hasApiKey) {
        var showGuideDialog by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shape = SoftOrganicShape,
                tonalElevation = 4.dp,
                border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = AmberGold.copy(alpha = 0.18f),
                        shape = CircleShape,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Text(
                        text = "AI Tutor je uzamčen",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Celá aplikace (lekce, slovíčka, gramatika, hry i výslovnost) funguje naplno i bez klíče. Pro AI konverzaci zadej v Nastavení svůj vlastní Gemini API klíč.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onOpenApiKeySettings,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tutor_locked_open_settings_button")
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Zadat API klíč v Nastavení")
                    }
                    OutlinedButton(
                        onClick = { showGuideDialog = true },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tutor_locked_guide_button")
                    ) {
                        Icon(Icons.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Návod, jak získat API klíč")
                    }
                }
            }
        }
        if (showGuideDialog) {
            ApiKeyGuideDialog(onDismiss = { showGuideDialog = false })
        }
        return
    }

    val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
    val gender = env.defaultGender
    val age = TutorAgeGroup.YOUNG

    var isTextMode by remember { mutableStateOf(false) }
    var isLiveHandsFree by remember { mutableStateOf(false) }
    var pendingEnableLive by remember { mutableStateOf(false) }
    var liveRetryTick by remember { mutableIntStateOf(0) }
    var pendingLiveDraft by remember { mutableStateOf("") }
    var liveDraftPauseTimer by remember { mutableStateOf(false) }
    var liveSendProgress by remember { mutableFloatStateOf(0f) }
    var downloadHintMsg by remember { mutableStateOf<String?>(null) }
    var showInlineVoiceInput by remember { mutableStateOf(false) }
    var showTranscriptSheet by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }
    var lastFailedPrompt by remember { mutableStateOf<String?>(null) }

    val isListening by speechManager.isListening.collectAsStateWithLifecycle()
    val isSpeaking by speechManager.isSpeaking.collectAsStateWithLifecycle()
    val speechPlaybackActive by speechManager.speechPlaybackActive.collectAsStateWithLifecycle()
    val spokenCharProgress by speechManager.spokenCharProgress.collectAsStateWithLifecycle()
    val livePartialSpeech by speechManager.recognizedText.collectAsStateWithLifecycle()
    val speechErr by speechManager.speechError.collectAsStateWithLifecycle()
    val needsSystemDialog by speechManager.needsSystemSpeechDialog.collectAsStateWithLifecycle()

    val autoSpeak = !isTextMode || model.profile.soundEffectsEnabled

    LaunchedEffect(env.code, model.activeLanguage.code) {
        lastFailedPrompt = null
        downloadHintMsg = null
        pendingLiveDraft = ""
        liveDraftPauseTimer = false
    }

    DisposableEffect(Unit) {
        onDispose {
            speechManager.stopListening()
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (spoken.isNotBlank()) {
                speechManager.submitExternalSpeechResult(spoken)
                lastFailedPrompt = spoken
                onSendMessage(spoken, true)
            }
        }
    }

    LaunchedEffect(needsSystemDialog) {
        if (needsSystemDialog) {
            speechManager.consumeSystemSpeechDialogFlag()
            isLiveHandsFree = false
            pendingLiveDraft = ""
            try {
                systemSpeechLauncher.launch(speechManager.buildRecognizerIntent(model.activeLanguage, extendedPause = true))
            } catch (_: ActivityNotFoundException) {
                showInlineVoiceInput = true
                speechManager.reportExternalSpeechError("Diktování není v tomto zařízení dostupné — můžeš psát níže nebo stáhnout jazykový balíček.")
            }
        }
    }

    LaunchedEffect(speechErr) {
        if (!speechErr.isNullOrBlank()) {
            isLiveHandsFree = false
            pendingLiveDraft = ""
            showInlineVoiceInput = true
        }
    }

    LaunchedEffect(hasApiKey, model.activeLanguage.code, env.code, messages.isEmpty()) {
        if (hasApiKey && messages.isEmpty() && aiState is AiChatState.Idle) {
            onRequestProactiveTopic(true)
        }
    }

    // 2.2-second live grace window before sending so the learner isn't cut off mid-thought
    LaunchedEffect(isLiveHandsFree, pendingLiveDraft, liveDraftPauseTimer, isListening) {
        if (isLiveHandsFree && pendingLiveDraft.isNotBlank() && !liveDraftPauseTimer && !isListening) {
            val totalMs = 2200L
            val stepMs = 50L
            var elapsed = 0L
            liveSendProgress = 0f
            while (elapsed < totalMs) {
                delay(stepMs)
                elapsed += stepMs
                liveSendProgress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            }
            val toSend = pendingLiveDraft.trim()
            pendingLiveDraft = ""
            liveSendProgress = 0f
            if (toSend.isNotBlank()) {
                lastFailedPrompt = toSend
                onSendMessage(toSend, true)
            }
        } else if (!liveDraftPauseTimer || pendingLiveDraft.isBlank()) {
            liveSendProgress = 0f
        }
    }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingEnableLive) {
                pendingEnableLive = false
                isTextMode = false
                isLiveHandsFree = true
            } else {
                speechManager.startListening(
                    language = model.activeLanguage,
                    extendedPause = true
                ) { spoken ->
                    lastFailedPrompt = spoken
                    onSendMessage(spoken, true)
                }
            }
        } else {
            pendingEnableLive = false
            isLiveHandsFree = false
        }
    }

    // Continuous hands-free loop: automatically listens right after tutor finishes speaking
    LaunchedEffect(
        isLiveHandsFree,
        isSpeaking,
        isListening,
        pendingLiveDraft,
        liveDraftPauseTimer,
        aiState,
        speechErr,
        isTextMode,
        model.activeLanguage.code,
        liveRetryTick
    ) {
        val shouldWaitForCountdown = pendingLiveDraft.isNotBlank() && !liveDraftPauseTimer
        if (
            isLiveHandsFree &&
            !isTextMode &&
            !isSpeaking &&
            !isListening &&
            !shouldWaitForCountdown &&
            aiState is AiChatState.Idle &&
            speechErr == null
        ) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPerm) {
                isLiveHandsFree = false
                pendingEnableLive = true
                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
            } else {
                delay(380L)
                if (
                    isLiveHandsFree &&
                    !isTextMode &&
                    !isSpeaking &&
                    !isListening &&
                    (pendingLiveDraft.isBlank() || liveDraftPauseTimer) &&
                    aiState is AiChatState.Idle
                ) {
                    liveDraftPauseTimer = false
                    speechManager.startListening(
                        language = model.activeLanguage,
                        silenceErrorOnNoMatch = true,
                        extendedPause = true,
                        onNoInputRetry = {
                            if (pendingLiveDraft.isNotBlank()) {
                                liveDraftPauseTimer = false
                            } else {
                                liveRetryTick++
                            }
                        }
                    ) { spoken ->
                        pendingLiveDraft = if (pendingLiveDraft.isBlank()) spoken else "$pendingLiveDraft $spoken"
                        liveDraftPauseTimer = false
                    }
                }
            }
        }
    }

    fun toggleLiveHandsFree() {
        if (isLiveHandsFree) {
            isLiveHandsFree = false
            pendingLiveDraft = ""
            liveDraftPauseTimer = false
            speechManager.stopListening()
        } else {
            isTextMode = false
            pendingLiveDraft = ""
            liveDraftPauseTimer = false
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                if (isListening) speechManager.stopListening()
                isLiveHandsFree = true
            } else {
                pendingEnableLive = true
                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    fun startMicFlow() {
        if (isLiveHandsFree) {
            isLiveHandsFree = false
            pendingLiveDraft = ""
            liveDraftPauseTimer = false
            speechManager.stopListening()
            return
        }
        if (isSpeaking) speechManager.stopSpeaking()
        if (isListening) {
            speechManager.stopListening()
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                speechManager.startListening(
                    language = model.activeLanguage,
                    extendedPause = true
                ) { spoken ->
                    lastFailedPrompt = spoken
                    onSendMessage(spoken, true)
                }
            } else {
                pendingEnableLive = false
                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val latestTutorMsg = remember(messages) { messages.lastOrNull { !it.fromUser } }
    val latestUserMsg = remember(messages) { messages.lastOrNull { it.fromUser } }
    var forceRevealText by remember(latestTutorMsg?.id) { mutableStateOf(false) }

    val isActiveSpokenMsg = latestTutorMsg != null && latestTutorMsg.id == activeSpokenMessageId
    val awaitingAudioStart = isActiveSpokenMsg && isSpeaking && !speechPlaybackActive && !forceRevealText
    val typingWithSpeech = isActiveSpokenMsg && isSpeaking && speechPlaybackActive && !forceRevealText

    val liveSubtitleText = when {
        aiState is AiChatState.Streaming -> "${env.shortName} přemýšlí..."
        latestTutorMsg == null -> "Připravuji živé setkání s ${env.shortName}..."
        awaitingAudioStart -> "${env.shortName} začíná mluvit..."
        typingWithSpeech -> {
            val full = latestTutorMsg.text
            val visibleChars = (full.length * spokenCharProgress).roundToInt().coerceIn(1, full.length)
            full.take(visibleChars)
        }
        else -> latestTutorMsg.text
    }
    val showHintNow = aiState !is AiChatState.Streaming && !awaitingAudioStart &&
        (!typingWithSpeech || spokenCharProgress > 0.85f)
    val liveCzechHint = if (showHintNow) latestTutorMsg?.czechHint else null

    Column(modifier = Modifier.fillMaxSize()) {
        // TOP HALF (~48%): Animated Live Tutor Stage with moving facial expressions
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.48f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar: Voice / Hands-Free Live / Text Switch + Transcript Button + Tune
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !isTextMode && !isLiveHandsFree,
                            onClick = {
                                isTextMode = false
                                isLiveHandsFree = false
                                speechManager.stopListening()
                            },
                            shape = CircleShape,
                            leadingIcon = {
                                Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = { Text("Hlas", maxLines = 1) },
                            modifier = Modifier.testTag("tutor_live_mode_chip")
                        )
                        FilterChip(
                            selected = !isTextMode && isLiveHandsFree,
                            onClick = { toggleLiveHandsFree() },
                            shape = CircleShape,
                            leadingIcon = {
                                Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = { Text("Live", maxLines = 1) },
                            modifier = Modifier.testTag("tutor_live_handsfree_chip")
                        )
                        FilterChip(
                            selected = isTextMode,
                            onClick = {
                                isTextMode = true
                                isLiveHandsFree = false
                                speechManager.stopListening()
                            },
                            shape = CircleShape,
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = { Text("Chat", maxLines = 1) },
                            modifier = Modifier.testTag("tutor_text_mode_chip")
                        )
                    }
                    Spacer(Modifier.width(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { showTranscriptSheet = true },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("tutor_transcript_button")
                        ) {
                            Icon(Icons.Filled.HistoryEdu, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Přepis (${messages.size})", style = MaterialTheme.typography.labelMedium)
                        }

                        IconButton(
                            enabled = aiState !is AiChatState.Streaming && messages.isNotEmpty(),
                            onClick = {
                                isLiveHandsFree = false
                                pendingLiveDraft = ""
                                liveDraftPauseTimer = false
                                onNewConversation()
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("tutor_new_conversation_button")
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = "Nová konverzace",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Tutor Switcher Row with auto-matched gender/age
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(StudyEnvironment.entries) { item ->
                        FilterChip(
                            selected = item == env,
                            onClick = { onSelectEnvironment(item) },
                            shape = CircleShape,
                            leadingIcon = if (item.avatarRes != null) {
                                {
                                    Image(
                                        painter = painterResource(id = item.avatarRes),
                                        contentDescription = item.shortName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            } else {
                                {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = item.shortName,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.shortName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (item == env) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("select_tutor_${item.code.lowercase()}")
                        )
                    }
                }

                LiveAnimatedTutorStage(
                    env = env,
                    isThinking = aiState is AiChatState.Streaming,
                    isSpeaking = speechPlaybackActive || (isSpeaking && !awaitingAudioStart),
                    isListening = isListening,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }

        // BOTTOM HALF (~52%): Unclipped Subtitles + Practiced Text + Voice Controls OR Scrollable Text Chat
        if (!isTextMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.52f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = SoftOrganicShape,
                    tonalElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${env.tutorName} • Živé titulky",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (isLiveHandsFree) {
                                Surface(
                                    color = EmeraldSuccess.copy(alpha = 0.16f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = when {
                                            aiState is AiChatState.Streaming -> "LIVE • Přemýšlí"
                                            isSpeaking -> "LIVE • Mluví"
                                            isListening -> "LIVE • Naslouchá"
                                            else -> "LIVE • Aktivní"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldSuccess,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = liveSubtitleText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        if (awaitingAudioStart) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape,
                                modifier = Modifier.clickable { forceRevealText = true }
                            ) {
                                Text(
                                    text = "Zobrazit text hned",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        if (!liveCzechHint.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "Tip: $liveCzechHint",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                        if (isListening && !livePartialSpeech.isNullOrBlank()) {
                            Surface(
                                color = EmeraldSuccess.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Říkáš: „${if (pendingLiveDraft.isNotBlank()) "$pendingLiveDraft $livePartialSpeech" else livePartialSpeech}“",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        } else if (isLiveHandsFree && pendingLiveDraft.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Zachyceno: „$pendingLiveDraft“",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                    LinearProgressIndicator(
                                        progress = { liveSendProgress },
                                        modifier = Modifier.fillMaxWidth(),
                                        strokeCap = StrokeCap.Round
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                liveDraftPauseTimer = true
                                                liveRetryTick++
                                            },
                                            shape = CircleShape,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp)
                                        ) {
                                            Text("Mluvit dál", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                        }
                                        Button(
                                            onClick = {
                                                val toSend = pendingLiveDraft.trim()
                                                pendingLiveDraft = ""
                                                liveDraftPauseTimer = false
                                                liveSendProgress = 0f
                                                if (toSend.isNotBlank()) {
                                                    lastFailedPrompt = toSend
                                                    onSendMessage(toSend, true)
                                                }
                                            },
                                            shape = CircleShape,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp)
                                        ) {
                                            Text("Odeslat hned", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                pendingLiveDraft = ""
                                                liveDraftPauseTimer = false
                                                liveSendProgress = 0f
                                                liveRetryTick++
                                            },
                                            shape = CircleShape,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Text("Zrušit", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        } else if (latestUserMsg != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Ty: ${latestUserMsg.text}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                if (aiState is AiChatState.Error) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = aiState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                val retryPrompt = lastFailedPrompt
                                if (!retryPrompt.isNullOrBlank()) {
                                    onSendMessage(retryPrompt, true)
                                } else {
                                    onRequestProactiveTopic(true)
                                }
                            },
                            shape = CircleShape
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Znovu")
                        }
                    }
                }

                if (!speechErr.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = downloadHintMsg ?: speechErr.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (downloadHintMsg != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                speechManager.triggerSpeechPackDownload(context, model.activeLanguage) { msg ->
                                    downloadHintMsg = msg
                                }
                            }
                        ) {
                            Icon(
                                Icons.Filled.SettingsVoice,
                                contentDescription = "Stáhnout nebo nastavit hlasový balíček",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showInlineVoiceInput) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Napiš odpověď v ${model.activeLanguage.code}...") },
                            singleLine = true,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_voice_inline_input")
                        )
                        IconButton(
                            enabled = inputText.isNotBlank() && aiState !is AiChatState.Streaming,
                            onClick = {
                                val txt = inputText
                                inputText = ""
                                lastFailedPrompt = txt
                                onSendMessage(txt, true)
                            },
                            modifier = Modifier.testTag("ai_voice_inline_send")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Odeslat odpověď")
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        enabled = aiState !is AiChatState.Streaming,
                        onClick = {
                            val prompt = "Nevím, o čem se bavit. Navrhni mi téma!"
                            lastFailedPrompt = prompt
                            onSendMessage(prompt, true)
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Nevím téma", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showInlineVoiceInput = !showInlineVoiceInput },
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Napsat odpověď", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (showInlineVoiceInput) "Skrýt" else "Napsat", maxLines = 1)
                    }
                    OutlinedButton(
                        enabled = latestTutorMsg != null,
                        onClick = {
                            latestTutorMsg?.let { msg ->
                                speechManager.speak(msg.text, model.activeLanguage, gender, age, environment = env)
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Zopakovat", modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { startMicFlow() },
                        enabled = aiState !is AiChatState.Streaming,
                        shape = CircleShape,
                        colors = if (isLiveHandsFree || isListening) {
                            ButtonDefaults.buttonColors(
                                containerColor = EmeraldSuccess,
                                contentColor = Color.White
                            )
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("ai_voice_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isLiveHandsFree || isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isLiveHandsFree && isListening -> "LIVE: Naslouchám... (pozastavit)"
                                isLiveHandsFree -> "LIVE konverzace (pozastavit)"
                                isListening -> "Poslouchám... (zastavit)"
                                else -> "Mluvit s ${env.shortName}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    if (!isLiveHandsFree) {
                        OutlinedButton(
                            onClick = { toggleLiveHandsFree() },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("ai_live_handsfree_start_button")
                        ) {
                            Icon(Icons.Filled.GraphicEq, contentDescription = "Spustit Live rozhovor bez mačkání", modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Live", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        } else {
            val listState = rememberLazyListState()
            LaunchedEffect(messages.size) {
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.size - 1)
                }
            }

            Column(modifier = Modifier.weight(0.52f).fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                        ) {
                            val bubbleShape = if (msg.fromUser) {
                                RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 6.dp)
                            } else {
                                RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 22.dp)
                            }
                            Surface(
                                color = if (msg.fromUser) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface,
                                contentColor = if (msg.fromUser) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                shape = bubbleShape,
                                tonalElevation = 2.dp,
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = msg.text, style = MaterialTheme.typography.bodyLarge)
                                    if (!msg.czechHint.isNullOrBlank()) {
                                        Text(
                                            text = "Tip: ${msg.czechHint}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!msg.fromUser) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    speechManager.speak(
                                                        msg.text,
                                                        model.activeLanguage,
                                                        gender,
                                                        age,
                                                        environment = env
                                                    )
                                                },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = "Přehrát odpověď",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (aiState is AiChatState.Streaming) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 22.dp),
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Text(
                                    text = parseTutorReply(aiState.partialText).spokenText.ifBlank { "${env.tutorName} píše..." },
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    if (aiState is AiChatState.Error) {
                        item {
                            Text(text = aiState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { startMicFlow() },
                            modifier = Modifier.testTag("ai_voice_mic_button_text")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Filled.GraphicEq else Icons.Filled.Mic,
                                contentDescription = "Mluvit s tutorem",
                                tint = if (isListening) EmeraldSuccess else MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Napiš zprávu v ${model.activeLanguage.code}...") },
                            singleLine = true,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_input")
                        )
                        IconButton(
                            enabled = inputText.isNotBlank() && aiState !is AiChatState.Streaming,
                            onClick = {
                                val txt = inputText
                                inputText = ""
                                lastFailedPrompt = txt
                                onSendMessage(txt, autoSpeak)
                            },
                            modifier = Modifier.testTag("ai_chat_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Odeslat")
                        }
                    }
                }
            }
        }
    }

    // Clickable Transcript Modal Sheet ("Přepis")
    if (showTranscriptSheet) {
        val revealedIds = remember { mutableStateMapOf<String, Boolean>() }
        ModalBottomSheet(onDismissRequest = { showTranscriptSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.HistoryEdu, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(
                                text = "Přepis konverzace",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Klepni na libovolnou repliku tutora pro zobrazení českého významu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (messages.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                showTranscriptSheet = false
                                isLiveHandsFree = false
                                pendingLiveDraft = ""
                                liveDraftPauseTimer = false
                                onNewConversation()
                            },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Nová", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (messages.isEmpty()) {
                    Text(
                        text = "Zatím neproběhla žádná konverzace.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            val isRevealed = revealedIds[msg.id] == true
                            Surface(
                                color = if (msg.fromUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !msg.fromUser) {
                                        revealedIds[msg.id] = !isRevealed
                                    }
                                    .testTag("transcript_msg_${msg.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (msg.fromUser) "Ty" else env.shortName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (!msg.fromUser) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Filled.Translate,
                                                    contentDescription = "Český význam",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = if (isRevealed) "Skrýt CZ" else "Český význam",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    AnimatedVisibility(visible = !msg.fromUser && isRevealed) {
                                        val czText = msg.czechTranslation ?: msg.czechHint
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = czText?.let { "CZ: $it" }
                                                    ?: "CZ: Překlad pro tuto větu není k dispozici.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveAnimatedTutorStage(
    env: StudyEnvironment,
    isThinking: Boolean,
    isSpeaking: Boolean,
    isListening: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tutor_stage_anim")

    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.988f,
        targetValue = if (isSpeaking) 1.035f else 1.018f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpeaking) 440 else 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )
    val nodTilt by infiniteTransition.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpeaking) 580 else 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nod_tilt"
    )
    val auraPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_phase"
    )
    val speechCadence by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 190, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speech_cadence"
    )
    val blinkCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eye_blink"
    )

    val ringColor = when {
        isListening -> EmeraldSuccess
        isSpeaking -> MaterialTheme.colorScheme.primary
        isThinking -> AmberGold
        else -> MaterialTheme.colorScheme.outline
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val portraitSize = minOf(maxWidth * 0.56f, (maxHeight - 46.dp).coerceAtLeast(96.dp)).coerceIn(96.dp, 192.dp)
        val stageSize = portraitSize + 20.dp
        val isBlinking = blinkCycle > 0.945f

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(stageSize)
                    .testTag("tutor_animated_avatar")
            ) {
                // Studio audio halo when speaking, listening, or thinking
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = size.minDimension * 0.40f

                    if (isSpeaking || isListening || isThinking) {
                        val pulseRadius = baseRadius + auraPhase * (size.minDimension * 0.10f)
                        drawCircle(
                            color = ringColor.copy(alpha = (1f - auraPhase) * 0.36f),
                            radius = pulseRadius,
                            center = center
                        )
                    }
                }

                // Realistic Photorealistic Portrait Frame with organic voice & facial resonance
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(if (isSpeaking || isListening) 3.5.dp else 2.dp, ringColor),
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .size(portraitSize)
                        .graphicsLayer {
                            scaleX = breathScale
                            scaleY = breathScale + if (isSpeaking) (speechCadence - 0.5f) * 0.018f else 0f
                            translationY = if (isSpeaking) -speechCadence * 4.5f else nodTilt * 1.1f
                            rotationZ = nodTilt * 0.65f
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (env.avatarRes != null) {
                            Image(
                                painter = painterResource(id = env.avatarRes),
                                contentDescription = env.tutorName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        if (isBlinking) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(portraitSize * 0.24f)
                                    .padding(top = portraitSize * 0.26f)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0x552E2018), Color.Transparent)
                                        )
                                    )
                            )
                        }

                        if (isSpeaking) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(portraitSize * 0.28f)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, ringColor.copy(alpha = 0.28f))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 10.dp)
                                    .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(0.55f, 0.95f, 0.72f, 1.0f, 0.60f).forEachIndexed { idx, weight ->
                                    val barHeight = (6f + 10f * speechCadence * weight * if (idx % 2 == 0) 1f else 0.75f).dp
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(barHeight)
                                            .background(Color.White, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = when {
                    isThinking -> "${env.shortName} přemýšlí..."
                    isSpeaking -> "${env.shortName} mluví..."
                    isListening -> "Naslouchám ti..."
                    else -> env.tutorName
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = ringColor,
                maxLines = 1
            )
        }
    }
}
