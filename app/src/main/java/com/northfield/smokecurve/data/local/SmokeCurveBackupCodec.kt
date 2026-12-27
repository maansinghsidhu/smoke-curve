package com.northfield.smokecurve.data.local

import com.northfield.smokecurve.domain.ExportSanitizer
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupEnvelope(
    val cooks: List<BackupCook> = emptyList(),
    val cures: List<BackupCure> = emptyList(),
)

@Serializable
data class BackupCook(
    val cookId: String,
    val title: String,
    val cutName: String,
    val weightLbs: Double,
    val pitTempF: Int,
    val wrapTempF: Int,
    val wrapMethod: String,
    val pitType: String,
    val restMinutes: Int,
    val serveEpochMillis: Long,
    val currentStage: String,
)

@Serializable
data class BackupCure(
    val batchId: String,
    val label: String,
    val cureType: String,
    val meatWeightGrams: Double,
    val saltPercent: Double,
    val sugarPercent: Double,
    val targetNitritePpm: Int,
    val cureGrams: Double,
    val saltGrams: Double,
    val sugarGrams: Double,
    val estimatedDays: Int,
)

object SmokeCurveBackupCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    fun encode(cooks: List<CookSessionEntity>, cures: List<CureBatchEntity>): String {
        val envelope = BackupEnvelope(
            cooks = cooks.map {
                BackupCook(
                    cookId = it.cookId,
                    title = it.title,
                    cutName = it.cutName,
                    weightLbs = it.weightLbs,
                    pitTempF = it.pitTempF,
                    wrapTempF = it.wrapTempF,
                    wrapMethod = it.wrapMethod,
                    pitType = it.pitType,
                    restMinutes = it.restMinutes,
                    serveEpochMillis = it.serveEpochMillis,
                    currentStage = it.currentStage,
                )
            },
            cures = cures.map {
                BackupCure(
                    batchId = it.batchId,
                    label = it.label,
                    cureType = it.cureType,
                    meatWeightGrams = it.meatWeightGrams,
                    saltPercent = it.saltPercent,
                    sugarPercent = it.sugarPercent,
                    targetNitritePpm = it.targetNitritePpm,
                    cureGrams = it.cureGrams,
                    saltGrams = it.saltGrams,
                    sugarGrams = it.sugarGrams,
                    estimatedDays = it.estimatedDays,
                )
            },
        )
        return json.encodeToString(envelope)
    }

    fun decode(raw: String): BackupEnvelope? {
        return runCatching { json.decodeFromString<BackupEnvelope>(raw) }.getOrNull()
    }

    fun toEntities(
        envelope: BackupEnvelope,
        nowMillis: Long,
    ): Pair<List<CookSessionEntity>, List<CureBatchEntity>> {
        val cooks = envelope.cooks.take(ExportSanitizer.MAX_IMPORT_RECORDS).map { c ->
            CookSessionEntity(
                cookId = c.cookId,
                title = c.title,
                cutName = c.cutName,
                weightLbs = c.weightLbs,
                pitTempF = c.pitTempF,
                wrapTempF = c.wrapTempF,
                wrapMethod = c.wrapMethod,
                pitType = c.pitType,
                restMinutes = c.restMinutes,
                serveEpochMillis = c.serveEpochMillis,
                currentStage = c.currentStage,
                updatedAtMillis = nowMillis,
            )
        }
        val cures = envelope.cures.take(ExportSanitizer.MAX_IMPORT_RECORDS).map { b ->
            CureBatchEntity(
                batchId = b.batchId,
                label = b.label,
                cureType = b.cureType,
                meatWeightGrams = b.meatWeightGrams,
                saltPercent = b.saltPercent,
                sugarPercent = b.sugarPercent,
                targetNitritePpm = b.targetNitritePpm,
                cureGrams = b.cureGrams,
                saltGrams = b.saltGrams,
                sugarGrams = b.sugarGrams,
                estimatedDays = b.estimatedDays,
                createdAtMillis = nowMillis,
            )
        }
        return cooks to cures
    }
}
