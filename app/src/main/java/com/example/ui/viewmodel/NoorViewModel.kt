package com.example.ui.viewmodel

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesManager
import com.example.data.TasbeehRepository
import com.example.data.UserPreferences
import com.example.data.local.ChallengeEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.DailyTotalRow
import com.example.data.local.HistoryLogRow
import com.example.data.local.ReminderEntity
import com.example.data.local.TasbeehEntity
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class NoorViewModel(
    private val appContext: Context,
    private val repository: TasbeehRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _todayIso = MutableStateFlow(repository.todayIso())
    val todayIso: StateFlow<String> = _todayIso.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _activeChallengeIdForCounter = MutableStateFlow<Long?>(null)
    val activeChallengeIdForCounter: StateFlow<Long?> = _activeChallengeIdForCounter.asStateFlow()

    private val _celebrationChallenge = MutableStateFlow<ChallengeEntity?>(null)
    val celebrationChallenge: StateFlow<ChallengeEntity?> = _celebrationChallenge.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _selectedCalendarDate = MutableStateFlow(repository.todayIso())
    val selectedCalendarDate: StateFlow<String> = _selectedCalendarDate.asStateFlow()

    val userPreferences: StateFlow<UserPreferences> = prefs.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val tasbeehat: StateFlow<List<TasbeehEntity>> = repository.allTasbeehat
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lifetimeTotal: StateFlow<Long> = repository.lifetimeTotal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val challenges: StateFlow<List<ChallengeEntity>> = repository.allChallenges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = repository.reminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyRows: StateFlow<List<HistoryLogRow>> = repository.historyRows
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDaysCount: StateFlow<Long> = repository.activeDaysCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val todayTotal: StateFlow<Long> = _todayIso
        .flatMapLatest { repository.observeTotalForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val todayLogs: StateFlow<List<DailyLogEntity>> = _todayIso
        .flatMapLatest { repository.observeDailyLogs(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedDateLogs: StateFlow<List<DailyLogEntity>> = _selectedCalendarDate
        .flatMapLatest { repository.observeDailyLogs(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyTotal: StateFlow<Long> = repository.observeWeeklyTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val monthlyTotal: StateFlow<Long> = repository.observeMonthlyTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val last35DaysTotals: StateFlow<List<DailyTotalRow>> = repository.observeDailyTotalsLastDays(35)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTasbeeh: StateFlow<TasbeehEntity?> = combine(
        tasbeehat,
        userPreferences
    ) { list, p ->
        list.firstOrNull { it.id == p.activeTasbeehId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val undoCountForActive: StateFlow<Int> = activeTasbeeh
        .flatMapLatest { t ->
            if (t == null) MutableStateFlow(0) else repository.observeUndoCount(t.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val primaryChallenge: StateFlow<ChallengeEntity?> = challenges
        .combine(MutableStateFlow(Unit)) { list, _ ->
            list.firstOrNull { it.isActive && !it.isCompleted } ?: list.firstOrNull()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun refreshTodayDate() {
        val current = repository.todayIso()
        if (_todayIso.value != current) {
            _todayIso.value = current
        }
    }

    fun selectActiveTasbeeh(tasbeehId: Long, challengeId: Long? = null) {
        _isPaused.value = false
        _activeChallengeIdForCounter.value = challengeId
        viewModelScope.launch {
            prefs.setActiveTasbeehId(tasbeehId)
        }
    }

    fun selectCalendarDate(dateIso: String) {
        _selectedCalendarDate.value = dateIso
    }

    fun togglePause() {
        _isPaused.value = !_isPaused.value
    }

    fun setPaused(paused: Boolean) {
        _isPaused.value = paused
    }

    fun onCounterTap() {
        if (_isPaused.value) {
            _snackbarEvents.tryEmit("Counter is paused. Tap Resume to continue.")
            return
        }
        val current = activeTasbeeh.value ?: return
        val currentPrefs = userPreferences.value

        // Immediate tactile & audio feedback
        if (currentPrefs.vibrationEnabled) {
            performHapticPulse(currentPrefs.vibrationStrength)
        }
        if (currentPrefs.soundEnabled) {
            playClickTone()
        }

        val challengeId = _activeChallengeIdForCounter.value
        val today = repository.todayIso()
        if (_todayIso.value != today) _todayIso.value = today

        viewModelScope.launch {
            val justCompleted = repository.incrementCount(
                tasbeehId = current.id,
                explicitChallengeId = challengeId,
                dateIso = today
            )
            if (justCompleted) {
                val updatedList = repository.allChallenges
                // Trigger celebratory modal using latest matching challenge
                val match = challenges.value.firstOrNull {
                    (challengeId != null && it.id == challengeId) ||
                        (challengeId == null && it.tasbeehId == current.id && it.isActive)
                }
                if (match != null) {
                    _celebrationChallenge.value = match.copy(
                        completedCount = maxOf(match.completedCount + 1L, match.targetCount),
                        isCompleted = true
                    )
                    repository.markCelebrationShown(match.id)
                }
                if (currentPrefs.vibrationEnabled) {
                    performCelebrationVibration()
                }
                _snackbarEvents.tryEmit("MashaAllah! Challenge target completed.")
                updatedList // keep reference clean
            }
        }
    }

    fun undoLastTap() {
        val current = activeTasbeeh.value ?: return
        viewModelScope.launch {
            val undone = repository.undoLastTap(current.id)
            if (undone) {
                _snackbarEvents.tryEmit("Last count undone")
            } else {
                _snackbarEvents.tryEmit("Nothing left to undo for this Tasbeeh")
            }
        }
    }

    fun resetActiveTasbeeh() {
        val current = activeTasbeeh.value ?: return
        viewModelScope.launch {
            repository.resetTasbeehCurrentCount(current.id)
            _isPaused.value = false
            _snackbarEvents.tryEmit("${current.name} counter reset. Lifetime & history preserved.")
        }
    }

    fun dismissCelebration() {
        _celebrationChallenge.value = null
    }

    // --- Custom Tasbeeh CRUD ---
    fun addCustomTasbeeh(
        name: String,
        arabicText: String,
        urduTransliteration: String,
        urduMeaning: String,
        targetCount: Long,
        targetDateIso: String?
    ) {
        if (name.isBlank()) {
            _snackbarEvents.tryEmit("Please enter a Tasbeeh name.")
            return
        }
        viewModelScope.launch {
            val id = repository.addCustomTasbeeh(
                name = name,
                arabicText = arabicText,
                urduTransliteration = urduTransliteration,
                urduMeaning = urduMeaning,
                targetCount = targetCount,
                targetDateIso = targetDateIso
            )
            prefs.setActiveTasbeehId(id)
            _snackbarEvents.tryEmit("Custom Tasbeeh added")
        }
    }

    fun updateTasbeeh(tasbeeh: TasbeehEntity) {
        viewModelScope.launch {
            repository.updateTasbeeh(tasbeeh)
            _snackbarEvents.tryEmit("Tasbeeh updated")
        }
    }

    fun deleteCustomTasbeeh(tasbeeh: TasbeehEntity) {
        if (!tasbeeh.isCustom) return
        viewModelScope.launch {
            repository.deleteCustomTasbeeh(tasbeeh.id)
            _snackbarEvents.tryEmit("Custom Tasbeeh removed")
        }
    }

    // --- Challenges ---
    fun startNewChallenge(tasbeeh: TasbeehEntity, targetCount: Long, customTitle: String) {
        val title = customTitle.trim().ifEmpty {
            "${com.example.ui.components.formatCount(targetCount)} ${tasbeeh.name} Challenge"
        }
        viewModelScope.launch {
            val newId = repository.createChallenge(
                tasbeehId = tasbeeh.id,
                title = title,
                targetCount = targetCount
            )
            _activeChallengeIdForCounter.value = newId
            prefs.setActiveTasbeehId(tasbeeh.id)
            _snackbarEvents.tryEmit("Challenge started: $title")
        }
    }

    fun toggleChallengeActive(challenge: ChallengeEntity) {
        viewModelScope.launch {
            repository.setChallengeActive(challenge, !challenge.isActive)
        }
    }

    fun deleteChallenge(challenge: ChallengeEntity) {
        viewModelScope.launch {
            if (_activeChallengeIdForCounter.value == challenge.id) {
                _activeChallengeIdForCounter.value = null
            }
            repository.deleteChallenge(challenge.id)
            _snackbarEvents.tryEmit("Challenge removed")
        }
    }

    // --- Reminders ---
    fun toggleReminder(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(isEnabled = enabled)
            repository.updateReminder(updated)
            if (enabled) {
                ReminderScheduler.scheduleReminder(appContext, updated)
                _snackbarEvents.tryEmit("Reminder set for ${formatTime(updated.hour, updated.minute)}")
            } else {
                ReminderScheduler.cancelReminder(appContext, updated.id)
                _snackbarEvents.tryEmit("Reminder turned off")
            }
        }
    }

    fun updateReminderTime(reminder: ReminderEntity, hour: Int, minute: Int) {
        viewModelScope.launch {
            val updated = reminder.copy(hour = hour, minute = minute)
            repository.updateReminder(updated)
            if (updated.isEnabled) {
                ReminderScheduler.scheduleReminder(appContext, updated)
            }
            _snackbarEvents.tryEmit("Time updated to ${formatTime(hour, minute)}")
        }
    }

    fun sendTestNotification(reminder: ReminderEntity) {
        val sent = ReminderScheduler.showNotification(
            appContext,
            900 + reminder.id,
            reminder.title,
            reminder.message
        )
        if (sent) {
            _snackbarEvents.tryEmit("Test reminder notification sent")
        } else {
            _snackbarEvents.tryEmit("Enable notification permission to preview reminders")
        }
    }

    // --- Preferences ---
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setDailyTarget(target: Long) {
        viewModelScope.launch {
            prefs.setDailyTarget(target)
            _snackbarEvents.tryEmit("Daily target set to ${com.example.ui.components.formatCount(target)}")
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setVibrationEnabled(enabled) }
    }

    fun setVibrationStrength(strength: Int) {
        viewModelScope.launch {
            prefs.setVibrationStrength(strength)
            if (userPreferences.value.vibrationEnabled) {
                performHapticPulse(strength)
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setSoundEnabled(enabled) }
    }

    fun setKeepScreenOn(keepOn: Boolean) {
        viewModelScope.launch { prefs.setKeepScreenOn(keepOn) }
    }

    // --- SAF Local Backup & Restore ---
    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val p = prefs.getSnapshot()
                val json = withContext(Dispatchers.IO) {
                    repository.buildBackupJson(p.dailyTarget, p.themeMode)
                }
                withContext(Dispatchers.IO) {
                    appContext.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Could not open backup destination")
                }
                prefs.setLastBackupMillis(System.currentTimeMillis())
                _snackbarEvents.tryEmit("Backup saved successfully")
            } catch (e: Exception) {
                _snackbarEvents.tryEmit("Backup failed: ${e.message ?: "Unable to write file"}")
            }
        }
    }

    fun restoreBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val json = withContext(Dispatchers.IO) {
                    appContext.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Could not read backup file")
                }
                val payload = withContext(Dispatchers.IO) {
                    repository.restoreFromBackupJson(json)
                }
                prefs.setDailyTarget(payload.dailyTarget)
                prefs.setThemeMode(payload.themeMode)
                payload.tasbeehat.firstOrNull()?.let { prefs.setActiveTasbeehId(it.id) }
                // Reschedule enabled reminders
                payload.reminders.forEach { r ->
                    if (r.isEnabled) ReminderScheduler.scheduleReminder(appContext, r)
                    else ReminderScheduler.cancelReminder(appContext, r.id)
                }
                _snackbarEvents.tryEmit("Backup restored: ${payload.tasbeehat.size} Tasbeehat")
            } catch (e: Exception) {
                _snackbarEvents.tryEmit("Restore failed: Invalid backup file")
            }
        }
    }

    private fun performHapticPulse(strength: Int) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                mgr.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            val durationMs = when (strength) {
                1 -> 18L
                3 -> 55L
                else -> 32L
            }
            val amplitude = when (strength) {
                1 -> 80
                3 -> 220
                else -> 140
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Safe no-op on devices without vibrator service
        }
    }

    private fun performCelebrationVibration() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                mgr.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 80, 60, 120, 60, 180), -1))
            }
        } catch (_: Exception) {
        }
    }

    private fun playClickTone() {
        try {
            val tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 35)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
            viewModelScope.launch {
                kotlinx.coroutines.delay(80L)
                tone.release()
            }
        } catch (_: Exception) {
        }
    }

    companion object {
        fun formatTime(hour: Int, minute: Int): String {
            val amPm = if (hour < 12) "AM" else "PM"
            val h12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            return String.format(java.util.Locale.US, "%02d:%02d %s", h12, minute, amPm)
        }

        fun factory(
            context: Context,
            repository: TasbeehRepository,
            prefs: PreferencesManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NoorViewModel(context.applicationContext, repository, prefs) as T
            }
        }
    }
}
