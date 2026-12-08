package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.LanguagePackStatus
import com.example.core.LessonCheckpoint
import com.example.core.LocalPrefsManager
import com.example.core.SoundAndSpeechManager
import com.example.data.local.OfflineDatabase
import com.example.data.model.CefrLevel
import com.example.data.model.LearningMode
import com.example.data.model.StudyEnvironment
import com.example.data.model.TeachingStyle
import com.example.data.model.TutorAgeGroup
import com.example.data.remote.AiTutorRepository
import com.example.data.remote.LanguageRepository
import com.example.ui.DashboardUiModel
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.AboutAppDialog
import com.example.ui.components.AbsenceRefresherDialog
import com.example.ui.components.AiModeWelcomeDialog
import com.example.ui.components.ApiKeyGuideDialog
import com.example.ui.components.LevelExamDialog
import com.example.ui.components.OrganicAmbientBackdrop
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PlacementTestScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.SettingsAndProfileScreen
import com.example.ui.screens.StatsAndLeaderboardScreen
import com.example.ui.theme.SlovickoTheme

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Přehled", Icons.Filled.Home),
    PRACTICE("Výuka", Icons.AutoMirrored.Filled.MenuBook),
    REVIEW("Opakování", Icons.Filled.Replay),
    GAMES("Hry", Icons.Filled.SportsEsports),
    TUTOR("AI Tutor", Icons.Filled.AutoAwesome)
}

private enum class HomeOverlay {
    NONE,
    STATS,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LocalPrefsManager.init(this)

        enableEdgeToEdge()
        setContent {
            SlovickoTheme(darkTheme = false) {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    LocalAppRoot(currentUserId = LocalPrefsManager.LOCAL_USER_ID)
}

@Composable
private fun LocalAppRoot(
    currentUserId: String
) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val offlineDao = OfflineDatabase.getInstance(app).offlineDao()
                val repo = LanguageRepository(offlineDao = offlineDao)
                val aiRepo = AiTutorRepository()
                val speechMgr = SoundAndSpeechManager(app)
                MainViewModel(
                    repo = repo,
                    aiRepo = aiRepo,
                    speechManager = speechMgr,
                    currentUserId = currentUserId
                )
            }
        }
    )

    DisposableEffect(currentUserId) {
        onDispose {
            viewModel.speechManager.release()
        }
    }

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBanner.collectAsStateWithLifecycle()
    val showAbsenceRefresher by viewModel.showAbsenceRefresher.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()
    val activeSpokenMessageId by viewModel.activeSpokenMessageId.collectAsStateWithLifecycle()
    val teachingStyle by viewModel.teachingStyle.collectAsStateWithLifecycle()
    val adaptiveExplainState by viewModel.adaptiveExplainState.collectAsStateWithLifecycle()
    val userGeminiApiKey by viewModel.userGeminiApiKey.collectAsStateWithLifecycle()
    val dailyAiUsage by viewModel.dailyAiUsage.collectAsStateWithLifecycle()
    val hasSeenAiModeIntro by viewModel.hasSeenAiModeIntro.collectAsStateWithLifecycle()
    val apiKeyVerifyState by viewModel.apiKeyVerifyState.collectAsStateWithLifecycle()
    val completedPlacements by viewModel.completedPlacements.collectAsStateWithLifecycle()
    val lessonCheckpoints by viewModel.lessonCheckpoints.collectAsStateWithLifecycle()
    val ttsInitCompleted by viewModel.speechManager.ttsInitCompleted.collectAsStateWithLifecycle()

    var dismissedPackLangs by remember(currentUserId) { mutableStateOf<Set<String>>(emptySet()) }
    var missingPackDialogStatus by remember(currentUserId) { mutableStateOf<LanguagePackStatus?>(null) }
    var showFirstLaunchKeyGuide by remember(currentUserId) { mutableStateOf(false) }

    val activeSuccessLang = (dashboardState as? UiState.Success)?.data?.activeLanguage
    LaunchedEffect(ttsInitCompleted, activeSuccessLang?.code, hasSeenAiModeIntro) {
        if (hasSeenAiModeIntro && ttsInitCompleted && activeSuccessLang != null && !dismissedPackLangs.contains(activeSuccessLang.code)) {
            viewModel.speechManager.checkLanguagePackStatus(activeSuccessLang) { status ->
                if (!status.hasAllPacks) {
                    missingPackDialogStatus = status
                }
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    when (val state = dashboardState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        is UiState.Success -> {
            val model = state.data
            val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
            val placementKey = LocalPrefsManager.placementKey(currentUserId, model.activeLanguage.code)
            val savedCheckpoint = lessonCheckpoints[placementKey]
            val needsPlacement = !completedPlacements.contains(placementKey) &&
                model.unitMastery.isEmpty() &&
                (model.activeProgress?.xp ?: 0L) == 0L &&
                (model.activeProgress?.currentLevel ?: "A1") == "A1"

            SlovickoTheme(
                darkTheme = model.profile.darkModeEnabled,
                environment = env
            ) {
                if (needsPlacement) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            OrganicAmbientBackdrop()
                            PlacementTestScreen(
                                language = model.activeLanguage,
                                onSelectLanguage = { viewModel.switchLanguage(it) },
                                onCompletePlacement = { level ->
                                    viewModel.completePlacementTest(context, level, model)
                                }
                            )
                        }
                    }
                } else {
                    MainShell(
                        model = model,
                        viewModel = viewModel,
                        savedCheckpoint = savedCheckpoint,
                        snackbarHostState = snackbarHostState,
                        showAbsenceRefresher = showAbsenceRefresher,
                        chatMessages = chatMessages,
                        aiChatState = aiChatState,
                        activeSpokenMessageId = activeSpokenMessageId,
                        teachingStyle = teachingStyle,
                        adaptiveExplainState = adaptiveExplainState,
                        userGeminiApiKey = userGeminiApiKey,
                        dailyAiUsage = dailyAiUsage,
                        apiKeyVerifyState = apiKeyVerifyState
                    )
                }

                if (!hasSeenAiModeIntro) {
                    AiModeWelcomeDialog(
                        onContinue = { viewModel.markAiModeIntroSeen(context) },
                        onOpenApiKeyGuide = { showFirstLaunchKeyGuide = true }
                    )
                }

                if (showFirstLaunchKeyGuide) {
                    ApiKeyGuideDialog(onDismiss = { showFirstLaunchKeyGuide = false })
                }

                missingPackDialogStatus?.let { packStatus ->
                    var dialogFeedback by remember(packStatus.language.code) { mutableStateOf<String?>(null) }
                    var rechecking by remember(packStatus.language.code) { mutableStateOf(false) }

                    AlertDialog(
                        onDismissRequest = {
                            dismissedPackLangs = dismissedPackLangs + packStatus.language.code
                            missingPackDialogStatus = null
                        },
                        title = {
                            Text(
                                text = "Chybí jazykový balíček (${packStatus.language.czechName})",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(packStatus.summaryCs)
                                Text(
                                    text = "• Výslovnost: ${packStatus.ttsDetailCs}\n• Rozpoznávání řeči: ${packStatus.sttDetailCs}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                dialogFeedback?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (!packStatus.ttsInstalled) {
                                    Button(
                                        onClick = {
                                            val opened = viewModel.speechManager.openTtsLanguagePackInstaller(context)
                                            dialogFeedback = if (opened) {
                                                "Otevřen instalátor hlasových dat. Po stažení klepni na Zkontrolovat znovu."
                                            } else {
                                                "V tomto telefonu chybí systémový instalátor TTS dat (např. Řečové služby Google)."
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Stáhnout hlasová data (TTS)")
                                    }
                                }
                                if (!packStatus.sttInstalled) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.speechManager.triggerSpeechPackDownload(
                                                callerContext = context,
                                                language = packStatus.language
                                            ) { statusMsg ->
                                                dialogFeedback = statusMsg
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            if (packStatus.sttCanDownloadOnDevice) "Stáhnout balíček rozpoznávání řeči"
                                            else "Nastavení rozpoznávání hlasu"
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(
                                        enabled = !rechecking,
                                        onClick = {
                                            rechecking = true
                                            viewModel.speechManager.checkLanguagePackStatus(packStatus.language) { fresh ->
                                                rechecking = false
                                                if (fresh.hasAllPacks) {
                                                    missingPackDialogStatus = null
                                                } else {
                                                    missingPackDialogStatus = fresh
                                                    dialogFeedback = "Kontrola hotova — některá jazyková data stále chybí."
                                                }
                                            }
                                        }
                                    ) {
                                        Text(if (rechecking) "Kontroluji..." else "Zkontrolovat znovu")
                                    }
                                    TextButton(
                                        onClick = {
                                            dismissedPackLangs = dismissedPackLangs + packStatus.language.code
                                            missingPackDialogStatus = null
                                        }
                                    ) {
                                        Text("Pokračovat")
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainShell(
    model: DashboardUiModel,
    viewModel: MainViewModel,
    savedCheckpoint: LessonCheckpoint?,
    snackbarHostState: SnackbarHostState,
    showAbsenceRefresher: Boolean,
    chatMessages: List<com.example.data.remote.ChatMessage>,
    aiChatState: com.example.ui.AiChatState,
    activeSpokenMessageId: String?,
    teachingStyle: TeachingStyle,
    adaptiveExplainState: UiState<String>?,
    userGeminiApiKey: String,
    dailyAiUsage: com.example.core.DailyAiUsage,
    apiKeyVerifyState: UiState<String>?
) {
    val context = LocalContext.current
    val hasApiKey = userGeminiApiKey.isNotBlank()
    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var homeOverlay by remember { mutableStateOf(HomeOverlay.NONE) }
    var practiceMode by remember { mutableStateOf(LearningMode.GUIDED) }
    var selectedGuidedUnitId by remember { mutableStateOf<String?>(null) }
    var showExamDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
    val gender = env.defaultGender
    val age = TutorAgeGroup.YOUNG

    BackHandler(enabled = homeOverlay != HomeOverlay.NONE || activeTab != AppTab.HOME) {
        if (homeOverlay != HomeOverlay.NONE) {
            homeOverlay = HomeOverlay.NONE
        } else {
            activeTab = AppTab.HOME
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && homeOverlay == HomeOverlay.NONE) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = {
                                    homeOverlay = HomeOverlay.NONE
                                    activeTab = tab
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && homeOverlay == HomeOverlay.NONE) {
                    NavigationRail {
                        AppTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = {
                                    homeOverlay = HomeOverlay.NONE
                                    activeTab = tab
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    OrganicAmbientBackdrop()
                    if (homeOverlay != HomeOverlay.NONE) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(onClick = { homeOverlay = HomeOverlay.NONE }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zpět na Přehled", modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Zpět na Přehled")
                                    }
                                    Text(
                                        text = if (homeOverlay == HomeOverlay.STATS) "Pokrok a žebříček" else "Profil a nastavení",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(end = 12.dp)
                                    )
                                }
                            }
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                when (homeOverlay) {
                                    HomeOverlay.STATS -> StatsAndLeaderboardScreen(
                                        model = model,
                                        onSelectLanguage = { viewModel.switchLanguage(it) }
                                    )
                                    HomeOverlay.SETTINGS -> {
                                        LaunchedEffect(homeOverlay) {
                                            viewModel.refreshDailyAiUsageIfNewDay()
                                        }
                                        SettingsAndProfileScreen(
                                            model = model,
                                            speechManager = viewModel.speechManager,
                                            userApiKey = userGeminiApiKey,
                                            dailyAiUsage = dailyAiUsage,
                                            apiKeyVerifyState = apiKeyVerifyState,
                                            onVerifyAndSaveApiKey = { raw -> viewModel.verifyAndSaveGeminiApiKey(context, raw) },
                                            onClearApiKey = { viewModel.clearUserGeminiApiKey(context) },
                                            onClearApiKeyVerifyState = { viewModel.clearApiKeyVerifyState() },
                                            onSelectLanguage = { viewModel.switchLanguage(it) },
                                            onSelectEnvironment = { viewModel.switchEnvironment(it) },
                                            onToggleSetting = { key, value -> viewModel.updateSettingsToggle(key, value) },
                                            onDownloadPack = { lang, lvl -> viewModel.downloadOfflinePack(lang, lvl) },
                                            onRemovePack = { viewModel.removeOfflinePack(it) },
                                            onOpenAbout = { showAboutDialog = true },
                                            onResetProgress = {
                                                selectedGuidedUnitId = null
                                                practiceMode = LearningMode.GUIDED
                                                homeOverlay = HomeOverlay.NONE
                                                activeTab = AppTab.HOME
                                                viewModel.resetAllProgress(context)
                                            }
                                        )
                                    }
                                    HomeOverlay.NONE -> Unit
                                }
                            }
                        }
                    } else {
                        when (activeTab) {
                            AppTab.HOME -> HomeDashboardScreen(
                                model = model,
                                savedCheckpoint = savedCheckpoint,
                                hasApiKey = hasApiKey,
                                onSelectLanguage = {
                                    selectedGuidedUnitId = null
                                    viewModel.switchLanguage(it)
                                },
                                onSelectEnvironment = { viewModel.switchEnvironment(it) },
                                onOpenLearningMode = { mode ->
                                    practiceMode = mode
                                    activeTab = AppTab.PRACTICE
                                },
                                onOpenUnit = { unitId ->
                                    selectedGuidedUnitId = unitId
                                    practiceMode = LearningMode.GUIDED
                                    activeTab = AppTab.PRACTICE
                                },
                                onOpenAiTutor = { activeTab = AppTab.TUTOR },
                                onOpenExam = { showExamDialog = true },
                                onOpenStats = { homeOverlay = HomeOverlay.STATS },
                                onOpenSettings = { homeOverlay = HomeOverlay.SETTINGS }
                            )
                            AppTab.PRACTICE -> PracticeScreen(
                                model = model,
                                selectedMode = practiceMode,
                                onModeChange = { practiceMode = it },
                                initialUnitId = selectedGuidedUnitId,
                                savedCheckpoint = savedCheckpoint,
                                onConsumeInitialUnitId = { selectedGuidedUnitId = null },
                                onSaveCheckpoint = { unitId, stageName, wordIdx, sentIdx ->
                                    viewModel.saveLessonCheckpoint(
                                        context = context,
                                        langCode = model.activeLanguage.code,
                                        unitId = unitId,
                                        stageName = stageName,
                                        wordIndex = wordIdx,
                                        sentenceIndex = sentIdx
                                    )
                                },
                                teachingStyle = teachingStyle,
                                onSelectTeachingStyle = { viewModel.setTeachingStyle(context, it) },
                                hasApiKey = hasApiKey,
                                adaptiveExplainState = adaptiveExplainState,
                                onRequestAiExplain = { lvl, title, ctx, style ->
                                    viewModel.requestAlternativeExplanation(
                                        language = model.activeLanguage,
                                        level = lvl,
                                        conceptTitle = title,
                                        mistakeContext = ctx,
                                        style = style
                                    )
                                },
                                onClearAiExplain = { viewModel.clearAdaptiveExplanation() },
                                onRecordLessonOutcome = { unit, mistakes, done ->
                                    viewModel.recordLessonOutcome(unit, mistakes, done)
                                },
                                speechManager = viewModel.speechManager,
                                onReviewCard = { card, q -> viewModel.reviewVocabCard(card, q, model) },
                                onSubmitPractice = { topic, lDelta, sDelta, ok, daily ->
                                    viewModel.submitPracticeAnswer(topic, lDelta, sDelta, ok, daily, model)
                                },
                                onImportCustomList = { raw -> viewModel.importCustomList(raw, model) }
                            )
                            AppTab.REVIEW -> ReviewScreen(
                                model = model,
                                teachingStyle = teachingStyle,
                                onSelectTeachingStyle = { viewModel.setTeachingStyle(context, it) },
                                hasApiKey = hasApiKey,
                                adaptiveExplainState = adaptiveExplainState,
                                onRequestAiExplain = { lvl, title, ctx, style ->
                                    viewModel.requestAlternativeExplanation(
                                        language = model.activeLanguage,
                                        level = lvl,
                                        conceptTitle = title,
                                        mistakeContext = ctx,
                                        style = style
                                    )
                                },
                                onClearAiExplain = { viewModel.clearAdaptiveExplanation() },
                                onOpenUnitForReview = { unitId ->
                                    selectedGuidedUnitId = unitId
                                    practiceMode = LearningMode.GUIDED
                                    activeTab = AppTab.PRACTICE
                                },
                                onSpeak = { txt ->
                                    viewModel.speechManager.speak(txt, model.activeLanguage, gender, age, false, env)
                                },
                                onSubmitGrammarAnswer = { topic, ok ->
                                    viewModel.submitPracticeAnswer(topic, 0L, 0L, ok, false, model)
                                }
                            )
                            AppTab.GAMES -> GamesScreen(
                                model = model,
                                speechManager = viewModel.speechManager,
                                onSubmitPractice = { topic, lDelta, sDelta, ok, daily ->
                                    viewModel.submitPracticeAnswer(topic, lDelta, sDelta, ok, daily, model)
                                }
                            )
                            AppTab.TUTOR -> AiTutorScreen(
                                model = model,
                                messages = chatMessages,
                                aiState = aiChatState,
                                activeSpokenMessageId = activeSpokenMessageId,
                                hasApiKey = hasApiKey,
                                onOpenApiKeySettings = {
                                    activeTab = AppTab.HOME
                                    homeOverlay = HomeOverlay.SETTINGS
                                },
                                speechManager = viewModel.speechManager,
                                onSendMessage = { txt, speak -> viewModel.sendAiTutorMessage(txt, model, speak) },
                                onRequestProactiveTopic = { speak -> viewModel.requestProactiveTutorTopic(model, speak) },
                                onNewConversation = { viewModel.startNewAiConversation(model) },
                                onSelectEnvironment = { viewModel.switchEnvironment(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAbsenceRefresher) {
        AbsenceRefresherDialog(
            language = model.activeLanguage,
            onStartRefresher = {
                viewModel.dismissAbsenceRefresher()
                practiceMode = LearningMode.FLASHCARDS
                activeTab = AppTab.PRACTICE
            },
            onDismiss = { viewModel.dismissAbsenceRefresher() }
        )
    }

    if (showExamDialog) {
        LevelExamDialog(
            language = model.activeLanguage,
            level = CefrLevel.fromCode(model.activeProgress?.currentLevel),
            onDismiss = { showExamDialog = false },
            onPassedExam = { score ->
                viewModel.completeLevelExam(score, model)
            }
        )
    }

    if (showAboutDialog) {
        AboutAppDialog(onDismiss = { showAboutDialog = false })
    }
}
