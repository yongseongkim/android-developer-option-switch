# 개발자옵션 스위치 에이전트 지침

안드로이드 빠른 설정 타일을 한 번 탭해 개발자 옵션과 선택한 `Settings.Global` 항목을 함께 켜고 끄는 단일 모듈(`app`) 앱이다.
전체 호출 경계와 대표 호출 흐름은 [README.md](README.md#구조와-동작-흐름)을 참고한다.

## 작업별 진입점

| 작업 | 처음 열 파일 | 핵심 대상 | 검증 명령 |
| --- | --- | --- | --- |
| 전환 항목·쓰기 규칙 변경 | `app/src/main/kotlin/dev/local/devoptionstile/Option.kt` | `Option`, `settingsToWrite` | `./gradlew :app:testDebugUnitTest` |
| 선택 저장·기본값 변경 | `app/src/main/kotlin/dev/local/devoptionstile/Selection.kt` | `Selection.load`, `Selection.setSelected` | `./gradlew test lint assembleDebug` |
| 타일 상태·잠금·옵저버 동작 | `app/src/main/kotlin/dev/local/devoptionstile/DevOptionsTileService.kt` | `onStartListening`, `onClick`, `toggle`, `updateTile` | `./gradlew test lint assembleDebug` |
| 항목 선택 UI·권한 안내 배너 | `app/src/main/kotlin/dev/local/devoptionstile/OptionsActivity.kt` | `onCreate`, `updatePermissionBanner` | `./gradlew test lint assembleDebug` |
| 권한·인텐트·타일 메타데이터 | `app/src/main/AndroidManifest.xml` | `WRITE_SECURE_SETTINGS`, `QS_TILE`, `QS_TILE_PREFERENCES` | `./gradlew lint` |
| 앱 아이콘·단색·스플래시 자산 | `app/src/main/res/drawable/ic_launcher_foreground.xml` | Adaptive Icon, `ic_brand_logo.xml`, `values*-v31/themes.xml` | `verify_icons.py --strict android app/src/main/res` |
| 기기 설치·권한·타일 등록 | `install.sh` | `find_adb`, `pm grant`, `cmd statusbar add-tile` | `bash -n install.sh` |

## 기술과 의존성 제약

- 패키지명과 `applicationId`는 `dev.local.devoptionstile`, SDK 설정은 `minSdk = 29`, `compileSdk = 36`, `targetSdk = 36`을 유지한다.
- AGP 9.5.3(Gradle 9.9.4)은 Kotlin 지원을 내장하므로 `org.jetbrains.kotlin.android` 플러그인을 추가하지 않는다.
- 런타임 의존성은 내장 Kotlin 표준 라이브러리(`kotlin-stdlib`)만 허용하며 AndroidX·Compose·Material을 추가하지 않는다.
- 테스트 의존성은 JUnit 4(`libs.junit`)만 사용한다.
- `AndroidManifest.xml`에는 `WRITE_SECURE_SETTINGS` 권한 하나만 선언하고 인터넷 권한을 추가하지 않는다.
- `ProtectedPermissions` 린트 예외(`tools:ignore="ProtectedPermissions"`)는 해당 `<uses-permission>` 요소에만 둔다.

## 도메인 불변식과 제외 항목

- `settingsToWrite`는 Android 런타임 없이 단위 테스트할 수 있는 순수 함수로 유지한다.
- `development_settings_enabled`는 선택 집합과 무관하게 반환 맵의 첫 번째 키로 기록하며, 선택하지 않은 항목은 맵에 절대 넣지 않는다.
- `adb_wifi_enabled`는 공개 SDK 상수가 아니므로 문자열 키를 직접 사용한다.
- `stay_on_while_plugged_in`의 `15`는 AC(`1`), USB(`2`), 무선 충전(`4`), 도크(`8`)를 합친 비트마스크이다.
- 터치 표시, 포인터 위치, 레이아웃 경계는 일반 앱의 `WRITE_SECURE_SETTINGS` 권한으로 바꿀 수 없으므로 항목에 넣지 않는다.
- 잠긴 기기에서 타인이 USB 디버깅을 켜지 못하도록 `DevOptionsTileService.onClick`에서 `isLocked`를 확인해 `unlockAndRun`으로 잠금 해제 후 전환한다.
- `OptionsActivity`에서 체크박스를 바꿔도 시스템 설정을 즉시 쓰지 않고 `Selection`에만 저장해 다음 타일 탭 시점에 반영한다.
- 체크박스는 코드로 동적 생성해 뷰 ID가 없으므로 `isSaveEnabled = false`를 유지해 Android 뷰 상태 복원 충돌을 막는다.

## 아이콘과 리소스 규칙

- 앱 아이콘과 앱 내부 UI 로고의 배경·여백을 분리한다.
  - 런처 아이콘(`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `mipmap-*` PNG)은 `#FFFFFF` 단색 배경과 `108dp × 108dp` 중앙 안전 영역(`21..87`, 64% 폭)을 유지한다.
  - UI 로고(`ic_brand_logo.xml`)는 외곽 여백 없는 투명 `100 × 68` 뷰포트 심볼로 유지한다.
- `ic_launcher_foreground.xml`과 `ic_launcher_monochrome.xml`의 음각(`<`, `>`, 노브 간격)은 흰색 덧칠을 금지하고 `android:fillType="evenOdd"`로 뚫어 Material You 단색 테마와 다크 스플래시(`#0F1115`)에서 깨지지 않게 한다.
- `ic_tile.xml`은 빠른 설정 패널 전용 흰색 24dp `< >` 벡터이며, 타일 라벨(`tile_label`)은 앱 이름(`개발자옵션 스위치`)과 별도로 짧게 `개발자 옵션`을 유지한다.
