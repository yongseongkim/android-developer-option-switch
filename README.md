<p>
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="72" alt="개발자옵션 스위치 아이콘" />
</p>

# 개발자옵션 스위치

상단 빠른 설정 패널의 타일을 한 번 탭해 안드로이드 개발자 옵션과 선택한 항목을 함께 켜고 끄는 개인용 앱입니다.
앱을 열거나 타일을 길게 눌러 함께 전환할 항목(USB 디버깅, 무선 디버깅, 충전 중 화면 켜짐 유지, 애니메이션 끄기)을 고를 수 있습니다.

## 테스트와 빌드

JDK 17 이상과 Android SDK(API 36)가 설치된 환경에서 실행합니다.

```bash
./gradlew test lint assembleDebug
```

## 설치

`WRITE_SECURE_SETTINGS` 권한은 일반 설치로 부여되지 않으므로 기기를 PC에 연결한 뒤 `install.sh`로 설치합니다.
스크립트는 디버그 APK 빌드, 설치, 권한 부여, 빠른 설정 타일 등록을 순서대로 실행합니다.

```bash
./install.sh
```

## 주의사항

- **앱을 삭제하면 `WRITE_SECURE_SETTINGS` 권한이 사라집니다.** 다시 설치할 때는 `./install.sh`를 다시 실행해 권한을 부여해야 타일이 동작합니다.
- **`USB 디버깅`을 선택한 상태로 타일을 끄면 adb 연결도 함께 끊깁니다.** 이후에는 adb로 개발자 옵션을 다시 켤 수 없으므로 기기에서 타일이나 설정을 통해 직접 켜야 합니다.
