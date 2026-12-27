package com.northfield.smokecurve.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cook_sessions")
data class CookSessionEntity(
    @PrimaryKey val cookId: String,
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
    val updatedAtMillis: Long,
)

@Entity(
    tableName = "probe_logs",
    foreignKeys = [
        ForeignKey(
            entity = CookSessionEntity::class,
            parentColumns = ["cookId"],
            childColumns = ["cookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["cookId"])],
)
data class ProbeLogEntity(
    @PrimaryKey val logId: String,
    val cookId: String,
    val elapsedMinutes: Int,
    val internalTempF: Double,
    val pitTempF: Double,
    val note: String,
    val recordedAtMillis: Long,
)

@Entity(tableName = "cure_batches")
data class CureBatchEntity(
    @PrimaryKey val batchId: String,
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
    val createdAtMillis: Long,
)

@Entity(tableName = "pit_profiles")
data class PitProfileEntity(
    @PrimaryKey val pitId: String,
    val name: String,
    val pitType: String,
    val avgTempSwingF: Int,
    val fuelType: String,
    val notes: String,
    val updatedAtMillis: Long,
)
