package com.trian0.viary.helpers

import android.content.Context
import androidx.core.content.edit
import com.trian0.viary.data.models.Country

class CountryStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): Country? {
        val currency = prefs.getString(KEY_CURRENCY, null) ?: return null
        return Country(
            currency = currency,
            countryCode = prefs.getString(KEY_COUNTRY_CODE, "").orEmpty(),
            symbol = prefs.getString(KEY_SYMBOL, null) ?: currency,
            loading = false,
        )
    }

    fun save(country: Country) {
        prefs.edit {
            putString(KEY_CURRENCY, country.currency)
            putString(KEY_COUNTRY_CODE, country.countryCode)
            putString(KEY_SYMBOL, country.symbol)
        }
    }

    private companion object {
        const val PREFS_NAME = "viary_country"
        const val KEY_CURRENCY = "currency"
        const val KEY_COUNTRY_CODE = "country_code"
        const val KEY_SYMBOL = "symbol"
    }
}
