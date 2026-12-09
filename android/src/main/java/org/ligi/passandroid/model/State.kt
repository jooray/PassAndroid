package org.ligi.passandroid.model

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/** UI state kept across launches; same file and keys the former Kotpref model used. */
object State {

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences("State", Context.MODE_PRIVATE)
    }

    var lastSelectedTab: Int
        get() = prefs.getInt("lastSelectedTab", 0)
        set(value) = prefs.edit { putInt("lastSelectedTab", value) }

    var lastSelectedPassUUID: String
        get() = prefs.getString("lastSelectedPassUUID", "") ?: ""
        set(value) = prefs.edit { putString("lastSelectedPassUUID", value) }
}
