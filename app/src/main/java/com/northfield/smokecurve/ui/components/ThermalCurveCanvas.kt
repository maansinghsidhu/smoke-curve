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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.northfield.smokecurve.R
import com.northfield.smokecurve.domain.CookPlanResult
import com.northfield.smokecurve.domain.CookTimelineEngine
import com.northfield.smokecurve.domain.ProbeCheckpoint
import com.northfield.smokecurve.ui.theme.StallZoneTintDark
import com.northfield.smokecurve.ui.theme.StallZoneTintLight
import com.northfield.smokecurve.ui.theme.TabularTelemetryStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class DragHandleTarget {
    NONE,
    PIT_TEMP,
    WRAP_TEMP,
}

private data class CanvasGeometry(
    val padL: Float = 44f,
    val padR: Float = 44f,
    val padT: Float = 18f,
    val padB: Float = 26f,
    val plotW: Float = 1f,
    val plotH: Float = 1f,
)

private data class CurvePalette(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val outlineVariant: Color,
    val onSurfaceVariant: Color,
    val stallTint: Color,
)

@Composable
fun ThermalCurveCard(
    plan: CookPlanResult,
    probeLogs: List<ProbeCheckpoint>,
    useCelsius: Boolean,
    onPitTempChange: (Int) -> Unit,
    onWrapTempChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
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
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.curve_drag_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            ThermalCurvePlotBox(
                plan = plan,
                probeLogs = probeLogs,
                useCelsius = useCelsius,
                onPitTempChange = onPitTempChange,
                onWrapTempChange = onWrapTempChange,
            )
            Spacer(modifier = Modifier.height(10.dp))
            ThermalCurveSteppers(
                plan = plan,
                useCelsius = useCelsius,
                onPitTempChange = onPitTempChange,
                onWrapTempChange = onWrapTempChange,
            )
        }
    }
}

@Composable
private fun ThermalCurvePlotBox(
    plan: CookPlanResult,
    probeLogs: List<ProbeCheckpoint>,
    useCelsius: Boolean,
    onPitTempChange: (Int) -> Unit,
    onWrapTempChange: (Int) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val darkTheme = isSystemInDarkTheme()
    val currentPlan by rememberUpdatedState(plan)
    val latestPitCallback by rememberUpdatedState(onPitTempChange)
    val latestWrapCallback by rememberUpdatedState(onWrapTempChange)
    var activeHandle by remember { mutableStateOf(DragHandleTarget.NONE) }

    val palette = CurvePalette(
        primary = MaterialTheme.colorScheme.primary,
        secondary = MaterialTheme.colorScheme.secondary,
        tertiary = MaterialTheme.colorScheme.tertiary,
        outlineVariant = MaterialTheme.colorScheme.outlineVariant,
        onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant,
        stallTint = if (darkTheme) StallZoneTintDark else StallZoneTintLight,
    )
    val canvasCd = stringResource(
        R.string.cd_thermal_curve,
        formatTempValue(plan.input.pitTempF, useCelsius),
        formatTempValue(plan.input.wrapTempF, useCelsius),
    )

    val density = LocalDensity.current
    val fontScale = density.fontScale.coerceAtLeast(1f)
    val baseGeom = with(density) {
        CanvasGeometry(
            padL = (26.dp * fontScale).toPx(),
            padR = (26.dp * fontScale).toPx(),
            padT = 10.dp.toPx(),
            padB = (16.dp * fontScale).toPx(),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .border(1.dp, palette.outlineVariant, RoundedCornerShape(12.dp))
            .padding(8.dp),
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .testTag("thermal_curve_canvas")
                .semantics { contentDescription = canvasCd }
                .pointerInput(baseGeom) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            activeHandle = pickClosestHandle(
                                offset = offset,
                                plan = currentPlan,
                                base = baseGeom,
                                width = size.width.toFloat(),
                                height = size.height.toFloat(),
                            )
                        },
                        onDragEnd = { activeHandle = DragHandleTarget.NONE },
                        onDragCancel = { activeHandle = DragHandleTarget.NONE },
                        onDrag = { change, _ ->
                            change.consume()
                            val adjusted = computeDragValue(
                                posY = change.position.y,
                                base = baseGeom,
                                height = size.height.toFloat(),
                                activeHandle = activeHandle,
                                currentPlan = currentPlan,
                            )
                            if (adjusted != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (activeHandle == DragHandleTarget.PIT_TEMP) {
                                    latestPitCallback(adjusted)
                                } else {
                                    latestWrapCallback(adjusted)
                                }
                            }
                        },
                    )
                },
        ) {
            val geom = baseGeom.copy(
                plotW = (size.width - baseGeom.padL - baseGeom.padR).coerceAtLeast(1f),
                plotH = (size.height - baseGeom.padT - baseGeom.padB).coerceAtLeast(1f),
            )
            drawThermalGrid(geom, plan, useCelsius, palette, textMeasurer)
            drawThermalPathAndLogs(geom, plan, probeLogs, palette)
            drawThermalHandles(geom, plan, activeHandle, palette, textMeasurer)
        }
    }
}

private fun pickClosestHandle(
    offset: Offset,
    plan: CookPlanResult,
    base: CanvasGeometry,
    width: Float,
    height: Float,
): DragHandleTarget {
    val plotW = (width - base.padL - base.padR).coerceAtLeast(1f)
    val plotH = (height - base.padT - base.padB).coerceAtLeast(1f)
    val pitY = pitTempToY(plan.input.pitTempF, base.padT, plotH)
    val pitX = base.padL + plotW * 0.86f
    val totalMin = plan.curvePoints.lastOrNull()?.elapsedMinutes?.coerceAtLeast(1) ?: 1
    val wrapMin = plan.preStallMinutes + plan.stallMinutes
    val wrapX = base.padL + (wrapMin.toFloat() / totalMin) * plotW
    val wrapY = internalTempToY(plan.input.wrapTempF.toFloat(), base.padT, plotH)
    val dPit = abs(offset.y - pitY) + abs(offset.x - pitX) * 0.4f
    val dWrap = abs(offset.y - wrapY) + abs(offset.x - wrapX) * 0.6f
    return if (dPit < dWrap && dPit < 110f) DragHandleTarget.PIT_TEMP else DragHandleTarget.WRAP_TEMP
}

private fun computeDragValue(
    posY: Float,
    base: CanvasGeometry,
    height: Float,
    activeHandle: DragHandleTarget,
    currentPlan: CookPlanResult,
): Int? {
    val plotH = (height - base.padT - base.padB).coerceAtLeast(1f)
    val normY = (1f - ((posY - base.padT) / plotH)).coerceIn(0f, 1f)
    return when (activeHandle) {
        DragHandleTarget.PIT_TEMP -> {
            val snapped = (((200f + normY * 125f).roundToInt() + 2) / 5) * 5
            val clamped = snapped.coerceIn(225, 300)
            clamped.takeIf { it != currentPlan.input.pitTempF }
        }
        DragHandleTarget.WRAP_TEMP -> {
            val snapped = (((40f + normY * 180f).roundToInt() + 1) / 2) * 2
            val clamped = snapped.coerceIn(150, 180)
            clamped.takeIf { it != currentPlan.input.wrapTempF }
        }
        DragHandleTarget.NONE -> null
    }
}

private fun DrawScope.drawThermalGrid(
    geom: CanvasGeometry,
    plan: CookPlanResult,
    useCelsius: Boolean,
    palette: CurvePalette,
    measurer: TextMeasurer,
) {
    val stallTopY = internalTempToY(175f, geom.padT, geom.plotH)
    val stallBottomY = internalTempToY(150f, geom.padT, geom.plotH)
    drawRect(
        color = palette.stallTint,
        topLeft = Offset(geom.padL, stallTopY),
        size = Size(geom.plotW, (stallBottomY - stallTopY).coerceAtLeast(2f)),
    )
    listOf(50, 100, 150, 200).forEach { tempF ->
        val gy = internalTempToY(tempF.toFloat(), geom.padT, geom.plotH)
        drawLine(
            color = palette.outlineVariant,
            start = Offset(geom.padL, gy),
            end = Offset(geom.padL + geom.plotW, gy),
            strokeWidth = 1f,
        )
        drawAxisLabel(measurer, formatShortTemp(tempF, useCelsius), 2f, gy - 14f, palette.onSurfaceVariant)
    }
    val pitY = pitTempToY(plan.input.pitTempF, geom.padT, geom.plotH)
    drawLine(
        color = palette.secondary,
        start = Offset(geom.padL, pitY),
        end = Offset(geom.padL + geom.plotW, pitY),
        strokeWidth = 3f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f),
    )
    drawAxisLabel(
        measurer,
        formatShortTemp(plan.input.pitTempF, useCelsius),
        geom.padL + geom.plotW + 6f,
        pitY - 14f,
        palette.secondary,
    )
}

private fun DrawScope.drawThermalPathAndLogs(
    geom: CanvasGeometry,
    plan: CookPlanResult,
    probeLogs: List<ProbeCheckpoint>,
    palette: CurvePalette,
) {
    val points = plan.curvePoints
    if (points.size < 2) return
    val totalMin = points.last().elapsedMinutes.coerceAtLeast(1).toFloat()
    val curvePath = Path()
    val fillPath = Path()

    points.forEachIndexed { idx, pt ->
        val x = geom.padL + (pt.elapsedMinutes / totalMin) * geom.plotW
        val y = internalTempToY(pt.internalTempF.toFloat(), geom.padT, geom.plotH)
        if (idx == 0) {
            curvePath.moveTo(x, y)
            fillPath.moveTo(x, geom.padT + geom.plotH)
            fillPath.lineTo(x, y)
        } else {
            curvePath.lineTo(x, y)
            fillPath.lineTo(x, y)
        }
        if (idx == points.lastIndex) {
            fillPath.lineTo(x, geom.padT + geom.plotH)
            fillPath.close()
        }
    }

    drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
            colors = listOf(palette.primary.copy(alpha = 0.22f), Color.Transparent),
            startY = geom.padT,
            endY = geom.padT + geom.plotH,
        ),
    )
    drawPath(
        path = curvePath,
        color = palette.primary,
        style = Stroke(width = 5f, cap = StrokeCap.Round),
    )

    probeLogs.forEach { log ->
        val px = geom.padL + (log.elapsedMinutes.toFloat() / totalMin).coerceIn(0f, 1f) * geom.plotW
        val py = internalTempToY(log.internalTempF.toFloat(), geom.padT, geom.plotH)
        drawCircle(color = palette.tertiary, radius = 8f, center = Offset(px, py))
        drawCircle(color = Color.White, radius = 3.5f, center = Offset(px, py))
    }
}

private fun DrawScope.drawThermalHandles(
    geom: CanvasGeometry,
    plan: CookPlanResult,
    activeHandle: DragHandleTarget,
    palette: CurvePalette,
    measurer: TextMeasurer,
) {
    val points = plan.curvePoints
    if (points.size >= 2) {
        val totalMin = points.last().elapsedMinutes.coerceAtLeast(1).toFloat()
        val wrapMin = plan.preStallMinutes + plan.stallMinutes
        val wrapX = geom.padL + (wrapMin.toFloat() / totalMin).coerceIn(0f, 1f) * geom.plotW
        val wrapY = internalTempToY(plan.input.wrapTempF.toFloat(), geom.padT, geom.plotH)
        val wrapHalo = if (activeHandle == DragHandleTarget.WRAP_TEMP) 22f else 17f
        drawCircle(color = palette.primary.copy(alpha = 0.24f), radius = wrapHalo, center = Offset(wrapX, wrapY))
        drawCircle(color = palette.primary, radius = 10f, center = Offset(wrapX, wrapY))
        drawCircle(color = Color.White, radius = 4f, center = Offset(wrapX, wrapY))
    }

    val pitY = pitTempToY(plan.input.pitTempF, geom.padT, geom.plotH)
    val pitHandleX = geom.padL + geom.plotW * 0.86f
    val pitHalo = if (activeHandle == DragHandleTarget.PIT_TEMP) 22f else 17f
    drawCircle(color = palette.secondary.copy(alpha = 0.24f), radius = pitHalo, center = Offset(pitHandleX, pitY))
    drawCircle(color = palette.secondary, radius = 10f, center = Offset(pitHandleX, pitY))
    drawCircle(color = Color.White, radius = 4f, center = Offset(pitHandleX, pitY))

    val totalHrs = (plan.totalCookMinutes + plan.restMinutes) / 60f
    drawAxisLabel(measurer, "0h", geom.padL, geom.padT + geom.plotH + 4f, palette.onSurfaceVariant)
    drawAxisLabel(
        measurer,
        String.format(Locale.US, "%.1fh", totalHrs),
        geom.padL + geom.plotW - 36f,
        geom.padT + geom.plotH + 4f,
        palette.onSurfaceVariant,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThermalCurveSteppers(
    plan: CookPlanResult,
    useCelsius: Boolean,
    onPitTempChange: (Int) -> Unit,
    onWrapTempChange: (Int) -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val minChipWidth = (172 * fontScale).dp
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        InstrumentStepperChip(
            label = stringResource(R.string.label_pit_temp),
            valueText = formatTempValue(plan.input.pitTempF, useCelsius),
            accentColor = MaterialTheme.colorScheme.secondary,
            minusTag = "btn_pit_temp_minus",
            plusTag = "btn_pit_temp_plus",
            valueTag = "txt_pit_temp_value",
            onMinus = { onPitTempChange((plan.input.pitTempF - 5).coerceIn(225, 300)) },
            onPlus = { onPitTempChange((plan.input.pitTempF + 5).coerceIn(225, 300)) },
            modifier = Modifier.weight(1f, fill = true).widthIn(min = minChipWidth),
        )
        InstrumentStepperChip(
            label = stringResource(R.string.label_wrap_temp),
            valueText = formatTempValue(plan.input.wrapTempF, useCelsius),
            accentColor = MaterialTheme.colorScheme.primary,
            minusTag = "btn_wrap_temp_minus",
            plusTag = "btn_wrap_temp_plus",
            valueTag = "txt_wrap_temp_value",
            onMinus = { onWrapTempChange((plan.input.wrapTempF - 2).coerceIn(150, 180)) },
            onPlus = { onWrapTempChange((plan.input.wrapTempF + 2).coerceIn(150, 180)) },
            modifier = Modifier.weight(1f, fill = true).widthIn(min = minChipWidth),
        )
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
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FilledTonalIconButton(onClick = onMinus, modifier = Modifier.testTag(minusTag)) {
                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.cd_decrease, label))
            }
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = valueText,
                    style = TabularTelemetryStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                    color = accentColor,
                    modifier = Modifier.testTag(valueTag),
                )
            }
            FilledTonalIconButton(onClick = onPlus, modifier = Modifier.testTag(plusTag)) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_increase, label))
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

private fun DrawScope.drawAxisLabel(
    measurer: TextMeasurer,
    text: String,
    x: Float,
    y: Float,
    color: Color,
) {
    val measured = measurer.measure(
        text = text,
        style = TabularTelemetryStyle.copy(fontSize = TextUnit(10f, TextUnitType.Sp)),
    )
    drawText(
        textLayoutResult = measured,
        color = color,
        topLeft = Offset(x.coerceAtLeast(0f), y.coerceIn(0f, size.height - measured.size.height)),
    )
}

fun formatTempValue(tempF: Int, useCelsius: Boolean): String {
    return if (useCelsius) {
        "${CookTimelineEngine.fahrenheitToCelsius(tempF.toDouble()).roundToInt()}°C"
    } else {
        "$tempF°F"
    }
}

private fun formatShortTemp(tempF: Int, useCelsius: Boolean): String {
    return if (useCelsius) {
        "${CookTimelineEngine.fahrenheitToCelsius(tempF.toDouble()).roundToInt()}°"
    } else {
        "$tempF°"
    }
}
