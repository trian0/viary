package com.trian0.viary.ui.newactivity

private val DURATION = Regex("""^(?:(\d+)\s*h)?\s*(?:(\d+)\s*(?:m|min)?)?$""")
private val CLOCK_DURATION = Regex("""^(\d+):(\d{2})$""")
private const val MAX_DURATION_MINUTES = 24 * 60

fun parseDuration(text: String): Int? {
    val input = text.trim().lowercase()
    val minutes = CLOCK_DURATION.matchEntire(input)?.destructured?.let { (h, m) -> toMinutes(h, m) }
        ?: DURATION.matchEntire(input)?.let { match ->
            val hours = match.groupValues[1]
            val mins = match.groupValues[2]
            if (hours.isEmpty() && mins.isEmpty()) null else toMinutes(hours, mins)
        }
    return minutes?.takeIf { it in 1..MAX_DURATION_MINUTES }
}

private fun toMinutes(hours: String, minutes: String): Int? {
    val h = if (hours.isEmpty()) 0 else hours.toIntOrNull()
    val m = if (minutes.isEmpty()) 0 else minutes.toIntOrNull()
    if (h == null || m == null || h > MAX_DURATION_MINUTES || m > MAX_DURATION_MINUTES) return null
    return h * 60 + m
}

fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> "${rest}m"
        rest == 0 -> "${hours}h"
        else -> "${hours}h ${rest}m"
    }
}

fun parseCost(text: String): Double? {
    val input = text.trim()
    if ('.' in input && ',' in input) return null
    return input.replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0 && it.isFinite() }
}

fun formatCostInput(cost: Double, decimalSeparator: Char): String =
    java.math.BigDecimal.valueOf(cost).stripTrailingZeros().toPlainString().replace('.', decimalSeparator)
