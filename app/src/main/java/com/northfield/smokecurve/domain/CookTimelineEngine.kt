package com.northfield.smokecurve.domain

import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure-Kotlin backward-planned BBQ cook timeline engine modeling evaporative stall plateau,
 * butcher-paper/foil crutch slope acceleration, carryover rest, and dual-axis curve points.
 */
object CookTimelineEngine {

    private const val MIN_WEIGHT_LBS = 1.5
    private const val MAX_WEIGHT_LBS = 24.0
    private const val MIN_PIT_TEMP_F = 225
    private const val MAX_PIT_TEMP_F = 300
    private const val MIN_WRAP_TEMP_F = 150
    private const val MAX_WRAP_TEMP_F = 180
    private const val MIN_REST_MINUTES = 15
    private const val MAX_REST_MINUTES = 240
    private const val MS_PER_MINUTE = 60_000L

    private data class CurveModelConfig(
        val cut: MeatCut,
        val pitTempF: Double,
        val wrapEffectiveTemp: Double,
        val preStallMinutes: Int,
        val stallMinutes: Int,
        val postWrapMinutes: Int,
        val restMinutes: Int,
    )

    fun calculate(rawInput: CookPlanInput): CookPlanResult {
        val sanitized = rawInput.copy(
            weightLbs = rawInput.weightLbs.coerceIn(MIN_WEIGHT_LBS, MAX_WEIGHT_LBS),
            pitTempF = rawInput.pitTempF.coerceIn(MIN_PIT_TEMP_F, MAX_PIT_TEMP_F),
            wrapTempF = rawInput.wrapTempF.coerceIn(MIN_WRAP_TEMP_F, MAX_WRAP_TEMP_F),
            restMinutes = rawInput.restMinutes.coerceIn(MIN_REST_MINUTES, MAX_REST_MINUTES),
        )
        val cut = sanitized.cut
        val tempSpeedRatio = (250.0 - 165.0) / (sanitized.pitTempF.toDouble() - 165.0)
        val baseTotalCook = sanitized.weightLbs * cut.baseMinutesPerLbAt250F *
            tempSpeedRatio.pow(0.88) *
            sanitized.pitType.airflowFactor

        val preStallMinutes = max(25, (baseTotalCook * 0.36).roundToInt())
        val wrapFraction = (
            (sanitized.wrapTempF.toDouble() - cut.stallEntryTempF) /
                max(6.0, cut.stallExitTempF - cut.stallEntryTempF)
            ).coerceIn(0.15, 1.0)
        val stallPenalty = if (sanitized.wrapMethod == WrapMethod.UNWRAPPED) {
            1.15
        } else {
            1.0 - sanitized.wrapMethod.postWrapAcceleration * (1.0 - wrapFraction * 0.45)
        }
        val stallMinutes = max(20, (baseTotalCook * 0.34 * stallPenalty).roundToInt())
        val postWrapMinutes = max(
            25,
            (baseTotalCook * 0.30 * (1.0 - sanitized.wrapMethod.postWrapAcceleration)).roundToInt(),
        )

        val totalCookMinutes = preStallMinutes + stallMinutes + postWrapMinutes
        val preHeatMinutes = sanitized.pitType.preHeatMinutes
        val totalTimelineMinutes = preHeatMinutes + totalCookMinutes + sanitized.restMinutes

        val serveMillis = sanitized.serveEpochMillis
        val pullOffMillis = serveMillis - sanitized.restMinutes * MS_PER_MINUTE
        val wrapMillis = pullOffMillis - postWrapMinutes * MS_PER_MINUTE
        val stallEntryMillis = wrapMillis - stallMinutes * MS_PER_MINUTE
        val meatOnMillis = stallEntryMillis - preStallMinutes * MS_PER_MINUTE
        val firePitMillis = meatOnMillis - preHeatMinutes * MS_PER_MINUTE

        val wrapEffectiveTemp = if (sanitized.wrapMethod == WrapMethod.UNWRAPPED) {
            cut.stallExitTempF
        } else {
            sanitized.wrapTempF.toDouble().coerceIn(cut.stallEntryTempF + 2.0, cut.targetPullTempF - 8.0)
        }
        val curvePoints = buildCurvePoints(
            CurveModelConfig(
                cut = cut,
                pitTempF = sanitized.pitTempF.toDouble(),
                wrapEffectiveTemp = wrapEffectiveTemp,
                preStallMinutes = preStallMinutes,
                stallMinutes = stallMinutes,
                postWrapMinutes = postWrapMinutes,
                restMinutes = sanitized.restMinutes,
            ),
        )
        val milestones = buildMilestones(
            sanitized = sanitized,
            firePitMillis = firePitMillis,
            meatOnMillis = meatOnMillis,
            stallEntryMillis = stallEntryMillis,
            wrapMillis = wrapMillis,
            pullOffMillis = pullOffMillis,
            preHeatMinutes = preHeatMinutes,
            preStallMinutes = preStallMinutes,
            stallMinutes = stallMinutes,
            totalCookMinutes = totalCookMinutes,
            totalTimelineMinutes = totalTimelineMinutes,
        )

        return CookPlanResult(
            input = sanitized,
            preHeatMinutes = preHeatMinutes,
            preStallMinutes = preStallMinutes,
            stallMinutes = stallMinutes,
            postWrapMinutes = postWrapMinutes,
            restMinutes = sanitized.restMinutes,
            totalCookMinutes = totalCookMinutes,
            totalTimelineMinutes = totalTimelineMinutes,
            firePitMillis = firePitMillis,
            meatOnMillis = meatOnMillis,
            stallEntryMillis = stallEntryMillis,
            wrapMillis = wrapMillis,
            pullOffMillis = pullOffMillis,
            serveMillis = serveMillis,
            curvePoints = curvePoints,
            milestones = milestones,
        )
    }

    @Suppress("LongParameterList")
    private fun buildMilestones(
        sanitized: CookPlanInput,
        firePitMillis: Long,
        meatOnMillis: Long,
        stallEntryMillis: Long,
        wrapMillis: Long,
        pullOffMillis: Long,
        preHeatMinutes: Int,
        preStallMinutes: Int,
        stallMinutes: Int,
        totalCookMinutes: Int,
        totalTimelineMinutes: Int,
    ): List<CookMilestone> {
        val cut = sanitized.cut
        return listOf(
            CookMilestone(CookStage.FIRE_PIT, firePitMillis, 0, cut.startTempF.roundToInt()),
            CookMilestone(CookStage.MEAT_ON, meatOnMillis, preHeatMinutes, cut.startTempF.roundToInt()),
            CookMilestone(
                CookStage.STALL_WATCH,
                stallEntryMillis,
                preHeatMinutes + preStallMinutes,
                cut.stallEntryTempF.roundToInt(),
            ),
            CookMilestone(
                CookStage.WRAPPED,
                wrapMillis,
                preHeatMinutes + preStallMinutes + stallMinutes,
                sanitized.wrapTempF.coerceAtMost(cut.targetPullTempF.roundToInt() - 4),
            ),
            CookMilestone(
                CookStage.RESTING,
                pullOffMillis,
                preHeatMinutes + totalCookMinutes,
                cut.targetPullTempF.roundToInt(),
            ),
            CookMilestone(CookStage.READY_TO_SERVE, sanitized.serveEpochMillis, totalTimelineMinutes, 148),
        )
    }

    private fun buildCurvePoints(config: CurveModelConfig): List<CurvePoint> {
        val totalMinutes = config.preStallMinutes + config.stallMinutes +
            config.postWrapMinutes + config.restMinutes
        val step = 15
        val points = mutableListOf<CurvePoint>()
        var t = 0
        while (t <= totalMinutes) {
            points.add(sampleAtMinute(t, config))
            if (t == totalMinutes) break
            t = minOf(t + step, totalMinutes)
        }
        return points
    }

    private fun sampleAtMinute(minute: Int, config: CurveModelConfig): CurvePoint {
        val cut = config.cut
        val stallEnd = config.preStallMinutes + config.stallMinutes
        val cookEnd = stallEnd + config.postWrapMinutes
        return when {
            minute <= config.preStallMinutes -> {
                val p = (minute.toDouble() / config.preStallMinutes).coerceIn(0.0, 1.0)
                val eased = 1.0 - (1.0 - p).pow(1.45)
                val temp = cut.startTempF + (cut.stallEntryTempF - cut.startTempF) * eased
                CurvePoint(minute, temp, config.pitTempF, ThermalPhase.PRE_STALL)
            }
            minute <= stallEnd -> {
                val p = ((minute - config.preStallMinutes).toDouble() / config.stallMinutes).coerceIn(0.0, 1.0)
                val temp = cut.stallEntryTempF + (config.wrapEffectiveTemp - cut.stallEntryTempF) * p.pow(1.2)
                CurvePoint(minute, temp, config.pitTempF, ThermalPhase.STALL)
            }
            minute <= cookEnd -> {
                val p = ((minute - stallEnd).toDouble() / config.postWrapMinutes).coerceIn(0.0, 1.0)
                val temp = config.wrapEffectiveTemp + (cut.targetPullTempF - config.wrapEffectiveTemp) * p.pow(0.85)
                CurvePoint(minute, temp, config.pitTempF, ThermalPhase.POST_WRAP)
            }
            else -> {
                val p = ((minute - cookEnd).toDouble() / max(1, config.restMinutes)).coerceIn(0.0, 1.0)
                val temp = if (p < 0.2) {
                    cut.targetPullTempF + (2.0 * (p / 0.2))
                } else {
                    val coolP = (p - 0.2) / 0.8
                    (cut.targetPullTempF + 2.0) - ((cut.targetPullTempF + 2.0 - 150.0) * coolP)
                }
                CurvePoint(minute, temp, 155.0, ThermalPhase.REST)
            }
        }
    }

    fun fahrenheitToCelsius(tempF: Double): Double = (tempF - 32.0) * 5.0 / 9.0

    fun lbsToKg(lbs: Double): Double = lbs * 0.45359237
}
