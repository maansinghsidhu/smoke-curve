package com.northfield.smokecurve.domain

import kotlinx.serialization.Serializable

enum class MeatCut(
    val defaultWeightLbs: Double,
    val startTempF: Double,
    val stallEntryTempF: Double,
    val stallExitTempF: Double,
    val targetPullTempF: Double,
    val baseMinutesPerLbAt250F: Double,
    val defaultRestMinutes: Int,
) {
    BRISKET(
        defaultWeightLbs = 12.0,
        startTempF = 42.0,
        stallEntryTempF = 155.0,
        stallExitTempF = 172.0,
        targetPullTempF = 203.0,
        baseMinutesPerLbAt250F = 72.0,
        defaultRestMinutes = 120,
    ),
    PORK_BUTT(
        defaultWeightLbs = 8.5,
        startTempF = 42.0,
        stallEntryTempF = 158.0,
        stallExitTempF = 174.0,
        targetPullTempF = 200.0,
        baseMinutesPerLbAt250F = 70.0,
        defaultRestMinutes = 60,
    ),
    BEEF_RIBS(
        defaultWeightLbs = 5.5,
        startTempF = 42.0,
        stallEntryTempF = 154.0,
        stallExitTempF = 170.0,
        targetPullTempF = 203.0,
        baseMinutesPerLbAt250F = 64.0,
        defaultRestMinutes = 45,
    ),
    PORK_RIBS(
        defaultWeightLbs = 3.2,
        startTempF = 42.0,
        stallEntryTempF = 156.0,
        stallExitTempF = 166.0,
        targetPullTempF = 196.0,
        baseMinutesPerLbAt250F = 92.0,
        defaultRestMinutes = 20,
    ),
    TURKEY_BREAST(
        defaultWeightLbs = 4.0,
        startTempF = 42.0,
        stallEntryTempF = 148.0,
        stallExitTempF = 152.0,
        targetPullTempF = 162.0,
        baseMinutesPerLbAt250F = 38.0,
        defaultRestMinutes = 25,
    ),
    CHUCK_ROAST(
        defaultWeightLbs = 4.0,
        startTempF = 42.0,
        stallEntryTempF = 152.0,
        stallExitTempF = 170.0,
        targetPullTempF = 202.0,
        baseMinutesPerLbAt250F = 78.0,
        defaultRestMinutes = 45,
    ),
}

enum class PitType(val airflowFactor: Double, val preHeatMinutes: Int) {
    OFFSET_STICK(airflowFactor = 0.94, preHeatMinutes = 45),
    PELLET(airflowFactor = 1.00, preHeatMinutes = 20),
    KAMADO(airflowFactor = 1.06, preHeatMinutes = 35),
    KETTLE_WSM(airflowFactor = 1.02, preHeatMinutes = 30),
}

enum class WrapMethod(val postWrapAcceleration: Double) {
    BUTCHER_PAPER(postWrapAcceleration = 0.22),
    FOIL_CRUTCH(postWrapAcceleration = 0.38),
    UNWRAPPED(postWrapAcceleration = 0.0),
}

enum class ThermalPhase {
    PRE_STALL,
    STALL,
    POST_WRAP,
    REST,
}

enum class CookStage {
    FIRE_PIT,
    MEAT_ON,
    STALL_WATCH,
    WRAPPED,
    RESTING,
    READY_TO_SERVE,
}

@Serializable
data class CookPlanInput(
    val cut: MeatCut = MeatCut.BRISKET,
    val weightLbs: Double = 12.0,
    val pitTempF: Int = 250,
    val wrapTempF: Int = 165,
    val wrapMethod: WrapMethod = WrapMethod.BUTCHER_PAPER,
    val pitType: PitType = PitType.OFFSET_STICK,
    val restMinutes: Int = 120,
    val serveEpochMillis: Long = 1_767_214_800_000L, // Default deterministic 18:00 local anchor
)

@Serializable
data class CurvePoint(
    val elapsedMinutes: Int,
    val internalTempF: Double,
    val pitTempF: Double,
    val phase: ThermalPhase,
)

@Serializable
data class CookMilestone(
    val stage: CookStage,
    val epochMillis: Long,
    val offsetFromStartMinutes: Int,
    val targetInternalTempF: Int,
)

@Serializable
data class CookPlanResult(
    val input: CookPlanInput,
    val preHeatMinutes: Int,
    val preStallMinutes: Int,
    val stallMinutes: Int,
    val postWrapMinutes: Int,
    val restMinutes: Int,
    val totalCookMinutes: Int,
    val totalTimelineMinutes: Int,
    val firePitMillis: Long,
    val meatOnMillis: Long,
    val stallEntryMillis: Long,
    val wrapMillis: Long,
    val pullOffMillis: Long,
    val serveMillis: Long,
    val curvePoints: List<CurvePoint>,
    val milestones: List<CookMilestone>,
)

@Serializable
data class ProbeCheckpoint(
    val id: String,
    val elapsedMinutes: Int,
    val internalTempF: Double,
    val pitTempF: Double,
    val note: String,
    val recordedAtMillis: Long,
)
