package com.northfield.smokecurve.domain

import kotlinx.serialization.Serializable
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

enum class CurePowderType(val nitriteFraction: Double, val minDryCureDays: Int) {
    PRAGUE_NO_1(nitriteFraction = 0.0625, minDryCureDays = 5),
    PRAGUE_NO_2(nitriteFraction = 0.0625, minDryCureDays = 14),
}

@Serializable
data class CureInput(
    // 5.0 lbs pork belly
    val meatWeightGrams: Double = 2268.0,
    val saltPercent: Double = 2.25,
    val sugarPercent: Double = 1.0,
    val targetNitritePpm: Int = 156,
    val cureType: CurePowderType = CurePowderType.PRAGUE_NO_1,
    val cutThicknessMm: Int = 45,
)

@Serializable
data class CureResult(
    val input: CureInput,
    val saltGrams: Double,
    val sugarGrams: Double,
    val cureGrams: Double,
    val effectiveNitritePpm: Int,
    val exceedsUsdaLimit: Boolean,
    val estimatedCureDays: Int,
    val cureTeaspoonsApprox: Double,
)

/**
 * Equilibrium cure calculator enforcing USDA 156 ppm sodium nitrite safety guardrail
 * (`Weight_g * 0.0025` at 156 ppm for 6.25% Cure #1 / Cure #2).
 */
object CureCalculator {

    const val USDA_MAX_NITRITE_PPM = 156
    private const val MIN_WEIGHT_G = 100.0
    private const val MAX_WEIGHT_G = 50_000.0
    private const val GRAMS_PER_TSP_CURE = 5.6

    fun calculate(raw: CureInput): CureResult {
        val weightG = raw.meatWeightGrams.coerceIn(MIN_WEIGHT_G, MAX_WEIGHT_G)
        val saltPct = raw.saltPercent.coerceIn(0.5, 4.0)
        val sugarPct = raw.sugarPercent.coerceIn(0.0, 4.0)
        val thicknessMm = raw.cutThicknessMm.coerceIn(10, 150)

        val exceedsLimit = raw.targetNitritePpm > USDA_MAX_NITRITE_PPM
        val effectivePpm = raw.targetNitritePpm.coerceIn(50, USDA_MAX_NITRITE_PPM)

        val saltGrams = weightG * (saltPct / 100.0)
        val sugarGrams = weightG * (sugarPct / 100.0)

        // At 156 ppm with 6.25% NaNO2: Weight_g * 0.0025 matches USDA equilibrium target.
        val cureGrams = if (effectivePpm == USDA_MAX_NITRITE_PPM) {
            weightG * 0.0025
        } else {
            (weightG * effectivePpm / 1_000_000.0) / raw.cureType.nitriteFraction
        }

        val thicknessInches = thicknessMm / 25.4
        val daysByThickness = ceil(thicknessInches * 3.5 + 2.0).roundToInt()
        val estimatedCureDays = max(raw.cureType.minDryCureDays, daysByThickness)

        return CureResult(
            input = raw.copy(
                meatWeightGrams = weightG,
                saltPercent = saltPct,
                sugarPercent = sugarPct,
                cutThicknessMm = thicknessMm,
            ),
            saltGrams = saltGrams,
            sugarGrams = sugarGrams,
            cureGrams = cureGrams,
            effectiveNitritePpm = effectivePpm,
            exceedsUsdaLimit = exceedsLimit,
            estimatedCureDays = estimatedCureDays,
            cureTeaspoonsApprox = cureGrams / GRAMS_PER_TSP_CURE,
        )
    }
}
