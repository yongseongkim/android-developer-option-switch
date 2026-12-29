package dev.local.devoptionstile

const val DEVELOPMENT_SETTINGS_ENABLED = "development_settings_enabled"

enum class Option(
    val keys: List<String>,
    val onValue: String,
    val offValue: String,
    val defaultSelected: Boolean,
) {
    USB_DEBUGGING(
        keys = listOf("adb_enabled"),
        onValue = "1",
        offValue = "0",
        defaultSelected = true,
    ),
    WIRELESS_DEBUGGING(
        // Settings.Global.ADB_WIFI_ENABLED 는 공개 API 가 아니므로 문자열 키를 직접 사용한다.
        keys = listOf("adb_wifi_enabled"),
        onValue = "1",
        offValue = "0",
        defaultSelected = false,
    ),
    STAY_AWAKE(
        // 15 = AC(1) | USB(2) | WIRELESS(4) | DOCK(8)
        keys = listOf("stay_on_while_plugged_in"),
        onValue = "15",
        offValue = "0",
        defaultSelected = false,
    ),
    NO_ANIMATIONS(
        keys = listOf(
            "window_animation_scale",
            "transition_animation_scale",
            "animator_duration_scale",
        ),
        onValue = "0",
        offValue = "1",
        defaultSelected = false,
    ),
}

// 쓰는 순서가 유지되는 Map 을 반환한다.
fun settingsToWrite(on: Boolean, selected: Set<Option>): Map<String, String> = buildMap {
    put(DEVELOPMENT_SETTINGS_ENABLED, if (on) "1" else "0")
    for (option in Option.entries) {
        if (option in selected) {
            val value = if (on) option.onValue else option.offValue
            for (key in option.keys) {
                put(key, value)
            }
        }
    }
}
