package com.micuentaclara.presentation.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply {
    maximumFractionDigits = 0
    minimumFractionDigits = 0
}
private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

fun Double.toCurrency(): String = currencyFormat.format(this)
fun Long.toDateText(): String = dateFormat.format(Date(this))

fun getTodayDisplayDate(): String = System.currentTimeMillis().toDateText()

fun parseDisplayDateToMillis(displayDate: String): Long? {
    val trimmedDate = displayDate.trim()
    if (trimmedDate.isEmpty()) {
        return null
    }

    val parser = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    parser.isLenient = false
    val parsedDate = parser.parse(trimmedDate) ?: return null

    if (parser.format(parsedDate) != trimmedDate) {
        return null
    }

    return parsedDate.time
}

fun isFutureDate(displayDate: String): Boolean {
    val dateMillis = parseDisplayDateToMillis(displayDate) ?: return false
    val endOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
    return dateMillis > endOfToday
}
