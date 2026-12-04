package com.xpf.multi_language.activity

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import com.xpf.multi_language.R
import com.xpf.multi_language.utils.LocaleUtil
import com.xpf.multi_language.utils.SpUtil

// 多语言选择页面
class MultiLanguage : Activity(), View.OnClickListener {

    private lateinit var rgLanguages: RadioGroup
    private var currentLanguage = -1

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleUtil.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_multi_language)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener(this)
        findViewById<TextView>(R.id.tvSave).setOnClickListener(this)
        rgLanguages = findViewById(R.id.rgLanguages)

        initData()
        initListener()
    }

    private fun initData() {
        when (SpUtil.getInstance().getInt("currentLanguage", currentLanguage)) {
            0 -> rgLanguages.check(R.id.rbSimpleChinese)
            1 -> rgLanguages.check(R.id.rbComplexChinese)
            2 -> rgLanguages.check(R.id.rbEnglish)
            3 -> rgLanguages.check(R.id.rbJapanese)
            4 -> rgLanguages.check(R.id.rbKorean)
        }
    }

    private fun initListener() {
        rgLanguages.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbSimpleChinese -> currentLanguage = 0
                R.id.rbComplexChinese -> currentLanguage = 1
                R.id.rbEnglish -> currentLanguage = 2
                R.id.rbJapanese -> currentLanguage = 3
                R.id.rbKorean -> currentLanguage = 4
            }
        }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.ivBack -> finish()
            R.id.tvSave -> {
                if (currentLanguage != -1) {
                    LocaleUtil.changeAppLanguage(this, currentLanguage)
                } else {
                    Toast.makeText(this, R.string.select_please, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
