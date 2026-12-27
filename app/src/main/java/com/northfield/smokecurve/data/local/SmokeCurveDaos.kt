package com.northfield.smokecurve.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CookSessionDao {
    @Query("SELECT * FROM cook_sessions ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<CookSessionEntity>>

    @Query("SELECT * FROM cook_sessions WHERE cookId = :cookId LIMIT 1")
    suspend fun getById(cookId: String): CookSessionEntity?

    @Upsert
    suspend fun upsert(session: CookSessionEntity)

    @Query("DELETE FROM cook_sessions WHERE cookId = :cookId")
    suspend fun deleteById(cookId: String)
}

@Dao
interface ProbeLogDao {
    @Query("SELECT * FROM probe_logs WHERE cookId = :cookId ORDER BY elapsedMinutes ASC")
    fun observeForCook(cookId: String): Flow<List<ProbeLogEntity>>

    @Upsert
    suspend fun upsert(log: ProbeLogEntity)

    @Query("DELETE FROM probe_logs WHERE logId = :logId")
    suspend fun deleteById(logId: String)
}

@Dao
interface CureBatchDao {
    @Query("SELECT * FROM cure_batches ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<CureBatchEntity>>

    @Upsert
    suspend fun upsert(batch: CureBatchEntity)

    @Query("DELETE FROM cure_batches WHERE batchId = :batchId")
    suspend fun deleteById(batchId: String)
}

@Dao
interface PitProfileDao {
    @Query("SELECT * FROM pit_profiles ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<PitProfileEntity>>

    @Query("SELECT COUNT(*) FROM pit_profiles")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(profile: PitProfileEntity)

    @Upsert
    suspend fun upsertAll(profiles: List<PitProfileEntity>)

    @Query("DELETE FROM pit_profiles WHERE pitId = :pitId")
    suspend fun deleteById(pitId: String)
}
