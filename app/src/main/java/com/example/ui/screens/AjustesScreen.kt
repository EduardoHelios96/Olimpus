package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.LanguageToggleRow
import com.example.ui.components.MarbleCard
import com.example.ui.components.MeanderDivider
import com.example.ui.theme.AgedBronze
import com.example.ui.theme.DarkMarble
import com.example.ui.theme.DarkMarbleBorder
import com.example.ui.theme.Ivory
import com.example.ui.theme.MarbleMuted
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OlympicGold
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.viewmodel.OlymposDashboardState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AjustesScreen(
    dashboard: OlymposDashboardState,
    onLanguageChange: (String) -> Unit,
    onSaveName: (String) -> Unit,
    onRestSecondsChange: (Int) -> Unit,
    onCadenceToggle: (Boolean) -> Unit,
    onHapticsToggle: (Boolean) -> Unit,
    onExportJsonToUri: (Uri) -> Unit,
    onExportCsvToUri: (Uri) -> Unit,
    onExportCancelled: () -> Unit,
    onCheckPenalty: () -> Unit,
    onEraseAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stamp = remember { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()) }
    val jsonDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportJsonToUri(uri) else onExportCancelled()
    }
    val csvDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) onExportCsvToUri(uri) else onExportCancelled()
    }
    var nameDraft by remember(dashboard.profile.warriorName) {
        mutableStateOf(dashboard.profile.warriorName)
    }
    var restDraft by remember(dashboard.prefs.defaultRestSeconds) {
        mutableFloatStateOf(dashboard.prefs.defaultRestSeconds.toFloat())
    }
    var showEraseDialog by remember { mutableStateOf(false) }

    if (showEraseDialog) {
        AlertDialog(
            onDismissRequest = { showEraseDialog = false },
            containerColor = DarkMarble,
            titleContentColor = Ivory,
            textContentColor = MarbleMuted,
            title = { Text(stringResource(R.string.settings_reset_confirm_title)) },
            text = { Text(stringResource(R.string.settings_reset_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showEraseDialog = false
                        onEraseAll()
                    }
                ) {
                    Text(stringResource(R.string.settings_confirm), color = PenaltyCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEraseDialog = false }) {
                    Text(stringResource(R.string.settings_cancel), color = Ivory)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Ivory
                )
                Text(
                    text = stringResource(R.string.settings_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MarbleMuted
                )
            }

            // Instant Bilingual Selector
            MarbleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.lang_label).uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = OlympicGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                LanguageToggleRow(
                    selectedCode = dashboard.prefs.languageCode,
                    onSelect = onLanguageChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Warrior Identity
            MarbleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.settings_profile_section),
                    style = MaterialTheme.typography.titleSmall,
                    color = OlympicGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it.take(28) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OlympicGold,
                            unfocusedBorderColor = DarkMarbleBorder,
                            focusedTextColor = Ivory,
                            unfocusedTextColor = Ivory,
                            cursorColor = OlympicGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_name_input")
                    )
                    Button(
                        onClick = { onSaveName(nameDraft) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OlympicGold,
                            contentColor = Obsidian
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("settings_save_name_btn")
                    ) {
                        Text(stringResource(R.string.settings_save_name), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Scientific Defaults
            MarbleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.settings_training_section),
                    style = MaterialTheme.typography.titleSmall,
                    color = OlympicGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.settings_rest_label, restDraft.roundToInt()),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ivory
                )
                Slider(
                    value = restDraft,
                    onValueChange = { restDraft = it },
                    onValueChangeFinished = { onRestSecondsChange(restDraft.roundToInt()) },
                    valueRange = 60f..120f,
                    steps = 3,
                    colors = SliderDefaults.colors(
                        thumbColor = OlympicGold,
                        activeTrackColor = OlympicGold,
                        inactiveTrackColor = DarkMarbleBorder
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_cadence_toggle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ivory,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = dashboard.prefs.cadenceEnabled,
                        onCheckedChange = onCadenceToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = Obsidian, checkedTrackColor = OlympicGold)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_haptic_toggle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ivory,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = dashboard.prefs.hapticsEnabled,
                        onCheckedChange = onHapticsToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = Obsidian, checkedTrackColor = OlympicGold)
                    )
                }
            }

            // Local Export / Backup
            MarbleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.settings_backup_section),
                    style = MaterialTheme.typography.titleSmall,
                    color = OlympicGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { jsonDocLauncher.launch("olympos_backup_$stamp.json") },
                        border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_json_btn")
                    ) {
                        Icon(Icons.Default.Download, null, tint = OlympicGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("JSON", color = Ivory, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { csvDocLauncher.launch("olympos_ledger_$stamp.csv") },
                        border = BorderStroke(1.dp, AgedBronze.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_csv_btn")
                    ) {
                        Icon(Icons.Default.Download, null, tint = AgedBronze, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CSV", color = Ivory, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // System Penalty Check
            MarbleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.settings_sim_section),
                    style = MaterialTheme.typography.titleSmall,
                    color = AgedBronze
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onCheckPenalty,
                    border = BorderStroke(1.dp, DarkMarbleBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("check_penalty_btn")
                ) {
                    Icon(Icons.Default.Warning, null, tint = AgedBronze, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_sim_penalty_btn), color = Ivory)
                }
            }

            // Privacy & Architecture Note
            MarbleCard(borderColor = DarkMarbleBorder, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, null, tint = OlympicGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_privacy_section),
                        style = MaterialTheme.typography.titleSmall,
                        color = OlympicGold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.settings_privacy_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MarbleMuted
                )
            }

            MeanderDivider()

            // Danger Zone: Reset Local Progress
            OutlinedButton(
                onClick = { showEraseDialog = true },
                border = BorderStroke(1.dp, PenaltyCrimson.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("erase_data_btn")
            ) {
                Text(
                    text = stringResource(R.string.settings_reset_btn),
                    color = PenaltyCrimson,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text(
                text = stringResource(R.string.settings_version),
                style = MaterialTheme.typography.labelSmall,
                color = MarbleMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }
    }
}
