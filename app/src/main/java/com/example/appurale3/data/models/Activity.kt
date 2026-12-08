package com.example.appurale3.data.models

data class Activity(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val duration: Int = 0,
    val durationSeconds: Int = 0,   // segundos sueltos (0-59)
    val completed: Boolean = false,
    val active: Boolean = true
)