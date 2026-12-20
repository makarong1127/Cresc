package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppMode
import com.example.data.AppState
import com.example.data.CoreCheckKey
import com.example.data.HeightEntry
import com.example.data.ReminderKind
import com.example.data.RoutineRepository
import com.example.reminder.ReminderScheduler
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CrescViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RoutineRepository(application.applicationContext)

    val appState: StateFlow<AppState> = repository.stateFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppState()
        )

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents = _toastEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            val snapshot = repository.getSnapshot()
            ReminderScheduler.scheduleAll(getApplication(), snapshot.mode, snapshot.reminders)
            WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setMode(mode: AppMode) {
        viewModelScope.launch {
            repository.setMode(mode)
            _toastEvents.emit("${mode.label} 전환 · 운동 알림 ${String.format("%02d:%02d", mode.defaultWorkoutHour, mode.defaultWorkoutMinute)}")
        }
    }

    fun setWaterGoal(goalMl: Int) {
        viewModelScope.launch { repository.setWaterGoal(goalMl) }
    }

    fun setWaterSnap(snapMl: Int) {
        viewModelScope.launch { repository.setWaterSnap(snapMl) }
    }

    fun setWaterMl(ml: Int) {
        viewModelScope.launch { repository.setWaterMl(ml) }
    }

    fun toggleCheck(key: CoreCheckKey) {
        viewModelScope.launch { repository.toggleCheck(key) }
    }

    fun toggleOutdoorSport() {
        viewModelScope.launch { repository.toggleOutdoorSport() }
    }

    fun markWorkoutStageComplete(stageIndex: Int) {
        viewModelScope.launch {
            repository.markWorkoutStageComplete(stageIndex)
            val label = when (stageIndex) {
                0 -> "야외 점프 코스"
                else -> "${stageIndex}단계 운동"
            }
            _toastEvents.emit("$label 완료 기록됨!")
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun updateReminder(kind: ReminderKind, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateReminder(kind, enabled, hour, minute)
            _toastEvents.emit("${kind.title.removePrefix("Cresc · ")} 알림 저장 (${String.format("%02d:%02d", hour, minute)})")
        }
    }

    fun addHeightEntry(entry: HeightEntry) {
        viewModelScope.launch {
            repository.addHeightEntry(entry)
            _toastEvents.emit("키 기록 저장 완료 (${String.format("%.1f", entry.heightCm)}cm)")
        }
    }

    fun deleteHeightEntry(dateKey: String) {
        viewModelScope.launch {
            repository.deleteHeightEntry(dateKey)
            _toastEvents.emit("기록이 삭제되었습니다")
        }
    }

    suspend fun exportJson(): String = repository.exportJson()

    fun importJson(jsonText: String) {
        viewModelScope.launch {
            val ok = repository.importJson(jsonText)
            _toastEvents.emit(if (ok) "JSON 백업을 성공적으로 복원했습니다." else "유효하지 않은 백업 파일입니다.")
        }
    }

    fun resetAll() {
        viewModelScope.launch {
            repository.resetAll()
            _toastEvents.emit("모든 기록과 설정이 초기화되었습니다.")
        }
    }
}
