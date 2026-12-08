package com.example.appurale3.auth.presentation.addroutine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appurale3.data.models.Routine
import com.example.appurale3.data.repositories.RoutineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import com.example.appurale3.data.models.Activity
import com.example.appurale3.auth.presentation.common.parseDuration

// Valores por defecto: la fecha de hoy y la hora actual
private fun todayString(): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

private fun nowString(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

data class AddRoutineUiState(
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val date: String = todayString(),
    val hour: String = nowString(),
    val durationHours: String = "",
    val durationMinutes: String = "",
    val durationSeconds: String = "",
    val soundUri: String = "",
    val activities: List<Activity> = emptyList(),
    val currentActivityName: String = "",
    val currentActivityDescription: String = "",
    val currentActivityDuration: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    // Campos con error (se marcan en rojo en la pantalla)
    val nameError: Boolean = false,
    val descriptionError: Boolean = false,
    val categoryError: Boolean = false,
    val dateError: Boolean = false,
    val hourError: Boolean = false,
    val durationError: Boolean = false
)

@HiltViewModel
class AddRoutineViewModel @Inject constructor(
    private val routineRepository: RoutineRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddRoutineUiState())
    val uiState: StateFlow<AddRoutineUiState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, nameError = false, errorMessage = null) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description, descriptionError = false, errorMessage = null) }
    }

    fun updateCategory(category: String) {
        _uiState.update { it.copy(category = category, categoryError = false, errorMessage = null) }
    }

    fun updateDate(date: String) {
        _uiState.update { it.copy(date = date, dateError = false, errorMessage = null) }
    }

    fun updateHour(hour: String) {
        _uiState.update { it.copy(hour = hour, hourError = false, errorMessage = null) }
    }

    fun updateDurationHours(value: String) {
        _uiState.update { it.copy(durationHours = value, durationError = false, errorMessage = null) }
    }

    fun updateDurationMinutes(value: String) {
        _uiState.update { it.copy(durationMinutes = value, durationError = false, errorMessage = null) }
    }

    fun updateDurationSeconds(value: String) {
        _uiState.update { it.copy(durationSeconds = value, durationError = false, errorMessage = null) }
    }

    fun updateSoundUri(uri: String) {
        _uiState.update { it.copy(soundUri = uri) }
    }

    fun updateCurrentActivityName(name: String) {
        _uiState.update { it.copy(currentActivityName = name) }
    }

    fun updateCurrentActivityDescription(description: String) {
        _uiState.update { it.copy(currentActivityDescription = description) }
    }

    fun updateCurrentActivityDuration(duration: String) {
        _uiState.update { it.copy(currentActivityDuration = duration) }
    }

    fun addActivity() {
        val currentState = _uiState.value
        if (currentState.currentActivityName.isNotBlank()) {
            val newActivity = Activity(
                id = System.currentTimeMillis().toString(),
                name = currentState.currentActivityName,
                description = currentState.currentActivityDescription,
                duration = currentState.currentActivityDuration.toIntOrNull() ?: 0,
                active = true
            )
            _uiState.update {
                it.copy(
                    activities = it.activities + newActivity,
                    currentActivityName = "",
                    currentActivityDescription = "",
                    currentActivityDuration = ""
                )
            }
        }
    }

    fun removeActivity(activityId: String) {
        _uiState.update {
            it.copy(activities = it.activities.filter { act -> act.id != activityId })
        }
    }

    fun toggleActivityActive(activityId: String) {
        _uiState.update { state ->
            val updatedActivities = state.activities.map { activity ->
                if (activity.id == activityId) {
                    activity.copy(active = !activity.active)
                } else {
                    activity
                }
            }
            state.copy(activities = updatedActivities)
        }
    }

    private fun parseDate(dateString: String): Date? {
        return try {
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            format.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    fun saveRoutine(userId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }

            val currentState = _uiState.value
            val MAX_CHARS = 500

            val (durationMinutesTotal, durationSecondsExtra) = parseDuration(
                currentState.durationHours,
                currentState.durationMinutes,
                currentState.durationSeconds
            )
            val dateObj = parseDate(currentState.date)

            val nameError = currentState.name.isBlank()
            val descriptionError = currentState.description.isBlank() ||
                    currentState.description.length > MAX_CHARS
            val categoryError = currentState.category.isBlank()
            val dateError = dateObj == null
            val hourError = currentState.hour.isBlank()
            val durationError = durationMinutesTotal == 0 && durationSecondsExtra == 0

            if (nameError || descriptionError || categoryError || dateError || hourError || durationError) {
                val message = when {
                    currentState.description.length > MAX_CHARS ->
                        "La descripción excede el límite de $MAX_CHARS caracteres"
                    else -> "No se pudo guardar: completa o corrige los campos marcados en rojo"
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = message,
                        nameError = nameError,
                        descriptionError = descriptionError,
                        categoryError = categoryError,
                        dateError = dateError,
                        hourError = hourError,
                        durationError = durationError
                    )
                }
                return@launch
            }

            val routine = Routine(
                name = currentState.name.trim(),
                nameLowercase = currentState.name.trim().lowercase(),
                description = currentState.description,
                category = currentState.category,
                date = dateObj,
                hour = currentState.hour,
                duration = durationMinutesTotal,
                durationSeconds = durationSecondsExtra,
                soundUri = currentState.soundUri,
                activities = currentState.activities,
                userId = userId
            )

            val result = routineRepository.saveRoutine(routine)

            result.fold(
                onSuccess = { id ->
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = "✓ Rutina guardada correctamente")
                    }
                    onSuccess()
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al guardar los datos: ${exception.message}"
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}