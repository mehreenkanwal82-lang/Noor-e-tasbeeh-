package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.TasbeehRepository
import com.example.data.local.NoorDatabase
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TasbeehPersistenceTest {

    private lateinit var context: Context
    private lateinit var db: NoorDatabase
    private lateinit var repo: TasbeehRepository
    private val testDbName = "test_noor_tasbeeh.db"

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(testDbName)
        db = Room.databaseBuilder(context, NoorDatabase::class.java, testDbName)
            .allowMainThreadQueries()
            .build()
        repo = TasbeehRepository(db.tasbeehDao(), db)
    }

    @After
    fun teardown() {
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }
        context.deleteDatabase(testDbName)
    }

    @Test
    fun `seeds all 13 authentic Tasbeehat and 4 reminders`() = runTest {
        repo.ensureSeeded()
        val list = repo.allTasbeehat.first()
        assertEquals(13, list.size)
        assertTrue(list.any { it.name == "Astaghfirullah" && it.arabicText == "أَسْتَغْفِرُ اللّٰهَ" })
        assertTrue(list.any { it.name == "SubhanAllah" && it.arabicText == "سُبْحَانَ اللّٰهِ" })
        assertTrue(list.any { it.name == "Alhamdulillah" && it.arabicText == "الْحَمْدُ لِلّٰهِ" })
        assertTrue(list.any { it.name == "Allahu Akbar" && it.arabicText == "اللّٰهُ أَكْبَرُ" })
        assertTrue(list.any { it.name == "Durood Ibrahim" })
        assertTrue(list.any { it.name == "Ya Raheem" && it.arabicText == "يَا رَحِيمُ" })

        val reminders = repo.getRemindersOnce()
        assertEquals(4, reminders.size)
    }

    @Test
    fun `counter increment, undo, and reset keep lifetime and daily records intact`() = runTest {
        repo.ensureSeeded()
        val subhan = repo.allTasbeehat.first().first { it.name == "SubhanAllah" }
        val today = "2026-12-20"

        repeat(5) {
            repo.incrementCount(subhan.id, dateIso = today)
        }

        var updated = repo.observeTasbeeh(subhan.id).first()!!
        assertEquals(5L, updated.currentCount)
        assertEquals(5L, updated.lifetimeCount)
        assertEquals(5L, repo.observeTotalForDate(today).first())

        // Undo last tap
        assertTrue(repo.undoLastTap(subhan.id))
        updated = repo.observeTasbeeh(subhan.id).first()!!
        assertEquals(4L, updated.currentCount)
        assertEquals(4L, updated.lifetimeCount)
        assertEquals(4L, repo.observeTotalForDate(today).first())

        // Reset clears currentCount but preserves lifetime & daily log
        repo.resetTasbeehCurrentCount(subhan.id)
        updated = repo.observeTasbeeh(subhan.id).first()!!
        assertEquals(0L, updated.currentCount)
        assertEquals(4L, updated.lifetimeCount)
        assertEquals(4L, repo.observeTotalForDate(today).first())

        // Undo after reset returns false
        assertFalse(repo.undoLastTap(subhan.id))
    }

    @Test
    fun `data persists across database close and reopen (simulated app restart)`() = runTest {
        repo.ensureSeeded()
        val astaghfirullah = repo.allTasbeehat.first().first { it.name == "Astaghfirullah" }
        val today = "2026-12-20"
        repeat(7) {
            repo.incrementCount(astaghfirullah.id, dateIso = today)
        }

        // Simulate app close & process restart
        db.close()

        val reopenedDb = Room.databaseBuilder(context, NoorDatabase::class.java, testDbName)
            .allowMainThreadQueries()
            .build()
        val reopenedRepo = TasbeehRepository(reopenedDb.tasbeehDao(), reopenedDb)

        val restored = reopenedRepo.observeTasbeeh(astaghfirullah.id).first()
        assertNotNull(restored)
        assertEquals(7L, restored!!.currentCount)
        assertEquals(7L, restored.lifetimeCount)
        assertEquals(7L, reopenedRepo.observeTotalForDate(today).first())

        db = reopenedDb
    }

    @Test
    fun `challenge increments atomically and completes at target while allowing continuation`() = runTest {
        repo.ensureSeeded()
        val durood = repo.allTasbeehat.first().first { it.name == "Durood Sharif" }
        val chId = repo.createChallenge(durood.id, "Mini Challenge", targetCount = 3L)

        assertFalse(repo.incrementCount(durood.id, chId, "2026-12-20"))
        assertFalse(repo.incrementCount(durood.id, chId, "2026-12-20"))
        assertTrue(repo.incrementCount(durood.id, chId, "2026-12-20")) // Hit 3/3!

        var ch = repo.allChallenges.first().first { it.id == chId }
        assertTrue(ch.isCompleted)
        assertEquals(3L, ch.completedCount)

        // Continuing past target does not trigger duplicate completion
        assertFalse(repo.incrementCount(durood.id, chId, "2026-12-20"))
        ch = repo.allChallenges.first().first { it.id == chId }
        assertEquals(4L, ch.completedCount)
        assertTrue(ch.isCompleted)
    }

    @Test
    fun `custom Tasbeeh CRUD and JSON backup restore round-trip safely`() = runTest {
        repo.ensureSeeded()
        val customId = repo.addCustomTasbeeh(
            name = "My Morning Zikr",
            arabicText = "يَا حَيُّ يَا قَيُّومُ",
            urduTransliteration = "یَا حَیُّ یَا قَیُّوْمُ",
            urduMeaning = "اے ہمیشہ زندہ اور قائم رکھنے والے",
            targetCount = 50L,
            targetDateIso = "2027-01-31"
        )
        repeat(3) { repo.incrementCount(customId, dateIso = "2026-12-20") }

        val json = repo.buildBackupJson(dailyTarget = 500L, themeMode = ThemeMode.DARK)

        // Delete custom record, then restore from backup JSON
        repo.deleteCustomTasbeeh(customId)
        assertTrue(repo.allTasbeehat.first().none { it.name == "My Morning Zikr" })
        assertEquals(13, repo.allTasbeehat.first().size)

        val payload = repo.restoreFromBackupJson(json)
        assertEquals(500L, payload.dailyTarget)
        assertEquals(ThemeMode.DARK, payload.themeMode)

        val restoredCustom = repo.allTasbeehat.first().firstOrNull { it.name == "My Morning Zikr" }
        assertNotNull(restoredCustom)
        assertEquals(3L, restoredCustom!!.currentCount)
        assertEquals(3L, restoredCustom.lifetimeCount)
    }
}
