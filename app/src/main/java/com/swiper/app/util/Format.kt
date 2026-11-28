package com.swiper.app.util

import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    if (bytes < 1024L) return "$bytes B"
    val kilobytes = bytes / 1024.0
    if (kilobytes < 1024.0) return String.format(Locale.US, "%.1f KB", kilobytes)
    val megabytes = kilobytes / 1024.0
    if (megabytes < 1024.0) return String.format(Locale.US, "%.1f MB", megabytes)
    return String.format(Locale.US, "%.2f GB", megabytes / 1024.0)
}

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(millis))

fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.US).format(Date(millis))

fun deviceName(): String = "${Build.MANUFACTURER} ${Build.MODEL}".trim()

fun formatLabel(mime: String): String = mime.substringAfterLast('/').uppercase(Locale.US)
