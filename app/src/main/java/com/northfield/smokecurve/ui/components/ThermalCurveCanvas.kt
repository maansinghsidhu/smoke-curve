package com.northfield.smokecurve.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.northfield.smokecurve.R
import com.northfield.smokecurve.domain.CookPlanResult
import com.northfield.smokecurve.domain.CookTimelineEngine
import com.northfield.smokecurve.domain.ProbeCheckpoint
import com.northfield.smokecurve.domain.ThermalPhase
import com.northfield.smokecurve.ui.theme.StallZoneTintDark
import com.northfield.smokecurve.ui.theme.StallZoneTintLight
import com.northfield.smokecurve.ui.theme.TabularTelemetryStyle
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class DragHandleTarget {
    NONE,
    PIT_TEMP,
    WRAP_TEMP,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThermalCurveCard(
    plan: CookPlanResult,
    probeLogs: List<ProbeCheckpoint>,
    useCelsius: Boolean,
    onPitTempChange: (Int) -> Unit,
    onWrapTempChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val darkTheme = isSystemInDarkTheme()

    val currentPlan by rememberUpdatedState(plan)
    val latestPitCallback by rememberUpdatedState(onPitTempChange)
    val latestWrapCallback by rememberUpdatedState(onWrapTempChange)
    var activeHandle by remember { mutableStateOf(DragHandleTarget.NONE) }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surfaceContainer = MaterialTheme.colorScheme.surfaceContainerLow
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val stallTint = if (darkTheme) StallZoneTintDark else StallZoneTintLight

    val canvasCd = stringResource(
        R.string.cd_thermal_curve,
        formatTempValue(plan.input.pitTempF, useCelsius),
        formatTempValue(plan.input.wrapTempF, useCelsius),
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = surfaceContainer,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, outlineVariant, RoundedCornerShape(18.dp))
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.curve_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = onSurface,
                )
                Text(
                    text = stringResource(R.string.curve_drag_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .border(1.dp, outlineVariant, RoundedCornerShape(12.dp))
                    .padding(8.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .testTag("thermal_curve_canvas")
                        .semantics { contentDescription = canvasCd }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val c = currentPlan
                                    val w = size.width.toFloat()
                                    val h = size.height.toFloat()
                                    val padL = 44f
                                    val padR = 44f
                                    val padT = 18f
                                    val padB = 26f
                                    val plotW = (w - padL - padR).coerceAtLeast(1f)
                                    val plotH = (h - padT - padB).coerceAtLeast(1f)

                                    val pitY = pitTempToY(c.input.pitTempF, padT, plotH)
                                    val pitX = padL + plotW * 0.86f

                                    val totalMin = c.curvePoints.lastOrNull()?.elapsedMinutes?.coerceAtLeast(1) ?: 1
                                    val wrapMin = c.preStallMinutes + c.stallMinutes
                                    val wrapX = padL + (wrapMin.toFloat() / totalMin) * plotW
                                    val wrapY = internalTempToY(c.input.wrapTempF.toFloat(), padT, plotH)

                                    val dPit = abs(offset.y - pitY) + abs(offset.x - pitX) * 0.4f
                                    val dWrap = abs(offset.y - wrapY) + abs(offset.x - wrapX) * 0.6f
                                    activeHandle = if (dPit < dWrap && dPit < 110f) {
                                        DragHandleTarget.PIT_TEMP
                                    } else {
                                        DragHandleTarget.WRAP_TEMP
                                    }
                                },
                                onDragEnd = { activeHandle = DragHandleTarget.NONE },
                                onDragCancel = { activeHandle = DragHandleTarget.NONE },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val h = size.height.toFloat()
                                    val padT = 18f
                                    val padB = 26f
                                    val plotH = (h - padT - padB).coerceAtLeast(1f)
                                    val normY = (1f - ((change.position.y - padT) / plotH)).coerceIn(0f, 1f)

                                    when (activeHandle) {
                                        DragHandleTarget.PIT_TEMP -> {
                                            val rawPit = (200f + normY * 125f).roundToInt()
                                            val snapped = ((rawPit + 2) / 5) * 5
                                            val clamped = snapped.coerceIn(225, 300)
                                            if (clamped != currentPlan.input.pitTempF) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                latestPitCallback(clamped)
                                            }
                                        }
                                        DragHandleTarget.WRAP_TEMP -> {
                                            val rawWrap = (40f + normY * 180f).roundToInt()
                                            val snapped = ((rawWrap + 1) / 2) * 2
                                            val clamped = snapped.coerceIn(150, 180)
                                            if (clamped != currentPlan.input.wrapTempF) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                latestWrapCallback(clamped)
                                            }
                                        }
                                        DragHandleTarget.NONE -> Unit
                                    }
                                },
                            )
                        },
                ) {
                    val padL = 44f
                    val padR = 44f
                    val padT = 18f
                    val padB = 26f
                    val plotW = (size.width - padL - padR).coerceAtLeast(1f)
                    val plotH = (size.height - padT - padB).coerceAtLeast(1f)

                    // Evaporative stall plateau band (150F - 175F)
                    val stallTopY = internalTempToY(175f, padT, plotH)
                    val stallBottomY = internalTempToY(150f, padT, plotH)
                    drawRect(
                        color = stallTint,
                        topLeft = Offset(padL, stallTopY),
                        size = Size(plotW, (stallBottomY - stallTopY).coerceAtLeast(2f)),
                    )

                    // Grid lines
                    listOf(50, 100, 150, 200).forEach { tempF ->
                        val gy = internalTempToY(tempF.toFloat(), padT, plotH)
                        drawLine(
                            color = outlineVariant,
                            start = Offset(padL, gy),
                            end = Offset(padL + plotW, gy),
                            strokeWidth = 1f,
                        )
                        drawAxisLabel(
                            measurer = textMeasurer,
                            text = formatShortTemp(tempF, useCelsius),
                            x = 2f,
                            y = gy - 14f,
                            color = onSurfaceVariant,
                        )
                    }

                    // Pit target horizontal dashed line
                    val pitY = pitTempToY(plan.input.pitTempF, padT, plotH)
                    drawLine(
                        color = secondary,
                        start = Offset(padL, pitY),
                        end = Offset(padL + plotW, pitY),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f),
                    )
                    drawAxisLabel(
                        measurer = textMeasurer,
                        text = formatShortTemp(plan.input.pitTempF, useCelsius),
                        x = padL + plotW + 6f,
                        y = pitY - 14f,
                        color = secondary,
                    )

                    // Thermal internal curve path
                    val points = plan.curvePoints
                    if (points.size >= 2) {
                        val totalMin = points.last().elapsedMinutes.coerceAtLeast(1).toFloat()
                        val curvePath = Path()
                        val fillPath = Path()

                        points.forEachIndexed { idx, pt ->
                            val x = padL + (pt.elapsedMinutes / totalMin) * plotW
                            val y = internalTempToY(pt.internalTempF.toFloat(), padT, plotH)
                            if (idx == 0) {
                                curvePath.moveTo(x, y)
                                fillPath.moveTo(x, padT + plotH)
                                fillPath.lineTo(x, y)
                            } else {
                                curvePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                            if (idx == points.lastIndex) {
                                fillPath.lineTo(x, padT + plotH)
                                fillPath.close()
                            }
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(primary.copy(alpha = 0.22f), Color.Transparent),
                                startY = padT,
                                endY = padT + plotH,
                            ),
                        )

                        drawPath(
                            path = curvePath,
                            color = primary,
                            style = Stroke(width = 5f, cap = StrokeCap.Round),
                        )

                        // Manual probe log dots
                        probeLogs.forEach { log ->
                            val px = padL + (log.elapsedMinutes.toFloat() / totalMin).coerceIn(0f, 1f) * plotW
                            val py = internalTempToY(log.internalTempF.toFloat(), padT, plotH)
                            drawCircle(color = tertiary, radius = 8f, center = Offset(px, py))
                            drawCircle(color = Color.White, radius = 3.5f, center = Offset(px, py))
                        }

                        // Wrap handle node
                        val wrapMin = plan.preStallMinutes + plan.stallMinutes
                        val wrapX = padL + (wrapMin.toFloat() / totalMin).coerceIn(0f, 1f) * plotW
                        val wrapY = internalTempToY(plan.input.wrapTempF.toFloat(), padT, plotH)
                        drawCircle(
                            color = primary.copy(alpha = 0.24f),
                            radius = if (activeHandle == DragHandleTarget.WRAP_TEMP) 22f else 17f,
                            center = Offset(wrapX, wrapY),
                        )
                        drawCircle(color = primary, radius = 10f, center = Offset(wrapX, wrapY))
                        drawCircle(color = Color.White, radius = 4f, center = Offset(wrapX, wrapY))
                    }

                    // Pit handle node
                    val pitHandleX = padL + plotW * 0.86f
                    drawCircle(
                        color = secondary.copy(alpha = 0.24f),
                        radius = if (activeHandle == DragHandleTarget.PIT_TEMP) 22f else 17f,
                        center = Offset(pitHandleX, pitY),
                    )
                    drawCircle(color = secondary, radius = 10f, center = Offset(pitHandleX, pitY))
                    drawCircle(color = Color.White, radius = 4f, center = Offset(pitHandleX, pitY))

                    // Phase legend at bottom
                    val totalHrs = (plan.totalCookMinutes + plan.restMinutes) / 60f
                    drawAxisLabel(
                        measurer = textMeasurer,
                        text = "0h",
                        x = padL,
                        y = padT + plotH + 4f,
                        color = onSurfaceVariant,
                    )
                    drawAxisLabel(
                        measurer = textMeasurer,
                        text = String.format("%.1fh", totalHrs),
                        x = padL + plotW - 36f,
                        y = padT + plotH + 4f,
                        color = onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Accessible tactile steppers synchronized with canvas handles
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InstrumentStepperChip(
                    label = stringResource(R.string.label_pit_temp),
                    valueText = formatTempValue(plan.input.pitTempF, useCelsius),
                    accentColor = secondary,
                    minusTag = "btn_pit_temp_minus",
                    plusTag = "btn_pit_temp_plus",
                    valueTag = "txt_pit_temp_value",
                    onMinus = { onPitTempChange((plan.input.pitTempF - 5).coerceIn(225, 300)) },
                    onPlus = { onPitTempChange((plan.input.pitTempF + 5).coerceIn(225, 300)) },
                    modifier = Modifier.weight(1f, fill = true),
                )
                InstrumentStepperChip(
                    label = stringResource(R.string.label_wrap_temp),
                    valueText = formatTempValue(plan.input.wrapTempF, useCelsius),
                    accentColor = primary,
                    minusTag = "btn_wrap_temp_minus",
                    plusTag = "btn_wrap_temp_plus",
                    valueTag = "txt_wrap_temp_value",
                    onMinus = { onWrapTempChange((plan.input.wrapTempF - 2).coerceIn(150, 180)) },
                    onPlus = { onWrapTempChange((plan.input.wrapTempF + 2).coerceIn(150, 180)) },
                    modifier = Modifier.weight(1f, fill = true),
                )
            }
        }
    }
}

@Composable
private fun InstrumentStepperChip(
    label: String,
    valueText: String,
    accentColor: Color,
    minusTag: String,
    plusTag: String,
    valueTag: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FilledTonalIconButton(
                onClick = onMinus,
                modifier = Modifier.testTag(minusTag),
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = stringResource(R.string.cd_decrease, label),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = valueText,
                    style = TabularTelemetryStyle.copy(
                        fontSize = MaterialTheme.typography.titleMedium.fontSize,
                    ),
                    color = accentColor,
                    modifier = Modifier.testTag(valueTag),
                )
            }
            FilledTonalIconButton(
                onClick = onPlus,
                modifier = Modifier.testTag(plusTag),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_increase, label),
                )
            }
        }
    }
}

private fun internalTempToY(tempF: Float, padT: Float, plotH: Float): Float {
    val norm = ((tempF - 40f) / 180f).coerceIn(0f, 1f)
    return padT + (1f - norm) * plotH
}

private fun pitTempToY(pitTempF: Int, padT: Float, plotH: Float): Float {
    val norm = ((pitTempF - 200f) / 125f).coerceIn(0f, 1f)
    return padT + (1f - norm) * plotH
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAxisLabel(
    measurer: TextMeasurer,
    text: String,
    x: Float,
    y: Float,
    color: Color,
) {
    val measured = measurer.measure(
        text = text,
        style = TabularTelemetryStyle.copy(
            fontSize = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp),
        ),
    )
    drawText(
        textLayoutResult = measured,
        color = color,
        topLeft = Offset(x.coerceAtLeast(0f), y.coerceIn(0f, size.height - measured.size.height)),
    )
}

fun formatTempValue(tempF: Int, useCelsius: Boolean): String {
    return if (useCelsius) {
        val c = CookTimelineEngine.fahrenheitToCelsius(tempF.toDouble()).roundToInt()
        "${c}°C"
    } else {
        "${tempF}°F"
    }
}

private fun formatShortTemp(tempF: Int, useCelsius: Boolean): String {
    return if (useCelsius) {
        "${CookTimelineEngine.fahrenheitToCelsius(tempF.toDouble()).roundToInt()}°"
    } else {
        "${tempF}°"
    }
}

@Suppress("unused")
private fun phaseLabel(phase: ThermalPhase): String = phase.name
