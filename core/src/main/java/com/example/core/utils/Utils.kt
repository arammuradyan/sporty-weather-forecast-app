package com.example.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun Int?.toHour(): String {
    if (this == null) return emptyString()
    val date = Date(this.toLong() * 1000)
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(date)
}

fun Int?.toDayOfWeek(): String {
    if (this == null) return emptyString()
    val date = Date(this.toLong() * 1000)
    val formatter = SimpleDateFormat("EEEE", Locale.getDefault())
    return formatter.format(date)
}

fun String?.getFullUrl() = this?.let {
    if (this.startsWith("//")) {
        "https:$this"
    } else {
        this
    }
} ?: emptyString()

fun Double?.roundToString(): String {
    return this?.roundToInt()?.toString() ?: emptyString()
}

fun String?.orDefault(default: String = emptyString()) = if(this.isNullOrEmpty() || this.isBlank()) default else this

fun emptyString() = ""
