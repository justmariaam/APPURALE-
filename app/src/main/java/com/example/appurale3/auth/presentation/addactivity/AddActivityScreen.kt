package com.example.appurale3.presentation.addactivity

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appurale3.auth.presentation.common.DurationFields
import com.example.appurale3.auth.presentation.common.FeedbackBanner
import com.example.appurale3.auth.presentation.common.parseDuration
import com.example.appurale3.auth.presentation.common.splitMinutes
import com.example.appurale3.data.models.Activity
import com.example.appurale3.data.receiver.ActivityAlarmReceiver
import com.example.appurale3.presentation.detailroutine.DetailRoutineViewModel
import com.example.appurale3.ui.theme.durationMillis
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Date
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityScreen(
    routineId: String,
    viewModel: DetailRoutineViewModel,
    existingActivity: Activity? = null,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(existingActivity?.name ?: "") }
    var description by remember { mutableStateOf(existingActivity?.description ?: "") }
    val initialSplit = splitMinutes(existingActivity?.duration ?: 0)
    var durationHours by remember { mutableStateOf(initialSplit.first) }
    var durationMinutes by remember { mutableStateOf(initialSplit.second) }
    var durationSeconds by remember {
        mutableStateOf(existingActivity?.durationSeconds?.takeIf { it > 0 }?.toString() ?: "")
    }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var durationError by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val isEditing = existingActivity != null
    val MAX_CHARS = 500

    fun convertToMillis(date: Date?, hour: String): Long {
        return try {
            if (date == null || hour.isEmpty()) return System.currentTimeMillis()
            val calendar = Calendar.getInstance()
            calendar.time = date
            val parts = hour.split(":")
            calendar.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
            calendar.set(Calendar.MINUTE, parts[1].toInt())
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            calendar.timeInMillis
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    fun calculateStartTime(): Long {
        val routine = viewModel.routine.value ?: return System.currentTimeMillis()
        val startTime = convertToMillis(routine.date, routine.hour)
        var startTimeAccumulated = startTime
        val currentActivities = viewModel.activities.value
        currentActivities.forEach { act ->
            startTimeAccumulated += act.durationMillis()
        }
        return startTimeAccumulated
    }

    fun scheduleActivity(context: Context, activity: Activity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val durationMs = activity.durationMillis()
        val calculatedStart = calculateStartTime()

        // Obtenemos el sonido de la rutina
        val routineSoundUri = viewModel.routine.value?.soundUri ?: ""

        // No programar si la hora ya pasó
        if (calculatedStart <= System.currentTimeMillis()) return

        val intent = Intent(context, ActivityAlarmReceiver::class.java).apply {
            putExtra("ACTIVITY_NAME", activity.name)
            putExtra("DURATION_MS", durationMs)
            putExtra("SOUND_URI", routineSoundUri) // <-- Pasamos el sonido a la alarma
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            activity.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calculatedStart,
                pendingIntent
            )
        } catch (e: SecurityException) {
            Toast.makeText(context, "Error de permisos de alarma", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            delay(1500)
            onNavigateBack()
        }
    }

    fun validateAndSave() {
        if (successMessage != null) return
        val (durationMin, durationSec) = parseDuration(durationHours, durationMinutes, durationSeconds)
        val nameInvalid = name.isBlank()
        val descTooLong = description.length > MAX_CHARS
        val durationInvalid = durationMin == 0 && durationSec == 0

        durationError = durationInvalid

        if (nameInvalid || descTooLong || durationInvalid) {
            errorMessage = when {
                descTooLong -> "La nota excede el límite de $MAX_CHARS caracteres"
                else -> "No se pudo guardar: completa o corrige los campos marcados en rojo"
            }
            showError = true
            return
        }

        val activity = Activity(
            id = existingActivity?.id ?: UUID.randomUUID().toString(),
            name = name.trim(),
            description = description,
            duration = durationMin,
            durationSeconds = durationSec,
            completed = existingActivity?.completed ?: false
        )

        try {
            if (isEditing) {
                viewModel.updateActivity(activity.id, activity)
                scheduleActivity(context, activity) // <-- BUG CORREGIDO: Reprogramar alarma al editar
                successMessage = "✓ Actividad actualizada correctamente"
            } else {
                scheduleActivity(context, activity)
                viewModel.addActivity(activity)
                successMessage = "✓ Actividad guardada correctamente"
            }
            showError = false
        } catch (e: Exception) {
            errorMessage = "Error al guardar los datos. Inténtalo de nuevo"
            showError = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Editar Actividad" else "Agregar Actividad",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    TextButton(onClick = { validateAndSave() }) {
                        Icon(Icons.Default.Check, contentDescription = "Guardar")
                        Text("Guardar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (showError) FeedbackBanner(message = errorMessage, isError = true)
            successMessage?.let { FeedbackBanner(message = it, isError = false) }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; showError = false },
                label = { Text("Nombre de la actividad *") },
                placeholder = { Text("Ej: Correr 5km") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = showError && name.isBlank(),
                supportingText = {
                    if (showError && name.isBlank()) {
                        Text("⚠ El nombre es obligatorio", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                }
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; showError = false },
                label = { Text("Nota / Descripción (opcional)") },
                placeholder = { Text("Escribe una nota o descripción...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6,
                isError = showError && description.length > MAX_CHARS,
                supportingText = {
                    if (description.length > MAX_CHARS) {
                        Text("⚠️ Límite: ${description.length}/$MAX_CHARS caracteres", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    } else {
                        Text("${description.length}/$MAX_CHARS caracteres", style = MaterialTheme.typography.labelSmall)
                    }
                }
            )

            DurationFields(
                hours = durationHours,
                minutes = durationMinutes,
                seconds = durationSeconds,
                onHoursChange = { durationHours = it; durationError = false; showError = false },
                onMinutesChange = { durationMinutes = it; durationError = false; showError = false },
                onSecondsChange = { durationSeconds = it; durationError = false; showError = false },
                isError = durationError
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { validateAndSave() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Actualizar actividad" else "Agregar actividad")
            }
        }
    }
}