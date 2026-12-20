package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TasbeehDao {

    // --- Tasbeeh queries ---
    @Query("SELECT * FROM tasbeehat ORDER BY isCustom ASC, sortOrder ASC, id ASC")
    fun observeAllTasbeehat(): Flow<List<TasbeehEntity>>

    @Query("SELECT * FROM tasbeehat ORDER BY isCustom ASC, sortOrder ASC, id ASC")
    suspend fun getAllTasbeehatOnce(): List<TasbeehEntity>

    @Query("SELECT * FROM tasbeehat WHERE id = :id LIMIT 1")
    fun observeTasbeehById(id: Long): Flow<TasbeehEntity?>

    @Query("SELECT * FROM tasbeehat WHERE id = :id LIMIT 1")
    suspend fun getTasbeehById(id: Long): TasbeehEntity?

    @Query("SELECT COALESCE(SUM(lifetimeCount), 0) FROM tasbeehat")
    fun observeLifetimeTotal(): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbeeh(tasbeeh: TasbeehEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbeehat(items: List<TasbeehEntity>)

    @Update
    suspend fun updateTasbeeh(tasbeeh: TasbeehEntity)

    @Delete
    suspend fun deleteTasbeeh(tasbeeh: TasbeehEntity)

    @Query("DELETE FROM tasbeehat WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomTasbeehById(id: Long)

    @Query("UPDATE tasbeehat SET currentCount = currentCount + 1, lifetimeCount = lifetimeCount + 1, lastUpdatedMillis = :now WHERE id = :id")
    suspend fun incrementTasbeehCountRaw(id: Long, now: Long)

    @Query(
        "UPDATE tasbeehat SET " +
            "currentCount = CASE WHEN currentCount > 0 THEN currentCount - 1 ELSE 0 END, " +
            "lifetimeCount = CASE WHEN lifetimeCount > 0 THEN lifetimeCount - 1 ELSE 0 END, " +
            "lastUpdatedMillis = :now WHERE id = :id"
    )
    suspend fun decrementTasbeehCountRaw(id: Long, now: Long)

    @Query("UPDATE tasbeehat SET currentCount = 0, lastUpdatedMillis = :now WHERE id = :id")
    suspend fun resetTasbeehCurrentCountRaw(id: Long, now: Long)

    @Query("SELECT COUNT(*) FROM tasbeehat")
    suspend fun countTasbeehat(): Int

    // --- Daily Log queries ---
    @Query("SELECT * FROM daily_logs WHERE dateIso = :dateIso ORDER BY count DESC")
    fun observeDailyLogsForDate(dateIso: String): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs ORDER BY dateIso DESC, lastUpdatedMillis DESC")
    suspend fun getAllDailyLogsOnce(): List<DailyLogEntity>

    @Query("SELECT COALESCE(SUM(count), 0) FROM daily_logs WHERE dateIso = :dateIso")
    fun observeTotalForDate(dateIso: String): Flow<Long>

    @Query("SELECT COALESCE(SUM(count), 0) FROM daily_logs WHERE dateIso BETWEEN :startDate AND :endDate")
    fun observeTotalInRange(startDate: String, endDate: String): Flow<Long>

    @Query("SELECT COUNT(DISTINCT dateIso) FROM daily_logs WHERE count > 0")
    fun observeActiveDaysCount(): Flow<Long>

    @Query(
        "SELECT dateIso, SUM(count) AS totalCount FROM daily_logs " +
            "WHERE dateIso BETWEEN :startDate AND :endDate GROUP BY dateIso ORDER BY dateIso ASC"
    )
    fun observeDailyTotalsInRange(startDate: String, endDate: String): Flow<List<DailyTotalRow>>

    @Query(
        "SELECT dl.dateIso, dl.tasbeehId, t.name AS tasbeehName, t.arabicText, dl.count, dl.lastUpdatedMillis " +
            "FROM daily_logs dl INNER JOIN tasbeehat t ON dl.tasbeehId = t.id " +
            "WHERE dl.count > 0 ORDER BY dl.dateIso DESC, dl.lastUpdatedMillis DESC"
    )
    fun observeHistoryRows(): Flow<List<HistoryLogRow>>

    @Query("SELECT * FROM daily_logs WHERE dateIso = :dateIso AND tasbeehId = :tasbeehId LIMIT 1")
    suspend fun getDailyLog(dateIso: String, tasbeehId: Long): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLogs(logs: List<DailyLogEntity>)

    @Query(
        "UPDATE daily_logs SET count = CASE WHEN count > 0 THEN count - 1 ELSE 0 END, lastUpdatedMillis = :now " +
            "WHERE dateIso = :dateIso AND tasbeehId = :tasbeehId"
    )
    suspend fun decrementDailyLogRaw(dateIso: String, tasbeehId: Long, now: Long)

    // --- Challenge queries ---
    @Query("SELECT * FROM challenges ORDER BY isActive DESC, isCompleted ASC, startedAtMillis DESC")
    fun observeAllChallenges(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges ORDER BY startedAtMillis DESC")
    suspend fun getAllChallengesOnce(): List<ChallengeEntity>

    @Query("SELECT * FROM challenges WHERE id = :id LIMIT 1")
    suspend fun getChallengeById(id: Long): ChallengeEntity?

    @Query("SELECT * FROM challenges WHERE tasbeehId = :tasbeehId AND isActive = 1 ORDER BY isCompleted ASC, id DESC LIMIT 1")
    suspend fun getActiveChallengeForTasbeeh(tasbeehId: Long): ChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ChallengeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<ChallengeEntity>)

    @Update
    suspend fun updateChallenge(challenge: ChallengeEntity)

    @Query("DELETE FROM challenges WHERE id = :id")
    suspend fun deleteChallengeById(id: Long)

    @Query("UPDATE challenges SET celebrationShown = 1 WHERE id = :id")
    suspend fun markChallengeCelebrationShown(id: Long)

    // --- Undo stack ---
    @Insert
    suspend fun insertUndoEntry(entry: UndoEntryEntity): Long

    @Query("SELECT * FROM undo_entries WHERE tasbeehId = :tasbeehId ORDER BY id DESC LIMIT 1")
    suspend fun getLatestUndoEntry(tasbeehId: Long): UndoEntryEntity?

    @Query("SELECT COUNT(*) FROM undo_entries WHERE tasbeehId = :tasbeehId")
    fun observeUndoCount(tasbeehId: Long): Flow<Int>

    @Query("DELETE FROM undo_entries WHERE id = :id")
    suspend fun deleteUndoEntryById(id: Long)

    @Query("DELETE FROM undo_entries WHERE tasbeehId = :tasbeehId")
    suspend fun clearUndoEntriesForTasbeeh(tasbeehId: Long)

    @Query(
        "DELETE FROM undo_entries WHERE tasbeehId = :tasbeehId AND id NOT IN " +
            "(SELECT id FROM undo_entries WHERE tasbeehId = :tasbeehId ORDER BY id DESC LIMIT 200)"
    )
    suspend fun trimUndoStack(tasbeehId: Long)

    // --- Reminders ---
    @Query("SELECT * FROM reminders ORDER BY id ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY id ASC")
    suspend fun getRemindersOnce(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<ReminderEntity>)

    @Query("SELECT COUNT(*) FROM reminders")
    suspend fun countReminders(): Int

    // --- Atomic Transactional Operations ---

    @Transaction
    suspend fun incrementCountAtomic(
        tasbeehId: Long,
        explicitChallengeId: Long?,
        dateIso: String,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        val tasbeeh = getTasbeehById(tasbeehId) ?: return false
        incrementTasbeehCountRaw(tasbeeh.id, now)

        val existingLog = getDailyLog(dateIso, tasbeehId)
        if (existingLog == null) {
            upsertDailyLog(DailyLogEntity(dateIso = dateIso, tasbeehId = tasbeehId, count = 1L, lastUpdatedMillis = now))
        } else {
            upsertDailyLog(existingLog.copy(count = existingLog.count + 1L, lastUpdatedMillis = now))
        }

        val challenge = if (explicitChallengeId != null) {
            getChallengeById(explicitChallengeId)
        } else {
            getActiveChallengeForTasbeeh(tasbeehId)
        }

        var challengeJustCompleted = false
        val linkedChallengeId = if (challenge != null && challenge.tasbeehId == tasbeehId) {
            val newCompleted = challenge.completedCount + 1L
            val nowCompleted = newCompleted >= challenge.targetCount
            if (nowCompleted && !challenge.isCompleted) {
                challengeJustCompleted = true
            }
            updateChallenge(
                challenge.copy(
                    completedCount = newCompleted,
                    isCompleted = nowCompleted || challenge.isCompleted,
                    completedAtMillis = if (nowCompleted && challenge.completedAtMillis == null) now else challenge.completedAtMillis
                )
            )
            challenge.id
        } else null

        insertUndoEntry(
            UndoEntryEntity(
                tasbeehId = tasbeehId,
                challengeId = linkedChallengeId,
                dateIso = dateIso,
                timestampMillis = now
            )
        )
        trimUndoStack(tasbeehId)
        return challengeJustCompleted
    }

    @Transaction
    suspend fun undoLastTapAtomic(
        tasbeehId: Long,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        val lastUndo = getLatestUndoEntry(tasbeehId) ?: return false
        deleteUndoEntryById(lastUndo.id)
        decrementTasbeehCountRaw(tasbeehId, now)
        decrementDailyLogRaw(lastUndo.dateIso, tasbeehId, now)

        val chId = lastUndo.challengeId
        if (chId != null) {
            val challenge = getChallengeById(chId)
            if (challenge != null && challenge.completedCount > 0L) {
                val decremented = challenge.completedCount - 1L
                val stillCompleted = decremented >= challenge.targetCount
                updateChallenge(
                    challenge.copy(
                        completedCount = decremented,
                        isCompleted = stillCompleted,
                        completedAtMillis = if (stillCompleted) challenge.completedAtMillis else null
                    )
                )
            }
        }
        return true
    }

    @Transaction
    suspend fun resetTasbeehCurrentCountAtomic(
        tasbeehId: Long,
        now: Long = System.currentTimeMillis()
    ) {
        resetTasbeehCurrentCountRaw(tasbeehId, now)
        clearUndoEntriesForTasbeeh(tasbeehId)
    }

    // --- Backup / Restore helpers ---
    @Query("DELETE FROM undo_entries")
    suspend fun deleteAllUndoEntries()

    @Query("DELETE FROM daily_logs")
    suspend fun deleteAllDailyLogs()

    @Query("DELETE FROM challenges")
    suspend fun deleteAllChallenges()

    @Query("DELETE FROM tasbeehat")
    suspend fun deleteAllTasbeehat()

    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()

    @Transaction
    suspend fun replaceAllData(
        tasbeehat: List<TasbeehEntity>,
        dailyLogs: List<DailyLogEntity>,
        challenges: List<ChallengeEntity>,
        reminders: List<ReminderEntity>
    ) {
        deleteAllUndoEntries()
        deleteAllDailyLogs()
        deleteAllChallenges()
        deleteAllTasbeehat()
        deleteAllReminders()
        insertTasbeehat(tasbeehat)
        insertDailyLogs(dailyLogs)
        insertChallenges(challenges)
        insertReminders(reminders)
    }
}
