package com.xpf.multi_language.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.xpf.multi_language.MyApplication

/**
 * Created by xpf on 2017/03/25 :)
 * Function: sp 存储的工具类
 */
object SpUtil {

    private const val APP_SP = "app_sp"
    private const val TAG = "SpUtil"

    private val mSp: SharedPreferences by lazy {
        MyApplication.getContext().getSharedPreferences(APP_SP, Context.MODE_PRIVATE)
    }

    fun getInstance(): SpUtil = this

    /**
     * 保存数据
     *
     * @param key   键
     * @param value 值
     */
    fun save(key: String, value: Any?) {
        if (value == null) {
            Log.e(TAG, "value==null保存失败")
            return
        }
        val editor = mSp.edit()
        when (value) {
            is String -> editor.putString(key, value)
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
        }
        editor.commit()
    }

    /**
     * 读取 String 类型数据
     */
    fun getString(key: String, defValue: String): String? {
        return mSp.getString(key, defValue)
    }

    /**
     * 读取 boolean 类型数据
     */
    fun getBoolean(key: String, defValue: Boolean): Boolean {
        return mSp.getBoolean(key, defValue)
    }

    /**
     * 读取 int 类型数据
     */
    fun getInt(key: String, defValue: Int): Int {
        return mSp.getInt(key, defValue)
    }

    /**
     * 在一次 commit 中写入多个 int，避免迁移过程中的中间状态
     */
    fun saveInts(vararg values: Pair<String, Int>) {
        val editor = mSp.edit()
        values.forEach { (key, value) -> editor.putInt(key, value) }
        editor.commit()
    }

    /**
     * 清除所有保存的数据（xxx.xml 仍然存在，但是内部没有数据）
     */
    fun clearAll() {
        mSp.edit().clear().commit()
    }
}
