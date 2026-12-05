# Multi-Language

**앱 실행 중에 58개 언어/지역 변형(중국어 간체부터 베트남어까지)을 전환하는 최소 구성의 Android 샘플 — 재시작 후에도 선택을 기억합니다.**

[English](README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · **한국어**

[![Version](https://img.shields.io/badge/version-1.0-blue.svg)](https://github.com/xinpengfei520/Multi-Language)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84.svg)](https://github.com/xinpengfei520/Multi-Language)
[![minSdk](https://img.shields.io/badge/minSdk-19-3DDC84.svg)](https://github.com/xinpengfei520/Multi-Language)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF.svg)](https://github.com/xinpengfei520/Multi-Language)
[![License](https://img.shields.io/badge/License-Not%20specified-lightgrey.svg)](https://github.com/xinpengfei520/Multi-Language)
[![Download](https://img.shields.io/badge/Download-v1.0-success.svg)](https://github.com/xinpengfei520/Multi-Language/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/Multi-Language.svg?style=social)](https://github.com/xinpengfei520/Multi-Language/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/Multi-Language.svg?style=social)](https://github.com/xinpengfei520/Multi-Language/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/Multi-Language.svg)](https://github.com/xinpengfei520/Multi-Language/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/Multi-Language/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="Multi-Language 아키텍처: UI 계층, 로케일 코어, 설정 저장소, Android 리소스" width="100%" />
</p>

<p align="center">
  <sub>UI → 로케일 코어 → 저장된 설정 → 현지화 리소스. 앱을 시작할 때마다 저장된 언어를 복원합니다.</sub>
</p>

---

## 목차

- [이 프로젝트 소개](#이-프로젝트-소개)
- [기능](#기능)
- [아키텍처](#아키텍처)
- [언어 리소스 폴더](#언어-리소스-폴더)
- [요구 사항](#요구-사항)
- [설치](#설치)
- [빠른 시작](#빠른-시작)
- [사용 방법](#사용-방법)
- [API 레퍼런스](#api-레퍼런스)
- [프로젝트 구조](#프로젝트-구조)
- [호환성 및 알려진 제한](#호환성-및-알려진-제한)
- [FAQ](#faq)
- [기여하기](#기여하기)
- [작성자](#작성자)
- [라이선스](#라이선스)
- [감사의 글](#감사의-글)

## 이 프로젝트 소개

Android에는 리소스 한정자를 이용한 번역 시스템이 기본으로 제공되지만, 많은 앱이 시스템 기본 언어만 확인하고 사용자가 앱 안에서 언어를 선택할 수 있게 하지 않습니다. 이 저장소는 의도적으로 작고 읽기 쉽게 만든 참고 구현으로, 언어 선택 → 저장 → 구성 덮어쓰기 → 시스템 언어 변경 시 유지 → 깔끔한 재시작까지 전체 흐름을 보여 줍니다.

다음과 같은 경우에 유용합니다.

- 대형 i18n 라이브러리 없이 앱 내 언어 선택 기능을 추가하고 싶을 때.
- `values-*` 폴더와 언어·지역의 대응 관계를 이해하고 싶을 때.
- 동작하는 `LocaleUtil`을 기존 Android 프로젝트로 복사하고 싶을 때.

이 프로젝트는 번역 프레임워크가 아닙니다. 실행 중에 언어 팩을 내려받거나 번역 파일을 관리하지 않으며, `app/src/main/res`에 이미 있는 리소스 폴더만 사용합니다.

## 기능

- ✅ **실행 중 언어 전환** — 검색 가능한 선택 화면에서 58개 언어/지역 변형을 선택할 수 있습니다. 시스템 설정으로 이동할 필요가 없습니다.
- ✅ **타이틀바 지구본 아이콘** — 액션바 오른쪽의 지구본 아이콘에서 언어 선택 화면을 엽니다.
- ✅ **선택 저장** — 선택한 언어 인덱스를 `SharedPreferences`에 저장하고, 앱을 시작할 때마다 `Application.onCreate()`에서 다시 적용합니다.
- ✅ **시스템 변경 후에도 유지** — `onConfigurationChanged()`가 저장된 로케일을 다시 적용하므로 시스템 언어 변경으로 앱 설정이 조용히 초기화되지 않습니다.
- ✅ **깔끔한 재시작** — `LocaleUtil.restartApp()`이 `CLEAR_TASK | NEW_TASK`로 런처 Activity를 다시 시작하여 화면의 모든 문자열을 갱신합니다.
- ✅ **완전한 리소스 세트** — 표의 58개 로케일 폴더와 `values`/`values-en`/`values-ja`/`values-ko` 대체 폴더가 동일한 8개 문자열 키를 정의하므로 리소스 링크가 실패하지 않습니다.
- ✅ **API 19+ 대응** — Android 7.0 이상에서는 `Configuration#getLocales()`, 그 이하에서는 기존 `locale` 필드로 현재 로케일을 읽습니다.
- ✅ **폴더 대조표** — Android 언어/지역 리소스 폴더 한정자 전체 목록을 제공합니다([언어 리소스 폴더](#언어-리소스-폴더) 참고).

## 아키텍처

```mermaid
graph TB
    subgraph UI["UI 계층"]
        A["MainActivity<br/>(런처 + 지구본 아이콘)"]
        B["MultiLanguage<br/>(검색 가능한 선택 화면)"]
        A -->|"지구본 아이콘 탭"| B
    end

    B -->|"저장: 언어 인덱스"| C["LocaleUtil"]
    C -->|"인덱스 저장"| D["SpUtil<br/>SharedPreferences: app_sp"]
    C -->|"updateConfiguration()"| E["Android 리소스<br/>58개 로케일 폴더"]
    E -->|"문자열 다시 로드"| A

    F["MyApplication.onCreate()"] -->|"저장된 로케일 복원"| C
    G["시스템 구성 변경"] -->|"onConfigurationChanged()"| C
    C -->|"restartApp(): CLEAR_TASK + NEW_TASK"| A
```

흐름은 네 단계로 구성됩니다.

1. **선택** — `MultiLanguage`가 `LocaleUtil.languages`의 모든 항목을 표시합니다. 저장되는 인덱스는 이 목록에서의 위치이며 폴더 표 순서와 같습니다.
2. **저장 및 적용** — `LocaleUtil.changeAppLanguage(context, index)`가 `currentLanguage`를 `SharedPreferences`에 쓰고, 해당 `Locale`로 `Resources.updateConfiguration()`을 호출합니다.
3. **복원** — 다음 실행 시 `MyApplication.onCreate()`가 `LocaleUtil.changeAppLanguage(context)`를 호출하여 Activity가 레이아웃을 로드하기 전에 저장된 인덱스를 적용합니다. 각 Activity는 `attachBaseContext`에서 `LocaleUtil.wrapContext`도 호출하므로 Android 12+에서도 레이아웃 리소스가 선택한 언어로 표시됩니다.
4. **재시작** — 저장 후 `restartApp()`이 새 태스크로 `MainActivity`를 시작하여 이미 로드된 화면도 새 문자열을 읽도록 합니다.

사용자가 언어를 한 번도 선택하지 않았다면 저장 값은 `-1`이며, 언어를 강제하지 않고 시스템 로케일을 따릅니다.

## 언어 리소스 폴더

Android는 기기 언어와 지역에 따라 `values-*` 폴더를 선택합니다. 아래 접미사는 표준 한정자입니다. **표의 모든 폴더가 포함되어 있고** 선택 화면에는 58개 항목이 표시됩니다. `values`, `values-en`, `values-ja`, `values-ko`는 대체(fallback) 폴더로 유지합니다.

| 언어 / 지역 | 리소스 폴더 |
| --- | --- |
| 중국어(중국) | `values-zh-rCN` |
| 중국어(대만) | `values-zh-rTW` |
| 중국어(홍콩) | `values-zh-rHK` |
| 영어(미국) | `values-en-rUS` |
| 영어(영국) | `values-en-rGB` |
| 영어(호주) | `values-en-rAU` |
| 영어(캐나다) | `values-en-rCA` |
| 영어(아일랜드) | `values-en-rIE` |
| 영어(인도) | `values-en-rIN` |
| 영어(뉴질랜드) | `values-en-rNZ` |
| 영어(싱가포르) | `values-en-rSG` |
| 영어(남아프리카) | `values-en-rZA` |
| 아랍어(이집트) | `values-ar-rEG` |
| 아랍어(이스라엘) | `values-ar-rIL` |
| 불가리아어 | `values-bg-rBG` |
| 카탈루냐어 | `values-ca-rES` |
| 체코어 | `values-cs-rCZ` |
| 덴마크어 | `values-da-rDK` |
| 독일어(오스트리아) | `values-de-rAT` |
| 독일어(스위스) | `values-de-rCH` |
| 독일어(독일) | `values-de-rDE` |
| 독일어(리히텐슈타인) | `values-de-rLI` |
| 그리스어 | `values-el-rGR` |
| 스페인어(스페인) | `values-es-rES` |
| 스페인어(미국) | `values-es-rUS` |
| 핀란드어(핀란드) | `values-fi-rFI` |
| 프랑스어(벨기에) | `values-fr-rBE` |
| 프랑스어(캐나다) | `values-fr-rCA` |
| 프랑스어(스위스) | `values-fr-rCH` |
| 프랑스어(프랑스) | `values-fr-rFR` |
| 히브리어 | `values-iw-rIL` |
| 힌디어 | `values-hi-rIN` |
| 크로아티아어 | `values-hr-rHR` |
| 헝가리어 | `values-hu-rHU` |
| 인도네시아어 | `values-in-rID` |
| 이탈리아어(스위스) | `values-it-rCH` |
| 이탈리아어(이탈리아) | `values-it-rIT` |
| 일본어 | `values-ja-rJP` |
| 한국어 | `values-ko-rKR` |
| 리투아니아어 | `values-lt-rLT` |
| 라트비아어 | `values-lv-rLV` |
| 노르웨이어(보크몰) | `values-nb-rNO` |
| 네덜란드어(벨기에) | `values-nl-rBE` |
| 네덜란드어(네덜란드) | `values-nl-rNL` |
| 폴란드어 | `values-pl-rPL` |
| 포르투갈어(브라질) | `values-pt-rBR` |
| 포르투갈어(포르투갈) | `values-pt-rPT` |
| 루마니아어 | `values-ro-rRO` |
| 러시아어 | `values-ru-rRU` |
| 슬로바키아어 | `values-sk-rSK` |
| 슬로베니아어 | `values-sl-rSI` |
| 세르비아어 | `values-sr-rRS` |
| 스웨덴어 | `values-sv-rSE` |
| 태국어 | `values-th-rTH` |
| 타갈로그어 | `values-tl-rPH` |
| 터키어 | `values-tr-rTR` |
| 우크라이나어 | `values-uk-rUA` |
| 베트남어 | `values-vi-rVN` |

> 리소스 한정자는 대소문자를 구분합니다. 언어 코드는 소문자, 지역은 `-r` 뒤에 대문자로 작성합니다.

## 요구 사항

| 항목 | 요구 사항 |
| --- | --- |
| 플랫폼 | Android 4.4(API 19) 이상 |
| 컴파일 / 대상 SDK | compileSdk 35(Android 15) / targetSdk 34(Android 14) |
| 언어 | Kotlin 2.1.0 |
| 빌드 도구 | Gradle 8.9(Wrapper) + Android Gradle Plugin 8.7.2 |
| 도구 | JDK 17+(JDK 21로 검증), Android SDK Platform 35, Build Tools 34+ |
| 하드웨어 | 없음 — 기기 또는 에뮬레이터에서 실행됩니다 |

## 설치

### 방법 1: APK 다운로드

[GitHub Releases](https://github.com/xinpengfei520/Multi-Language/releases/latest)에서 `app-release.apk`를 내려받아 기기에 설치합니다. 필요하면 알 수 없는 출처의 앱 설치를 허용하세요.

### 방법 2: 소스에서 빌드

```bash
git clone https://github.com/xinpengfei520/Multi-Language.git
cd Multi-Language
./gradlew assembleDebug
```

디버그 APK 출력 경로:

```text
app/build/outputs/apk/debug/app-debug.apk
```

연결된 기기 또는 에뮬레이터에 설치합니다.

```bash
./gradlew installDebug
# 또는
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

최신 Android Studio(Ladybug 이상)에서 프로젝트를 열고 `app` 구성을 실행해도 됩니다. Gradle Wrapper는 첫 빌드 시 Gradle 8.9를 내려받으며, JDK 17+와 Android SDK Platform 35가 필요합니다.

## 빠른 시작

앱에는 두 개의 화면이 있습니다.

```text
MainActivity  →  지구본 아이콘  →  MultiLanguage 선택 화면  →  저장
```

자신의 코드에서 언어를 적용하려면 샘플과 같은 유틸리티를 호출합니다.

```kotlin
// index는 LocaleUtil.languages에서의 위치(폴더 표 순서)입니다.
// 위치를 하드코딩하지 말고 태그로 찾으세요:
val index = LocaleUtil.indexOfTag("en-US")
LocaleUtil.changeAppLanguage(context, index)
```

저장된 선택을 나중에 적용하려면 인덱스가 없는 오버로드를 호출합니다. 저장된 언어를 적용하며, 저장된 값이 없으면 시스템 로케일을 따릅니다.

```kotlin
LocaleUtil.changeAppLanguage(context)
```

다른 프로젝트에서 재사용하려면 `LocaleUtil.kt`와 `SpUtil.kt`를 자신의 패키지로 복사한 뒤 `Application.onCreate()`에서 `LocaleUtil.changeAppLanguage(this)`를 호출합니다.

## 사용 방법

1. 앱을 실행합니다. 액션바 오른쪽에 지구본 아이콘이 표시되고 화면에 인사말(`hello_world`, 모든 로케일에서 동일한 중국어)이 나옵니다.
2. 지구본 아이콘을 눌러 검색 가능한 선택 화면을 엽니다. 58개 언어/지역 변형이 나열되며 검색창으로 필터링할 수 있습니다. 현재 선택은 `SharedPreferences`에서 복원됩니다.
3. 언어를 선택하고 "保存"을 누릅니다.
4. 성공 토스트가 표시되고 런처 Activity가 재시작됩니다. 화면의 모든 문자열은 이제 해당 리소스 폴더에서 읽습니다.
5. 앱을 종료했다가 다시 열면 `MyApplication.onCreate()`가 저장된 언어를 다시 적용합니다.

아무것도 선택하지 않고 "保存"을 누르면 재시작 없이 `select_please` 토스트가 표시됩니다.

## API 레퍼런스

### `LocaleUtil`

| 메서드 | 설명 |
| --- | --- |
| `val languages: List<AppLanguage>` | 폴더 표 순서로 정렬된 58개 항목. 저장되는 인덱스는 이 목록에서의 위치입니다. |
| `indexOfTag(tag: String): Int` | `en-US` 같은 태그의 인덱스를 반환하며, 없으면 `-1`입니다. |
| `changeAppLanguage(context: Context)` | 저장된 언어 인덱스를 적용합니다. 저장된 값이 없으면 시스템 로케일을 따릅니다. |
| `changeAppLanguage(context: Context, currentLanguage: Int)` | 인덱스를 저장하고 로케일을 적용한 뒤 성공 토스트를 표시하고 앱을 재시작합니다. |
| `getUserLocale()` | 저장된 인덱스에 해당하는 `Locale`을 반환합니다(미설정 시 중국어 간체). |
| `getCurrentLocale(context: Context)` | 현재 적용된 로케일을 반환합니다. API 24 이상은 `getLocales().get(0)`, 그 이하는 `configuration.locale`을 사용합니다. |
| `wrapContext(context: Context): Context` | 저장된 로케일을 적용한 Context를 반환합니다. 각 Activity의 `attachBaseContext`에서 호출합니다. |
| `updateLocale(context: Context, locale: Locale)` | 대상 로케일이 현재와 다를 때 `Resources` 구성을 업데이트합니다. |
| `needUpdateLocale(context: Context, locale: Locale?)` | 대상 로케일이 현재와 다르면 `true`를 반환합니다. |
| `setLanguage(context: Context, newConfig: Configuration)` | 시스템 구성 변경 후 저장된 로케일을 다시 적용합니다. |
| `restartApp(context: Context)` | `CLEAR_TASK`와 `NEW_TASK`로 `MainActivity`를 재시작합니다. |

`AppLanguage`는 `index`, `tag`(예: `de-AT`), `locale`, 모국어 이름 `displayName`을 가집니다. 저장되는 인덱스는 `languages`에서의 위치이며 폴더 표 순서와 같습니다. `-1`은 시스템 로케일을 따른다는 뜻입니다. 위치를 하드코딩하지 말고 `indexOfTag()`를 사용하세요.

### `SpUtil`

| 메서드 | 설명 |
| --- | --- |
| `SpUtil.getInstance()` | `app_sp`라는 `SharedPreferences` 파일을 사용하는 싱글턴 객체를 반환합니다. |
| `save(key: String, value: Any?)` | `String`, `Boolean`, `Int`를 `commit()`으로 저장합니다. |
| `getString(key: String, defValue: String)` | 문자열 값을 읽습니다(null 가능). |
| `getBoolean(key: String, defValue: Boolean)` | 불리언 값을 읽습니다. |
| `getInt(key: String, defValue: Int)` | 정수 값을 읽습니다. |
| `clearAll()` | 설정 파일의 모든 키를 삭제합니다. |

`SpUtil`은 `MyApplication.getContext()`로 초기화되므로 `Application.onCreate()`가 실행되기 전에는 사용하면 안 됩니다.

## 프로젝트 구조

```text
Multi-Language/
├── app/
│   ├── build.gradle                     # app 모듈: compileSdk 35, targetSdk 34, appcompat 1.6.1
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # MainActivity와 MultiLanguage 선언
│       │   ├── java/com/xpf/multi_language/
│       │   │   ├── MainActivity.kt      # 런처 화면
│       │   │   ├── MyApplication.kt     # 시작 및 구성 변경 시 로케일 복원
│       │   │   ├── activity/MultiLanguage.kt     # 언어 선택 화면
│       │   │   └── utils/
│       │   │       ├── LocaleUtil.kt    # 로케일 적용 및 재시작 로직
│       │   │       └── SpUtil.kt        # SharedPreferences 헬퍼
│       │   └── res/
│       │       ├── values/              # 기본 문자열(중국어 간체)
│       │       ├── values-en/           # 영어 대체 문자열
│       │       ├── values-ja/           # 일본어 대체 문자열
│       │       ├── values-ko/           # 한국어 대체 문자열
│       │       ├── values-*/            # 58개 로케일 폴더(위 표 참고)
│       │       ├── drawable/ic_globe.xml
│       │       ├── menu/menu_main.xml   # 액션바 지구본 아이콘
│       │       └── layout/              # 메인 화면과 선택 화면 레이아웃
│       ├── test/                        # 로컬 JUnit 테스트
│       └── androidTest/                 # 계측 테스트
├── build.gradle                         # AGP 8.7.2 + Kotlin 2.1.0
├── gradle/wrapper/                      # Gradle 8.9 Wrapper
├── gradlew / gradlew.bat
└── README.md
```

## 호환성 및 알려진 제한

| 영역 | 상태 |
| --- | --- |
| Android 4.4+(API 19+) | 지원 대상입니다. `minSdk 19`, API 35로 컴파일하고 API 34를 대상으로 합니다. |
| Android 7.1–12(API 25–31) | 지원 대상입니다. `Resources.updateConfiguration()`은 API 25부터 사용 중단되었지만 계속 동작하며, 이 샘플은 해당 메서드에 의존합니다. |
| Android 13+(API 33+) | 동작하지만 샘플은 여전히 사용 중단된 `Resources.updateConfiguration()`을 사용합니다. 플랫폼의 앱별 언어 API 사용을 권장합니다. |
| 언어 옵션 | 폴더 표의 58개 언어/지역 변형을 모두 포함하며 각각 전체 문자열 세트를 가집니다. |
| AndroidX | AndroidX(`appcompat 1.6.1`)를 사용합니다. support library 의존성이 남아 있지 않아 Jetifier를 활성화하지 않았습니다. |
| 번역 완전성 | 모든 리소스 폴더에 전체 키 세트가 있어야 합니다. lint는 `MissingTranslation`을 보고하며, 릴리스 빌드는 치명적인 리소스 문제에서 실패합니다. |
| 일부 제조사 ROM의 영어 문제 | 해결됨: `values-en-rUS`, `values-en-rGB`, 지역에 무관한 `values-en`을 모두 제공합니다. |

## FAQ

<details>
<summary><b>휴대폰에서 영어로 바뀌지 않는 이유는 무엇인가요?</b></summary>

일부 제조사는 기본 영어 로케일로 영국 영어(`en-GB`)를 사용합니다. 앱이 `values-en-rUS`만 제공하면 Android가 일치하는 폴더를 찾지 못하고 기본 문자열로 대체합니다. 원작자는 Redmi Note 4에서 이 문제를 겪었습니다. 이 저장소는 `values-en-rUS`, `values-en-rGB`, 지역에 무관한 `values-en`을 모두 제공하므로 해결되었습니다.
</details>

<details>
<summary><b>저장 후 앱이 재시작되는 이유는 무엇인가요?</b></summary>

`LocaleUtil.restartApp()`이 `FLAG_ACTIVITY_CLEAR_TASK | FLAG_ACTIVITY_NEW_TASK`로 런처 Activity를 다시 시작합니다. 이미 로드된 Activity는 이전 구성을 유지하므로, 재시작이 모든 화면에 새 문자열을 반영하는 가장 간단한 방법입니다.
</details>

<details>
<summary><b>시스템 언어를 따르나요?</b></summary>

사용자가 명시적으로 저장하기 전까지는 따릅니다. 저장 인덱스의 기본값은 `-1`이며, 이 경우 `changeAppLanguage()`는 중국어나 영어를 강제하지 않고 현재 구성 로케일을 읽습니다.
</details>

<details>
<summary><b>다른 언어를 추가하려면 어떻게 하나요?</b></summary>

`LocaleUtil`의 `LANGUAGE_TAGS`에 태그를 추가하고, `values/strings.xml`의 모든 키를 포함한 `values-<한정자>` 폴더를 만들어 번역합니다. 선택 화면과 인덱스 매핑은 자동으로 갱신됩니다. 저장된 인덱스를 안정적으로 유지하려면 `LANGUAGE_TAGS`를 README 폴더 표와 같은 순서로 유지하세요.
</details>

<details>
<summary><b>재사용 가능한 라이브러리인가요?</b></summary>

아니요, 샘플 앱입니다. `LocaleUtil`과 `SpUtil`은 Kotlin `object`이므로 다른 프로젝트로 복사할 수 있지만, 아티팩트로 배포되지 않으며 추가할 의존성 좌표도 없습니다.
</details>

## 기여하기

기여를 환영합니다. 특히 언어 리소스 폴더 추가, 호환성 수정, 문서 개선을 환영합니다.

1. 저장소를 포크합니다.
2. 브랜치를 만듭니다: `git checkout -b feat/my-change`.
3. 변경 후 `./gradlew assembleDebug`로 빌드를 확인합니다.
4. 명확한 메시지로 커밋합니다(Conventional Commits 권장).
5. 변경 내용과 검증 방법을 설명하여 Pull Request를 엽니다.

모든 리소스 폴더를 동기화하세요. 문자열을 추가할 때는 같은 Pull Request에서 `values`와 모든 `values-*` 폴더를 함께 업데이트합니다.

## 작성자

**xinpengfei520** ([@xinpengfei520](https://github.com/xinpengfei520))

## 라이선스

이 저장소에는 `LICENSE` 파일이 없으며 GitHub에도 오픈소스 라이선스가 선언되어 있지 않습니다. 소스는 공개되어 있지만 재사용이나 재배포에 대한 허가는 부여되지 않습니다. 코드를 재사용하려면 작성자에게 문의하거나 프로젝트에 적절한 라이선스를 추가하세요.

## 감사의 글

- Android 공식 [현지화 가이드](https://developer.android.com/guide/topics/resources/localization). 리소스 한정자 규칙은 이 문서를 따릅니다.
- 제조사 ROM의 영어 로케일 문제와 번역 완전성 요구 사항을 기록한 원본 README.
- 이슈와 Pull Request를 보내 주신 모든 분.

---

이 프로젝트가 도움이 되었다면 ⭐를 눌러 주세요.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/Multi-Language&type=Date)](https://star-history.com/#xinpengfei520/Multi-Language&Date)
