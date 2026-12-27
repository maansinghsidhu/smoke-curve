package com.northfield.smokecurve.data.remote

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import com.northfield.smokecurve.domain.CookPlanResult
import com.northfield.smokecurve.domain.CureResult
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CookPdfReportBuilder {

    fun generateCookReportPdf(
        context: Context,
        plan: CookPlanResult,
        latestCure: CureResult?,
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "smokecurve-cook-log.pdf")
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#1E1714")
            textSize = 22f
            isFakeBoldText = true
        }
        val accentPaint = Paint().apply {
            color = Color.parseColor("#B83B1D")
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#3B312C")
            textSize = 11f
        }
        val curvePaint = Paint().apply {
            color = Color.parseColor("#B83B1D")
            strokeWidth = 3f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        val gridPaint = Paint().apply {
            color = Color.parseColor("#D4C6BC")
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        val timeFmt = SimpleDateFormat("EEE HH:mm", Locale.US)
        canvas.drawText("SmokeCurve — Pitmaster Cook-Log Report", 40f, 52f, titlePaint)
        canvas.drawText(
            "${plan.input.cut.name} • ${String.format(Locale.US, "%.1f", plan.input.weightLbs)} lb • " +
                "Pit ${plan.input.pitTempF}°F • Wrap ${plan.input.wrapTempF}°F",
            40f,
            78f,
            accentPaint,
        )

        // Thermal curve chart box
        val left = 40f
        val top = 104f
        val right = 555f
        val bottom = 304f
        canvas.drawRect(left, top, right, bottom, gridPaint)
        val points = plan.curvePoints
        if (points.size >= 2) {
            val maxMin = points.last().elapsedMinutes.coerceAtLeast(1).toFloat()
            val path = Path()
            points.forEachIndexed { idx, pt ->
                val x = left + (pt.elapsedMinutes / maxMin) * (right - left)
                val yNorm = ((pt.internalTempF - 35.0) / 185.0).toFloat().coerceIn(0f, 1f)
                val y = bottom - yNorm * (bottom - top)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, curvePaint)
        }

        var yCursor = 336f
        canvas.drawText("Backward-Planned Milestones", 40f, yCursor, accentPaint)
        yCursor += 22f
        plan.milestones.forEach { m ->
            val line = "${m.stage.name.padEnd(16)}  ${timeFmt.format(Date(m.epochMillis))}   " +
                "+${m.offsetFromStartMinutes}m   Target ${m.targetInternalTempF}°F"
            canvas.drawText(line, 40f, yCursor, bodyPaint)
            yCursor += 20f
        }

        if (latestCure != null) {
            yCursor += 18f
            canvas.drawText("Equilibrium Cure Batch Record", 40f, yCursor, accentPaint)
            yCursor += 20f
            val cureLine = String.format(
                Locale.US,
                "Meat: %.0fg • Salt: %.1fg • Sugar: %.1fg • Cure (%s): %.2fg (%d ppm)",
                latestCure.input.meatWeightGrams,
                latestCure.saltGrams,
                latestCure.sugarGrams,
                latestCure.input.cureType.name,
                latestCure.cureGrams,
                latestCure.effectiveNitritePpm,
            )
            canvas.drawText(cureLine, 40f, yCursor, bodyPaint)
        }

        document.finishPage(page)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()
        return file
    }
}
