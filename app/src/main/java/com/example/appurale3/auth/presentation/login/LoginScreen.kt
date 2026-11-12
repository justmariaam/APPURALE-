package com.example.appurale3.auth.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.appurale3.auth.presentation.common.AuthHeader
import com.example.appurale3.auth.presentation.common.EmailField
import com.example.appurale3.auth.presentation.common.ErrorBanner
import com.example.appurale3.auth.presentation.common.PasswordField

@Composable
fun LoginScreen(
    onGoToRegister: () -> Unit,
    onLoggedIn: () -> Unit,
    vm: LoginViewModel = hiltViewModel()
) {
    val ui by vm.ui.collectAsState()
    val focusManager = LocalFocusManager.current

    var email by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(vm) {
        vm.event.collect { event ->
            when (event) {
                LoginViewModel.Event.Success -> onLoggedIn()
            }
        }
    }

    val canSubmit = !ui.loading && email.isNotBlank() && pass.isNotBlank()
    val submit = {
        focusManager.clearFocus()
        vm.singIn(email, pass)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthHeader(
                icon = Icons.Filled.Lock,
                title = "Bienvenido de nuevo",
                subtitle = "Inicia sesión para ver tus rutinas",
                circleColor = MaterialTheme.colorScheme.primary,
                iconColor = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(Modifier.height(32.dp))

            EmailField(
                value = email,
                onValueChange = { email = it; vm.clearError() },
                enabled = !ui.loading
            )

            Spacer(Modifier.height(8.dp))

            PasswordField(
                value = pass,
                onValueChange = { pass = it; vm.clearError() },
                label = "Contraseña",
                enabled = !ui.loading,
                keyboardActions = KeyboardActions(onDone = { if (canSubmit) submit() })
            )

            ui.error?.let {
                Spacer(Modifier.height(8.dp))
                ErrorBanner(message = it)
            }

            Spacer(Modifier.height(16.dp))

            Button(
                enabled = canSubmit,
                onClick = { submit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (ui.loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(text = "Iniciar sesión")
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(24.dp))

            Text(
                text = "¿Aún no tienes cuenta?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onGoToRegister,
                enabled = !ui.loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(text = "Crear cuenta nueva")
            }
        }
    }
}