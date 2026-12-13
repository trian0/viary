package com.trian0.viary.ui.plandetail

import java.text.NumberFormat
import java.util.Locale

class MoneyFormatter(locale: Locale) {
    private val whole = NumberFormat.getCurrencyInstance(locale).apply { maximumFractionDigits = 0 }
    private val cents = NumberFormat.getCurrencyInstance(locale)

    fun format(value: Double): String = if (value % 1.0 == 0.0) whole.format(value) else cents.format(value)
}
