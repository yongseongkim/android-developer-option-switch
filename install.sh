#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

find_adb() {
    if command -v adb >/dev/null 2>&1; then
        command -v adb
        return
    fi

    local candidates=(
        "${ANDROID_HOME:-}/platform-tools/adb"
        "${ANDROID_SDK_ROOT:-}/platform-tools/adb"
        "$HOME/Library/Android/sdk/platform-tools/adb"
        "$HOME/Android/Sdk/platform-tools/adb"
    )

    for candidate in "${candidates[@]}"; do
        if [[ -n "$candidate" && -x "$candidate" ]]; then
            echo "$candidate"
            return
        fi
    done

    echo "adb를 찾을 수 없습니다. PATH에 추가하거나 ANDROID_HOME을 설정하세요." >&2
    exit 1
}

ADB="$(find_adb)"

./gradlew assembleDebug
"$ADB" install -r app/build/outputs/apk/debug/app-debug.apk
"$ADB" shell pm grant dev.local.devoptionstile android.permission.WRITE_SECURE_SETTINGS
"$ADB" shell cmd statusbar add-tile dev.local.devoptionstile/.DevOptionsTileService
