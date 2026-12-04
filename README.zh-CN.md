# Multi-Language

**一个极简的 Android 示例：在应用内运行时切换语言 —— 简体中文、繁体中文、英文、日文、韩文 —— 并在重启后记住用户的选择。**

[English](README.md) · **简体中文** · [日本語](README.ja.md) · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-1.0-blue.svg)](https://github.com/xinpengfei520/Multi-Language)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84.svg)](https://github.com/xinpengfei520/Multi-Language)
[![minSdk](https://img.shields.io/badge/minSdk-19-3DDC84.svg)](https://github.com/xinpengfei520/Multi-Language)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF.svg)](https://github.com/xinpengfei520/Multi-Language)
[![License](https://img.shields.io/badge/License-Not%20specified-lightgrey.svg)](https://github.com/xinpengfei520/Multi-Language)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/Multi-Language.svg?style=social)](https://github.com/xinpengfei520/Multi-Language/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/Multi-Language.svg?style=social)](https://github.com/xinpengfei520/Multi-Language/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/Multi-Language.svg)](https://github.com/xinpengfei520/Multi-Language/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/Multi-Language/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="Multi-Language 架构图：UI 层、语言核心、偏好存储与 Android 资源" width="100%" />
</p>

<p align="center">
  <sub>界面 → 语言核心 → 持久化偏好 → 本地化资源，每次启动时恢复已保存的语言。</sub>
</p>

---

## 目录

- [为什么选择这个项目](#为什么选择这个项目)
- [功能特性](#功能特性)
- [架构](#架构)
- [语言资源目录](#语言资源目录)
- [环境要求](#环境要求)
- [安装集成](#安装集成)
- [快速开始](#快速开始)
- [使用方法](#使用方法)
- [API 参考](#api-参考)
- [项目结构](#项目结构)
- [兼容性与已知限制](#兼容性与已知限制)
- [常见问题](#常见问题)
- [贡献指南](#贡献指南)
- [作者](#作者)
- [许可证](#许可证)
- [致谢](#致谢)

## 为什么选择这个项目

Android 自带基于资源限定符的翻译机制，但很多应用只测试系统默认语言，从不允许用户在应用内切换语言。这个仓库是一个刻意做小、便于阅读的参考实现，完整演示了整条链路：选择语言、持久化保存、覆盖配置、在系统语言变化时保持设置、干净地重启。

以下场景适合参考它：

- 想加入应用内语言选择器，又不想引入庞大的国际化库；
- 想弄清楚 `values-*` 目录与语言、地区的对应关系；
- 想直接把可用的 `LocaleUtil` 复制到现有 Android 工程中。

它不是一套翻译框架：不会在运行时下载语言包，也不管理翻译文件，只使用 `app/src/main/res` 中已有的资源目录。

## 功能特性

- ✅ **运行时切换语言** —— 在应用内选择器中选择简体中文、繁体中文、英文、日文或韩文，无需进入系统设置。
- ✅ **持久化选择** —— 所选语言索引保存在 `SharedPreferences`，每次启动时在 `Application.onCreate()` 中重新应用。
- ✅ **系统变化后仍生效** —— `onConfigurationChanged()` 会重新应用已保存的语言，系统语言变化不会悄悄重置应用。
- ✅ **干净重启** —— `LocaleUtil.restartApp()` 以 `CLEAR_TASK | NEW_TASK` 重新启动入口 Activity，让所有可见文案立即刷新。
- ✅ **完整资源集** —— `values`、`values-en`、`values-zh-rTW`、`values-ja`、`values-ko` 定义了相同的字符串键，资源链接不会失败。
- ✅ **兼容 API 19+** —— Android 7.0 及以上通过 `Configuration#getLocales()` 读取当前语言，低版本使用旧的 `locale` 字段。
- ✅ **目录对照表** —— 完整的 Android 语言/地区资源目录限定符列表（见[语言资源目录](#语言资源目录)）。

## 架构

```mermaid
graph TB
    subgraph UI["UI 层"]
        A["MainActivity<br/>（入口）"]
        B["MultiLanguage<br/>（语言选择页）"]
        A -->|"点击 多语言"| B
    end

    B -->|"保存：语言索引"| C["LocaleUtil"]
    C -->|"保存索引"| D["SpUtil<br/>SharedPreferences: app_sp"]
    C -->|"updateConfiguration()"| E["Android 资源<br/>values · values-en · values-zh-rTW · values-ja · values-ko"]
    E -->|"重新加载字符串"| A

    F["MyApplication.onCreate()"] -->|"恢复已保存语言"| C
    G["系统配置变化"] -->|"onConfigurationChanged()"| C
    C -->|"restartApp(): CLEAR_TASK + NEW_TASK"| A
```

整个流程分四步：

1. **选择** —— `MultiLanguage` 把选中的单选按钮映射为索引：`0` 为简体中文，`1` 为繁体中文，`2` 为英文，`3` 为日文，`4` 为韩文。
2. **保存并应用** —— `LocaleUtil.changeAppLanguage(context, index)` 把 `currentLanguage` 写入 `SharedPreferences`，并用对应的 `Locale` 调用 `Resources.updateConfiguration()`。
3. **恢复** —— 下次启动时，`MyApplication.onCreate()` 调用 `LocaleUtil.changeAppLanguage(context)`，在任何 Activity 加载布局之前读取并应用已保存的索引。每个 Activity 还会在 `attachBaseContext` 中调用 `LocaleUtil.wrapContext`，使布局资源在 Android 12+ 上也使用所选语言。
4. **重启** —— 保存后 `restartApp()` 以全新任务栈启动 `MainActivity`，让已经加载的界面读取新文案。

如果用户从未选择过语言，保存值为 `-1`，应用会跟随系统语言，而不是强制指定某种语言。

## 语言资源目录

Android 根据设备语言和地区选择 `values-*` 目录。下表中的后缀是标准限定符；**本示例只提供 `values`、`values-en`、`values-zh-rTW`、`values-ja`、`values-ko`**，其余条目是添加更多语言时的参考列表。

| 语言 / 地区 | 资源目录 |
| --- | --- |
| 中文（中国） | `values-zh-rCN` |
| 中文（台湾） | `values-zh-rTW` |
| 中文（香港） | `values-zh-rHK` |
| 英语（美国） | `values-en-rUS` |
| 英语（英国） | `values-en-rGB` |
| 英文（澳大利亚） | `values-en-rAU` |
| 英文（加拿大） | `values-en-rCA` |
| 英文（爱尔兰） | `values-en-rIE` |
| 英文（印度） | `values-en-rIN` |
| 英文（新西兰） | `values-en-rNZ` |
| 英文（新加坡） | `values-en-rSG` |
| 英文（南非） | `values-en-rZA` |
| 阿拉伯文（埃及） | `values-ar-rEG` |
| 阿拉伯文（以色列） | `values-ar-rIL` |
| 保加利亚文 | `values-bg-rBG` |
| 加泰罗尼亚文 | `values-ca-rES` |
| 捷克文 | `values-cs-rCZ` |
| 丹麦文 | `values-da-rDK` |
| 德文（奥地利） | `values-de-rAT` |
| 德文（瑞士） | `values-de-rCH` |
| 德文（德国） | `values-de-rDE` |
| 德文（列支敦士登） | `values-de-rLI` |
| 希腊文 | `values-el-rGR` |
| 西班牙文（西班牙） | `values-es-rES` |
| 西班牙文（美国） | `values-es-rUS` |
| 芬兰文（芬兰） | `values-fi-rFI` |
| 法文（比利时） | `values-fr-rBE` |
| 法文（加拿大） | `values-fr-rCA` |
| 法文（瑞士） | `values-fr-rCH` |
| 法文（法国） | `values-fr-rFR` |
| 希伯来文 | `values-iw-rIL` |
| 印地文 | `values-hi-rIN` |
| 克罗地亚文 | `values-hr-rHR` |
| 匈牙利文 | `values-hu-rHU` |
| 印度尼西亚文 | `values-in-rID` |
| 意大利文（瑞士） | `values-it-rCH` |
| 意大利文（意大利） | `values-it-rIT` |
| 日文 | `values-ja-rJP` |
| 韩文 | `values-ko-rKR` |
| 立陶宛文 | `values-lt-rLT` |
| 拉脱维亚文 | `values-lv-rLV` |
| 挪威博克马尔文 | `values-nb-rNO` |
| 荷兰文（比利时） | `values-nl-rBE` |
| 荷兰文（荷兰） | `values-nl-rNL` |
| 波兰文 | `values-pl-rPL` |
| 葡萄牙文（巴西） | `values-pt-rBR` |
| 葡萄牙文（葡萄牙） | `values-pt-rPT` |
| 罗马尼亚文 | `values-ro-rRO` |
| 俄文 | `values-ru-rRU` |
| 斯洛伐克文 | `values-sk-rSK` |
| 斯洛文尼亚文 | `values-sl-rSI` |
| 塞尔维亚文 | `values-sr-rRS` |
| 瑞典文 | `values-sv-rSE` |
| 泰文 | `values-th-rTH` |
| 塔加洛语 | `values-tl-rPH` |
| 土耳其文 | `values-tr-rTR` |
| 乌克兰文 | `values-uk-rUA` |
| 越南文 | `values-vi-rVN` |

> 资源限定符名称区分大小写：语言代码用小写，地区在 `-r` 后使用大写。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 平台 | Android 4.4（API 19）及以上 |
| 编译 / 目标 SDK | compileSdk 35（Android 15）/ targetSdk 34（Android 14） |
| 语言 | Kotlin 2.1.0 |
| 构建工具 | Gradle 8.9（Wrapper）+ Android Gradle Plugin 8.7.2 |
| 工具链 | JDK 17+（已用 JDK 21 验证）、Android SDK Platform 35、Build Tools 34+ |
| 硬件 | 无 —— 在真机或模拟器上即可运行 |

## 安装集成

本仓库没有发布 APK 或 GitHub Release，需要从源码构建。

```bash
git clone https://github.com/xinpengfei520/Multi-Language.git
cd Multi-Language
./gradlew assembleDebug
```

Debug APK 输出路径：

```text
app/build/outputs/apk/debug/app-debug.apk
```

安装到已连接的设备或模拟器：

```bash
./gradlew installDebug
# 或者
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

也可以用较新的 Android Studio（Ladybug 或更新版本）打开工程并运行 `app` 配置。Gradle Wrapper 在首次构建时会下载 Gradle 8.9；请确保已安装 JDK 17+ 和 Android SDK Platform 35。

## 快速开始

应用有两个入口页面：

```text
MainActivity  →  按钮「多语言」  →  MultiLanguage 选择页  →  保存
```

在自己的代码中应用语言，调用示例使用的同一个工具类：

```kotlin
// index：0 = 简体中文，1 = 繁体中文，2 = 英文，3 = 日文，4 = 韩文
LocaleUtil.changeAppLanguage(context, 2)
```

之后需要读取并应用已保存的选择时，调用不带索引的重载。它会应用已保存的语言；若从未保存过，则跟随系统语言：

```kotlin
LocaleUtil.changeAppLanguage(context)
```

要在其他工程中复用，把 `LocaleUtil.kt` 和 `SpUtil.kt` 复制到你的包中，然后在 `Application.onCreate()` 中调用 `LocaleUtil.changeAppLanguage(this)`。

## 使用方法

1. 启动应用。主界面显示「多语言」按钮和一条本地化问候语（`hello_world`）。
2. 点击按钮进入语言选择页，可选简体中文、繁体中文、英文、日文、韩文；当前选中项从 `SharedPreferences` 恢复。
3. 选择语言后点击「保存」。
4. 应用弹出成功提示并重启入口 Activity，所有可见文案改为从对应资源目录读取。
5. 杀掉进程后重新打开，`MyApplication.onCreate()` 会再次应用已保存的语言。

如果未选择任何语言就点击「保存」，会提示 `select_please`，不会重启应用。

## API 参考

### `LocaleUtil`

| 方法 | 说明 |
| --- | --- |
| `changeAppLanguage(context: Context)` | 应用已保存的语言索引；未保存过则跟随系统语言。 |
| `changeAppLanguage(context: Context, currentLanguage: Int)` | 保存索引、应用语言、弹出成功提示并重启应用。 |
| `getUserLocale()` | 返回已保存索引对应的 `Locale`。示例中未调用该方法，详见下方说明。 |
| `getCurrentLocale(context: Context)` | 返回当前生效的 `Locale`；API 24+ 使用 `getLocales().get(0)`，更低版本使用 `configuration.locale`。 |
| `wrapContext(context: Context): Context` | 返回应用了已保存语言的 Context，供各 Activity 的 `attachBaseContext` 调用。 |
| `updateLocale(context: Context, locale: Locale)` | 当目标语言与当前语言不同时，更新 `Resources` 配置。 |
| `needUpdateLocale(context: Context, locale: Locale?)` | 目标语言与当前语言不同时返回 `true`。 |
| `setLanguage(context: Context, newConfig: Configuration)` | 系统配置变化后重新应用已保存的语言。 |
| `restartApp(context: Context)` | 以 `CLEAR_TASK` 和 `NEW_TASK` 重启 `MainActivity`。 |

`changeAppLanguage` 使用的语言索引映射：

| 索引 | Locale |
| --- | --- |
| `0` | `Locale.SIMPLIFIED_CHINESE` |
| `1` | `Locale.TRADITIONAL_CHINESE` |
| `2` | `Locale.ENGLISH` |
| `3` | `Locale.JAPANESE` |
| `4` | `Locale.KOREAN` |
| 未设置（`-1`） | 跟随系统语言 |

> **注意：** `getUserLocale()` 把 `1` 映射为英文、`2` 映射为繁体中文，与 `changeAppLanguage()` 的顺序相反。示例中没有任何地方调用该方法，请以上表的 `changeAppLanguage()` 映射为准。

### `SpUtil`

| 方法 | 说明 |
| --- | --- |
| `SpUtil.getInstance()` | 返回基于 `app_sp` 这个 `SharedPreferences` 文件的单例对象。 |
| `save(key: String, value: Any?)` | 以 `commit()` 保存 `String`、`Boolean` 或 `Int`。 |
| `getString(key: String, defValue: String)` | 读取字符串（结果可为空）。 |
| `getBoolean(key: String, defValue: Boolean)` | 读取布尔值。 |
| `getInt(key: String, defValue: Int)` | 读取整数。 |
| `clearAll()` | 清空偏好文件中的所有键。 |

`SpUtil` 通过 `MyApplication.getContext()` 初始化，因此不能在 `Application.onCreate()` 执行前使用。

## 项目结构

```text
Multi-Language/
├── app/
│   ├── build.gradle                     # app 模块：compileSdk 35、targetSdk 34、appcompat 1.6.1
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # 声明 MainActivity 与 MultiLanguage
│       │   ├── java/com/xpf/multi_language/
│       │   │   ├── MainActivity.kt      # 入口页
│       │   │   ├── MyApplication.kt     # 启动与配置变化时恢复语言
│       │   │   ├── activity/MultiLanguage.kt     # 语言选择页
│       │   │   └── utils/
│       │   │       ├── LocaleUtil.kt    # 应用语言与重启逻辑
│       │   │       └── SpUtil.kt        # SharedPreferences 工具类
│       │   └── res/
│       │       ├── values/              # 默认字符串（简体中文）
│       │       ├── values-en/           # 英文字符串
│       │       ├── values-zh-rTW/       # 繁体中文字符串
│       │       ├── values-ja/           # 日文字符串
│       │       ├── values-ko/           # 韩文字符串
│       │       └── layout/              # 主界面与选择页布局
│       ├── test/                        # 本地 JUnit 测试
│       └── androidTest/                 # 仪器化测试
├── build.gradle                         # AGP 8.7.2 + Kotlin 2.1.0
├── gradle/wrapper/                      # Gradle 8.9 Wrapper
├── gradlew / gradlew.bat
└── README.md
```

## 兼容性与已知限制

| 范围 | 状态 |
| --- | --- |
| Android 4.4+（API 19+） | 支持；`minSdk 19`，以 API 35 编译、目标 API 34。 |
| Android 7.1–12（API 25–31） | 支持。`Resources.updateConfiguration()` 从 API 25 起已废弃，但仍可正常使用；本示例依赖该方法。 |
| Android 13+（API 33+） | 可以运行，但示例仍使用已废弃的 `Resources.updateConfiguration()`；在更高版本上建议改用系统提供的按应用语言 API。 |
| 语言选项 | 内置简体中文、繁体中文、英文、日文、韩文。新增语言需要提供包含全部字符串键的 `values-*` 目录。 |
| `getUserLocale()` | 索引 `1`/`2` 的映射与 `changeAppLanguage()` 相反；示例中未使用。见 [API 参考](#api-参考)。 |
| AndroidX | 工程使用 AndroidX（`appcompat 1.6.1`）；已无 support library 依赖，因此未启用 Jetifier。 |
| 翻译完整性 | Release 构建会执行 `lintVitalRelease`；任意 `<string>` 缺少翻译都会导致构建失败 —— 每个资源目录都必须定义完整键集。 |
| 部分国产 ROM 的英文问题 | 某些厂商 ROM 默认使用英式英语（`en-GB`），而应用只定义了 `values-en`。建议使用不区分地区的 `values-en`（本仓库即如此），或同时提供 `values-en-rUS` 和 `values-en-rGB`。 |

## 常见问题

<details>
<summary><b>为什么我的手机设置英文后没有生效？</b></summary>

部分手机厂商把英式英语（`en-GB`）作为默认英文区域。如果应用只提供 `values-en-rUS`，Android 找不到匹配目录，就会回退到默认字符串。原作者在 Redmi Note 4 上遇到过该问题。使用不区分地区的 `values-en`（本仓库做法），或同时提供 `values-en-rUS` 与 `values-en-rGB`。
</details>

<details>
<summary><b>为什么保存后应用会重启？</b></summary>

`LocaleUtil.restartApp()` 以 `FLAG_ACTIVITY_CLEAR_TASK | FLAG_ACTIVITY_NEW_TASK` 重新启动入口 Activity。已经加载完成的 Activity 仍持有旧配置，重启是让所有页面读取新文案最简单的方式。
</details>

<details>
<summary><b>应用会跟随系统语言吗？</b></summary>

会，在用户主动保存选择之前。保存索引默认为 `-1`，此时 `changeAppLanguage()` 读取当前配置的语言，而不是强制使用中文或英文。
</details>

<details>
<summary><b>如何新增其他语言？</b></summary>

创建 `values-<限定符>` 目录（例如 `values-fr`），复制 `values/strings.xml` 的全部键并翻译，然后在 `activity_multi_language.xml` 中添加选项，在 `MultiLanguage` 中使用下一个索引，并在 `LocaleUtil` 中补上对应分支。所有位置的索引映射必须保持一致。
</details>

<details>
<summary><b>这是一个可复用的库吗？</b></summary>

不是，这是一个示例应用。`LocaleUtil` 和 `SpUtil` 是 Kotlin `object`，可以复制到其他工程，但没有发布成构件，也不存在可添加的依赖坐标。
</details>

## 贡献指南

欢迎贡献 —— 尤其是新增语言资源目录、兼容性修复和文档改进。

1. Fork 本仓库。
2. 创建分支：`git checkout -b feat/my-change`。
3. 修改后用 `./gradlew assembleDebug` 验证构建。
4. 使用清晰的提交信息（推荐 Conventional Commits）。
5. 提交 Pull Request，说明改了什么、如何验证。

请保持所有资源目录同步：新增字符串时，在同一个 PR 中同时更新 `values`、`values-en` 和 `values-zh-rTW`。

## 作者

**xinpengfei520**（[@xinpengfei520](https://github.com/xinpengfei520)）

## 许可证

本仓库没有 `LICENSE` 文件，GitHub 上也未声明开源许可证。源码可以公开阅读，但未授予复用或再分发许可。如需复用代码，请联系作者，或为项目添加合适的许可证。

## 致谢

- Android 官方[本地化指南](https://developer.android.com/guide/topics/resources/localization)，资源限定符规则以其为准。
- 原 README 记录了厂商英文区域问题以及翻译完整性的要求。
- 所有提交 Issue 和 Pull Request 的贡献者。

---

如果这个项目对你有帮助，欢迎点一个 ⭐。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/Multi-Language&type=Date)](https://star-history.com/#xinpengfei520/Multi-Language&Date)
