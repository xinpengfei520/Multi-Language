package com.xpf.multi_language.utils

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.widget.Toast
import com.xpf.multi_language.MainActivity
import com.xpf.multi_language.R
import java.util.Locale

/**
 * A selectable language/region pair. [index] is the value persisted in
 * SharedPreferences and must stay aligned with [LocaleUtil.languages].
 */
data class AppLanguage(val index: Int, val tag: String, val locale: Locale) {
    val displayName: String = when (tag) {
        "zh-CN" -> "简体中文"
        "zh-TW" -> "繁體中文（台灣）"
        "zh-HK" -> "繁體中文（香港）"
        else -> locale.getDisplayName(locale).ifBlank { tag }
    }

    override fun toString(): String = displayName
}

object LocaleUtil {

    private const val KEY_CURRENT_LANGUAGE = "currentLanguage"
    private const val KEY_LANGUAGE_INDEX_VERSION = "languageIndexVersion"
    private const val LANGUAGE_INDEX_VERSION = 2

    /**
     * Ordered exactly like the locale table in the README.
     */
    private val LANGUAGE_TAGS = listOf(
        "zh-CN", "zh-TW", "zh-HK",
        "en-US", "en-GB", "en-AU", "en-CA", "en-IE", "en-IN", "en-NZ", "en-SG", "en-ZA",
        "ar-EG", "ar-IL",
        "bg-BG", "ca-ES", "cs-CZ", "da-DK",
        "de-AT", "de-CH", "de-DE", "de-LI",
        "el-GR", "es-ES", "es-US", "fi-FI",
        "fr-BE", "fr-CA", "fr-CH", "fr-FR",
        "iw-IL", "hi-IN", "hr-HR", "hu-HU", "in-ID",
        "it-CH", "it-IT", "ja-JP", "ko-KR",
        "lt-LT", "lv-LV", "nb-NO", "nl-BE", "nl-NL", "pl-PL",
        "pt-BR", "pt-PT", "ro-RO", "ru-RU", "sk-SK", "sl-SI", "sr-RS", "sv-SE",
        "th-TH", "tl-PH", "tr-TR", "uk-UA", "vi-VN"
    )

    val languages: List<AppLanguage> = LANGUAGE_TAGS.mapIndexed { index, tag ->
        AppLanguage(index, tag, localeFromTag(tag))
    }

    /**
     * Locale.forLanguageTag is API 21+; minSdk is 19, so parse the tag manually.
     */
    @Suppress("DEPRECATION")
    private fun localeFromTag(tag: String): Locale {
        val parts = tag.split("-")
        return if (parts.size >= 2) Locale(parts[0], parts[1]) else Locale(tag)
    }

    private fun languageAt(index: Int): AppLanguage? = languages.getOrNull(index)

    fun indexOfTag(tag: String): Int = languages.indexOfFirst { it.tag == tag }

    /**
     * Returns the saved index, migrating the old 0..4 scheme once.
     */
    fun getSavedLanguageIndex(): Int {
        var index = SpUtil.getInstance().getInt(KEY_CURRENT_LANGUAGE, -1)
        val version = SpUtil.getInstance().getInt(KEY_LANGUAGE_INDEX_VERSION, 0)
        if (version < LANGUAGE_INDEX_VERSION) {
            index = migrateLegacyIndex(index)
            SpUtil.getInstance().saveInts(
                KEY_CURRENT_LANGUAGE to index,
                KEY_LANGUAGE_INDEX_VERSION to LANGUAGE_INDEX_VERSION
            )
        }
        return if (index in languages.indices) index else -1
    }

    /**
     * Maps the pre-v2 indices (0..4) to positions in [languages].
     */
    fun migrateLegacyIndex(oldIndex: Int): Int = when (oldIndex) {
        0 -> indexOfTag("zh-CN")
        1 -> indexOfTag("zh-TW")
        2 -> indexOfTag("en-US")
        3 -> indexOfTag("ja-JP")
        4 -> indexOfTag("ko-KR")
        else -> oldIndex
    }

    private fun configurationLocale(configuration: Configuration): Locale {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
            configuration.locales.size() > 0
        ) {
            configuration.locales.get(0)
        } else {
            @Suppress("DEPRECATION")
            configuration.locale ?: Locale.getDefault()
        }
    }

    /**
     * For a system locale such as es-MX, pick the first supported es-* entry so
     * the region-specific resource folder still resolves.
     */
    private fun matchSupportedLocale(locale: Locale): Locale {
        return languages.firstOrNull { it.locale.language == locale.language }?.locale ?: locale
    }

    /**
     * 获取用户设置的 Locale
     */
    fun getUserLocale(): Locale {
        return languageAt(getSavedLanguageIndex())?.locale ?: Locale.SIMPLIFIED_CHINESE
    }

    /**
     * 设置语言：如果之前有设置就遵循设置，如果没设置过就跟随系统语言
     */
    fun changeAppLanguage(context: Context) {
        val appContext = context.applicationContext
        val locale = languageAt(getSavedLanguageIndex())?.locale
            ?: matchSupportedLocale(configurationLocale(appContext.resources.configuration))
        if (needUpdateLocale(appContext, locale)) {
            updateLocale(appContext, locale)
        }
    }

    /**
     * 保存设置的语言
     *
     * @param currentLanguage index in [languages]
     */
    fun changeAppLanguage(context: Context, currentLanguage: Int) {
        val appContext = context.applicationContext
        val language = languageAt(currentLanguage) ?: return
        SpUtil.getInstance().saveInts(
            KEY_CURRENT_LANGUAGE to currentLanguage,
            KEY_LANGUAGE_INDEX_VERSION to LANGUAGE_INDEX_VERSION
        )
        val locale = language.locale
        Locale.setDefault(locale)
        if (needUpdateLocale(appContext, locale)) {
            updateLocale(appContext, locale)
        }

        Toast.makeText(appContext, appContext.getString(R.string.set_success), Toast.LENGTH_SHORT).show()
        restartApp(appContext)
    }

    /**
     * 重启 app 生效
     */
    fun restartApp(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    /**
     * 获取当前的 Locale
     */
    fun getCurrentLocale(context: Context): Locale {
        return configurationLocale(context.resources.configuration)
    }

    /**
     * 为 Activity 创建应用了当前语言的 Context，供 attachBaseContext 使用。
     * 仅修改 Application 的 Resources 在 Android 12+ 上不会影响 Activity 布局。
     */
    fun wrapContext(context: Context): Context {
        val appContext = context.applicationContext
        val locale = languageAt(getSavedLanguageIndex())?.locale
            ?: matchSupportedLocale(configurationLocale(appContext.resources.configuration))
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        return context.createConfigurationContext(configuration)
    }

    /**
     * 更新 Locale
     *
     * @param context Context
     * @param locale  New User Locale
     */
    fun updateLocale(context: Context, locale: Locale) {
        if (needUpdateLocale(context, locale)) {
            val configuration = Configuration(context.resources.configuration)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                configuration.setLocale(locale)
            } else {
                @Suppress("DEPRECATION")
                configuration.locale = locale
            }
            val displayMetrics = context.resources.displayMetrics
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(configuration, displayMetrics)
            Locale.setDefault(locale)
        }
    }

    /**
     * 判断需不需要更新
     */
    fun needUpdateLocale(context: Context, locale: Locale?): Boolean {
        return locale != null && !getCurrentLocale(context).equals(locale)
    }

    /**
     * 当系统语言发生改变的时候还是继续遵循用户设置的语言
     */
    fun setLanguage(context: Context, newConfig: Configuration) {
        val appContext = context.applicationContext
        val locale = languageAt(getSavedLanguageIndex())?.locale
            ?: matchSupportedLocale(configurationLocale(newConfig))
        Locale.setDefault(locale)
        val configuration = Configuration(newConfig)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            configuration.setLocale(locale)
        } else {
            @Suppress("DEPRECATION")
            configuration.locale = locale
        }
        @Suppress("DEPRECATION")
        appContext.resources.updateConfiguration(
            configuration,
            appContext.resources.displayMetrics
        )
    }
}
