package com.xpf.multi_language

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.xpf.multi_language.utils.LocaleUtil

/**
 * Created by xpf on 2017/12/3 :)
 * Function:
 */
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Allow the vector globe icon to load on API 19/20.
        @Suppress("DEPRECATION")
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        mContext = this
        LocaleUtil.changeAppLanguage(mContext)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.e("TAG", "onConfigurationChanged")
        LocaleUtil.setLanguage(mContext, newConfig)
    }

    companion object {
        private lateinit var mContext: Application

        @JvmStatic
        fun getContext(): Context = mContext
    }
}
