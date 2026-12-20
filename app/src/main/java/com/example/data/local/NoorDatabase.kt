package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TasbeehEntity::class,
        DailyLogEntity::class,
        ChallengeEntity::class,
        UndoEntryEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun tasbeehDao(): TasbeehDao

    companion object {
        const val DB_NAME = "noor_tasbeeh.db"

        @Volatile
        private var INSTANCE: NoorDatabase? = null

        fun getInstance(context: Context): NoorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    DB_NAME
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                seedIfNeeded(getInstance(context))
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedIfNeeded(db: NoorDatabase) {
            val dao = db.tasbeehDao()
            if (dao.countTasbeehat() == 0) {
                dao.insertTasbeehat(PreloadedData.initialTasbeehat())
                // Seed a default 100,000 Zikr Challenge linked to Durood Sharif so users can start immediately
                val all = dao.getAllTasbeehatOnce()
                val durood = all.firstOrNull { it.name.equals("Durood Sharif", ignoreCase = true) }
                    ?: all.firstOrNull()
                if (durood != null && dao.getAllChallengesOnce().isEmpty()) {
                    dao.insertChallenge(
                        ChallengeEntity(
                            tasbeehId = durood.id,
                            title = "100,000 Durood Sharif Challenge",
                            targetCount = 100_000L,
                            completedCount = 0L,
                            isActive = true,
                            isCompleted = false
                        )
                    )
                }
            }
            if (dao.countReminders() == 0) {
                dao.insertReminders(PreloadedData.initialReminders())
            }
        }
    }
}
