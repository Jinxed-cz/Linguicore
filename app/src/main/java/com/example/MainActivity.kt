package com.example.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.SoundAndSpeechManager
import com.example.core.attemptAutoSignIn
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.data.local.OfflineDatabase
import com.example.data.model.CefrLevel
import com.example.data.model.LearningMode
import com.example.data.model.LevelCertificateDoc
import com.example.data.model.StudyEnvironment
import com.example.data.remote.AiTutorRepository
import com.example.data.remote.LanguageRepository
import com.example.ui.DashboardUiModel
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.AbsenceRefresherDialog
import com.example.ui.components.CertificateDetailDialog
import com.example.ui.components.EasterEggOverlay
import com.example.ui.components.HobbiesOnboardingDialog
import com.example.ui.components.LevelExamDialog
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.SettingsAndProfileScreen
import com.example.ui.screens.StatsAndLeaderboardScreen
import com.example.ui.theme.SlovickoTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Přehled", Icons.Filled.Home),
    PRACTICE("Výuka", Icons.AutoMirrored.Filled.MenuBook),
    TUTOR("AI Tutor", Icons.Filled.AutoAwesome),
    STATS("Pokrok", Icons.Filled.BarChart),
    SETTINGS("Profil", Icons.Filled.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: App Check with launch intent before Compose UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            SlovickoTheme(darkTheme = true) {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedAppRoot(
                currentUserId = user.uid,
                onSignOut = {
                    signOutUser(credentialManager, scope)
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedAppRoot(
    currentUserId: String,
    onSignOut: () -> Unit
) {
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val offlineDao = OfflineDatabase.getInstance(app).offlineDao()
                val repo = LanguageRepository(db = db, offlineDao = offlineDao)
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
    val activeEasterEgg by viewModel.activeEasterEgg.collectAsStateWithLifecycle()
    val showAbsenceRefresher by viewModel.showAbsenceRefresher.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()
    val lastIssuedCert by viewModel.lastIssuedCertificate.collectAsStateWithLifecycle()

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
            SlovickoTheme(
                darkTheme = model.profile.darkModeEnabled,
                environment = env
            ) {
                MainShell(
                    model = model,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    activeEasterEgg = activeEasterEgg,
                    showAbsenceRefresher = showAbsenceRefresher,
                    chatMessages = chatMessages,
                    aiChatState = aiChatState,
                    lastIssuedCert = lastIssuedCert,
                    onSignOut = onSignOut
                )
            }
        }
    }
}

@Composable
private fun MainShell(
    model: DashboardUiModel,
    viewModel: MainViewModel,
    snackbarHostState: SnackbarHostState,
    activeEasterEgg: com.example.data.model.EasterEggEvent?,
    showAbsenceRefresher: Boolean,
    chatMessages: List<com.example.data.remote.ChatMessage>,
    aiChatState: com.example.ui.AiChatState,
    lastIssuedCert: LevelCertificateDoc?,
    onSignOut: () -> Unit
) {
    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var practiceMode by remember { mutableStateOf(LearningMode.FLASHCARDS) }
    var showHobbiesEditor by remember { mutableStateOf(false) }
    var showExamDialog by remember { mutableStateOf(false) }
    var viewedCert by remember { mutableStateOf<LevelCertificateDoc?>(null) }

    BackHandler(enabled = activeTab != AppTab.HOME) {
        activeTab = AppTab.HOME
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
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
                if (useRail) {
                    NavigationRail {
                        AppTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        AppTab.HOME -> HomeDashboardScreen(
                            model = model,
                            onSelectLanguage = { viewModel.switchLanguage(it) },
                            onSelectEnvironment = { viewModel.switchEnvironment(it) },
                            onOpenLearningMode = { mode ->
                                practiceMode = mode
                                activeTab = AppTab.PRACTICE
                            },
                            onOpenAiTutor = { activeTab = AppTab.TUTOR },
                            onOpenExam = { showExamDialog = true },
                            onDownloadPack = { lang, lvl -> viewModel.downloadOfflinePack(lang, lvl) },
                            onRemovePack = { viewModel.removeOfflinePack(it) }
                        )
                        AppTab.PRACTICE -> PracticeScreen(
                            model = model,
                            selectedMode = practiceMode,
                            onModeChange = { practiceMode = it },
                            speechManager = viewModel.speechManager,
                            onReviewCard = { card, q -> viewModel.reviewVocabCard(card, q, model) },
                            onSubmitPractice = { topic, lDelta, sDelta, ok, daily, egg ->
                                viewModel.submitPracticeAnswer(topic, lDelta, sDelta, ok, daily, egg, model)
                            },
                            onImportCustomList = { raw -> viewModel.importCustomList(raw, model) }
                        )
                        AppTab.TUTOR -> AiTutorScreen(
                            model = model,
                            messages = chatMessages,
                            aiState = aiChatState,
                            speechManager = viewModel.speechManager,
                            onSendMessage = { txt, speak -> viewModel.sendAiTutorMessage(txt, model, speak) },
                            onSelectEnvironment = { viewModel.switchEnvironment(it) },
                            onUpdatePersona = { g, a -> viewModel.updateTutorPersona(g, a) }
                        )
                        AppTab.STATS -> StatsAndLeaderboardScreen(
                            model = model,
                            onSelectLanguage = { viewModel.switchLanguage(it) },
                            onOpenCertificate = { viewedCert = it }
                        )
                        AppTab.SETTINGS -> SettingsAndProfileScreen(
                            model = model,
                            onSelectLanguage = { viewModel.switchLanguage(it) },
                            onSelectEnvironment = { viewModel.switchEnvironment(it) },
                            onUpdatePersona = { g, a -> viewModel.updateTutorPersona(g, a) },
                            onToggleSetting = { key, value -> viewModel.updateSettingsToggle(key, value) },
                            onEditHobbies = { showHobbiesEditor = true },
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }

        EasterEggOverlay(
            event = activeEasterEgg,
            onDismiss = { viewModel.dismissEasterEgg() }
        )
    }

    if (!model.profile.onboardingCompleted || showHobbiesEditor) {
        HobbiesOnboardingDialog(
            initialHobbies = model.profile.hobbies,
            onConfirm = { hobbies ->
                showHobbiesEditor = false
                viewModel.saveHobbiesOnboarding(hobbies)
            },
            onSkipAllCategories = {
                showHobbiesEditor = false
                viewModel.saveHobbiesOnboarding(emptyList())
            }
        )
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

    val certToShow = viewedCert ?: lastIssuedCert
    if (certToShow != null) {
        CertificateDetailDialog(
            cert = certToShow,
            socialShareEnabled = model.profile.socialShareEnabled,
            onDismiss = {
                viewedCert = null
                viewModel.clearIssuedCertificate()
            }
        )
    }
}
