package com.example.ui.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

private val UTC_ZONE: TimeZone = TimeZone.getTimeZone("UTC")
const val MAX_ALLOWED_AMOUNT: Long = 999_999_999_999L

data class YearMonthKey(val year: Int, val month: Int) {
    val storageKey: String
        get() = String.format(Locale.US, "%04d-%02d", year, month)

    fun previous(): YearMonthKey =
        if (month == 1) YearMonthKey(year - 1, 12) else YearMonthKey(year, month - 1)

    fun next(): YearMonthKey =
        if (month == 12) YearMonthKey(year + 1, 1) else YearMonthKey(year, month + 1)

    fun displayTitle(): String = "Tháng $month, $year"

    companion object {
        fun current(): YearMonthKey {
            val cal = Calendar.getInstance()
            return YearMonthKey(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1
            )
        }

        fun fromStorageKey(key: String?): YearMonthKey {
            if (key.isNullOrBlank()) return current()
            val parts = key.split("-")
            if (parts.size != 2) return current()
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            return if (y != null && m != null && m in 1..12 && y in 1970..2100) {
                YearMonthKey(y, m)
            } else {
                current()
            }
        }
    }
}

fun todayUtcMidnightMillis(): Long {
    val local = Calendar.getInstance()
    val utc = Calendar.getInstance(UTC_ZONE)
    utc.clear()
    utc.set(
        local.get(Calendar.YEAR),
        local.get(Calendar.MONTH),
        local.get(Calendar.DAY_OF_MONTH),
        0,
        0,
        0
    )
    utc.set(Calendar.MILLISECOND, 0)
    return utc.timeInMillis
}

fun dateMillisToYearMonthKey(utcMillis: Long): YearMonthKey {
    val utc = Calendar.getInstance(UTC_ZONE)
    utc.timeInMillis = utcMillis
    return YearMonthKey(
        year = utc.get(Calendar.YEAR),
        month = utc.get(Calendar.MONTH) + 1
    )
}

fun monthRangeUtcMillis(ym: YearMonthKey): Pair<Long, Long> {
    val start = Calendar.getInstance(UTC_ZONE)
    start.clear()
    start.set(ym.year, ym.month - 1, 1, 0, 0, 0)
    start.set(Calendar.MILLISECOND, 0)
    val startMillis = start.timeInMillis

    val end = Calendar.getInstance(UTC_ZONE)
    end.timeInMillis = startMillis
    end.add(Calendar.MONTH, 1)
    return startMillis to end.timeInMillis
}

fun defaultDateForMonth(ym: YearMonthKey): Long {
    val currentYm = YearMonthKey.current()
    if (ym == currentYm) return todayUtcMidnightMillis()
    val utc = Calendar.getInstance(UTC_ZONE)
    utc.clear()
    utc.set(ym.year, ym.month - 1, 1, 0, 0, 0)
    utc.set(Calendar.MILLISECOND, 0)
    return utc.timeInMillis
}

fun daysElapsedInMonth(ym: YearMonthKey): Int {
    val current = YearMonthKey.current()
    val cal = Calendar.getInstance(UTC_ZONE)
    cal.clear()
    cal.set(ym.year, ym.month - 1, 1, 0, 0, 0)
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    return if (ym == current) {
        Calendar.getInstance().get(Calendar.DAY_OF_MONTH).coerceIn(1, maxDays)
    } else {
        maxDays
    }
}

fun formatDateVietnamese(utcMillis: Long): String {
    val utc = Calendar.getInstance(UTC_ZONE)
    utc.timeInMillis = utcMillis
    val day = utc.get(Calendar.DAY_OF_MONTH)
    val month = utc.get(Calendar.MONTH) + 1
    val year = utc.get(Calendar.YEAR)
    return String.format(Locale.US, "%02d/%02d/%04d", day, month, year)
}

fun formatDateHeading(utcMillis: Long): String {
    val today = todayUtcMidnightMillis()
    val oneDayMs = 86_400_000L
    val utc = Calendar.getInstance(UTC_ZONE)
    utc.timeInMillis = utcMillis
    val day = utc.get(Calendar.DAY_OF_MONTH)
    val month = utc.get(Calendar.MONTH) + 1
    val year = utc.get(Calendar.YEAR)
    val dayMonth = String.format(Locale.US, "%02d/%02d", day, month)

    return when (utcMillis) {
        today -> "Hôm nay, $dayMonth"
        today - oneDayMs -> "Hôm qua, $dayMonth"
        else -> {
            val dow = when (utc.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "Thứ 2"
                Calendar.TUESDAY -> "Thứ 3"
                Calendar.WEDNESDAY -> "Thứ 4"
                Calendar.THURSDAY -> "Thứ 5"
                Calendar.FRIDAY -> "Thứ 6"
                Calendar.SATURDAY -> "Thứ 7"
                else -> "Chủ nhật"
            }
            "$dow, $dayMonth/$year"
        }
    }
}

/**
 * Formats integer VND amount with dot thousands separators and trailing ₫ symbol.
 * Example: 1000000 -> "1.000.000 ₫", -50000 -> "-50.000 ₫".
 */
fun formatVnd(amount: Long): String {
    val isNegative = amount < 0
    val digits = abs(amount).toString()
    val formatted = buildDotsString(digits)
    return if (isNegative) "-$formatted ₫" else "$formatted ₫"
}

fun formatVndWithSign(amount: Long, isIncome: Boolean): String {
    val prefix = if (isIncome) "+" else "-"
    return "$prefix${buildDotsString(abs(amount).toString())} ₫"
}

fun formatDigitsPreview(digitsOnly: String): String {
    if (digitsOnly.isBlank()) return ""
    val normalized = digitsOnly.trimStart('0')
    if (normalized.isEmpty()) return "0 ₫"
    return "${buildDotsString(normalized)} ₫"
}

fun parsePositiveIntegerAmount(raw: String): Long? {
    if (raw.isEmpty() || raw.any { !it.isDigit() }) return null
    val parsed = raw.toLongOrNull() ?: return null
    if (parsed <= 0L || parsed > MAX_ALLOWED_AMOUNT) return null
    return parsed
}

private fun buildDotsString(digits: String): String {
    if (digits.length <= 3) return digits
    val sb = StringBuilder(digits.length + digits.length / 3)
    var count = 0
    for (i in digits.length - 1 downTo 0) {
        if (count > 0 && count % 3 == 0) {
            sb.append('.')
        }
        sb.append(digits[i])
        count++
    }
    return sb.reverse().toString()
}
