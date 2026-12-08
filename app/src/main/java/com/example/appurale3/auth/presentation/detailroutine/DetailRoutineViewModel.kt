package com.example.appurale3.presentation.detailroutine

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appurale3.data.models.Activity
import com.example.appurale3.data.models.ActivityTimer
import com.example.appurale3.data.models.Routine
import com.example.appurale3.data.models.repositories.TimerRepository
import com.example.appurale3.data.repositories.RoutineRepository
import com.example.appurale3.ui.theme.totalSeconds
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailRoutineUiState(
    val routine: Routine? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showDeleteDialog: Boolean = false
)

@HiltViewModel
class DetailRoutineViewModel @Inject constructor(
    private val routineRepository: RoutineRepository,
    private val timerRepository: TimerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailRoutineUiState())
    val uiState: StateFlow<DetailRoutineUiState> = _uiState.asStateFlow()

    val routine: StateFlow<Routine?> = _uiState.asStateFlow().map { it.routine }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _uiState.value.routine)

    val activities: StateFlow<List<Activity>> = _uiState.asStateFlow().map { it.routine?.activities ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _uiState.value.routine?.activities ?: emptyList())

    private val _timers = MutableStateFlow<Map<String, ActivityTimer>>(emptyMap())
    val timers: StateFlow<Map<String, ActivityTimer>> = _timers

    fun loadRoutine(routineId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val routine = routineRepository.getRoutineById(routineId)
                if (routine == null) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Rutina no encontrada") }
                } else {
                    _uiState.update { it.copy(routine = routine, isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e("DetailRoutineVM", "Error cargando rutina", e)
                _uiState.update { it.copy(errorMessage = "Error al cargar: ${e.message}", isLoading = false) }
            }
        }
    }

    fun updateRoutine(updatedRoutine: Routine, onSuccess: () -> Unit = {}) {
        _uiState.update { it.copy(routine = updatedRoutine, isLoading = false) }
        viewModelScope.launch { routineRepository.updateRoutine(updatedRoutine) }
        onSuccess()
    }

    fun deleteRoutine(routineId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = routineRepository.deleteRoutine(routineId)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, showDeleteDialog = false) }
                    onSuccess()
                },
                onFailure = { exception ->
                    _uiState.update { it.copy(errorMessage = exception.message, isLoading = false, showDeleteDialog = false) }
                }
            )
        }
    }

    fun addActivity(activity: Activity) {
        val currentRoutine = _uiState.value.routine ?: return
        val updatedRoutine = currentRoutine.copy(activities = currentRoutine.activities + activity)
        updateRoutine(updatedRoutine)
    }

    fun removeActivity(activityId: String) {
        val currentRoutine = _uiState.value.routine ?: return
        val updatedRoutine = currentRoutine.copy(activities = currentRoutine.activities.filter { it.id != activityId })
        updateRoutine(updatedRoutine)
    }

    fun updateActivity(activityId: String, updatedActivity: Activity) {
        val currentRoutine = _uiState.value.routine ?: return
        val updatedActivities = currentRoutine.activities.map {
            if (it.id == activityId) updatedActivity else it
        }
        val updatedRoutine = currentRoutine.copy(activities = updatedActivities)
        updateRoutine(updatedRoutine)
    }

    fun toggleActivityCompletion(activityId: String) {
        val currentRoutine = _uiState.value.routine ?: return
        val updatedActivities = currentRoutine.activities.map { activity ->
            if (activity.id == activityId) activity.copy(completed = !activity.completed) else activity
        }
        val updatedRoutine = currentRoutine.copy(activities = updatedActivities)
        _uiState.update { it.copy(routine = updatedRoutine) }
        viewModelScope.launch { routineRepository.updateRoutine(updatedRoutine) }
    }

    fun toggleDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = !it.showDeleteDialog) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun loadTimer(activityId: String, userId: String) {
        viewModelScope.launch {
            val existingTimer = timerRepository.getTimer(userId, activityId)
            val timer = existingTimer ?: ActivityTimer(
                activityId = activityId,
                startTime = System.currentTimeMillis(),
                accumulatedTime = 0L,
                isRunning = true
            ).also { timerRepository.saveTimer(userId, it) }

            _timers.value = _timers.value + (activityId to timer)
        }
    }

    fun startTimer(activityId: String, userId: String) {
        val now = System.currentTimeMillis()
        val current = _timers.value[activityId]
        val updated = ActivityTimer(
            activityId = activityId,
            startTime = now,
            accumulatedTime = current?.accumulatedTime ?: 0L,
            isRunning = true
        )
        _timers.value = _timers.value + (activityId to updated)
        viewModelScope.launch { timerRepository.saveTimer(userId, updated) }
    }

    fun pauseTimer(activityId: String, userId: String) {
        val now = System.currentTimeMillis()
        val current = _timers.value[activityId] ?: return
        val elapsed = if (current.startTime != null) now - current.startTime else 0L
        val updated = current.copy(
            accumulatedTime = current.accumulatedTime + elapsed,
            startTime = null,
            isRunning = false
        )
        _timers.value = _timers.value + (activityId to updated)
        viewModelScope.launch { timerRepository.saveTimer(userId, updated) }
    }

    fun getTimeLeft(activity: Activity, now: Long): Long {
        val timer = _timers.value[activity.id]
        // BUG CORREGIDO: Usar durationMillis o totalSeconds
        val totalMillis = totalSeconds(activity.duration, activity.durationSeconds) * 1000L

        val elapsed = if (timer?.isRunning == true && timer.startTime != null) {
            timer.accumulatedTime + (now - timer.startTime)
        } else {
            timer?.accumulatedTime ?: 0L
        }
        return (totalMillis - elapsed).coerceAtLeast(0)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getRoutineStartTime(hour: String): Long {
        val today = java.time.LocalDate.now()
        val time = java.time.LocalTime.parse(hour)
        return java.time.LocalDateTime.of(today, time)
            .atZone(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getActivityStartTime(routine: Routine, currentIndex: Int): Long {
        val routineStart = getRoutineStartTime(routine.hour)
        // BUG CORREGIDO: Sumar segundos también
        val previousDurations = routine.activities
            .take(currentIndex)
            .sumOf { totalSeconds(it.duration, it.durationSeconds) * 1000L }
        return routineStart + previousDurations
    }
}