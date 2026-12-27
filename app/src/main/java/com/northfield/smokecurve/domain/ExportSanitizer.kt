package com.northfield.smokecurve.domain

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CSV formula-injection neutralization and bounded JSON import validation helpers.
 */
object ExportSanitizer {

    const val MAX_IMPORT_BYTES = 512 * 1024 // 512 KB cap
    const val MAX_IMPORT_RECORDS = 500

    private val formulaPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCsvCell(raw: String): String {
        val neutralized = if (raw.isNotEmpty() && raw.first() in formulaPrefixes) {
            "'$raw"
        } else {
            raw
        }
        val escapedQuotes = neutralized.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun formatCsvCookSchedule(plan: CookPlanResult): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val header = listOf(
            "Stage",
            "ClockTime",
            "OffsetMin",
            "TargetInternalF",
            "PitTargetF",
            "Cut",
            "WeightLbs",
            "WrapMethod",
        ).joinToString(",") { escapeCsvCell(it) }

        val rows = plan.milestones.map { milestone ->
            listOf(
                milestone.stage.name,
                formatter.format(Date(milestone.epochMillis)),
                milestone.offsetFromStartMinutes.toString(),
                milestone.targetInternalTempF.toString(),
                plan.input.pitTempF.toString(),
                plan.input.cut.name,
                String.format(Locale.US, "%.1f", plan.input.weightLbs),
                plan.input.wrapMethod.name,
            ).joinToString(",") { escapeCsvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun formatCsvCureBatch(cure: CureResult): String {
        val header = listOf(
            "CureType",
            "MeatWeightG",
            "SaltG",
            "SugarG",
            "CurePowderG",
            "EffectivePpm",
            "EstimatedDays",
        ).joinToString(",") { escapeCsvCell(it) }

        val row = listOf(
            cure.input.cureType.name,
            String.format(Locale.US, "%.1f", cure.input.meatWeightGrams),
            String.format(Locale.US, "%.2f", cure.saltGrams),
            String.format(Locale.US, "%.2f", cure.sugarGrams),
            String.format(Locale.US, "%.2f", cure.cureGrams),
            cure.effectiveNitritePpm.toString(),
            cure.estimatedCureDays.toString(),
        ).joinToString(",") { escapeCsvCell(it) }

        return "$header\n$row"
    }

    fun validateImportPayload(bytes: ByteArray): Result<String> {
        if (bytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Import file is empty."))
        }
        if (bytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(
                IllegalArgumentException("Import file exceeds 512 KB safety limit."),
            )
        }
        return Result.success(bytes.toString(Charsets.UTF_8))
    }
}
