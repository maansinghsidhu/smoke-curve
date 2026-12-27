package com.northfield.smokecurve.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.smokecurve.R
import com.northfield.smokecurve.domain.CureInput
import com.northfield.smokecurve.domain.CurePowderType
import com.northfield.smokecurve.domain.CureResult
import com.northfield.smokecurve.ui.theme.SafetyGreen
import com.northfield.smokecurve.ui.theme.SafetyGreenDark
import com.northfield.smokecurve.ui.theme.TabularTelemetryStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CureLabScreen(
    cureResult: CureResult,
    onUpdateInput: (CureInput) -> Unit,
    onSaveBatch: (String) -> Unit,
    onShareCureCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = stringResource(R.string.cure_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            text = stringResource(R.string.cure_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = cureResult.input.cureType == CurePowderType.PRAGUE_NO_1,
                onClick = { onUpdateInput(cureResult.input.copy(cureType = CurePowderType.PRAGUE_NO_1)) },
                label = { Text(stringResource(R.string.cure_type_1)) },
                modifier = Modifier.testTag("chip_cure_1"),
            )
            FilterChip(
                selected = cureResult.input.cureType == CurePowderType.PRAGUE_NO_2,
                onClick = { onUpdateInput(cureResult.input.copy(cureType = CurePowderType.PRAGUE_NO_2)) },
                label = { Text(stringResource(R.string.cure_type_2)) },
                modifier = Modifier.testTag("chip_cure_2"),
            )
        }
        CureReadoutCard(cureResult = cureResult)
        CureParameterFields(input = cureResult.input, onUpdateInput = onUpdateInput)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = { onSaveBatch("") }, modifier = Modifier.testTag("btn_save_cure_batch")) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.cure_btn_save))
            }
            OutlinedButton(onClick = onShareCureCsv, modifier = Modifier.testTag("btn_share_cure_csv")) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.cure_btn_csv))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CureParameterFields(
    input: CureInput,
    onUpdateInput: (CureInput) -> Unit,
) {
    var weightText by rememberSaveable {
        mutableStateOf(input.meatWeightGrams.toInt().toString())
    }
    var saltText by rememberSaveable { mutableStateOf(input.saltPercent.toString()) }
    var sugarText by rememberSaveable { mutableStateOf(input.sugarPercent.toString()) }
    var ppmText by rememberSaveable { mutableStateOf(input.targetNitritePpm.toString()) }
    var thicknessText by rememberSaveable { mutableStateOf(input.cutThicknessMm.toString()) }

    OutlinedTextField(
        value = weightText,
        onValueChange = { raw ->
            weightText = raw
            raw.toDoubleOrNull()?.let { onUpdateInput(input.copy(meatWeightGrams = it)) }
        },
        label = { Text(stringResource(R.string.cure_label_weight)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_cure_weight"),
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = saltText,
            onValueChange = { raw ->
                saltText = raw
                raw.toDoubleOrNull()?.let { onUpdateInput(input.copy(saltPercent = it)) }
            },
            label = { Text(stringResource(R.string.cure_label_salt)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_cure_salt"),
        )
        OutlinedTextField(
            value = sugarText,
            onValueChange = { raw ->
                sugarText = raw
                raw.toDoubleOrNull()?.let { onUpdateInput(input.copy(sugarPercent = it)) }
            },
            label = { Text(stringResource(R.string.cure_label_sugar)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_cure_sugar"),
        )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = ppmText,
            onValueChange = { raw ->
                ppmText = raw
                raw.toIntOrNull()?.let { onUpdateInput(input.copy(targetNitritePpm = it)) }
            },
            label = { Text(stringResource(R.string.cure_label_ppm)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_cure_ppm"),
        )
        OutlinedTextField(
            value = thicknessText,
            onValueChange = { raw ->
                thicknessText = raw
                raw.toIntOrNull()?.let { onUpdateInput(input.copy(cutThicknessMm = it)) }
            },
            label = { Text(stringResource(R.string.cure_label_thickness)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_cure_thickness"),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CureReadoutCard(cureResult: CureResult) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val safetyColor = if (cureResult.exceedsUsdaLimit) {
        MaterialTheme.colorScheme.error
    } else if (isDark) {
        SafetyGreenDark
    } else {
        SafetyGreen
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricReadout(
                    label = stringResource(R.string.cure_result_powder),
                    value = String.format(Locale.US, "%.2f g", cureResult.cureGrams),
                    valueTag = "txt_cure_powder_grams",
                    modifier = Modifier.weight(1f).widthIn(min = 112.dp),
                )
                MetricReadout(
                    label = stringResource(R.string.cure_result_salt),
                    value = String.format(Locale.US, "%.1f g", cureResult.saltGrams),
                    valueTag = "txt_cure_salt_grams",
                    modifier = Modifier.weight(1f).widthIn(min = 112.dp),
                )
                MetricReadout(
                    label = stringResource(R.string.cure_result_sugar),
                    value = String.format(Locale.US, "%.1f g", cureResult.sugarGrams),
                    valueTag = "txt_cure_sugar_grams",
                    modifier = Modifier.weight(1f).widthIn(min = 112.dp),
                )
                MetricReadout(
                    label = stringResource(R.string.cure_result_days),
                    value = "${cureResult.estimatedCureDays}d",
                    valueTag = "txt_cure_days",
                    modifier = Modifier.weight(1f).widthIn(min = 112.dp),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (cureResult.exceedsUsdaLimit) {
                        Icons.Default.Warning
                    } else {
                        Icons.Default.CheckCircle
                    },
                    contentDescription = null,
                    tint = safetyColor,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (cureResult.exceedsUsdaLimit) {
                        stringResource(R.string.cure_safety_clamped)
                    } else {
                        stringResource(R.string.cure_safety_ok, cureResult.effectiveNitritePpm)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = safetyColor,
                    modifier = Modifier.testTag("txt_cure_safety_status"),
                )
            }
        }
    }
}

@Composable
private fun MetricReadout(
    label: String,
    value: String,
    valueTag: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = TabularTelemetryStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag(valueTag),
        )
    }
}
