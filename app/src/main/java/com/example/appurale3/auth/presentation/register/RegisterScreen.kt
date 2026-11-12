package com.example.appurale3.auth.presentation.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.appurale3.auth.presentation.common.AuthHeader
import com.example.appurale3.auth.presentation.common.EmailField
import com.example.appurale3.auth.presentation.common.ErrorBanner
import com.example.appurale3.auth.presentation.common.PasswordField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBackToLogin: () -> Unit,
    vm: RegisterViewModel = hiltViewModel()
) {
    val ui by vm.ui.collectAsState()
    val focusManager = LocalFocusManager.current

    var email by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.event.collect { event ->
            if (event is RegisterViewModel.RegisterEvent.Success) onRegistered()
        }
    }

    val canSubmit = !ui.loading && email.isNotBlank() && pass.isNotBlank() && confirm.isNotBlank()
    val submit = {
        focusManager.clearFocus()
        vm.register(email, pass, confirm)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = onBackToLogin, enabled = !ui.loading) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a iniciar sesión"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthHeader(
                icon = Icons.Filled.PersonAdd,
                title = "Crea tu cuenta",
                subtitle = "Solo necesitas un correo y una contraseña",
                circleColor = MaterialTheme.colorScheme.tertiary,
                iconColor = MaterialTheme.colorScheme.onTertiary
            )

            Spacer(Modifier.height(32.dp))

            EmailField(
                value = email,
                onValueChange = { email = it; vm.clearErrors() },
                enabled = !ui.loading,
                errorText = ui.emailError
            )

            Spacer(Modifier.height(8.dp))

            PasswordField(
                value = pass,
                onValueChange = { pass = it; vm.clearErrors() },
                label = "Contraseña",
                enabled = !ui.loading,
                errorText = ui.passwordError,
                helperText = "Mínimo 6 caracteres",
                imeAction = ImeAction.Next
            )

            Spacer(Modifier.height(8.dp))

            PasswordField(
                value = confirm,
                onValueChange = { confirm = it; vm.clearErrors() },
                label = "Confirmar contraseña",
                enabled = !ui.loading,
                errorText = ui.confirmError,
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
                    Text("Crear cuenta")
                }
            }

            Spacer(Modifier.height(8.dp))

            TextButton(onClick = onBackToLogin, enabled = !ui.loading) {
                Text("¿Ya tienes cuenta? Inicia sesión")
            }
        }
    }
}