package com.clasxc.bookmarks.ui.theme

import android.content.Context

// 0 = follow the phone, 1 = always light, 2 = always dark
object ThemePrefs {
    private const val FILE = "theme_prefs"
    private const val KEY = "mode"

    fun get(context: Context): Int =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(KEY, 0)

    fun set(context: Context, mode: Int) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY, mode)
            .apply()
    }
}