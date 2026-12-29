package dev.local.devoptionstile

/**
 * `Option.kt`가 Android 런타임 없이 단위 테스트되도록 `Settings.Global` 상수 대신 키 문자열을 직접 정의한다.
 */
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
        // Settings.Global.ADB_WIFI_ENABLED는 공개 SDK API가 아니므로 문자열 키를 직접 사용한다.
        keys = listOf("adb_wifi_enabled"),
        onValue = "1",
        offValue = "0",
        defaultSelected = false,
    ),
    STAY_AWAKE(
        // 15 = AC(1) | USB(2) | WIRELESS(4) | DOCK(8) 모든 충전·도크 전원을 합친 비트마스크이다.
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

/**
 * 타일 전환 시 `Settings.Global`에 기록할 키-값 쌍을 쓰기 순서가 유지되는 맵으로 계산한다.
 *
 * `development_settings_enabled`는 선택 여부와 무관하게 항상 첫 번째 키로 포함하며,
 * [selected]에 없는 항목은 결과 맵에 넣지 않아 기존 시스템 설정을 그대로 둔다.
 */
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
