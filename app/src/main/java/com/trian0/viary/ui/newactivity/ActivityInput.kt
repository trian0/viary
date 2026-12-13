package com.trian0.viary.ui.newactivity

private val DURATION = Regex("""^(?:(\d+)\s*h)?\s*(?:(\d+)\s*(?:m|min)?)?$""")
private val CLOCK_DURATION = Regex("""^(\d+):(\d{2})$""")

fun parseDuration(text: String): Int? {
    val input = text.trim().lowercase()
    val minutes = CLOCK_DURATION.matchEntire(input)?.destructured?.let { (h, m) -> h.toInt() * 60 + m.toInt() }
        ?: DURATION.matchEntire(input)?.let { match ->
            val hours = match.groupValues[1]
            val mins = match.groupValues[2]
            if (hours.isEmpty() && mins.isEmpty()) null else (hours.toIntOrNull() ?: 0) * 60 + (mins.toIntOrNull() ?: 0)
        }
    return minutes?.takeIf { it > 0 }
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
