package com.example.appurale3.auth.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val ErrorRed = Color(0xFFB3261E)
private val SuccessGreen = Color(0xFF1B6B2F)

/** Banner rojo (error) o verde (éxito) */
@Composable
fun FeedbackBanner(message: String, isError: Boolean, modifier: Modifier = Modifier) {
    val container = if (isError) ErrorRed else SuccessGreen
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = Color.White),
        border = BorderStroke(1.dp, container)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) Icons.Default.Warning else Icons.Default.CheckCircle,
                contentDescription = if (isError) "Error" else "Éxito",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Box(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
fun ErrorSupportingText(text: String) {
    Text(
        text = "⚠ $text",
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium
    )
}

/** Horas / minutos / segundos por separado, solo números */
@Composable
fun DurationFields(
    hours: String,
    minutes: String,
    seconds: String,
    onHoursChange: (String) -> Unit,
    onMinutesChange: (String) -> Unit,
    onSecondsChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String = "Ingresa una duración mayor a 0"
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Duración *",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DurationNumberField("Horas", hours, { onHoursChange(it.digitsOnly(2)) }, isError, Modifier.weight(1f))
            DurationNumberField("Minutos", minutes, { onMinutesChange(it.digitsOnly(2).cap(59)) }, isError, Modifier.weight(1f))
            DurationNumberField("Segundos", seconds, { onSecondsChange(it.digitsOnly(2).cap(59)) }, isError, Modifier.weight(1f))
        }
        if (isError) {
            Box(modifier = Modifier.padding(top = 4.dp)) { ErrorSupportingText(errorText) }
        } else {
            Text(
                text = "Ej: 2 horas = Horas 2, Minutos 0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun DurationNumberField(
    label: String, value: String, onValueChange: (String) -> Unit,
    isError: Boolean, modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        placeholder = { Text("0") },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

private fun String.digitsOnly(maxLen: Int): String = filter { it.isDigit() }.take(maxLen)

private fun String.cap(max: Int): String {
    val n = toIntOrNull() ?: return this
    return if (n > max) max.toString() else this
}

/** (horas, min, seg) en texto -> (minutosTotales, segundosSueltos) */
fun parseDuration(hours: String, minutes: String, seconds: String): Pair<Int, Int> {
    val h = hours.toIntOrNull() ?: 0
    val m = minutes.toIntOrNull() ?: 0
    val s = seconds.toIntOrNull() ?: 0
    return Pair(h * 60 + m, s)
}

/** minutos totales -> (horas, minutos) como texto */
fun splitMinutes(totalMinutes: Int): Pair<String, String> {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return Pair(if (h > 0) h.toString() else "", if (m > 0) m.toString() else "")
}

/** Campo de solo lectura: todo el campo abre un selector */
@Composable
fun PickerField(
    value: String,
    label: String,
    placeholder: String,
    icon: ImageVector,
    iconDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null
) {
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            trailingIcon = { Icon(icon, contentDescription = iconDescription) },
            isError = isError,
            supportingText = if (isError && errorText != null) {
                { ErrorSupportingText(errorText) }
            } else null,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(onClickLabel = iconDescription, onClick = onClick)
        )
    }
}