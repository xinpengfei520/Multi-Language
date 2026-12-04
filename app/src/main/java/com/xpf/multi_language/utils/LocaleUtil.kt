package com.xpf.multi_language.utils

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.widget.Toast
import com.xpf.multi_language.MainActivity
import com.xpf.multi_language.R
import java.util.Locale

object LocaleUtil {

    private const val KEY_CURRENT_LANGUAGE = "currentLanguage"

    /**
     * 获取用户设置的 Locale
     *
     * @return Locale
     */
    fun getUserLocale(): Locale {
        val currentLanguage = SpUtil.getInstance().getInt(KEY_CURRENT_LANGUAGE, 0)
        return when (currentLanguage) {
            0 -> Locale.SIMPLIFIED_CHINESE
            1 -> Locale.ENGLISH
            2 -> Locale.TRADITIONAL_CHINESE
            3 -> Locale.JAPANESE
            4 -> Locale.KOREAN
            else -> Locale.SIMPLIFIED_CHINESE
        }
    }

    /**
     * 设置语言：如果之前有设置就遵循设置，如果没设置过就跟随系统语言
     */
    fun changeAppLanguage(context: Context) {
        val appContext = context.applicationContext
        val currentLanguage = SpUtil.getInstance().getInt(KEY_CURRENT_LANGUAGE, -1)
        // 0 简体中文 1 繁体中文 2 English 3 日本語 4 한국어
        val myLocale: Locale? = when (currentLanguage) {
            0 -> Locale.SIMPLIFIED_CHINESE
            1 -> Locale.TRADITIONAL_CHINESE
            2 -> Locale.ENGLISH
            3 -> Locale.JAPANESE
            4 -> Locale.KOREAN
            else -> appContext.resources.configuration.locale
        }
        // 本地语言设置
        if (myLocale != null && needUpdateLocale(appContext, myLocale)) {
            updateLocale(appContext, myLocale)
        }
    }

    /**
     * 保存设置的语言
     *
     * @param currentLanguage index
     */
    fun changeAppLanguage(context: Context, currentLanguage: Int) {
        val appContext = context.applicationContext
        SpUtil.getInstance().save(KEY_CURRENT_LANGUAGE, currentLanguage)
        val myLocale = when (currentLanguage) {
            0 -> Locale.SIMPLIFIED_CHINESE
            1 -> Locale.TRADITIONAL_CHINESE
            2 -> Locale.ENGLISH
            3 -> Locale.JAPANESE
            4 -> Locale.KOREAN
            else -> Locale.SIMPLIFIED_CHINESE
        }
        // 本地语言设置
        if (needUpdateLocale(appContext, myLocale)) {
            updateLocale(appContext, myLocale)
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
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) { // 7.0 有多语言设置获取顶部的语言
            context.resources.configuration.locales.get(0)
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        }
    }

    /**
     * 为 Activity 创建应用了当前语言的 Context，供 attachBaseContext 使用。
     * 仅修改 Application 的 Resources 在 Android 12+ 上不会影响 Activity 布局。
     */
    fun wrapContext(context: Context): Context {
        val appContext = context.applicationContext
        val currentLanguage = SpUtil.getInstance().getInt(KEY_CURRENT_LANGUAGE, -1)
        val locale: Locale = when (currentLanguage) {
            0 -> Locale.SIMPLIFIED_CHINESE
            1 -> Locale.TRADITIONAL_CHINESE
            2 -> Locale.ENGLISH
            3 -> Locale.JAPANESE
            4 -> Locale.KOREAN
            else -> appContext.resources.configuration.locale ?: Locale.getDefault()
        }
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
        val currentLanguage = SpUtil.getInstance().getInt(KEY_CURRENT_LANGUAGE, -1)
        // 0 简体中文 1 繁体中文 2 English 3 日本語 4 한국어
        val locale: Locale? = when (currentLanguage) {
            0 -> Locale.SIMPLIFIED_CHINESE
            1 -> Locale.TRADITIONAL_CHINESE
            2 -> Locale.ENGLISH
            3 -> Locale.JAPANESE
            4 -> Locale.KOREAN
            else -> appContext.resources.configuration.locale
        }
        // 系统语言改变了应用保持之前设置的语言
        if (locale != null) {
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
}
