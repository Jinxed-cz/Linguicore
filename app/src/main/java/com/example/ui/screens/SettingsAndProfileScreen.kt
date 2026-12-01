package com.example.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TutorAgeGroup
import com.example.data.model.TutorVoiceGender
import com.example.ui.DashboardUiModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndProfileScreen(
    model: DashboardUiModel,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onSelectEnvironment: (StudyEnvironment) -> Unit,
    onUpdatePersona: (TutorVoiceGender, TutorAgeGroup) -> Unit,
    onToggleSetting: (String, Boolean) -> Unit,
    onEditHobbies: () -> Unit,
    onSignOut: () -> Unit
) {
    val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
    val gender = TutorVoiceGender.fromCode(model.profile.tutorVoiceGender)
    val age = TutorAgeGroup.fromCode(model.profile.tutorAgeGroup)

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
                shape = RoundedCornerShape(20.dp),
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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLanguage(lang) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Environment & AI Tutor Voice/Age
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Prostředí a styl lektora", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudyEnvironment.entries.forEach { item ->
                            FilterChip(
                                selected = item == env,
                                onClick = { onSelectEnvironment(item) },
                                label = { Text(item.czechTitle) }
                            )
                        }
                    }
                    Text("Hlas AI tutora", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TutorVoiceGender.entries.forEach { g ->
                            FilterChip(
                                selected = g == gender,
                                onClick = { onUpdatePersona(g, age) },
                                label = { Text(g.czechLabel) }
                            )
                        }
                    }
                    Text("Přibližný věk AI tutora", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TutorAgeGroup.entries.forEach { a ->
                            FilterChip(
                                selected = a == age,
                                onClick = { onUpdatePersona(gender, a) },
                                label = { Text(a.czechLabel) }
                            )
                        }
                    }
                }
            }
        }

        // App Preferences Toggles
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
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
                        title = "Vtípky a interaktivní efekty",
                        subtitle = "Falešná prasklina, houby, výbuchy a vtipné reakce na chyby",
                        checked = model.profile.humorEnabled,
                        tag = "toggle_humor",
                        onCheckedChange = { onToggleSetting("humorEnabled", it) }
                    )
                    SettingToggleRow(
                        title = "Zvukové efekty",
                        subtitle = "Zvukové podbarvení správných odpovědí a vtípků",
                        checked = model.profile.soundEffectsEnabled,
                        tag = "toggle_sound_fx",
                        onCheckedChange = { onToggleSetting("soundEffectsEnabled", it) }
                    )
                    SettingToggleRow(
                        title = "Sdílení na sociálních sítích",
                        subtitle = "Zobrazovat tlačítka pro sdílení výsledků a certifikátů",
                        checked = model.profile.socialShareEnabled,
                        tag = "toggle_social_share",
                        onCheckedChange = { onToggleSetting("socialShareEnabled", it) }
                    )
                }
            }
        }

        // Hobbies & Account Sync
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Koníčky a synchronizace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (model.profile.hobbies.isEmpty()) "Témata: Všechny kategorie" else "Koníčky: ${model.profile.hobbies.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onEditHobbies, modifier = Modifier.fillMaxWidth()) {
                        Text("Upravit koníčky a zájmy")
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Přihlášený účet: ${model.profile.displayName} (synchronizováno v cloudu)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_out_button")
                    ) {
                        Text("Odhlásit se z Google účtu")
                    }
                }
            }
        }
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
