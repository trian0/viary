package com.trian0.viary.helpers

import android.content.Context
import androidx.core.content.edit

class IntroStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasSeenIntro(): Boolean = prefs.getBoolean(KEY_SEEN, false)

    fun markIntroSeen() {
        prefs.edit { putBoolean(KEY_SEEN, true) }
    }

    private companion object {
        const val PREFS_NAME = "viary_intro"
        const val KEY_SEEN = "seen"
    }
}
