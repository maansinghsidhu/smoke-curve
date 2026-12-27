package com.northfield.smokecurve.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.smokecurve.domain.MeatCut
import com.northfield.smokecurve.domain.PitType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

data class BarkAiRequest(
    val cut: MeatCut,
    val weightLbs: Double,
    val pitType: PitType,
    val pitTempF: Int,
    val currentInternalTempF: Int,
    val hoursElapsed: Double,
    val barkObservation: String,
    val photoUri: Uri? = null,
)

data class BarkAiAdvice(
    val headline: String,
    val remainingStallMinutes: Int,
    val wrapRecommendation: String,
    val rubSpritzAdjustment: String,
    val barkHealthScore: Int,
    val isLiveGemini: Boolean,
)

class BarkAiAdvisor(private val context: Context) {

    suspend fun analyze(request: BarkAiRequest): BarkAiAdvice = withContext(Dispatchers.IO) {
        val bitmap = request.photoUri?.let { decodeScaledBitmap(it) }
        val hasFirebase = FirebaseApp.getApps(context).isNotEmpty()

        if (hasFirebase) {
            val liveResult = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel("gemini-2.5-flash")
                val prompt = buildPrompt(request)
                val response = if (bitmap != null) {
                    model.generateContent(
                        content {
                            image(bitmap)
                            text(prompt)
                        },
                    )
                } else {
                    model.generateContent(prompt)
                }
                parseStructuredResponse(response.text.orEmpty(), request)
            }
            if (liveResult.isSuccess) {
                return@withContext liveResult.getOrThrow()
            }
        }

        buildDeterministicFallback(request, hasImage = bitmap != null)
    }

    private fun buildPrompt(request: BarkAiRequest): String {
        return """
            You are a championship Texas BBQ pitmaster analyzing a live cook.
            Cut: ${request.cut.name}, Weight: ${request.weightLbs} lbs
            Smoker: ${request.pitType.name} at ${request.pitTempF}F
            Current internal temp: ${request.currentInternalTempF}F after ${request.hoursElapsed}h
            Pitmaster notes: ${request.barkObservation.ifBlank { "Standard dry rub bark" }}

            Respond with exactly 4 labeled lines:
            HEADLINE: <short 6-word verdict>
            STALL_MIN: <integer remaining stall minutes>
            WRAP: <concise butcher-paper vs foil wrap timing advice>
            SPRITZ: <concise rub/spritz moisture adjustment>
            SCORE: <integer 1-100 bark readiness score>
        """.trimIndent()
    }

    private fun parseStructuredResponse(text: String, request: BarkAiRequest): BarkAiAdvice {
        val lines = text.lines().associate { line ->
            val idx = line.indexOf(':')
            if (idx > 0) {
                line.substring(0, idx).trim().uppercase() to line.substring(idx + 1).trim()
            } else {
                "" to ""
            }
        }
        val fallback = buildDeterministicFallback(request, hasImage = false)
        return BarkAiAdvice(
            headline = lines["HEADLINE"]?.takeIf { it.isNotBlank() } ?: fallback.headline,
            remainingStallMinutes = lines["STALL_MIN"]?.toIntOrNull()?.coerceIn(0, 360)
                ?: fallback.remainingStallMinutes,
            wrapRecommendation = lines["WRAP"]?.takeIf { it.isNotBlank() }
                ?: fallback.wrapRecommendation,
            rubSpritzAdjustment = lines["SPRITZ"]?.takeIf { it.isNotBlank() }
                ?: fallback.rubSpritzAdjustment,
            barkHealthScore = lines["SCORE"]?.toIntOrNull()?.coerceIn(1, 100)
                ?: fallback.barkHealthScore,
            isLiveGemini = true,
        )
    }

    fun buildDeterministicFallback(request: BarkAiRequest, hasImage: Boolean): BarkAiAdvice {
        val stallEnd = request.cut.stallExitTempF.toInt()
        val tempGap = (stallEnd - request.currentInternalTempF).coerceAtLeast(0)
        val stallRemaining = if (request.currentInternalTempF < request.cut.stallEntryTempF) {
            (tempGap * 4.5).toInt().coerceIn(30, 210)
        } else {
            (tempGap * 7.0).toInt().coerceIn(0, 180)
        }

        val wrapAdvice = when {
            request.currentInternalTempF >= 170 ->
                "Bark is set past the stall peak. Wrap tightly in pink butcher paper with tallow now."
            request.currentInternalTempF >= 158 ->
                "Inside evaporative stall (${request.currentInternalTempF}°F). " +
                    "Wait ~${stallRemaining / 2}m until bark feels tack-dry before butcher paper wrap."
            else ->
                "Pre-stall climb (${request.currentInternalTempF}°F). " +
                    "Keep unwrapped for clean blue-smoke bark formation."
        }

        val spritzAdvice = when (request.pitType) {
            PitType.OFFSET_STICK ->
                "Mist dry edges every 45m with 50/50 apple cider vinegar & water; protect firebox-facing flat edge."
            PitType.PELLET ->
                "Hold off spritzing until 160°F so convection fan sets black-pepper bark cleanly."
            PitType.KAMADO ->
                "High ceramic moisture retention — skip spritzing to avoid washing pepper crust."
            PitType.KETTLE_WSM ->
                "Top up water pan warm water and spritz thin edges once at stall entry."
        }

        val scoreBase = when {
            request.currentInternalTempF >= 165 -> 88
            request.currentInternalTempF >= 150 -> 78
            else -> 72
        } + if (hasImage) 4 else 0

        return BarkAiAdvice(
            headline = if (request.currentInternalTempF >= 165) {
                "Mahogany Bark Ready for Wrap"
            } else {
                "Building Bark Before Stall Wrap"
            },
            remainingStallMinutes = stallRemaining,
            wrapRecommendation = wrapAdvice,
            rubSpritzAdjustment = spritzAdvice,
            barkHealthScore = scoreBase.coerceIn(50, 98),
            isLiveGemini = false,
        )
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? {
        return runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
            var sample = 1
            while (opts.outWidth / sample > 1024 || opts.outHeight / sample > 1024) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
            decoded?.also { bmp ->
                ByteArrayOutputStream().use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 82, out)
                }
            }
        }.getOrNull()
    }
}
