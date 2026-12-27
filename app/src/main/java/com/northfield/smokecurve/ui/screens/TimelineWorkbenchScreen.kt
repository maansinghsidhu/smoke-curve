package com.northfield.smokecurve.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.smokecurve.R
import com.northfield.smokecurve.domain.CookMilestone
import com.northfield.smokecurve.domain.CookPlanResult
import com.northfield.smokecurve.domain.CookStage
import com.northfield.smokecurve.domain.CookTimelineEngine
import com.northfield.smokecurve.domain.MeatCut
import com.northfield.smokecurve.domain.PitType
import com.northfield.smokecurve.domain.ProbeCheckpoint
import com.northfield.smokecurve.domain.WrapMethod
import com.northfield.smokecurve.ui.components.ThermalCurveCard
import com.northfield.smokecurve.ui.components.formatTempValue
import com.northfield.smokecurve.ui.theme.TabularTelemetryStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TimelineWorkbenchScreen(
    plan: CookPlanResult,
    probeLogs: List<ProbeCheckpoint>,
    activeStage: CookStage,
    useCelsius: Boolean,
    useMetricWeight: Boolean,
    liveNotificationEnabled: Boolean,
    onSelectCut: (MeatCut) -> Unit,
    onAdjustWeight: (Double) -> Unit,
    onSetPitTemp: (Int) -> Unit,
    onSetWrapTemp: (Int) -> Unit,
    onSelectWrapMethod: (WrapMethod) -> Unit,
    onSelectPitType: (PitType) -> Unit,
    onShiftServeMinutes: (Int) -> Unit,
    onSelectStage: (CookStage) -> Unit,
    onToggleNotification: (Boolean) -> Unit,
    onOpenProbeDialog: () -> Unit,
    onSaveCook: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ThermalCurveCard(
            plan = plan,
            probeLogs = probeLogs,
            useCelsius = useCelsius,
            onPitTempChange = onSetPitTemp,
            onWrapTempChange = onSetWrapTemp,
        )

        CutAndPitSetupCard(
            plan = plan,
            useMetricWeight = useMetricWeight,
            onSelectCut = onSelectCut,
            onAdjustWeight = onAdjustWeight,
            onSelectWrapMethod = onSelectWrapMethod,
            onSelectPitType = onSelectPitType,
            onShiftServeMinutes = onShiftServeMinutes,
        )

        TimelineActionBar(
            liveNotificationEnabled = liveNotificationEnabled,
            onToggleNotification = onToggleNotification,
            onOpenProbeDialog = onOpenProbeDialog,
            onSaveCook = onSaveCook,
            onExportCsv = onExportCsv,
            onExportPdf = onExportPdf,
        )

        Text(
            text = stringResource(R.string.section_milestones),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        plan.milestones.forEach { milestone ->
            MilestoneCard(
                milestone = milestone,
                isActive = milestone.stage == activeStage,
                useCelsius = useCelsius,
                onClick = { onSelectStage(milestone.stage) },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CutAndPitSetupCard(
    plan: CookPlanResult,
    useMetricWeight: Boolean,
    onSelectCut: (MeatCut) -> Unit,
    onAdjustWeight: (Double) -> Unit,
    onSelectWrapMethod: (WrapMethod) -> Unit,
    onSelectPitType: (PitType) -> Unit,
    onShiftServeMinutes: (Int) -> Unit,
) {
    val timeFmt = SimpleDateFormat("EEE HH:mm", Locale.getDefault())
    val serveLabel = timeFmt.format(Date(plan.serveMillis))
    val weightText = if (useMetricWeight) {
        String.format(Locale.US, "%.1f kg", CookTimelineEngine.lbsToKg(plan.input.weightLbs))
    } else {
        String.format(Locale.US, "%.1f lb", plan.input.weightLbs)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.section_cut_pit_setup),
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = stringResource(R.string.label_cut),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MeatCut.entries.forEach { cut ->
                    FilterChip(
                        selected = plan.input.cut == cut,
                        onClick = { onSelectCut(cut) },
                        label = { Text(cutDisplayName(cut)) },
                        modifier = Modifier.testTag("chip_cut_${cut.name}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_weight),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = { onAdjustWeight(-0.5) },
                        modifier = Modifier.testTag("btn_weight_minus"),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null)
                    }
                    Text(
                        text = weightText,
                        style = TabularTelemetryStyle.copy(
                            fontSize = MaterialTheme.typography.titleMedium.fontSize,
                        ),
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .testTag("txt_weight_value"),
                    )
                    FilledTonalIconButton(
                        onClick = { onAdjustWeight(0.5) },
                        modifier = Modifier.testTag("btn_weight_plus"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                    }
                }
            }

            Text(
                text = stringResource(R.string.label_wrap_method),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WrapMethod.entries.forEach { wrap ->
                    FilterChip(
                        selected = plan.input.wrapMethod == wrap,
                        onClick = { onSelectWrapMethod(wrap) },
                        label = { Text(wrapDisplayName(wrap)) },
                        modifier = Modifier.testTag("chip_wrap_${wrap.name}"),
                    )
                }
            }

            Text(
                text = stringResource(R.string.label_pit_type),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PitType.entries.forEach { pit ->
                    FilterChip(
                        selected = plan.input.pitType == pit,
                        onClick = { onSelectPitType(pit) },
                        label = { Text(pitDisplayName(pit)) },
                        modifier = Modifier.testTag("chip_pit_${pit.name}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.label_serve_target),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = serveLabel,
                        style = TabularTelemetryStyle.copy(
                            fontSize = MaterialTheme.typography.titleMedium.fontSize,
                        ),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onShiftServeMinutes(-30) },
                        modifier = Modifier.testTag("btn_serve_minus"),
                    ) {
                        Text(stringResource(R.string.btn_shift_serve_minus))
                    }
                    OutlinedButton(
                        onClick = { onShiftServeMinutes(30) },
                        modifier = Modifier.testTag("btn_serve_plus"),
                    ) {
                        Text(stringResource(R.string.btn_shift_serve_plus))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimelineActionBar(
    liveNotificationEnabled: Boolean,
    onToggleNotification: (Boolean) -> Unit,
    onOpenProbeDialog: () -> Unit,
    onSaveCook: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalButton(
            onClick = { onToggleNotification(!liveNotificationEnabled) },
            modifier = Modifier.testTag("btn_live_notification"),
        ) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (liveNotificationEnabled) {
                    stringResource(R.string.btn_live_notification_active)
                } else {
                    stringResource(R.string.btn_live_notification)
                },
            )
        }
        Button(
            onClick = onOpenProbeDialog,
            modifier = Modifier.testTag("btn_log_probe"),
        ) {
            Icon(Icons.Default.Thermostat, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_log_probe))
        }
        OutlinedButton(
            onClick = onSaveCook,
            modifier = Modifier.testTag("btn_save_cook"),
        ) {
            Icon(Icons.Default.BookmarkAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_save_cook))
        }
        OutlinedButton(
            onClick = onExportCsv,
            modifier = Modifier.testTag("btn_export_csv"),
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_export_csv))
        }
        OutlinedButton(
            onClick = onExportPdf,
            modifier = Modifier.testTag("btn_export_pdf"),
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_export_pdf))
        }
    }
}

@Composable
private fun MilestoneCard(
    milestone: CookMilestone,
    isActive: Boolean,
    useCelsius: Boolean,
    onClick: () -> Unit,
) {
    val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    val clock = timeFmt.format(Date(milestone.epochMillis))
    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val bgColor = if (isActive) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("milestone_${milestone.stage.name}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stageDisplayName(milestone.stage),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "+${milestone.offsetFromStartMinutes / 60}h " +
                        "${milestone.offsetFromStartMinutes % 60}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = clock,
                    style = TabularTelemetryStyle.copy(
                        fontSize = MaterialTheme.typography.titleMedium.fontSize,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = formatTempValue(milestone.targetInternalTempF, useCelsius),
                    style = TabularTelemetryStyle.copy(
                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                    ),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LogProbeDialog(
    defaultTempF: Int,
    onSave: (Double, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var tempText by remember { mutableStateOf(defaultTempF.toString()) }
    var noteText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_probe_title)) },
        text = {
            Column(
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("dialog_probe_root"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it },
                    label = { Text(stringResource(R.string.dialog_probe_temp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_probe_temp"),
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(stringResource(R.string.dialog_probe_note)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_probe_note"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = tempText.toDoubleOrNull() ?: defaultTempF.toDouble()
                    onSave(parsed, noteText)
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_probe_save"),
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_probe_cancel"),
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}

@Composable
private fun cutDisplayName(cut: MeatCut): String = when (cut) {
    MeatCut.BRISKET -> stringResource(R.string.cut_brisket)
    MeatCut.PORK_BUTT -> stringResource(R.string.cut_pork_butt)
    MeatCut.BEEF_RIBS -> stringResource(R.string.cut_beef_ribs)
    MeatCut.PORK_RIBS -> stringResource(R.string.cut_pork_ribs)
    MeatCut.TURKEY_BREAST -> stringResource(R.string.cut_turkey_breast)
    MeatCut.CHUCK_ROAST -> stringResource(R.string.cut_chuck_roast)
}

@Composable
private fun pitDisplayName(pit: PitType): String = when (pit) {
    PitType.OFFSET_STICK -> stringResource(R.string.pit_offset)
    PitType.PELLET -> stringResource(R.string.pit_pellet)
    PitType.KAMADO -> stringResource(R.string.pit_kamado)
    PitType.KETTLE_WSM -> stringResource(R.string.pit_kettle)
}

@Composable
private fun wrapDisplayName(wrap: WrapMethod): String = when (wrap) {
    WrapMethod.BUTCHER_PAPER -> stringResource(R.string.wrap_butcher_paper)
    WrapMethod.FOIL_CRUTCH -> stringResource(R.string.wrap_foil)
    WrapMethod.UNWRAPPED -> stringResource(R.string.wrap_unwrapped)
}

@Composable
private fun stageDisplayName(stage: CookStage): String = when (stage) {
    CookStage.FIRE_PIT -> stringResource(R.string.stage_fire_pit)
    CookStage.MEAT_ON -> stringResource(R.string.stage_meat_on)
    CookStage.STALL_WATCH -> stringResource(R.string.stage_stall_watch)
    CookStage.WRAPPED -> stringResource(R.string.stage_wrapped)
    CookStage.RESTING -> stringResource(R.string.stage_resting)
    CookStage.READY_TO_SERVE -> stringResource(R.string.stage_ready)
}
