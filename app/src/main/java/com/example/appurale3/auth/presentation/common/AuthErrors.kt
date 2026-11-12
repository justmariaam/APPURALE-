package com.example.appurale3.auth.presentation.common

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

/**
 * Convierte las excepciones de Firebase (que vienen en inglés) en mensajes
 * claros en español. El orden importa: WeakPassword hereda de InvalidCredentials.
 */
fun Throwable.toSpanishAuthMessage(): String = when (this) {
    is FirebaseAuthWeakPasswordException ->
        "La contraseña es muy débil. Usa al menos 6 caracteres."

    is FirebaseAuthUserCollisionException ->
        "Ya existe una cuenta con este correo. Intenta iniciar sesión."

    is FirebaseAuthInvalidUserException ->
        "No encontramos una cuenta con ese correo."

    is FirebaseAuthInvalidCredentialsException -> when (errorCode) {
        "ERROR_INVALID_EMAIL" -> "El correo no tiene un formato válido."
        "ERROR_WRONG_PASSWORD" -> "La contraseña es incorrecta."
        else -> "Correo o contraseña incorrectos."
    }

    is FirebaseNetworkException ->
        "Sin conexión a internet. Revisa tu red e intenta de nuevo."

    is FirebaseTooManyRequestsException ->
        "Demasiados intentos. Espera unos minutos e intenta de nuevo."

    is FirebaseFirestoreException ->
        "Tu cuenta se creó, pero no pudimos guardar tus datos. Revisa tu conexión e inicia sesión."

    else -> "Ocurrió un error inesperado. Intenta de nuevo."
}