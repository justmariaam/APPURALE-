package com.example.appurale3.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Temas que se pueden elegir desde el menú de perfil en Home. */
enum class AppTheme { LIGHT, DARK, OCEAN }

// Tema oscuro: texto casi blanco sobre fondos muy oscuros (contraste AA/AAA)
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    onPrimary = Color(0xFF2B0F63),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFF3EAFF),
    secondary = PurpleGrey80,
    onSecondary = Color(0xFF1F1A2B),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFF1E8FF),
    tertiary = Pink80,
    onTertiary = Color(0xFF3B1022),
    background = Color(0xFF121014),
    onBackground = Color(0xFFF5F0F6),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFF5F0F6),
    surfaceVariant = Color(0xFF3A3640),
    onSurfaceVariant = Color(0xFFE2DBE8),
    outline = Color(0xFFB9B1C1),
    outlineVariant = Color(0xFF6E6877),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF540003),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFEDEA)
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

// Tema Océano: azules más profundos para que botones y textos se lean bien
private val OceanColorScheme = lightColorScheme(
    primary = Color(0xFF004A70),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBFE1FF),
    onPrimaryContainer = Color(0xFF00172A),
    secondary = Color(0xFF3B4A58),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCADDF0),
    onSecondaryContainer = Color(0xFF07151F),
    tertiary = Color(0xFF004F53),
    onTertiary = Color.White,
    background = Color(0xFFF6FAFE),
    onBackground = Color(0xFF10151A),
    surface = Color(0xFFF6FAFE),
    onSurface = Color(0xFF10151A),
    surfaceVariant = Color(0xFFD5DEE7),
    onSurfaceVariant = Color(0xFF2E353B),
    outline = Color(0xFF566068),
    outlineVariant = Color(0xFF8A949C),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun Appurale3Theme(
    appTheme: AppTheme = AppTheme.LIGHT,
    content: @Composable () -> Unit
) {
    val colorScheme = when (appTheme) {
        AppTheme.LIGHT -> LightColorScheme
        AppTheme.DARK -> DarkColorScheme
        AppTheme.OCEAN -> OceanColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}