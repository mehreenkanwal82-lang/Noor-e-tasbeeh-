package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tasbeehat")
data class TasbeehEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val arabicText: String,
    val urduTransliteration: String,
    val urduMeaning: String,
    val currentCount: Long = 0L,
    val lifetimeCount: Long = 0L,
    val targetCount: Long = 100L,
    val targetDateIso: String? = null,
    val category: String = "Zikr",
    val isCustom: Boolean = false,
    val sortOrder: Int = 0,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_logs",
    primaryKeys = ["dateIso", "tasbeehId"],
    indices = [Index(value = ["dateIso"]), Index(value = ["tasbeehId"])],
    foreignKeys = [
        ForeignKey(
            entity = TasbeehEntity::class,
            parentColumns = ["id"],
            childColumns = ["tasbeehId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class DailyLogEntity(
    val dateIso: String,
    val tasbeehId: Long,
    val count: Long = 0L,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "challenges",
    indices = [Index(value = ["tasbeehId"])],
    foreignKeys = [
        ForeignKey(
            entity = TasbeehEntity::class,
            parentColumns = ["id"],
            childColumns = ["tasbeehId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ChallengeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tasbeehId: Long,
    val title: String,
    val targetCount: Long = 100_000L,
    val completedCount: Long = 0L,
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val celebrationShown: Boolean = false,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null
)

@Entity(
    tableName = "undo_entries",
    indices = [Index(value = ["tasbeehId"])]
)
data class UndoEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tasbeehId: Long,
    val challengeId: Long?,
    val dateIso: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val message: String,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = false,
    val tasbeehId: Long? = null
)

data class DailyTotalRow(
    val dateIso: String,
    val totalCount: Long
)

data class HistoryLogRow(
    val dateIso: String,
    val tasbeehId: Long,
    val tasbeehName: String,
    val arabicText: String,
    val count: Long,
    val lastUpdatedMillis: Long
)
