package com.example.appurale3.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Las cuatro secciones principales de la barra de abajo. */
enum class BottomTab(val label: String, val icon: ImageVector, val route: String) {
    HOME("Inicio", Icons.Default.Home, NavRoute.Home.route),
    CALENDAR("Calendario", Icons.Default.CalendarToday, NavRoute.Calendar.route),
    STATISTICS("Estadísticas", Icons.Default.ShowChart, NavRoute.Statistics.route),
    SETTINGS("Configuración", Icons.Default.Settings, NavRoute.Settings.route)
}

/** Barra de navegación única: la usan Inicio, Calendario, Estadísticas y Configuración. */
@Composable
fun AppBottomBar(
    selected: BottomTab,
    onSelect: (BottomTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
    ) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { if (tab != selected) onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) }
            )
        }
    }
}