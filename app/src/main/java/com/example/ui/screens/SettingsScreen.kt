package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameSettings
import com.example.data.PlayerProfile
import com.example.ui.components.AmbientBackground
import com.example.ui.components.BlockverseTopBar
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricNavyDeep
import com.example.ui.theme.NeonCoral

@Composable
fun SettingsScreen(
    profile: PlayerProfile,
    settings: GameSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onUpdateName: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    var nameDraft by remember(profile.name) { mutableStateOf(profile.name) }
    var confirmReset by remember { mutableStateOf(false) }

    AmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BlockverseTopBar(title = "Settings & Access", onBack = onBack)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SettingsCard("Player Profile") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = nameDraft,
                                onValueChange = { nameDraft = it.take(18) },
                                label = { Text("Display Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("settings_name_input")
                            )
                            Button(
                                onClick = { onUpdateName(nameDraft) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }

                item {
                    SettingsCard("Audio & Haptics") {
                        ToggleRow("Mute All Audio", settings.muted) { v -> onUpdateSettings { it.copy(muted = v) } }
                        Text("Music Volume: ${(settings.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(
                            value = settings.musicVolume,
                            onValueChange = { v -> onUpdateSettings { it.copy(musicVolume = v) } }
                        )
                        Text("SFX Volume: ${(settings.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(
                            value = settings.sfxVolume,
                            onValueChange = { v -> onUpdateSettings { it.copy(sfxVolume = v) } }
                        )
                        ToggleRow("Vibration Feedback", settings.vibrationEnabled) { v -> onUpdateSettings { it.copy(vibrationEnabled = v) } }
                    }
                }

                item {
                    SettingsCard("Visuals & Accessibility") {
                        ToggleRow("Dark Mode", settings.darkMode) { v -> onUpdateSettings { it.copy(darkMode = v) } }
                        ToggleRow("Color-Blind Safe Palette", settings.colorBlindMode) { v -> onUpdateSettings { it.copy(colorBlindMode = v) } }
                        ToggleRow("Reduced Motion", settings.reducedMotion) { v -> onUpdateSettings { it.copy(reducedMotion = v) } }
                        ToggleRow("Show Smart Hint Button", settings.showHintsButton) { v -> onUpdateSettings { it.copy(showHintsButton = v) } }
                    }
                }

                item {
                    SettingsCard("Default Board Grid") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = settings.defaultGridSize == 8,
                                onClick = { onUpdateSettings { it.copy(defaultGridSize = 8) } },
                                label = { Text("8×8 Classic") },
                                modifier = Modifier.weight(1f).height(48.dp)
                            )
                            FilterChip(
                                selected = settings.defaultGridSize == 10,
                                onClick = { onUpdateSettings { it.copy(defaultGridSize = 10) } },
                                label = { Text("10×10 Grand") },
                                modifier = Modifier.weight(1f).height(48.dp)
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { confirmReset = true },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCoral.copy(alpha = 0.2f), contentColor = NeonCoral),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Reset All Local Progress", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (confirmReset) {
            AlertDialog(
                onDismissRequest = { confirmReset = false },
                title = { Text("Reset Progress?") },
                text = { Text("This clears local scores, coins, unlocked themes, quests, and saved games.") },
                confirmButton = {
                    TextButton(onClick = {
                        confirmReset = false
                        onResetProgress()
                    }) { Text("Reset", color = NeonCoral) }
                },
                dismissButton = {
                    TextButton(onClick = { confirmReset = false }) { Text("Cancel", color = Color.Unspecified) }
                }
            )
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
