package com.example.appurale3

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.appurale3.auth.AuthViewModel
import com.example.appurale3.navigation.AppNaveHost
import com.example.appurale3.ui.theme.AppTheme
import com.example.appurale3.ui.theme.Appurale3Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var deepLinkRutinaId: String? = null

    private val prefs by lazy { getSharedPreferences("appurale_prefs", Context.MODE_PRIVATE) }

    /** Devuelve el tema guardado, o null si el usuario nunca eligió uno. */
    private fun loadSavedTheme(): AppTheme? =
        prefs.getString("app_theme", null)?.let { name ->
            runCatching { AppTheme.valueOf(name) }.getOrNull()
        }

    private fun saveTheme(theme: AppTheme) {
        prefs.edit().putString("app_theme", theme.name).apply()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        deepLinkRutinaId = extractRutinaId(intent)

        enableEdgeToEdge()

        setContent {
            // Si nunca eligió tema, se sigue el modo claro/oscuro del celular.
            val systemDark = isSystemInDarkTheme()
            var appTheme by remember {
                mutableStateOf(loadSavedTheme() ?: if (systemDark) AppTheme.DARK else AppTheme.LIGHT)
            }

            // Iconos de la barra de estado legibles según el tema elegido
            val darkIcons = appTheme != AppTheme.DARK
            DisposableEffect(darkIcons) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkIcons)
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    else
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                    navigationBarStyle = if (darkIcons)
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    else
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                )
                onDispose { }
            }

            Appurale3Theme(appTheme = appTheme) {
                val authVM: AuthViewModel = hiltViewModel()
                val user by authVM.user.collectAsState()
                val navController = rememberNavController()

                AppNaveHost(
                    navController = navController,
                    startOnHome = user != null,
                    userId = user?.uid.orEmpty(),
                    deepLinkRutinaId = deepLinkRutinaId,
                    currentTheme = appTheme,
                    onThemeChange = { newTheme ->
                        appTheme = newTheme
                        saveTheme(newTheme)
                    }
                )
            }
        }

        // Verificar si se abrió desde notificación
        intent?.let {
            if (it.getBooleanExtra("openRoutine", false)) {
                val routineId = it.getStringExtra("routineId")
                // Navegar a la rutina
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        deepLinkRutinaId = extractRutinaId(intent)
    }

    private fun extractRutinaId(intent: Intent?): String? {
        val data: Uri? = intent?.data

        val idQuery = data?.getQueryParameter("id")
        if (!idQuery.isNullOrEmpty()) return idQuery

        return data?.lastPathSegment
    }
}