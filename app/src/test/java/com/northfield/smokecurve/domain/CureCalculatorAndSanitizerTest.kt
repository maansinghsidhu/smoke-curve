package com.northfield.smokecurve.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CureCalculatorAndSanitizerTest {

    @Test
    fun `equilibrium cure at 156 ppm uses Weight_g times 0_0025`() {
        val res = CureCalculator.calculate(
            CureInput(
                meatWeightGrams = 2000.0,
                saltPercent = 2.25,
                sugarPercent = 1.0,
                targetNitritePpm = 156,
                cureType = CurePowderType.PRAGUE_NO_1,
                cutThicknessMm = 45,
            ),
        )

        assertFalse(res.exceedsUsdaLimit)
        assertEquals(156, res.effectiveNitritePpm)
        assertEquals(5.0, res.cureGrams, 0.01)
        assertEquals(45.0, res.saltGrams, 0.01)
        assertEquals(20.0, res.sugarGrams, 0.01)
    }

    @Test
    fun `target ppm above 156 triggers USDA safety guardrail clamp`() {
        val res = CureCalculator.calculate(
            CureInput(
                meatWeightGrams = 2000.0,
                targetNitritePpm = 220,
                cureType = CurePowderType.PRAGUE_NO_2,
            ),
        )

        assertTrue(res.exceedsUsdaLimit)
        assertEquals(156, res.effectiveNitritePpm)
        assertTrue(res.estimatedCureDays >= 14)
    }

    @Test
    fun `csv export neutralizes formula injection prefixes`() {
        assertEquals("\"'=CMD|calc\"", ExportSanitizer.escapeCsvCell("=CMD|calc"))
        assertEquals("\"'+1234\"", ExportSanitizer.escapeCsvCell("+1234"))
        assertEquals("\"'-1234\"", ExportSanitizer.escapeCsvCell("-1234"))
        assertEquals("\"'@SUM(A1)\"", ExportSanitizer.escapeCsvCell("@SUM(A1)"))
        assertEquals("\"'\\tbad\"".replace("\\t", "\t"), ExportSanitizer.escapeCsvCell("\tbad"))
    }

    @Test
    fun `import payload rejects empty and oversized backups`() {
        assertTrue(ExportSanitizer.validateImportPayload(ByteArray(0)).isFailure)
        val oversized = ByteArray(ExportSanitizer.MAX_IMPORT_BYTES + 1)
        assertTrue(ExportSanitizer.validateImportPayload(oversized).isFailure)
        val valid = "{\"cooks\":[]}".toByteArray(Charsets.UTF_8)
        assertTrue(ExportSanitizer.validateImportPayload(valid).isSuccess)
    }

    @Test
    fun `wood pairing matrix ranks ideal woods before overpowering`() {
        val brisketRanked = WoodPairingMatrix.filterForProtein(WoodProtein.BRISKET)
        assertEquals(PairingMatch.IDEAL, brisketRanked.first().pairings[WoodProtein.BRISKET])
        assertEquals(PairingMatch.OVERPOWERING, brisketRanked.last().pairings[WoodProtein.BRISKET])
    }
}
