package com.example.appurale3.ui.theme

import com.example.appurale3.data.models.Activity

fun totalSeconds(minutes: Int, seconds: Int): Int = minutes * 60 + seconds

fun Activity.durationMillis(): Long = totalSeconds(duration, durationSeconds) * 1000L

fun formatDuration(minutes: Int, seconds: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    val parts = buildList {
        if (h > 0) add("$h h")
        if (m > 0) add("$m min")
        if (seconds > 0) add("$seconds s")
    }
    return if (parts.isEmpty()) "0 min" else parts.joinToString(" ")
}