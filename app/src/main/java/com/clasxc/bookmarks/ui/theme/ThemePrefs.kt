package com.clasxc.bookmarks.ui.theme

import android.content.Context

// 0 = device, 1 = light, 2 = dark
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