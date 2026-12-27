package com.northfield.smokecurve.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.smokecurve.R
import com.northfield.smokecurve.data.remote.BarkAiAdvice
import com.northfield.smokecurve.domain.PairingMatch
import com.northfield.smokecurve.domain.SmokeWoodProfile
import com.northfield.smokecurve.domain.WoodPairingMatrix
import com.northfield.smokecurve.domain.WoodProtein
import com.northfield.smokecurve.ui.theme.SafetyGreen
import com.northfield.smokecurve.ui.theme.TabularTelemetryStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WoodAndAiScreen(
    selectedProtein: WoodProtein,
    isProUnlocked: Boolean,
    aiPhotoUri: Uri?,
    aiTempText: String,
    aiHoursText: String,
    aiNotesText: String,
    aiLoading: Boolean,
    aiAdvice: BarkAiAdvice?,
    onSelectProtein: (WoodProtein) -> Unit,
    onPickPhoto: (Uri?) -> Unit,
    onUpdateAiFields: (String?, String?, String?) -> Unit,
    onRunAiAnalysis: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> onPickPhoto(uri) }

    val sortedWoods = WoodPairingMatrix.filterForProtein(selectedProtein)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AiBarkAdvisorCard(
            isProUnlocked = isProUnlocked,
            aiPhotoUri = aiPhotoUri,
            aiTempText = aiTempText,
            aiHoursText = aiHoursText,
            aiNotesText = aiNotesText,
            aiLoading = aiLoading,
            aiAdvice = aiAdvice,
            onPickPhotoClick = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onUpdateAiFields = onUpdateAiFields,
            onRunAiAnalysis = onRunAiAnalysis,
            onOpenPaywall = onOpenPaywall,
        )

        Text(
            text = stringResource(R.string.wood_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WoodProtein.entries.forEach { protein ->
                FilterChip(
                    selected = selectedProtein == protein,
                    onClick = { onSelectProtein(protein) },
                    label = { Text(proteinLabel(protein)) },
                    modifier = Modifier.testTag("chip_protein_${protein.name}"),
                )
            }
        }

        sortedWoods.forEach { wood ->
            WoodProfileCard(wood = wood, protein = selectedProtein)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AiBarkAdvisorCard(
    isProUnlocked: Boolean,
    aiPhotoUri: Uri?,
    aiTempText: String,
    aiHoursText: String,
    aiNotesText: String,
    aiLoading: Boolean,
    aiAdvice: BarkAiAdvice?,
    onPickPhotoClick: () -> Unit,
    onUpdateAiFields: (String?, String?, String?) -> Unit,
    onRunAiAnalysis: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ai_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.ai_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = aiTempText,
                    onValueChange = { onUpdateAiFields(it, null, null) },
                    label = { Text(stringResource(R.string.ai_current_temp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ai_temp"),
                )
                OutlinedTextField(
                    value = aiHoursText,
                    onValueChange = { onUpdateAiFields(null, it, null) },
                    label = { Text(stringResource(R.string.ai_hours_elapsed)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ai_hours"),
                )
            }

            OutlinedTextField(
                value = aiNotesText,
                onValueChange = { onUpdateAiFields(null, null, it) },
                label = { Text(stringResource(R.string.ai_notes_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_notes"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onPickPhotoClick,
                    modifier = Modifier.testTag("btn_pick_bark_photo"),
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (aiPhotoUri != null) {
                            stringResource(R.string.ai_photo_attached)
                        } else {
                            stringResource(R.string.ai_pick_photo)
                        },
                    )
                }

                if (isProUnlocked) {
                    Button(
                        onClick = onRunAiAnalysis,
                        enabled = !aiLoading,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_run_ai_analysis"),
                    ) {
                        if (aiLoading) {
                            CircularProgressIndicator(strokeWidth = 2.dp)
                        } else {
                            Text(stringResource(R.string.ai_run_analysis))
                        }
                    }
                } else {
                    Button(
                        onClick = onOpenPaywall,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_ai_unlock_pro"),
                    ) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.ai_unlock_pro))
                    }
                }
            }

            if (aiAdvice != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp),
                        )
                        .testTag("card_ai_result"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = aiAdvice.headline,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = if (aiAdvice.isLiveGemini) {
                                    stringResource(R.string.ai_badge_gemini)
                                } else {
                                    stringResource(R.string.ai_badge_offline)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.ai_metrics_fmt,
                                aiAdvice.remainingStallMinutes,
                                aiAdvice.barkHealthScore,
                            ),
                            style = TabularTelemetryStyle.copy(
                                fontSize = MaterialTheme.typography.labelMedium.fontSize,
                            ),
                        )
                        Text(
                            text = aiAdvice.wrapRecommendation,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = aiAdvice.rubSpritzAdjustment,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WoodProfileCard(
    wood: SmokeWoodProfile,
    protein: WoodProtein,
) {
    val match = wood.pairings[protein] ?: PairingMatch.BALANCED
    val matchColor = when (match) {
        PairingMatch.IDEAL -> SafetyGreen
        PairingMatch.BALANCED -> MaterialTheme.colorScheme.secondary
        PairingMatch.OVERPOWERING -> MaterialTheme.colorScheme.error
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = wood.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "${match.name} • ${stringResource(R.string.wood_intensity, wood.intensityLevel)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = matchColor,
                )
            }
            Text(
                text = wood.flavorProfile,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "${wood.burnRateNote} • ${wood.recommendedBlend}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun proteinLabel(protein: WoodProtein): String = when (protein) {
    WoodProtein.BRISKET -> stringResource(R.string.protein_brisket)
    WoodProtein.PORK -> stringResource(R.string.protein_pork)
    WoodProtein.RIBS -> stringResource(R.string.protein_ribs)
    WoodProtein.POULTRY -> stringResource(R.string.protein_poultry)
    WoodProtein.FISH -> stringResource(R.string.protein_fish)
}
