package com.example

import android.app.Application
import com.example.data.PreferencesManager
import com.example.data.TasbeehRepository
import com.example.data.local.NoorDatabase
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NoorTasbeehApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: NoorDatabase by lazy { NoorDatabase.getInstance(this) }
    val repository: TasbeehRepository by lazy { TasbeehRepository(database.tasbeehDao(), database) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.createNotificationChannel(this)
        applicationScope.launch {
            repository.ensureSeeded()
        }
    }
}
