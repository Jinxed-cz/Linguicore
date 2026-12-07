package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.LanguagePackStatus
import com.example.core.LocalPrefsManager
import com.example.core.SoundAndSpeechManager
import com.example.data.local.OfflinePackEntity
import com.example.data.model.CefrLevel
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TutorVoiceStyle
import com.example.ui.DashboardUiModel
import com.example.ui.UiState
import com.example.ui.components.ApiKeyGuideDialog
import com.example.ui.components.PebbleCardShape
import com.example.ui.components.SoftOrganicShape
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndProfileScreen(
    model: DashboardUiModel,
    voiceStyle: TutorVoiceStyle,
    speechManager: SoundAndSpeechManager,
    userApiKey: String,
    apiKeyVerifyState: UiState<String>?,
    onVerifyAndSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onClearApiKeyVerifyState: () -> Unit,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onSelectEnvironment: (StudyEnvironment) -> Unit,
    onSelectVoiceStyle: (TutorVoiceStyle) -> Unit,
    onToggleSetting: (String, Boolean) -> Unit,
    onDownloadPack: (TargetLanguage, CefrLevel) -> Unit,
    onRemovePack: (OfflinePackEntity) -> Unit,
    onOpenAbout: () -> Unit,
    onResetProgress: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showApiKeyGuideDialog by remember { mutableStateOf(false) }
    var apiKeyDraft by remember(userApiKey) { mutableStateOf("") }
    var showApiKeyField by remember(userApiKey) { mutableStateOf(userApiKey.isBlank()) }
    var revealKeyChars by remember { mutableStateOf(false) }
    var packStatuses by remember { mutableStateOf<List<LanguagePackStatus>>(emptyList()) }
    var checkingPacks by remember { mutableStateOf(false) }
    var packActionMessage by remember { mutableStateOf<String?>(null) }

    fun scanPacks() {
        checkingPacks = true
        packActionMessage = null
        speechManager.checkAllLanguagePacks { statuses ->
            packStatuses = statuses
            checkingPacks = false
        }
    }

    LaunchedEffect(Unit) {
        scanPacks()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Profil a nastavení",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Language selector with separate level & XP per language
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = SoftOrganicShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Volba jazyka (samostatné hodnocení)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TargetLanguage.entries.forEach { lang ->
                        val prog = model.allProgress.firstOrNull { it.languageCode == lang.code }
                        val selected = lang == model.activeLanguage
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLanguage(lang) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${lang.flag} ${lang.czechName} (${lang.nativeName})",
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = "${prog?.currentLevel ?: "A1"} • ${prog?.xp ?: 0} XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // User Gemini API Key for AI Features
        item {
            val hasKey = userApiKey.isNotBlank()
            val verifying = apiKeyVerifyState is UiState.Loading
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = SoftOrganicShape,
                border = BorderStroke(
                    1.dp,
                    (if (hasKey) EmeraldSuccess else AmberGold).copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Icon(
                                imageVector = if (hasKey) Icons.Filled.Key else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (hasKey) EmeraldSuccess else AmberGold
                            )
                            Text(
                                text = "Vlastní Gemini API klíč",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = (if (hasKey) EmeraldSuccess else AmberGold).copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = if (hasKey) "Aktivní" else "AI zamčeno",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (hasKey) EmeraldSuccess else AmberGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Bez klíče funguje celá výuka, slovíčka, hry i výslovnost normálně. Pro AI tutora a AI výklad zadej vlastní klíč ze svého Google účtu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (hasKey) {
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Uložený klíč: ${LocalPrefsManager.maskedApiKey(userApiKey)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldSuccess
                                )
                                Text(
                                    text = "AI funkce jsou odemčeny a čerpají výhradně tvou osobní kvótu.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onClearApiKeyVerifyState()
                                    showApiKeyField = !showApiKeyField
                                },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (showApiKeyField) "Skrýt úpravu" else "Změnit klíč")
                            }
                            OutlinedButton(
                                onClick = {
                                    apiKeyDraft = ""
                                    showApiKeyField = true
                                    onClearApiKey()
                                },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("remove_api_key_button")
                            ) {
                                Text("Odebrat klíč")
                            }
                        }
                    }

                    if (showApiKeyField || !hasKey) {
                        OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = {
                                apiKeyDraft = it
                                if (apiKeyVerifyState != null) onClearApiKeyVerifyState()
                            },
                            label = { Text("Vlož Gemini API klíč (AIza...)") },
                            singleLine = true,
                            visualTransformation = if (revealKeyChars) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { revealKeyChars = !revealKeyChars }) {
                                    Icon(
                                        imageVector = if (revealKeyChars) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (revealKeyChars) "Skrýt klíč" else "Zobrazit klíč"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_api_key_input")
                        )

                        when (apiKeyVerifyState) {
                            is UiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text(
                                        text = "Ověřuji klíč u Google Gemini...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            is UiState.Error -> {
                                Text(
                                    text = apiKeyVerifyState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            is UiState.Success -> {
                                Text(
                                    text = apiKeyVerifyState.data,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            null -> Unit
                        }

                        Button(
                            onClick = { onVerifyAndSaveApiKey(apiKeyDraft) },
                            enabled = apiKeyDraft.isNotBlank() && !verifying,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_api_key_button")
                        ) {
                            Text(if (verifying) "Ověřuji..." else "Ověřit a uložit klíč")
                        }
                    }

                    OutlinedButton(
                        onClick = { showApiKeyGuideDialog = true },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_api_key_guide_button")
                    ) {
                        Icon(Icons.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Návod: Jak získat API klíč zdarma")
                    }
                }
            }
        }

        // AI Tutor & Delivery Style (voice gender & young age are matched automatically per tutor)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = PebbleCardShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Výběr AI lektora", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudyEnvironment.entries.forEach { item ->
                            FilterChip(
                                selected = item == env,
                                onClick = { onSelectEnvironment(item) },
                                label = { Text(item.tutorName) }
                            )
                        }
                    }

                    Text("Styl projevu AI lektora", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TutorVoiceStyle.entries.forEach { style ->
                            FilterChip(
                                selected = style == voiceStyle,
                                onClick = { onSelectVoiceStyle(style) },
                                label = { Text(style.czechLabel) }
                            )
                        }
                    }
                    Text(
                        text = voiceStyle.descriptionCs,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // App Preferences Toggles
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = SoftOrganicShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Předvolby výuky", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SettingToggleRow(
                        title = "Tmavý režim",
                        subtitle = "Pohodlné studium během večera",
                        checked = model.profile.darkModeEnabled,
                        tag = "toggle_dark_mode",
                        onCheckedChange = { onToggleSetting("darkModeEnabled", it) }
                    )
                    SettingToggleRow(
                        title = "Zvukové efekty",
                        subtitle = "Zvukové podbarvení správných odpovědí a akcí lektora",
                        checked = model.profile.soundEffectsEnabled,
                        tag = "toggle_sound_fx",
                        onCheckedChange = { onToggleSetting("soundEffectsEnabled", it) }
                    )
                }
            }
        }

        // System Speech & TTS Language Packs Verification & Download
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = SoftOrganicShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hlasové balíčky v telefonu",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Výslovnost (TTS) a rozpoznávání mluvené řeči",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { scanPacks() },
                            enabled = !checkingPacks,
                            shape = CircleShape,
                            modifier = Modifier.testTag("check_language_packs_button")
                        ) {
                            if (checkingPacks) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(if (checkingPacks) "Hledám..." else "Zkontrolovat")
                        }
                    }

                    packActionMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    packStatuses.forEach { st ->
                        val ok = st.hasAllPacks
                        Surface(
                            color = (if (ok) EmeraldSuccess else AmberGold).copy(alpha = 0.11f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, (if (ok) EmeraldSuccess else AmberGold).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = if (ok) EmeraldSuccess else AmberGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${st.language.flag} ${st.language.czechName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (ok) "Připraveno" else "Chybí data",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (ok) EmeraldSuccess else AmberGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Výslovnost: ${st.ttsDetailCs}\nRozpoznávání řeči: ${st.sttDetailCs}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!ok) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (!st.ttsInstalled) {
                                            OutlinedButton(
                                                onClick = {
                                                    val opened = speechManager.openTtsLanguagePackInstaller(context)
                                                    packActionMessage = if (opened) {
                                                        "Otevřen instalátor hlasových dat (TTS) pro ${st.language.czechName}."
                                                    } else {
                                                        "Nepodařilo se najít systémový instalátor TTS — zkontroluj nastavení Google TTS v telefonu."
                                                    }
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Stáhnout TTS", maxLines = 1)
                                            }
                                        }
                                        if (!st.sttInstalled) {
                                            OutlinedButton(
                                                onClick = {
                                                    speechManager.triggerSpeechPackDownload(context, st.language) { msg ->
                                                        packActionMessage = msg
                                                    }
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Stáhnout řeč", maxLines = 1)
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

        // Offline Lesson Packs Management (relocated from Home 3-dots menu)
        item {
            val activeLevel = CefrLevel.fromCode(model.activeProgress?.currentLevel)
            val packId = "${model.activeLanguage.code}_${activeLevel.code}"
            val isDownloaded = model.offlinePacks.any { it.packId == packId }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = PebbleCardShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.School, contentDescription = null, tint = EmeraldSuccess)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Offline lekce na cesty",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ulož si slovní zásobu aktuální úrovně do telefonu (${model.offlinePacks.size} uloženo)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!isDownloaded) {
                        OutlinedButton(
                            onClick = { onDownloadPack(model.activeLanguage, activeLevel) },
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("download_offline_pack_button")
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Stáhnout ${model.activeLanguage.czechName} (${activeLevel.code})")
                        }
                    } else {
                        Text(
                            text = "Balíček ${model.activeLanguage.code} ${activeLevel.code} je uložen v telefonu.",
                            color = EmeraldSuccess,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    model.offlinePacks.forEach { pack ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${pack.titleCs} (${pack.wordCount} slovíček)",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onRemovePack(pack) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Odebrat offline balíček")
                            }
                        }
                    }
                }
            }
        }

        // Storage & Account Mode
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = PebbleCardShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Ukládání dat a účet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (model.isLocalMode) {
                        Text(
                            text = "Lokální režim: Data se ukládají pouze do paměti tohoto telefonu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_out_button")
                        ) {
                            Text("Připojit Google účet / Zpět na výběr")
                        }
                    } else {
                        Text(
                            text = "Přihlášený účet: ${model.profile.displayName} (cloud)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_out_button")
                        ) {
                            Text("Odhlásit se z Google účtu")
                        }
                    }

                    OutlinedButton(
                        onClick = { showResetConfirmDialog = true },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_progress_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Vymazat veškerý postup (začít od nuly)")
                    }
                }
            }
        }

        // O aplikaci menu item
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAbout)
                    .testTag("about_app_menu_item")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "O aplikaci",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "LinguiCore • Verze 1.0 • Odkazy",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Otevřít informace o aplikaci",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Vymazat veškerý postup?") },
            text = {
                Text(
                    "Tato akce trvale smaže veškeré XP, naučená slovíčka, dokončené lekce, denní aktivitu i úroveň ve všech jazycích a vrátí tě na úplný začátek (A1, 0 %). Tuto akci nelze vrátit zpět."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_reset_progress_button")
                ) {
                    Text("Ano, smazat vše")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_reset_progress_button")
                ) {
                    Text("Zrušit")
                }
            }
        )
    }

    if (showApiKeyGuideDialog) {
        ApiKeyGuideDialog(onDismiss = { showApiKeyGuideDialog = false })
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
