package com.example.elearning.data

import android.content.Context

object SessionManager {

    private const val PREF_NAME = "user_session_jwt_v3"

    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_NAME = "name"
    private const val KEY_EMAIL = "email"
    private const val KEY_ROLE = "role"
    private const val KEY_TOKEN = "jwt_token"
    private const val KEY_TOKEN_TYPE = "token_type"

    fun saveSession(
        context: Context,
        userId: Int,
        name: String,
        email: String,
        role: String,
        token: String = "",
        tokenType: String = "bearer"
    ) {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        pref.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .putString(KEY_ROLE, role)
            .putString(KEY_TOKEN, token)
            .putString(KEY_TOKEN_TYPE, tokenType)
            .apply()
    }

    /**
     * Bersihkan session lama dari versi sebelumnya.
     * Ini penting karena Android bisa restore SharedPreferences setelah reinstall,
     * sehingga aplikasi terlihat auto-login sendiri memakai data lama tanpa token JWT.
     */
    fun clearLegacySessions(context: Context) {
        listOf(
            "user_session",
            "UserSession",
            "pref_helper",
            "PrefHelper"
        ).forEach { prefName ->
            context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()
        }
    }

    fun isLoggedIn(context: Context): Boolean {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getUserId(context: Context): Int {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getInt(KEY_USER_ID, 0)
    }

    fun getName(context: Context): String {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getString(KEY_NAME, "") ?: ""
    }

    fun getEmail(context: Context): String {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getString(KEY_EMAIL, "") ?: ""
    }

    fun getRole(context: Context): String {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getString(KEY_ROLE, "") ?: ""
    }

    fun getToken(context: Context): String {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getString(KEY_TOKEN, "") ?: ""
    }

    fun hasToken(context: Context): Boolean {
        return getToken(context).isNotBlank()
    }

    fun getTokenType(context: Context): String {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getString(KEY_TOKEN_TYPE, "bearer") ?: "bearer"
    }

    fun clearSession(context: Context) {
        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        pref.edit().clear().apply()
    }

    fun logout(context: Context) {
        clearSession(context)
    }
}
