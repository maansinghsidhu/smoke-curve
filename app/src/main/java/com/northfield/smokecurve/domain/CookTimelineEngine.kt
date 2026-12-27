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

    fun calculate(rawInput: CookPlanInput): CookPlanResult {
        val weightLbs = rawInput.weightLbs.coerceIn(MIN_WEIGHT_LBS, MAX_WEIGHT_LBS)
        val pitTempF = rawInput.pitTempF.coerceIn(MIN_PIT_TEMP_F, MAX_PIT_TEMP_F)
        val wrapTempF = rawInput.wrapTempF.coerceIn(MIN_WRAP_TEMP_F, MAX_WRAP_TEMP_F)
        val restMinutes = rawInput.restMinutes.coerceIn(MIN_REST_MINUTES, MAX_REST_MINUTES)
        val cut = rawInput.cut

        val sanitized = rawInput.copy(
            weightLbs = weightLbs,
            pitTempF = pitTempF,
            wrapTempF = wrapTempF,
            restMinutes = restMinutes,
        )

        val tempSpeedRatio = (250.0 - 165.0) / (pitTempF.toDouble() - 165.0)
        val baseTotalCook = weightLbs * cut.baseMinutesPerLbAt250F *
            tempSpeedRatio.pow(0.88) *
            sanitized.pitType.airflowFactor

        val preStallShare = 0.36
        val stallShare = 0.34
        val postWrapShare = 0.30

        val preStallMinutes = max(25, (baseTotalCook * preStallShare).roundToInt())

        // Wrapping earlier inside the stall trims evaporative cooling duration.
        val wrapFractionThroughStall = (
            (wrapTempF.toDouble() - cut.stallEntryTempF) /
                max(6.0, cut.stallExitTempF - cut.stallEntryTempF)
            ).coerceIn(0.15, 1.0)

        val stallPenalty = if (sanitized.wrapMethod == WrapMethod.UNWRAPPED) {
            1.15
        } else {
            1.0 - sanitized.wrapMethod.postWrapAcceleration * (1.0 - wrapFractionThroughStall * 0.45)
        }
        val stallMinutes = max(20, (baseTotalCook * stallShare * stallPenalty).roundToInt())

        val postWrapFactor = 1.0 - sanitized.wrapMethod.postWrapAcceleration
        val postWrapMinutes = max(25, (baseTotalCook * postWrapShare * postWrapFactor).roundToInt())

        val totalCookMinutes = preStallMinutes + stallMinutes + postWrapMinutes
        val preHeatMinutes = sanitized.pitType.preHeatMinutes
        val totalTimelineMinutes = preHeatMinutes + totalCookMinutes + restMinutes

        val serveMillis = sanitized.serveEpochMillis
        val pullOffMillis = serveMillis - restMinutes * MS_PER_MINUTE
        val wrapMillis = pullOffMillis - postWrapMinutes * MS_PER_MINUTE
        val stallEntryMillis = wrapMillis - stallMinutes * MS_PER_MINUTE
        val meatOnMillis = stallEntryMillis - preStallMinutes * MS_PER_MINUTE
        val firePitMillis = meatOnMillis - preHeatMinutes * MS_PER_MINUTE

        val curvePoints = buildCurvePoints(
            cut = cut,
            pitTempF = pitTempF.toDouble(),
            wrapTempF = wrapTempF.toDouble(),
            wrapMethod = sanitized.wrapMethod,
            preStallMinutes = preStallMinutes,
            stallMinutes = stallMinutes,
            postWrapMinutes = postWrapMinutes,
            restMinutes = restMinutes,
        )

        val milestones = listOf(
            CookMilestone(
                stage = CookStage.FIRE_PIT,
                epochMillis = firePitMillis,
                offsetFromStartMinutes = 0,
                targetInternalTempF = cut.startTempF.roundToInt(),
            ),
            CookMilestone(
                stage = CookStage.MEAT_ON,
                epochMillis = meatOnMillis,
                offsetFromStartMinutes = preHeatMinutes,
                targetInternalTempF = cut.startTempF.roundToInt(),
            ),
            CookMilestone(
                stage = CookStage.STALL_WATCH,
                epochMillis = stallEntryMillis,
                offsetFromStartMinutes = preHeatMinutes + preStallMinutes,
                targetInternalTempF = cut.stallEntryTempF.roundToInt(),
            ),
            CookMilestone(
                stage = CookStage.WRAPPED,
                epochMillis = wrapMillis,
                offsetFromStartMinutes = preHeatMinutes + preStallMinutes + stallMinutes,
                targetInternalTempF = wrapTempF.coerceAtMost(cut.targetPullTempF.roundToInt() - 4),
            ),
            CookMilestone(
                stage = CookStage.RESTING,
                epochMillis = pullOffMillis,
                offsetFromStartMinutes = preHeatMinutes + totalCookMinutes,
                targetInternalTempF = cut.targetPullTempF.roundToInt(),
            ),
            CookMilestone(
                stage = CookStage.READY_TO_SERVE,
                epochMillis = serveMillis,
                offsetFromStartMinutes = totalTimelineMinutes,
                targetInternalTempF = 148,
            ),
        )

        return CookPlanResult(
            input = sanitized,
            preHeatMinutes = preHeatMinutes,
            preStallMinutes = preStallMinutes,
            stallMinutes = stallMinutes,
            postWrapMinutes = postWrapMinutes,
            restMinutes = restMinutes,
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

    private fun buildCurvePoints(
        cut: MeatCut,
        pitTempF: Double,
        wrapTempF: Double,
        wrapMethod: WrapMethod,
        preStallMinutes: Int,
        stallMinutes: Int,
        postWrapMinutes: Int,
        restMinutes: Int,
    ): List<CurvePoint> {
        val totalMinutes = preStallMinutes + stallMinutes + postWrapMinutes + restMinutes
        val step = 15
        val points = mutableListOf<CurvePoint>()
        val wrapEffectiveTemp = if (wrapMethod == WrapMethod.UNWRAPPED) {
            cut.stallExitTempF
        } else {
            wrapTempF.coerceIn(cut.stallEntryTempF + 2.0, cut.targetPullTempF - 8.0)
        }

        var t = 0
        while (t <= totalMinutes) {
            val point = sampleAtMinute(
                minute = t,
                cut = cut,
                pitTempF = pitTempF,
                wrapEffectiveTemp = wrapEffectiveTemp,
                preStallMinutes = preStallMinutes,
                stallMinutes = stallMinutes,
                postWrapMinutes = postWrapMinutes,
                restMinutes = restMinutes,
            )
            points.add(point)
            if (t == totalMinutes) break
            t = minOf(t + step, totalMinutes)
        }
        return points
    }

    private fun sampleAtMinute(
        minute: Int,
        cut: MeatCut,
        pitTempF: Double,
        wrapEffectiveTemp: Double,
        preStallMinutes: Int,
        stallMinutes: Int,
        postWrapMinutes: Int,
        restMinutes: Int,
    ): CurvePoint {
        val stallEnd = preStallMinutes + stallMinutes
        val cookEnd = stallEnd + postWrapMinutes
        return when {
            minute <= preStallMinutes -> {
                val p = (minute.toDouble() / preStallMinutes).coerceIn(0.0, 1.0)
                val eased = 1.0 - (1.0 - p).pow(1.45)
                val temp = cut.startTempF + (cut.stallEntryTempF - cut.startTempF) * eased
                CurvePoint(minute, temp, pitTempF, ThermalPhase.PRE_STALL)
            }
            minute <= stallEnd -> {
                val p = ((minute - preStallMinutes).toDouble() / stallMinutes).coerceIn(0.0, 1.0)
                val temp = cut.stallEntryTempF + (wrapEffectiveTemp - cut.stallEntryTempF) * p.pow(1.2)
                CurvePoint(minute, temp, pitTempF, ThermalPhase.STALL)
            }
            minute <= cookEnd -> {
                val p = ((minute - stallEnd).toDouble() / postWrapMinutes).coerceIn(0.0, 1.0)
                val temp = wrapEffectiveTemp + (cut.targetPullTempF - wrapEffectiveTemp) * p.pow(0.85)
                CurvePoint(minute, temp, pitTempF, ThermalPhase.POST_WRAP)
            }
            else -> {
                val p = ((minute - cookEnd).toDouble() / max(1, restMinutes)).coerceIn(0.0, 1.0)
                // Brief +2F carryover peak followed by steady holding cooldown toward 150F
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
