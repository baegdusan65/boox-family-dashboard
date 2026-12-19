# 📱 Boox Poke 3 가족 대시보드

Boox Poke 3(6인치 흑백 E-Ink, 1072×1448, Android 10 / API 29)에 설치해 상시 켜 두는
**봉담 가족 대시보드** 안드로이드 앱 프로젝트입니다.

- 앱 이름: **봉담 가족 대시보드**
- 패키지: `com.baegdusan.booxfamilydashboard`
- 버전: `1.0.0` (versionCode 1)
- 구조: 외부 라이브러리 없이 `android.app.Activity` + `android.webkit.WebView`만 사용하는 초경량 구조
- UI: `app/src/main/assets/index.html` (단일 HTML/CSS/JS)

## 화면 구성 (모던 E-Ink 미니멀)

- **상단 헤더**: 오늘 날짜(`YYYY. MM. DD (요일)`), 큰 디지털 시계(`HH:MM`), 마지막 갱신 시각, 터치용 `새로고침` 버튼
- **날씨 카드** (경기도 화성시 봉담읍 · 위도 37.217, 경도 126.953)
  - Open-Meteo Forecast API: 현재 기온, 체감온도, 최저/최고, 강수확률, 흑백 SVG 날씨 아이콘
  - Open-Meteo Air Quality API: 미세먼지(PM10), 초미세먼지(PM2.5) 수치와 등급(좋음/보통/나쁨/매우나쁨)
  - API 키 불필요. 네트워크 실패 시 `localStorage`에 저장된 마지막 성공 데이터를 표시
- **미니 캘린더**: 이번 달 달력(이전/다음 달, `오늘` 버튼). 오늘은 검은 배경·흰 글씨로 반전, 일정 있는 날은 점 표시.
  날짜를 누르면 그 날짜로 일정 추가 모달이 열림
- **가족 일정**: 오늘/다가오는 일정 목록(D-day 표시) + `+ 일정 추가` 모달에서 추가/삭제 (`localStorage` 저장)
  - 기본 내장 일정: 라엘 생일(11/14), 라빈 생일(1/27), 백두산 생일(8/11) — 매년 반복
  - 기본 내장 일정: 평일 등원 준비(월~금 08:00~08:50)
- **갱신 주기**: 30분마다 자동 새로고침 + `새로고침` 버튼 터치 시 즉시 갱신
- **E-Ink 최적화**: 순수 흑/백(`#000000`/`#FFFFFF`), 애니메이션·트랜지션·그라데이션·블러 0%,
  굵은 검은 테두리(3px 카드 / 2px 내부), 화면 비율에 맞춰 글자 크기를 자동 스케일(스크롤 없음)

## 프로젝트 구조

```
boox-family-dashboard/
├── .github/workflows/build-apk.yml     # GitHub Actions: JDK 17 + Gradle 8.5 → assembleDebug → APK artifact
├── .gitignore
├── README.md
├── settings.gradle
├── build.gradle                        # AGP 8.2.2 (apply false)
├── gradle.properties
└── app/
    ├── build.gradle                    # compileSdk 34, minSdk 26, targetSdk 34, Java 17
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml         # INTERNET, ACCESS_NETWORK_STATE, portrait, cleartext=false
        ├── assets/index.html           # E-Ink 대시보드 UI (HTML/CSS/JS 단일 파일)
        ├── java/com/baegdusan/booxfamilydashboard/MainActivity.java
        └── res/
            ├── drawable/ic_launcher.xml
            └── values/
                ├── strings.xml         # 앱 이름: 봉담 가족 대시보드
                └── styles.xml          # 전체 화면, 흰 배경, 액션바 없음
```

## 빌드 (GitHub Actions)

> **안내**: 이 저장소를 처음 올린 Pickle GitHub 연동 토큰에는 workflow 파일 쓰기(`workflows`) 권한이 없어
> `.github/workflows/build-apk.yml` 을 자동으로 푸시하지 못했습니다. 동일한 워크플로우 파일을
> [`docs/github-workflows/build-apk.yml`](docs/github-workflows/build-apk.yml) 에 복사해 두었으니,
> GitHub 웹에서 `Add file → Create new file` 로 경로 `.github/workflows/build-apk.yml` 을 만들고
> 이 파일 내용을 그대로 붙여 넣어 커밋하면 됩니다. (한 번만 하면 이후에는 자동 빌드됩니다.)

`main` 브랜치에 푸시하거나 Actions 탭에서 `Build Debug APK`를 수동 실행(`workflow_dispatch`)하면
`ubuntu-latest`에서 아래 순서로 실행됩니다.

1. `actions/checkout@v4`
2. `actions/setup-java@v4` — Temurin JDK 17
3. `gradle/actions/setup-gradle@v4` — Gradle 8.5
4. `gradle assembleDebug`
5. `actions/upload-artifact@v4` — `app/build/outputs/apk/debug/app-debug.apk`
   (artifact 이름 `boox-family-dashboard-debug`)

빌드가 끝나면 Actions 실행 화면의 Artifacts에서 APK를 내려받아 Boox Poke 3에 설치합니다.
(Gradle wrapper 파일은 포함하지 않았고, 워크플로우가 설치하는 Gradle 8.5를 사용합니다.)

### 로컬 빌드로 검증한 결과 (2026-12-19)

같은 도구 버전(JDK 17 Temurin 17.0.21.1, Gradle 8.5, Android SDK Platform 34 / Build-Tools 34.0.0)으로
`gradle assembleDebug` 를 실행해 **BUILD SUCCESSFUL** 을 확인했습니다.
결과물 `app/build/outputs/apk/debug/app-debug.apk` (24,914 bytes)은
- package `com.baegdusan.booxfamilydashboard`, versionCode 1 / versionName 1.0.0
- minSdk 26, targetSdk 34, application-label `봉담 가족 대시보드`
- 권한 `INTERNET`, `ACCESS_NETWORK_STATE`, `usesCleartextTraffic=false`, `screenOrientation=portrait`
- `assets/index.html` 포함(원본과 동일), v2 스킴 서명 검증 통과

다운로드용 APK는 `downloads/boox-family-dashboard.apk` 에도 저장되어 있습니다.

## Boox Poke 3 설치 메모

- APK를 기기에 복사한 뒤 파일 관리자에서 열어 "출처를 알 수 없는 앱 설치"를 허용해 설치합니다.
- 앱은 세로 고정·전체 화면으로 동작하며, 대시보드 상시 표시를 위해 화면 꺼짐을 막습니다(`FLAG_KEEP_SCREEN_ON`).
- 앱 데이터(날씨 캐시, 추가한 일정)는 WebView `localStorage`에 저장되므로 앱 데이터 삭제 시 함께 지워집니다.
