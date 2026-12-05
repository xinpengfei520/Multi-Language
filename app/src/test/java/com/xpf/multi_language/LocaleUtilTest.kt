package com.xpf.multi_language

import com.xpf.multi_language.utils.LocaleUtil
import org.junit.Assert.assertEquals
import org.junit.Test

class LocaleUtilTest {

    @Test
    fun languagesMatchTheFolderTable() {
        assertEquals(58, LocaleUtil.languages.size)
        assertEquals(58, LocaleUtil.languages.map { it.tag }.distinct().size)
        assertEquals(0, LocaleUtil.indexOfTag("zh-CN"))
        assertEquals(57, LocaleUtil.indexOfTag("vi-VN"))
        assertEquals(-1, LocaleUtil.indexOfTag("xx-XX"))
    }

    @Test
    fun legacyIndicesMigrateToTheNewOrder() {
        assertEquals(0, LocaleUtil.migrateLegacyIndex(0))
        assertEquals(1, LocaleUtil.migrateLegacyIndex(1))
        assertEquals(3, LocaleUtil.migrateLegacyIndex(2))
        assertEquals(37, LocaleUtil.migrateLegacyIndex(3))
        assertEquals(38, LocaleUtil.migrateLegacyIndex(4))
        assertEquals(-1, LocaleUtil.migrateLegacyIndex(-1))
        assertEquals(57, LocaleUtil.migrateLegacyIndex(57))
    }

    @Test
    fun legacyLanguageTagsAreListed() {
        assertEquals(30, LocaleUtil.indexOfTag("iw-IL"))
        assertEquals(34, LocaleUtil.indexOfTag("in-ID"))
        assertEquals(37, LocaleUtil.indexOfTag("ja-JP"))
        assertEquals(38, LocaleUtil.indexOfTag("ko-KR"))
    }
}
