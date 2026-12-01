package com.revertron.mimir

import org.junit.Assert.*
import org.junit.Test

class LocaleRegressionTest {
    @Test fun allLocalesAndSelection() {
        assertEquals(18, LanguageCatalog.tags.size)
        assertEquals(17, LanguageCatalog.names.size)
        assertEquals(18, LanguageCatalog.tags.toSet().size)
        LanguageCatalog.tags.forEachIndexed { index, tag -> assertEquals(index, LanguageCatalog.selectedIndex(tag)) }
        assertEquals("zh-Hans", LanguageCatalog.tags[LanguageCatalog.selectedIndex("zh-CN")])
        assertEquals("bg", LanguageCatalog.tags[LanguageCatalog.selectedIndex("bg-BG")])
        assertEquals("ar", LanguageCatalog.tags[LanguageCatalog.selectedIndex("ar-EG")])
        assertEquals(0, LanguageCatalog.selectedIndex("xx-YY"))
    }
    @Test fun donationUrlsAndVersion() {
        for (url in listOf("", "http://example.org", "https://", "file:///tmp/x", "https://user@example.org", "https://bad host/path")) assertFalse(DonationLinks.validUrl(url))
        assertTrue(DonationLinks.validUrl("https://example.org/support"))
        assertTrue(Version.parse("3.3.9") > Version.parse("3.3.8"))
        assertTrue(Version.parse("3.3.10") > Version.parse("3.3.9"))
    }
}
