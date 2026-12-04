package com.xpf.multi_language

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.xpf.multi_language.activity.MultiLanguage
import com.xpf.multi_language.utils.LocaleUtil

class MainActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleUtil.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnMultiLanguage).setOnClickListener {
            startActivity(Intent(this, MultiLanguage::class.java))
        }
    }
}
