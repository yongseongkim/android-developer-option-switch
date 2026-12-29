package dev.local.devoptionstile

import android.content.Context

object Selection {
    private const val PREFS_NAME = "dev_options_selection"

    fun load(context: Context): Set<Option> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return Option.entries
            .filter { option -> prefs.getBoolean(option.name, option.defaultSelected) }
            .toSet()
    }

    fun setSelected(context: Context, option: Option, selected: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(option.name, selected)
            .apply()
    }
}
