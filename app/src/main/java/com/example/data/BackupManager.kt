package com.example.data

import com.example.data.local.ChallengeEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.TasbeehEntity
import com.example.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val version: Int,
    val exportedAtMillis: Long,
    val tasbeehat: List<TasbeehEntity>,
    val dailyLogs: List<DailyLogEntity>,
    val challenges: List<ChallengeEntity>,
    val reminders: List<ReminderEntity>,
    val dailyTarget: Long,
    val themeMode: ThemeMode
)

object BackupManager {
    private const val BACKUP_VERSION = 1

    fun serialize(payload: BackupPayload): String {
        val root = JSONObject()
        root.put("app", "Noor-e-Tasbeeh")
        root.put("version", payload.version)
        root.put("exportedAtMillis", payload.exportedAtMillis)
        root.put("dailyTarget", payload.dailyTarget)
        root.put("themeMode", payload.themeMode.name)

        val tasbeehArray = JSONArray()
        for (t in payload.tasbeehat) {
            tasbeehArray.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("name", t.name)
                    put("arabicText", t.arabicText)
                    put("urduTransliteration", t.urduTransliteration)
                    put("urduMeaning", t.urduMeaning)
                    put("currentCount", t.currentCount)
                    put("lifetimeCount", t.lifetimeCount)
                    put("targetCount", t.targetCount)
                    put("targetDateIso", t.targetDateIso ?: JSONObject.NULL)
                    put("category", t.category)
                    put("isCustom", t.isCustom)
                    put("sortOrder", t.sortOrder)
                    put("lastUpdatedMillis", t.lastUpdatedMillis)
                }
            )
        }
        root.put("tasbeehat", tasbeehArray)

        val logsArray = JSONArray()
        for (l in payload.dailyLogs) {
            logsArray.put(
                JSONObject().apply {
                    put("dateIso", l.dateIso)
                    put("tasbeehId", l.tasbeehId)
                    put("count", l.count)
                    put("lastUpdatedMillis", l.lastUpdatedMillis)
                }
            )
        }
        root.put("dailyLogs", logsArray)

        val challengesArray = JSONArray()
        for (c in payload.challenges) {
            challengesArray.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("tasbeehId", c.tasbeehId)
                    put("title", c.title)
                    put("targetCount", c.targetCount)
                    put("completedCount", c.completedCount)
                    put("isActive", c.isActive)
                    put("isCompleted", c.isCompleted)
                    put("celebrationShown", c.celebrationShown)
                    put("startedAtMillis", c.startedAtMillis)
                    put("completedAtMillis", c.completedAtMillis ?: JSONObject.NULL)
                }
            )
        }
        root.put("challenges", challengesArray)

        val remindersArray = JSONArray()
        for (r in payload.reminders) {
            remindersArray.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("message", r.message)
                    put("hour", r.hour)
                    put("minute", r.minute)
                    put("isEnabled", r.isEnabled)
                    put("tasbeehId", r.tasbeehId ?: JSONObject.NULL)
                }
            )
        }
        root.put("reminders", remindersArray)

        return root.toString(2)
    }

    fun deserialize(jsonString: String): BackupPayload {
        val root = JSONObject(jsonString)
        val version = root.optInt("version", BACKUP_VERSION)
        val exportedAt = root.optLong("exportedAtMillis", System.currentTimeMillis())
        val dailyTarget = root.optLong("dailyTarget", 300L).coerceAtLeast(1L)
        val themeMode = runCatching {
            ThemeMode.valueOf(root.optString("themeMode", ThemeMode.SYSTEM.name))
        }.getOrDefault(ThemeMode.SYSTEM)

        val tasbeehat = mutableListOf<TasbeehEntity>()
        val tArr = root.getJSONArray("tasbeehat")
        for (i in 0 until tArr.length()) {
            val o = tArr.getJSONObject(i)
            tasbeehat.add(
                TasbeehEntity(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    arabicText = o.optString("arabicText", ""),
                    urduTransliteration = o.optString("urduTransliteration", ""),
                    urduMeaning = o.optString("urduMeaning", ""),
                    currentCount = o.optLong("currentCount", 0L).coerceAtLeast(0L),
                    lifetimeCount = o.optLong("lifetimeCount", 0L).coerceAtLeast(0L),
                    targetCount = o.optLong("targetCount", 0L).coerceAtLeast(0L),
                    targetDateIso = if (o.isNull("targetDateIso")) null else o.optString("targetDateIso"),
                    category = o.optString("category", "Zikr"),
                    isCustom = o.optBoolean("isCustom", false),
                    sortOrder = o.optInt("sortOrder", i + 1),
                    lastUpdatedMillis = o.optLong("lastUpdatedMillis", System.currentTimeMillis())
                )
            )
        }
        require(tasbeehat.isNotEmpty()) { "Backup file contains no Tasbeeh records." }
        val validIds = tasbeehat.map { it.id }.toSet()

        val logs = mutableListOf<DailyLogEntity>()
        val lArr = root.optJSONArray("dailyLogs") ?: JSONArray()
        for (i in 0 until lArr.length()) {
            val o = lArr.getJSONObject(i)
            val tid = o.getLong("tasbeehId")
            if (tid in validIds) {
                logs.add(
                    DailyLogEntity(
                        dateIso = o.getString("dateIso"),
                        tasbeehId = tid,
                        count = o.optLong("count", 0L).coerceAtLeast(0L),
                        lastUpdatedMillis = o.optLong("lastUpdatedMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        val challenges = mutableListOf<ChallengeEntity>()
        val cArr = root.optJSONArray("challenges") ?: JSONArray()
        for (i in 0 until cArr.length()) {
            val o = cArr.getJSONObject(i)
            val tid = o.getLong("tasbeehId")
            if (tid in validIds) {
                challenges.add(
                    ChallengeEntity(
                        id = o.getLong("id"),
                        tasbeehId = tid,
                        title = o.getString("title"),
                        targetCount = o.optLong("targetCount", 100_000L).coerceAtLeast(1L),
                        completedCount = o.optLong("completedCount", 0L).coerceAtLeast(0L),
                        isActive = o.optBoolean("isActive", true),
                        isCompleted = o.optBoolean("isCompleted", false),
                        celebrationShown = o.optBoolean("celebrationShown", false),
                        startedAtMillis = o.optLong("startedAtMillis", System.currentTimeMillis()),
                        completedAtMillis = if (o.isNull("completedAtMillis")) null else o.optLong("completedAtMillis")
                    )
                )
            }
        }

        val reminders = mutableListOf<ReminderEntity>()
        val rArr = root.optJSONArray("reminders") ?: JSONArray()
        for (i in 0 until rArr.length()) {
            val o = rArr.getJSONObject(i)
            reminders.add(
                ReminderEntity(
                    id = o.getInt("id"),
                    title = o.getString("title"),
                    message = o.optString("message", ""),
                    hour = o.optInt("hour", 6).coerceIn(0, 23),
                    minute = o.optInt("minute", 0).coerceIn(0, 59),
                    isEnabled = o.optBoolean("isEnabled", false),
                    tasbeehId = if (o.isNull("tasbeehId")) null else o.optLong("tasbeehId")
                )
            )
        }

        return BackupPayload(
            version = version,
            exportedAtMillis = exportedAt,
            tasbeehat = tasbeehat,
            dailyLogs = logs,
            challenges = challenges,
            reminders = reminders,
            dailyTarget = dailyTarget,
            themeMode = themeMode
        )
    }
}
