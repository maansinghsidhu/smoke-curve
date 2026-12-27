package com.northfield.smokecurve.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.smokecurve.R
import com.northfield.smokecurve.data.local.CookSessionEntity
import com.northfield.smokecurve.data.local.CureBatchEntity
import com.northfield.smokecurve.data.local.PitProfileEntity
import com.northfield.smokecurve.domain.PitType
import com.northfield.smokecurve.ui.theme.TabularTelemetryStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryAndPitsScreen(
    savedCooks: List<CookSessionEntity>,
    savedCures: List<CureBatchEntity>,
    pitProfiles: List<PitProfileEntity>,
    onOpenAddPitDialog: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: (Uri) -> Unit,
    modifier: Modifier = Modifier,
) {
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportBackupJson(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onOpenAddPitDialog,
                modifier = Modifier.testTag("btn_add_pit_profile"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_add_pit))
            }
            OutlinedButton(
                onClick = onExportBackupJson,
                modifier = Modifier.testTag("btn_export_json"),
            ) {
                Icon(Icons.Default.Upload, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_export_json))
            }
            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json")) },
                modifier = Modifier.testTag("btn_import_json"),
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_import_json))
            }
        }

        Text(
            text = stringResource(R.string.history_cooks_section),
            style = MaterialTheme.typography.titleMedium,
        )
        if (savedCooks.isEmpty()) {
            EmptyHistoryCard(text = stringResource(R.string.history_empty_cooks))
        } else {
            savedCooks.forEach { cook ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cook.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${cook.pitType} • ${cook.wrapMethod}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "${cook.pitTempF}°F / ${cook.wrapTempF}°F",
                            style = TabularTelemetryStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.history_cures_section),
            style = MaterialTheme.typography.titleMedium,
        )
        if (savedCures.isEmpty()) {
            EmptyHistoryCard(text = stringResource(R.string.history_empty_cures))
        } else {
            savedCures.forEach { batch ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(batch.label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${batch.targetNitritePpm} ppm • ${batch.estimatedDays}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%.2f g", batch.cureGrams),
                            style = TabularTelemetryStyle,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.history_pits_section),
            style = MaterialTheme.typography.titleMedium,
        )
        pitProfiles.forEach { pit ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(pit.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${pit.pitType} • ${pit.fuelType} • ±${pit.avgTempSwingF}°F swing",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun EmptyHistoryCard(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun AddPitProfileDialog(
    onSave: (String, PitType, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var fuel by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(PitType.OFFSET_STICK) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_pit_title)) },
        text = {
            Column(
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("dialog_pit_root"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.dialog_pit_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_pit_name"),
                )
                OutlinedTextField(
                    value = fuel,
                    onValueChange = { fuel = it },
                    label = { Text(stringResource(R.string.dialog_pit_fuel)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_pit_fuel"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PitType.entries.forEach { pitType ->
                        FilterChip(
                            selected = selectedType == pitType,
                            onClick = { selectedType = pitType },
                            label = { Text(pitType.name) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedType, fuel) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_pit_save"),
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}
