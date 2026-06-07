package com.example.elearning.helper

import android.content.Context
import android.content.SharedPreferences

class PrefHelper(context: Context) {

    private val pref: SharedPreferences =
        context.getSharedPreferences(
            "elearning_pref",
            Context.MODE_PRIVATE
        )

    fun putString(
        key: String,
        value: String
    ) {
        pref.edit().putString(key, value).apply()
    }

    fun getString(
        key: String
    ): String? {
        return pref.getString(key, "")
    }

    fun clear() {
        pref.edit().clear().apply()
    }
}