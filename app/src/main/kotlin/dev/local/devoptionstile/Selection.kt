package dev.local.devoptionstile

import android.content.Context

/**
 * 타일과 함께 전환할 [Option] 선택 상태를 앱 전용 SharedPreferences에 저장한다.
 *
 * 문자열 집합 대신 항목별 Boolean으로 저장해, 사용자가 모든 항목을 해제한 상태도
 * 초기 기본값([Option.defaultSelected])으로 되돌아가지 않고 그대로 유지되게 한다.
 */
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
