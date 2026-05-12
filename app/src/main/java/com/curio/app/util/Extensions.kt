package com.curio.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.toDisplayDate(): String =
    SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(this))

fun Long.toDateKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(this))

fun Int.toMinutesSeconds(): String {
    val m = this / 60
    val s = this % 60
    return if (m > 0) "${m}m ${s}s" else "${s}s"
}

fun String.isValidPin(): Boolean = matches(Regex("\\d{6}"))
