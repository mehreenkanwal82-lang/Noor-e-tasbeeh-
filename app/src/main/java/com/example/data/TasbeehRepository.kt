package com.example.data

import com.example.data.local.ChallengeEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.DailyTotalRow
import com.example.data.local.HistoryLogRow
import com.example.data.local.NoorDatabase
import com.example.data.local.PreloadedData
import com.example.data.local.ReminderEntity
import com.example.data.local.TasbeehDao
import com.example.data.local.TasbeehEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TasbeehRepository(
    private val dao: TasbeehDao,
    private val db: NoorDatabase? = null
) {

    fun todayIso(): String = formatIsoDate(Date())

    fun formatIsoDate(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(date)
    }

    fun dateOffsetIso(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return formatIsoDate(cal.time)
    }

    suspend fun ensureSeeded() {
        db?.let { NoorDatabase.seedIfNeeded(it) }
    }

    // --- Tasbeehat ---
    val allTasbeehat: Flow<List<TasbeehEntity>> = dao.observeAllTasbeehat()
    val lifetimeTotal: Flow<Long> = dao.observeLifetimeTotal()
    val allChallenges: Flow<List<ChallengeEntity>> = dao.observeAllChallenges()
    val reminders: Flow<List<ReminderEntity>> = dao.observeReminders()
    val historyRows: Flow<List<HistoryLogRow>> = dao.observeHistoryRows()
    val activeDaysCount: Flow<Long> = dao.observeActiveDaysCount()

    fun observeTasbeeh(id: Long): Flow<TasbeehEntity?> = dao.observeTasbeehById(id)
    fun observeUndoCount(tasbeehId: Long): Flow<Int> = dao.observeUndoCount(tasbeehId)
    fun observeDailyLogs(dateIso: String): Flow<List<DailyLogEntity>> = dao.observeDailyLogsForDate(dateIso)
    fun observeTotalForDate(dateIso: String): Flow<Long> = dao.observeTotalForDate(dateIso)

    fun observeWeeklyTotal(): Flow<Long> = dao.observeTotalInRange(dateOffsetIso(-6), todayIso())
    fun observeMonthlyTotal(): Flow<Long> = dao.observeTotalInRange(dateOffsetIso(-29), todayIso())

    fun observeDailyTotalsLastDays(days: Int): Flow<List<DailyTotalRow>> =
        dao.observeDailyTotalsInRange(dateOffsetIso(-(days - 1)), todayIso())

    // --- Atomic Counter Operations ---
    suspend fun incrementCount(
        tasbeehId: Long,
        explicitChallengeId: Long? = null,
        dateIso: String = todayIso()
    ): Boolean = dao.incrementCountAtomic(
        tasbeehId = tasbeehId,
        explicitChallengeId = explicitChallengeId,
        dateIso = dateIso
    )

    suspend fun undoLastTap(tasbeehId: Long): Boolean = dao.undoLastTapAtomic(tasbeehId)

    suspend fun resetTasbeehCurrentCount(tasbeehId: Long) =
        dao.resetTasbeehCurrentCountAtomic(tasbeehId)

    // --- Custom Tasbeeh CRUD ---
    suspend fun addCustomTasbeeh(
        name: String,
        arabicText: String,
        urduTransliteration: String,
        urduMeaning: String,
        targetCount: Long,
        targetDateIso: String?
    ): Long {
        val current = dao.getAllTasbeehatOnce()
        val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: 13) + 1
        return dao.insertTasbeeh(
            TasbeehEntity(
                name = name.trim(),
                arabicText = arabicText.trim(),
                urduTransliteration = urduTransliteration.trim(),
                urduMeaning = urduMeaning.trim(),
                targetCount = targetCount.coerceAtLeast(0L),
                targetDateIso = targetDateIso?.takeIf { it.isNotBlank() },
                category = "Custom",
                isCustom = true,
                sortOrder = nextOrder
            )
        )
    }

    suspend fun updateTasbeeh(tasbeeh: TasbeehEntity) {
        dao.updateTasbeeh(tasbeeh.copy(lastUpdatedMillis = System.currentTimeMillis()))
    }

    suspend fun deleteCustomTasbeeh(id: Long) {
        dao.deleteCustomTasbeehById(id)
    }

    // --- Challenge Operations ---
    suspend fun createChallenge(
        tasbeehId: Long,
        title: String,
        targetCount: Long = 100_000L
    ): Long {
        return dao.insertChallenge(
            ChallengeEntity(
                tasbeehId = tasbeehId,
                title = title.trim(),
                targetCount = targetCount.coerceAtLeast(1L),
                completedCount = 0L,
                isActive = true,
                isCompleted = false,
                startedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setChallengeActive(challenge: ChallengeEntity, active: Boolean) {
        dao.updateChallenge(challenge.copy(isActive = active))
    }

    suspend fun deleteChallenge(challengeId: Long) {
        dao.deleteChallengeById(challengeId)
    }

    suspend fun markCelebrationShown(challengeId: Long) {
        dao.markChallengeCelebrationShown(challengeId)
    }

    // --- Reminders ---
    suspend fun updateReminder(reminder: ReminderEntity) {
        dao.upsertReminder(reminder)
    }

    suspend fun getRemindersOnce(): List<ReminderEntity> = dao.getRemindersOnce()

    // --- Backup / Restore ---
    suspend fun buildBackupJson(dailyTarget: Long, themeMode: com.example.ui.theme.ThemeMode): String {
        val payload = BackupPayload(
            version = 1,
            exportedAtMillis = System.currentTimeMillis(),
            tasbeehat = dao.getAllTasbeehatOnce(),
            dailyLogs = dao.getAllDailyLogsOnce(),
            challenges = dao.getAllChallengesOnce(),
            reminders = dao.getRemindersOnce(),
            dailyTarget = dailyTarget,
            themeMode = themeMode
        )
        return BackupManager.serialize(payload)
    }

    suspend fun restoreFromBackupJson(json: String): BackupPayload {
        val payload = BackupManager.deserialize(json)
        val remindersToInsert = if (payload.reminders.isEmpty()) {
            PreloadedData.initialReminders()
        } else {
            payload.reminders
        }
        dao.replaceAllData(
            tasbeehat = payload.tasbeehat,
            dailyLogs = payload.dailyLogs,
            challenges = payload.challenges,
            reminders = remindersToInsert
        )
        return payload
    }
}
