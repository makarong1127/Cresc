package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.reminder.ReminderScheduler
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

val Context.crescDataStore: DataStore<Preferences> by preferencesDataStore(name = "cresc_routine_store")

class RoutineRepository(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("app_mode")
        val WATER_GOAL_ML = intPreferencesKey("water_goal_ml")
        val WATER_SNAP_ML = intPreferencesKey("water_snap_ml")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val LOGS_JSON = stringPreferencesKey("logs_json")
        val HEIGHTS_JSON = stringPreferencesKey("heights_json")
        val REMINDERS_JSON = stringPreferencesKey("reminders_json")
        val GITHUB_REPO = stringPreferencesKey("github_repo")
        val AUTO_CHECK_UPDATE = booleanPreferencesKey("auto_check_update")
        val LAST_SYNCED = longPreferencesKey("last_synced_ms")
    }

    val stateFlow: Flow<AppState> = context.crescDataStore.data.map { prefs ->
        parseState(prefs)
    }

    suspend fun getSnapshot(): AppState = stateFlow.first()

    suspend fun setMode(mode: AppMode) {
        val updatedReminders: Map<ReminderKind, ReminderSetting>
        context.crescDataStore.edit { prefs ->
            prefs[Keys.MODE] = mode.id
            val currentReminders = parseReminders(prefs[Keys.REMINDERS_JSON])
            val workout = currentReminders[ReminderKind.WORKOUT] ?: ReminderSetting(ReminderKind.WORKOUT)
            val newMap = currentReminders.toMutableMap()
            newMap[ReminderKind.WORKOUT] = workout.copy(
                hour = mode.defaultWorkoutHour,
                minute = mode.defaultWorkoutMinute
            )
            prefs[Keys.REMINDERS_JSON] = encodeReminders(newMap)
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        val state = getSnapshot()
        updatedReminders = state.reminders
        ReminderScheduler.scheduleAll(context, state.mode, updatedReminders)
        WidgetUpdater.updateAllWidgets(context)
    }

    suspend fun setWaterGoal(goalMl: Int) {
        val clamped = if (goalMl <= 1500) 1500 else 2000
        context.crescDataStore.edit { prefs ->
            prefs[Keys.WATER_GOAL_ML] = clamped
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        WidgetUpdater.updateAllWidgets(context)
    }

    suspend fun setWaterSnap(snapMl: Int) {
        val clamped = if (snapMl <= 50) 50 else 100
        context.crescDataStore.edit { prefs ->
            prefs[Keys.WATER_SNAP_ML] = clamped
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.crescDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setUpdateConfig(githubRepo: String, autoCheck: Boolean) {
        val clean = githubRepo.trim()
            .removePrefix("https://github.com/")
            .removeSuffix("/")
            .removeSuffix(".git")
        context.crescDataStore.edit { prefs ->
            prefs[Keys.GITHUB_REPO] = clean
            prefs[Keys.AUTO_CHECK_UPDATE] = autoCheck
        }
    }

    suspend fun setWaterMl(ml: Int, dateKey: String = DateUtils.todayKey()) {
        context.crescDataStore.edit { prefs ->
            val logs = parseLogs(prefs[Keys.LOGS_JSON]).toMutableMap()
            val current = logs[dateKey] ?: DayLog(dateKey)
            val goal = prefs[Keys.WATER_GOAL_ML] ?: 2000
            logs[dateKey] = current.copy(waterMl = ml.coerceIn(0, goal))
            prefs[Keys.LOGS_JSON] = encodeLogs(logs)
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        WidgetUpdater.updateAllWidgets(context)
    }

    suspend fun toggleCheck(key: CoreCheckKey, dateKey: String = DateUtils.todayKey()) {
        context.crescDataStore.edit { prefs ->
            val logs = parseLogs(prefs[Keys.LOGS_JSON]).toMutableMap()
            val cur = logs[dateKey] ?: DayLog(dateKey)
            val next = when (key) {
                CoreCheckKey.BREAKFAST -> cur.copy(mealBreakfast = !cur.mealBreakfast)
                CoreCheckKey.LUNCH -> cur.copy(mealLunch = !cur.mealLunch)
                CoreCheckKey.DINNER -> cur.copy(mealDinner = !cur.mealDinner)
                CoreCheckKey.WORKOUT_1 -> cur.copy(workoutStage1 = !cur.workoutStage1)
                CoreCheckKey.WORKOUT_2 -> cur.copy(workoutStage2 = !cur.workoutStage2)
                CoreCheckKey.WORKOUT_3 -> cur.copy(workoutStage3 = !cur.workoutStage3)
                CoreCheckKey.SLEEP_PREP -> cur.copy(sleepPrepDone = !cur.sleepPrepDone)
                CoreCheckKey.SUPPLEMENT -> cur.copy(supplementDone = !cur.supplementDone)
            }
            logs[dateKey] = next
            prefs[Keys.LOGS_JSON] = encodeLogs(logs)
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        WidgetUpdater.updateAllWidgets(context)
    }

    suspend fun toggleOutdoorSport(dateKey: String = DateUtils.todayKey()) {
        context.crescDataStore.edit { prefs ->
            val logs = parseLogs(prefs[Keys.LOGS_JSON]).toMutableMap()
            val cur = logs[dateKey] ?: DayLog(dateKey)
            logs[dateKey] = cur.copy(outdoorSportDone = !cur.outdoorSportDone)
            prefs[Keys.LOGS_JSON] = encodeLogs(logs)
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        WidgetUpdater.updateAllWidgets(context)
    }

    suspend fun markWorkoutStageComplete(stageIndex: Int, dateKey: String = DateUtils.todayKey()) {
        context.crescDataStore.edit { prefs ->
            val logs = parseLogs(prefs[Keys.LOGS_JSON]).toMutableMap()
            val cur = logs[dateKey] ?: DayLog(dateKey)
            logs[dateKey] = when (stageIndex) {
                0 -> cur.copy(outdoorSportDone = true)
                1 -> cur.copy(workoutStage1 = true)
                2 -> cur.copy(workoutStage2 = true)
                3 -> cur.copy(workoutStage3 = true)
                else -> cur
            }
            prefs[Keys.LOGS_JSON] = encodeLogs(logs)
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        WidgetUpdater.updateAllWidgets(context)
    }

    suspend fun updateReminder(kind: ReminderKind, enabled: Boolean, hour: Int, minute: Int) {
        context.crescDataStore.edit { prefs ->
            val map = parseReminders(prefs[Keys.REMINDERS_JSON]).toMutableMap()
            map[kind] = ReminderSetting(kind, enabled, hour.coerceIn(0, 23), minute.coerceIn(0, 59))
            prefs[Keys.REMINDERS_JSON] = encodeReminders(map)
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        val state = getSnapshot()
        ReminderScheduler.scheduleAll(context, state.mode, state.reminders)
    }

    suspend fun addHeightEntry(entry: HeightEntry) {
        context.crescDataStore.edit { prefs ->
            val list = parseHeights(prefs[Keys.HEIGHTS_JSON])
                .filterNot { it.dateKey == entry.dateKey }
                .toMutableList()
            list.add(entry)
            list.sortBy { it.dateKey }
            prefs[Keys.HEIGHTS_JSON] = encodeHeights(list)
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
    }

    suspend fun deleteHeightEntry(dateKey: String) {
        context.crescDataStore.edit { prefs ->
            val list = parseHeights(prefs[Keys.HEIGHTS_JSON]).filterNot { it.dateKey == dateKey }
            prefs[Keys.HEIGHTS_JSON] = encodeHeights(list)
        }
    }

    suspend fun exportJson(): String {
        val state = getSnapshot()
        val root = JSONObject()
        root.put("app", "Cresc")
        root.put("schemaVersion", 2)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("mode", state.mode.id)
        root.put("waterGoalMl", state.waterGoalMl)
        root.put("waterSnapMl", state.waterSnapMl)
        root.put("soundEnabled", state.soundEnabled)
        root.put("githubRepo", state.githubRepo)
        root.put("autoCheckUpdate", state.autoCheckUpdate)
        root.put("logs", JSONArray(encodeLogs(state.logsByDate)))
        root.put("heights", JSONArray(encodeHeights(state.heightEntries)))
        root.put("reminders", JSONArray(encodeReminders(state.reminders)))
        return root.toString(2)
    }

    suspend fun importJson(jsonText: String): Boolean = runCatching {
        val root = JSONObject(jsonText)
        val mode = AppMode.fromId(root.optString("mode", AppMode.VACATION.id))
        val waterGoal = if (root.optInt("waterGoalMl", 2000) <= 1500) 1500 else 2000
        val waterSnap = if (root.optInt("waterSnapMl", 100) <= 50) 50 else 100
        val sound = root.optBoolean("soundEnabled", true)
        val githubRepo = root.optString("githubRepo", "")
        val autoCheck = root.optBoolean("autoCheckUpdate", true)
        val logsStr = root.optJSONArray("logs")?.toString() ?: "[]"
        val heightsStr = root.optJSONArray("heights")?.toString() ?: "[]"
        val remindersStr = root.optJSONArray("reminders")?.toString() ?: "[]"

        context.crescDataStore.edit { prefs ->
            prefs[Keys.MODE] = mode.id
            prefs[Keys.WATER_GOAL_ML] = waterGoal
            prefs[Keys.WATER_SNAP_ML] = waterSnap
            prefs[Keys.SOUND_ENABLED] = sound
            prefs[Keys.GITHUB_REPO] = githubRepo
            prefs[Keys.AUTO_CHECK_UPDATE] = autoCheck
            prefs[Keys.LOGS_JSON] = logsStr
            prefs[Keys.HEIGHTS_JSON] = heightsStr
            prefs[Keys.REMINDERS_JSON] = remindersStr
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        val state = getSnapshot()
        ReminderScheduler.scheduleAll(context, state.mode, state.reminders)
        WidgetUpdater.updateAllWidgets(context)
        true
    }.getOrDefault(false)

    suspend fun resetAll() {
        ReminderScheduler.cancelAll(context)
        context.crescDataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.LAST_SYNCED] = System.currentTimeMillis()
        }
        WidgetUpdater.updateAllWidgets(context)
    }

    companion object {
        fun parseState(prefs: Preferences): AppState {
            val mode = AppMode.fromId(prefs[Keys.MODE])
            val waterGoal = prefs[Keys.WATER_GOAL_ML] ?: 2000
            val waterSnap = prefs[Keys.WATER_SNAP_ML] ?: 100
            val sound = prefs[Keys.SOUND_ENABLED] ?: true
            val logs = parseLogs(prefs[Keys.LOGS_JSON])
            val heights = parseHeights(prefs[Keys.HEIGHTS_JSON])
            val reminders = parseReminders(prefs[Keys.REMINDERS_JSON])
            val githubRepo = prefs[Keys.GITHUB_REPO] ?: ""
            val autoCheck = prefs[Keys.AUTO_CHECK_UPDATE] ?: true
            val synced = prefs[Keys.LAST_SYNCED] ?: System.currentTimeMillis()
            return AppState(
                mode = mode,
                waterGoalMl = waterGoal,
                waterSnapMl = waterSnap,
                soundEnabled = sound,
                logsByDate = logs,
                heightEntries = heights,
                reminders = reminders,
                githubRepo = githubRepo,
                autoCheckUpdate = autoCheck,
                lastSyncedAtMillis = synced
            )
        }

        private fun parseLogs(raw: String?): Map<String, DayLog> {
            if (raw.isNullOrBlank()) return emptyMap()
            return runCatching {
                val arr = JSONArray(raw)
                val map = mutableMapOf<String, DayLog>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val dateKey = o.getString("dateKey")
                    map[dateKey] = DayLog(
                        dateKey = dateKey,
                        mealBreakfast = o.optBoolean("mealBreakfast", false),
                        mealLunch = o.optBoolean("mealLunch", false),
                        mealDinner = o.optBoolean("mealDinner", false),
                        workoutStage1 = o.optBoolean("workoutStage1", false),
                        workoutStage2 = o.optBoolean("workoutStage2", false),
                        workoutStage3 = o.optBoolean("workoutStage3", false),
                        outdoorSportDone = o.optBoolean("outdoorSportDone", false),
                        sleepPrepDone = o.optBoolean("sleepPrepDone", false),
                        supplementDone = o.optBoolean("supplementDone", false),
                        waterMl = o.optInt("waterMl", 0)
                    )
                }
                map
            }.getOrDefault(emptyMap())
        }

        private fun encodeLogs(map: Map<String, DayLog>): String {
            val arr = JSONArray()
            map.values.sortedBy { it.dateKey }.forEach { log ->
                val o = JSONObject()
                o.put("dateKey", log.dateKey)
                o.put("mealBreakfast", log.mealBreakfast)
                o.put("mealLunch", log.mealLunch)
                o.put("mealDinner", log.mealDinner)
                o.put("workoutStage1", log.workoutStage1)
                o.put("workoutStage2", log.workoutStage2)
                o.put("workoutStage3", log.workoutStage3)
                o.put("outdoorSportDone", log.outdoorSportDone)
                o.put("sleepPrepDone", log.sleepPrepDone)
                o.put("supplementDone", log.supplementDone)
                o.put("waterMl", log.waterMl)
                arr.put(o)
            }
            return arr.toString()
        }

        private fun parseHeights(raw: String?): List<HeightEntry> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                val list = mutableListOf<HeightEntry>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        HeightEntry(
                            dateKey = o.getString("dateKey"),
                            heightCm = o.getDouble("heightCm").toFloat(),
                            postureMemo = o.optString("postureMemo", ""),
                            conditionNote = o.optString("conditionNote", "")
                        )
                    )
                }
                list.sortedBy { it.dateKey }
            }.getOrDefault(emptyList())
        }

        private fun encodeHeights(list: List<HeightEntry>): String {
            val arr = JSONArray()
            list.forEach { entry ->
                val o = JSONObject()
                o.put("dateKey", entry.dateKey)
                o.put("heightCm", entry.heightCm.toDouble())
                o.put("postureMemo", entry.postureMemo)
                o.put("conditionNote", entry.conditionNote)
                arr.put(o)
            }
            return arr.toString()
        }

        private fun parseReminders(raw: String?): Map<ReminderKind, ReminderSetting> {
            val defaults = ReminderKind.entries.associateWith { ReminderSetting(it) }.toMutableMap()
            if (raw.isNullOrBlank()) return defaults
            return runCatching {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val kind = ReminderKind.entries.firstOrNull { it.id == o.optString("id") } ?: continue
                    defaults[kind] = ReminderSetting(
                        kind = kind,
                        enabled = o.optBoolean("enabled", kind.defaultEnabled),
                        hour = o.optInt("hour", kind.defaultHour).coerceIn(0, 23),
                        minute = o.optInt("minute", kind.defaultMinute).coerceIn(0, 59)
                    )
                }
                defaults
            }.getOrDefault(defaults)
        }

        private fun encodeReminders(map: Map<ReminderKind, ReminderSetting>): String {
            val arr = JSONArray()
            ReminderKind.entries.forEach { kind ->
                val s = map[kind] ?: ReminderSetting(kind)
                val o = JSONObject()
                o.put("id", kind.id)
                o.put("enabled", s.enabled)
                o.put("hour", s.hour)
                o.put("minute", s.minute)
                arr.put(o)
            }
            return arr.toString()
        }
    }
}
