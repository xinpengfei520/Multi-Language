# Multi-Language

**アプリ内で実行時に 58 の言語/地域バリアント（簡体字中国語からベトナム語まで）を切り替える最小構成の Android サンプル —— 再起動後も選択を保持します。**

[English](README.md) · [简体中文](README.zh-CN.md) · **日本語** · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="Multi-Language のアーキテクチャ：UI 層、ロケールコア、設定保存、Android リソース" width="100%" />
</p>

<p align="center">
  <sub>UI → ロケールコア → 保存された設定 → ローカライズ済みリソース。起動のたびに保存済みの言語を復元します。</sub>
</p>

---

## 目次

- [このプロジェクトについて](#このプロジェクトについて)
- [機能](#機能)
- [アーキテクチャ](#アーキテクチャ)
- [言語リソースフォルダー](#言語リソースフォルダー)
- [動作環境](#動作環境)
- [インストール](#インストール)
- [クイックスタート](#クイックスタート)
- [使い方](#使い方)
- [API リファレンス](#api-リファレンス)
- [プロジェクト構成](#プロジェクト構成)
- [互換性と既知の制限](#互換性と既知の制限)
- [FAQ](#faq)
- [コントリビューション](#コントリビューション)
- [作者](#作者)
- [ライセンス](#ライセンス)
- [謝辞](#謝辞)

## このプロジェクトについて

Android にはリソース修飾子による翻訳の仕組みが標準で備わっていますが、多くのアプリはシステムの既定言語しか確認せず、アプリ内で言語を選べるようにしていません。このリポジトリは、あえて小さく読みやすく作ったリファレンス実装で、言語の選択・保存・設定の上書き・システム言語変更時の維持・クリーンな再起動という一連の流れを完全に示します。

次のような場合に役立ちます。

- 大規模な i18n ライブラリを入れずに、アプリ内の言語選択機能を追加したい。
- `values-*` フォルダーと言語・地域の対応関係を理解したい。
- 動作する `LocaleUtil` を既存の Android プロジェクトへコピーしたい。

これは翻訳フレームワークではありません。実行時に言語パックをダウンロードしたり、翻訳ファイルを管理したりはせず、`app/src/main/res` に既にあるリソースフォルダーだけを使用します。

## 機能

- ✅ **実行時の言語切り替え** —— 検索可能な選択画面から 58 の言語/地域バリアントを選択できます。システム設定を開く必要はありません。
- ✅ **タイトルバーの地球アイコン** —— アクションバー右側の地球アイコンから言語選択画面を開けます。
- ✅ **選択の永続化** —— 選択した言語インデックスを `SharedPreferences` に保存し、起動のたびに `Application.onCreate()` で再適用します。
- ✅ **システム変更後も維持** —— `onConfigurationChanged()` が保存済みロケールを再適用するため、システム言語の変更でアプリの設定が勝手に戻ることはありません。
- ✅ **クリーンな再起動** —— `LocaleUtil.restartApp()` が `CLEAR_TASK | NEW_TASK` でランチャー Activity を再起動し、表示中の文字列をすべて更新します。
- ✅ **完全なリソースセット** —— 表の 58 ロケールフォルダーと `values`/`values-en`/`values-ja`/`values-ko` のフォールバックが同じ 8 つの文字列キーを定義しているため、リソースリンクが失敗しません。
- ✅ **API 19+ 対応** —— Android 7.0 以降は `Configuration#getLocales()`、それ以前は従来の `locale` フィールドで現在のロケールを取得します。
- ✅ **フォルダー対照表** —— Android の言語・地域リソースフォルダー修飾子の一覧を収録（[言語リソースフォルダー](#言語リソースフォルダー)を参照）。

## アーキテクチャ

```mermaid
graph TB
    subgraph UI["UI 層"]
        A["MainActivity<br/>（ランチャー + 地球アイコン）"]
        B["MultiLanguage<br/>（検索可能な選択画面）"]
        A -->|"地球アイコンをタップ"| B
    end

    B -->|"保存：言語インデックス"| C["LocaleUtil"]
    C -->|"インデックスを保存"| D["SpUtil<br/>SharedPreferences: app_sp"]
    C -->|"updateConfiguration()"| E["Android リソース<br/>58 個のロケールフォルダー"]
    E -->|"文字列を再読み込み"| A

    F["MyApplication.onCreate()"] -->|"保存済みロケールを復元"| C
    G["システム構成の変更"] -->|"onConfigurationChanged()"| C
    C -->|"restartApp(): CLEAR_TASK + NEW_TASK"| A
```

処理は 4 つのステップで構成されます。

1. **選択** —— `MultiLanguage` が `LocaleUtil.languages` の全項目を表示します。保存されるインデックスはそのリスト内の位置で、フォルダー表と同じ順序です。
2. **保存と適用** —— `LocaleUtil.changeAppLanguage(context, index)` が `currentLanguage` を `SharedPreferences` に書き込み、対応する `Locale` で `Resources.updateConfiguration()` を呼びます。
3. **復元** —— 次回起動時に `MyApplication.onCreate()` が `LocaleUtil.changeAppLanguage(context)` を呼び、Activity がレイアウトを読み込む前に保存済みインデックスを適用します。各 Activity は `attachBaseContext` で `LocaleUtil.wrapContext` も呼ぶため、Android 12+ でもレイアウトのリソースが選択した言語になります。
4. **再起動** —— 保存後に `restartApp()` が新しいタスクで `MainActivity` を起動し、既に読み込まれた画面にも新しい文字列を反映させます。

ユーザーが一度も言語を選んでいない場合、保存値は `-1` となり、言語を強制せずシステムロケールに従います。

## 言語リソースフォルダー

Android はデバイスの言語と地域に応じて `values-*` フォルダーを選択します。以下のサフィックスは標準の修飾子です。**表のすべてのフォルダーが含まれ**、選択画面には 58 項目が表示されます。`values`、`values-en`、`values-ja`、`values-ko` はフォールバックとして残しています。

| 言語 / 地域 | リソースフォルダー |
| --- | --- |
| 中国語（中国） | `values-zh-rCN` |
| 中国語（台湾） | `values-zh-rTW` |
| 中国語（香港） | `values-zh-rHK` |
| 英語（アメリカ） | `values-en-rUS` |
| 英語（イギリス） | `values-en-rGB` |
| 英語（オーストラリア） | `values-en-rAU` |
| 英語（カナダ） | `values-en-rCA` |
| 英語（アイルランド） | `values-en-rIE` |
| 英語（インド） | `values-en-rIN` |
| 英語（ニュージーランド） | `values-en-rNZ` |
| 英語（シンガポール） | `values-en-rSG` |
| 英語（南アフリカ） | `values-en-rZA` |
| アラビア語（エジプト） | `values-ar-rEG` |
| アラビア語（イスラエル） | `values-ar-rIL` |
| ブルガリア語 | `values-bg-rBG` |
| カタルーニャ語 | `values-ca-rES` |
| チェコ語 | `values-cs-rCZ` |
| デンマーク語 | `values-da-rDK` |
| ドイツ語（オーストリア） | `values-de-rAT` |
| ドイツ語（スイス） | `values-de-rCH` |
| ドイツ語（ドイツ） | `values-de-rDE` |
| ドイツ語（リヒテンシュタイン） | `values-de-rLI` |
| ギリシャ語 | `values-el-rGR` |
| スペイン語（スペイン） | `values-es-rES` |
| スペイン語（アメリカ） | `values-es-rUS` |
| フィンランド語（フィンランド） | `values-fi-rFI` |
| フランス語（ベルギー） | `values-fr-rBE` |
| フランス語（カナダ） | `values-fr-rCA` |
| フランス語（スイス） | `values-fr-rCH` |
| フランス語（フランス） | `values-fr-rFR` |
| ヘブライ語 | `values-iw-rIL` |
| ヒンディー語 | `values-hi-rIN` |
| クロアチア語 | `values-hr-rHR` |
| ハンガリー語 | `values-hu-rHU` |
| インドネシア語 | `values-in-rID` |
| イタリア語（スイス） | `values-it-rCH` |
| イタリア語（イタリア） | `values-it-rIT` |
| 日本語 | `values-ja-rJP` |
| 韓国語 | `values-ko-rKR` |
| リトアニア語 | `values-lt-rLT` |
| ラトビア語 | `values-lv-rLV` |
| ノルウェー語（ブークモール） | `values-nb-rNO` |
| オランダ語（ベルギー） | `values-nl-rBE` |
| オランダ語（オランダ） | `values-nl-rNL` |
| ポーランド語 | `values-pl-rPL` |
| ポルトガル語（ブラジル） | `values-pt-rBR` |
| ポルトガル語（ポルトガル） | `values-pt-rPT` |
| ルーマニア語 | `values-ro-rRO` |
| ロシア語 | `values-ru-rRU` |
| スロバキア語 | `values-sk-rSK` |
| スロベニア語 | `values-sl-rSI` |
| セルビア語 | `values-sr-rRS` |
| スウェーデン語 | `values-sv-rSE` |
| タイ語 | `values-th-rTH` |
| タガログ語 | `values-tl-rPH` |
| トルコ語 | `values-tr-rTR` |
| ウクライナ語 | `values-uk-rUA` |
| ベトナム語 | `values-vi-rVN` |

> リソース修飾子は大文字と小文字を区別します。言語コードは小文字、地域は `-r` の後に大文字で指定します。

## 動作環境

| 項目 | 要件 |
| --- | --- |
| プラットフォーム | Android 4.4（API 19）以降 |
| コンパイル / ターゲット SDK | compileSdk 35（Android 15）/ targetSdk 34（Android 14） |
| 言語 | Kotlin 2.1.0 |
| ビルドツール | Gradle 8.9（Wrapper）+ Android Gradle Plugin 8.7.2 |
| ツール | JDK 17+（JDK 21 で検証済み）、Android SDK Platform 35、Build Tools 34+ |
| ハードウェア | 不要 —— 実機またはエミュレーターで動作します |

## インストール

### 方法 1: APK をダウンロード

[GitHub Releases](https://github.com/xinpengfei520/Multi-Language/releases/latest) から `app-release.apk` をダウンロードし、端末にインストールします。必要に応じて提供元不明のアプリのインストールを許可してください。

### 方法 2: ソースからビルド

```bash
git clone https://github.com/xinpengfei520/Multi-Language.git
cd Multi-Language
./gradlew assembleDebug
```

デバッグ APK の出力先：

```text
app/build/outputs/apk/debug/app-debug.apk
```

接続済みの実機またはエミュレーターへインストールします。

```bash
./gradlew installDebug
# または
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

比較的新しい Android Studio（Ladybug 以降）でプロジェクトを開き、`app` 構成を実行してもかまいません。Gradle Wrapper は初回ビルド時に Gradle 8.9 をダウンロードします。JDK 17+ と Android SDK Platform 35 が必要です。

## クイックスタート

アプリには 2 つの画面があります。

```text
MainActivity  →  地球アイコン  →  MultiLanguage 選択画面  →  保存
```

自分のコードから言語を適用するには、サンプルと同じユーティリティを呼びます。

```kotlin
// index は LocaleUtil.languages 内の位置（フォルダー表と同じ順序）。
// 位置をハードコードせず、タグから解決します：
val index = LocaleUtil.indexOfTag("en-US")
LocaleUtil.changeAppLanguage(context, index)
```

保存済みの選択を後から適用するには、インデックスなしのオーバーロードを呼びます。保存済みの言語を適用し、未保存の場合はシステムロケールに従います。

```kotlin
LocaleUtil.changeAppLanguage(context)
```

別のプロジェクトで再利用するには、`LocaleUtil.kt` と `SpUtil.kt` を自分のパッケージへコピーし、`Application.onCreate()` から `LocaleUtil.changeAppLanguage(this)` を呼びます。

## 使い方

1. アプリを起動します。アクションバー右側に地球アイコンが表示され、画面に挨拶（`hello_world`、全ロケール共通の中国語）が出ます。
2. 地球アイコンをタップして検索可能な選択画面を開きます。58 の言語/地域バリアントが並び、検索欄で絞り込めます。現在の選択は `SharedPreferences` から復元されます。
3. 言語を選び、「保存」をタップします。
4. 成功トーストが表示され、ランチャー Activity が再起動します。表示中の文字列はすべて対応するリソースフォルダーから読み込まれます。
5. アプリを終了して再度開くと、`MyApplication.onCreate()` が保存済みの言語を再適用します。

何も選択せずに「保存」をタップすると、再起動せず `select_please` のトーストが表示されます。

## API リファレンス

### `LocaleUtil`

| メソッド | 説明 |
| --- | --- |
| `val languages: List<AppLanguage>` | フォルダー表順に並んだ 58 項目。保存されるインデックスはこのリスト内の位置です。 |
| `indexOfTag(tag: String): Int` | `en-US` などのタグに対応するインデックスを返します（不明なら `-1`）。 |
| `changeAppLanguage(context: Context)` | 保存済みの言語インデックスを適用します。未保存の場合はシステムロケールに従います。 |
| `changeAppLanguage(context: Context, currentLanguage: Int)` | インデックスを保存し、ロケールを適用し、成功トーストを表示してアプリを再起動します。 |
| `getUserLocale()` | 保存済みインデックスに対応する `Locale` を返します（未設定なら簡体字中国語）。 |
| `getCurrentLocale(context: Context)` | 現在有効なロケールを返します。API 24 以降は `getLocales().get(0)`、それ以前は `configuration.locale` を使用します。 |
| `wrapContext(context: Context): Context` | 保存済みロケールを適用した Context を返します。各 Activity の `attachBaseContext` から呼びます。 |
| `updateLocale(context: Context, locale: Locale)` | 対象ロケールが現在と異なる場合に `Resources` の設定を更新します。 |
| `needUpdateLocale(context: Context, locale: Locale?)` | 対象ロケールが現在と異なる場合に `true` を返します。 |
| `setLanguage(context: Context, newConfig: Configuration)` | システム構成の変更後に保存済みロケールを再適用します。 |
| `restartApp(context: Context)` | `CLEAR_TASK` と `NEW_TASK` を付けて `MainActivity` を再起動します。 |

`AppLanguage` は `index`、`tag`（例：`de-AT`）、`locale`、母語名 `displayName` を持ちます。保存されるインデックスは `languages` 内の位置で、順序はフォルダー表と同じです。`-1` はシステムロケールに従うことを意味します。位置をハードコードせず `indexOfTag()` を使ってください。

### `SpUtil`

| メソッド | 説明 |
| --- | --- |
| `SpUtil.getInstance()` | `app_sp` という `SharedPreferences` ファイルを使うシングルトンオブジェクトを返します。 |
| `save(key: String, value: Any?)` | `String`、`Boolean`、`Int` を `commit()` で保存します。 |
| `getString(key: String, defValue: String)` | 文字列を読み取ります（結果は null の可能性があります）。 |
| `getBoolean(key: String, defValue: Boolean)` | 真偽値を読み取ります。 |
| `getInt(key: String, defValue: Int)` | 整数を読み取ります。 |
| `clearAll()` | 設定ファイル内のすべてのキーを削除します。 |

`SpUtil` は `MyApplication.getContext()` で初期化されるため、`Application.onCreate()` の実行前に使用してはいけません。

## プロジェクト構成

```text
Multi-Language/
├── app/
│   ├── build.gradle                     # app モジュール：compileSdk 35、targetSdk 34、appcompat 1.6.1
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # MainActivity と MultiLanguage を宣言
│       │   ├── java/com/xpf/multi_language/
│       │   │   ├── MainActivity.kt      # ランチャー画面
│       │   │   ├── MyApplication.kt     # 起動時と構成変更時にロケールを復元
│       │   │   ├── activity/MultiLanguage.kt     # 言語選択画面
│       │   │   └── utils/
│       │   │       ├── LocaleUtil.kt    # ロケール適用と再起動のロジック
│       │   │       └── SpUtil.kt        # SharedPreferences ヘルパー
│       │   └── res/
│       │       ├── values/              # 既定の文字列（簡体字中国語）
│       │       ├── values-en/           # 英語のフォールバック文字列
│       │       ├── values-ja/           # 日本語のフォールバック文字列
│       │       ├── values-ko/           # 韓国語のフォールバック文字列
│       │       ├── values-*/            # 58 個のロケールフォルダー（上の表を参照）
│       │       ├── drawable/ic_globe.xml
│       │       ├── menu/menu_main.xml   # アクションバーの地球アイコン
│       │       └── layout/              # メイン画面と言語選択画面のレイアウト
│       ├── test/                        # ローカル JUnit テスト
│       └── androidTest/                 # インストルメンテーションテスト
├── build.gradle                         # AGP 8.7.2 + Kotlin 2.1.0
├── gradle/wrapper/                      # Gradle 8.9 Wrapper
├── gradlew / gradlew.bat
└── README.md
```

## 互換性と既知の制限

| 領域 | 状態 |
| --- | --- |
| Android 4.4+（API 19+） | サポート対象。`minSdk 19`、API 35 でコンパイルし、API 34 をターゲットにしています。 |
| Android 7.1–12（API 25–31） | サポート対象。`Resources.updateConfiguration()` は API 25 以降非推奨ですが動作します。このサンプルは同メソッドに依存しています。 |
| Android 13+（API 33+） | 動作しますが、サンプルは引き続き非推奨の `Resources.updateConfiguration()` を使用しています。プラットフォームのアプリ別言語 API が推奨されます。 |
| 言語オプション | フォルダー表の 58 の言語/地域バリアントをすべて収録し、それぞれ完全な文字列セットを持ちます。 |
| AndroidX | AndroidX（`appcompat 1.6.1`）を使用しています。support library の依存は残っていないため Jetifier は有効にしていません。 |
| 翻訳の完全性 | すべてのリソースフォルダーで完全なキーセットが必要です。lint は `MissingTranslation` を報告し、リリースビルドは致命的なリソース問題で失敗します。 |
| 一部メーカー ROM の英語問題 | 対応済み：`values-en-rUS`、`values-en-rGB`、地域を問わない `values-en` をすべて収録しています。 |

## FAQ

<details>
<summary><b>スマートフォンで英語に切り替わらないのはなぜですか？</b></summary>

一部のメーカーは既定の英語ロケールとしてイギリス英語（`en-GB`）を採用しています。アプリが `values-en-rUS` しか提供していない場合、Android は一致するフォルダーを見つけられず既定の文字列へフォールバックします。原作者は Redmi Note 4 でこの問題に遭遇しました。本リポジトリは `values-en-rUS`、`values-en-rGB`、地域を問わない `values-en` をすべて提供しているため対応済みです。
</details>

<details>
<summary><b>保存後にアプリが再起動するのはなぜですか？</b></summary>

`LocaleUtil.restartApp()` が `FLAG_ACTIVITY_CLEAR_TASK | FLAG_ACTIVITY_NEW_TASK` を付けてランチャー Activity を再起動します。既に読み込まれた Activity は古い構成を保持しているため、再起動がすべての画面に新しい文字列を反映させる最も簡単な方法です。
</details>

<details>
<summary><b>システム言語に従いますか？</b></summary>

ユーザーが明示的に保存するまでは従います。保存済みインデックスの既定値は `-1` で、その場合 `changeAppLanguage()` は中国語や英語を強制せず、現在の構成ロケールを読み取ります。
</details>

<details>
<summary><b>別の言語を追加するには？</b></summary>

`LocaleUtil` の `LANGUAGE_TAGS` にタグを追加し、`values/strings.xml` のすべてのキーを含む `values-<修飾子>` フォルダーを作成して翻訳します。選択画面とインデックス対応は自動で更新されます。保存済みインデックスを安定させるため、`LANGUAGE_TAGS` を README のフォルダー表と同じ順序に保ってください。
</details>

<details>
<summary><b>再利用可能なライブラリですか？</b></summary>

いいえ、サンプルアプリです。`LocaleUtil` と `SpUtil` は Kotlin の `object` なので他のプロジェクトへコピーできますが、成果物として公開されておらず、追加できる依存座標もありません。
</details>

## コントリビューション

コントリビューションを歓迎します。特に言語リソースフォルダーの追加、互換性の修正、ドキュメントの改善を歓迎します。

1. リポジトリをフォークします。
2. ブランチを作成します：`git checkout -b feat/my-change`。
3. 変更後、`./gradlew assembleDebug` でビルドを確認します。
4. 分かりやすいコミットメッセージでコミットします（Conventional Commits を推奨）。
5. 変更内容と検証方法を記載して Pull Request を開きます。

すべてのリソースフォルダーを同期してください。文字列を追加する場合は、同じ Pull Request で `values` とすべての `values-*` フォルダーを更新します。

## 作者

**xinpengfei520**（[@xinpengfei520](https://github.com/xinpengfei520)）

## ライセンス

このリポジトリには `LICENSE` ファイルがなく、GitHub 上でもオープンソースライセンスが宣言されていません。ソースは公開されていますが、再利用や再配布の許可は付与されていません。コードを再利用する場合は作者に確認するか、プロジェクトに適切なライセンスを追加してください。

## 謝辞

- Android 公式の[ローカリゼーションガイド](https://developer.android.com/guide/topics/resources/localization)。リソース修飾子の規則はこちらに準拠しています。
- メーカー製 ROM の英語ロケール問題と翻訳の完全性要件を記録した元の README。
- Issue や Pull Request を送ってくださったすべての方。

---

このプロジェクトが役に立ったら、⭐ を付けていただけると嬉しいです。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/Multi-Language&type=Date)](https://star-history.com/#xinpengfei520/Multi-Language&Date)
