<p>
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="72" alt="개발자옵션 스위치 아이콘" />
</p>

# 개발자옵션 스위치

상단 빠른 설정 패널의 타일을 한 번 탭해 안드로이드 개발자 옵션과 선택한 항목을 함께 켜고 끄는 개인용 앱입니다.
앱을 열거나 타일을 길게 눌러 함께 전환할 항목을 고를 수 있습니다.

## 구조와 동작 흐름

### 전체 구성

사용자 입력부터 앱 내부 컴포넌트, Android 시스템 설정까지의 호출 경계입니다.

```text
  +----------+
  | User     |
  +----------+
      |  User --tap--> TileService
      |  User --open--> OptionsUI
      v
+----------------------------------------------------+
| System: DevOptionsSwitch                           |
|   +----------------------+  +--------------------+ |
|   | TileService (1 file) |  | OptionsUI (1 file) | |
|   +----------------------+  +--------------------+ |
|       |  TileService --calc--> OptionRules         |
|       |  TileService --load--> Selection           |
|       |  OptionsUI --entries--> OptionRules        |
|       |  OptionsUI --load/save--> Selection        |
|       v                                            |
|   +----------------------+  +--------------------+ |
|   | OptionRules (1 file) |  | Selection (1 file) | |
|   +----------------------+  +--------------------+ |
+----------------------------------------------------+
      |  TileService --QS API--> QuickSettings
      |  TileService --ContentResolver--> Settings.Global
      |  Selection --boolean--> SharedPrefs
      v
  +------------------+  +---------------+  +-----------------+
  | (DB) SharedPrefs |  | QuickSettings |  | Settings.Global |
  +------------------+  +---------------+  +-----------------+

Legend:
  User            : 빠른 설정 타일을 탭하거나 전환 항목을 선택하는 사용자
  TileService     : DevOptionsTileService — 타일 상태 갱신, 잠금 해제, 설정 일괄 전환
  OptionsUI       : OptionsActivity — 전환 항목 선택 화면과 권한 안내 배너 표시
  OptionRules     : Option.kt — 전환 항목 정의와 쓰기 순서를 보장하는 순수 계산 함수
  Selection       : Selection.kt — 선택 항목을 SharedPreferences에 저장하고 복원
  SharedPrefs     : dev_options_selection 파일에 항목별 선택 여부 영구 저장
  QuickSettings   : 상단 빠른 설정 패널 호스트와 잠금 해제 콜백 제공
  Settings.Global : 개발자 옵션 및 디버깅·화면·애니메이션 전역 시스템 설정
```

### 대표 호출 흐름

타일을 탭했을 때 권한·잠금 확인부터 시스템 설정 일괄 기록까지의 실행 순서입니다.

```text
Flow: Quick Settings Tile Toggle
  타일 탭부터 잠금 확인, 선택 항목 계산, Settings.Global 일괄 반영까지

  +--------+  +-------------+  +---------------+  +-----------+  +------------------+
  | User   |  | TileService |  | QuickSettings |  | Selection |  | (DB) SharedPrefs |
  +--------+  +-------------+  +---------------+  +-----------+  +------------------+

  +-------------+  +-----------------+
  | OptionRules |  | Settings.Global |
  +-------------+  +-----------------+

  [1. 탭 수신과 권한·잠금 확인]
    1. User        --tap-->    TileService     : onClick 호출 및 권한 확인
    2. TileService --unlock--> QuickSettings   : 잠긴 상태면 잠금 해제 후 재개

  [2. 선택 항목 조회와 설정 계산]
    3. TileService --load-->   Selection       : 저장된 선택 항목 집합 조회
    4. Selection   --read-->   SharedPrefs     : 미저장 항목은 defaultSelected 적용
    5. TileService --calc-->   OptionRules
       : development_settings_enabled 최우선 맵 계산

  [3. 시스템 설정 쓰기와 타일 갱신]
    6. TileService --write-->  Settings.Global : 선택된 키만 순서대로 기록
    7. TileService --update--> QuickSettings   : 켜짐·꺼짐·권한 필요 상태 반영
```

선택 화면에서 체크박스를 바꿀 때는 선택 값만 저장하고 시스템 설정은 즉시 바꾸지 않습니다.

```text
Flow: Option Selection
  전환 항목 선택 변경(시스템 설정은 즉시 바꾸지 않고 저장만 수행)

  +--------+  +-----------+  +-----------+
  | User   |  | OptionsUI |  | Selection |
  +--------+  +-----------+  +-----------+

  1. User      --open-->   OptionsUI : 앱 아이콘 또는 타일 길게 누르기로 진입
  2. OptionsUI --load-->   Selection : 체크박스 초기 상태 복원
  3. User      --toggle--> OptionsUI : 함께 바꿀 항목 선택 또는 해제
  4. OptionsUI --save-->   Selection : 즉시 저장(시스템 설정은 다음 탭에 적용)
```

### 전환 항목

`development_settings_enabled`는 선택 여부와 무관하게 항상 첫 번째로 `1` 또는 `0`을 기록합니다.
선택하지 않은 항목은 시스템 설정에 쓰지 않고 기존 값을 유지합니다.

| 항목 | `Settings.Global` 키 | 켤 때 | 끌 때 | 기본 선택 |
| --- | --- | --- | --- | --- |
| USB 디버깅 | `adb_enabled` | `1` | `0` | 선택 |
| 무선 디버깅 | `adb_wifi_enabled` | `1` | `0` | 해제 |
| 충전 중 화면 켜짐 유지 | `stay_on_while_plugged_in` | `15` | `0` | 해제 |
| 애니메이션 끄기 | `window_animation_scale`, `transition_animation_scale`, `animator_duration_scale` | `0` | `1` | 해제 |

## 테스트와 빌드

JDK 17 이상과 Android SDK(API 36)가 설치된 환경에서 실행합니다.
아래 명령으로 단위 테스트(`OptionTest`), Android Lint, 디버그 APK 빌드를 한 번에 검증합니다.

```bash
./gradlew test lint assembleDebug
```

## 기기 설치

`WRITE_SECURE_SETTINGS` 권한은 일반 설치로 부여되지 않으므로 기기를 PC에 USB로 연결한 뒤 `install.sh`를 실행합니다.
스크립트는 디버그 APK 빌드, 기기 설치, 권한 부여, 빠른 설정 타일 등록을 순서대로 실행합니다.

```bash
./install.sh
```

설치 뒤 권한 부여 상태와 빠른 설정 타일 등록 여부는 아래 명령으로 확인합니다.

```bash
adb shell dumpsys package dev.local.devoptionstile | grep WRITE_SECURE_SETTINGS
adb shell settings get secure sysui_qs_tiles
```

## 주의사항

- **앱을 삭제하면 `WRITE_SECURE_SETTINGS` 권한이 사라집니다.** 다시 설치할 때는 `./install.sh`를 다시 실행해 권한을 부여해야 타일이 동작합니다.
- **`USB 디버깅`을 선택한 상태로 타일을 끄면 adb 연결도 함께 끊깁니다.** 이후에는 adb로 개발자 옵션을 다시 켤 수 없으므로 기기에서 타일이나 설정 화면을 통해 직접 켜야 합니다.
- 삼성 기기에서 **보안 위험 자동 차단**이 켜져 있으면 USB 디버깅이나 adb 설치가 막힐 수 있으므로 설치 전에 설정을 확인하세요.
