package com.xpf.multi_language.activity

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.xpf.multi_language.R
import com.xpf.multi_language.utils.AppLanguage
import com.xpf.multi_language.utils.LocaleUtil

// 多语言选择页面
class MultiLanguage : Activity(), View.OnClickListener {

    private lateinit var etSearch: EditText
    private lateinit var lvLanguages: ListView
    private lateinit var adapter: ArrayAdapter<AppLanguage>
    private var currentLanguage = -1

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleUtil.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_multi_language)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener(this)
        findViewById<TextView>(R.id.tvSave).setOnClickListener(this)
        etSearch = findViewById(R.id.etSearch)
        lvLanguages = findViewById(R.id.lvLanguages)

        currentLanguage = LocaleUtil.getSavedLanguageIndex()
        lvLanguages.choiceMode = ListView.CHOICE_MODE_SINGLE
        lvLanguages.setOnItemClickListener { _, _, position, _ ->
            currentLanguage = (lvLanguages.getItemAtPosition(position) as AppLanguage).index
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                filterLanguages(s?.toString().orEmpty())
            }
        })

        filterLanguages("")
    }

    private fun filterLanguages(query: String) {
        val filtered = if (query.isBlank()) {
            LocaleUtil.languages
        } else {
            LocaleUtil.languages.filter {
                it.displayName.contains(query, ignoreCase = true) ||
                    it.tag.contains(query, ignoreCase = true)
            }
        }
        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_single_choice,
            filtered
        )
        lvLanguages.adapter = adapter
        restoreSelection()
    }

    private fun restoreSelection() {
        if (currentLanguage !in LocaleUtil.languages.indices) return
        val position = adapter.getPosition(LocaleUtil.languages[currentLanguage])
        if (position >= 0) {
            lvLanguages.setItemChecked(position, true)
            lvLanguages.setSelection(position)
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
