package com.northfield.smokecurve.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CookTimelineEngineTest {

    @Test
    fun `backward planning produces strictly ordered milestones`() {
        val result = CookTimelineEngine.calculate(
            CookPlanInput(
                cut = MeatCut.BRISKET,
                weightLbs = 12.0,
                pitTempF = 250,
                wrapTempF = 165,
                wrapMethod = WrapMethod.BUTCHER_PAPER,
                pitType = PitType.OFFSET_STICK,
                restMinutes = 120,
                serveEpochMillis = 1_767_214_800_000L,
            ),
        )

        assertTrue(result.firePitMillis < result.meatOnMillis)
        assertTrue(result.meatOnMillis < result.stallEntryMillis)
        assertTrue(result.stallEntryMillis < result.wrapMillis)
        assertTrue(result.wrapMillis < result.pullOffMillis)
        assertTrue(result.pullOffMillis < result.serveMillis)
        assertEquals(1_767_214_800_000L, result.serveMillis)
        assertTrue(result.curvePoints.size >= 10)
    }

    @Test
    fun `higher pit temperature reduces total cook duration`() {
        val lowSlow = CookTimelineEngine.calculate(CookPlanInput(pitTempF = 225))
        val hotFast = CookTimelineEngine.calculate(CookPlanInput(pitTempF = 285))

        assertTrue(hotFast.totalCookMinutes < lowSlow.totalCookMinutes)
        assertTrue(hotFast.firePitMillis > lowSlow.firePitMillis)
    }

    @Test
    fun `foil crutch accelerates post-wrap climb compared to unwrapped`() {
        val foil = CookTimelineEngine.calculate(
            CookPlanInput(wrapMethod = WrapMethod.FOIL_CRUTCH),
        )
        val paper = CookTimelineEngine.calculate(
            CookPlanInput(wrapMethod = WrapMethod.BUTCHER_PAPER),
        )
        val unwrapped = CookTimelineEngine.calculate(
            CookPlanInput(wrapMethod = WrapMethod.UNWRAPPED),
        )

        assertTrue(foil.postWrapMinutes < paper.postWrapMinutes)
        assertTrue(paper.postWrapMinutes < unwrapped.postWrapMinutes)
    }

    @Test
    fun `extreme inputs are safely clamped to realistic pit envelopes`() {
        val clamped = CookTimelineEngine.calculate(
            CookPlanInput(
                weightLbs = 99.0,
                pitTempF = 500,
                wrapTempF = 110,
                restMinutes = 5,
            ),
        )

        assertEquals(24.0, clamped.input.weightLbs, 0.01)
        assertEquals(300, clamped.input.pitTempF)
        assertEquals(150, clamped.input.wrapTempF)
        assertEquals(15, clamped.restMinutes)
    }
}
