package com.revertron.mimir

import org.junit.Assert.*
import org.junit.Test

class CustomFeaturesTest {
    private val key = "A1".repeat(32)
    @Test fun rawKey() { assertEquals(key.lowercase(), ContactQrCodec.parse(key)?.key) }
    @Test fun originalQr() { assertEquals("Иван Петров+1", ContactQrCodec.parse("mimir://mm/u/$key/%D0%98%D0%B2%D0%B0%D0%BD+%D0%9F%D0%B5%D1%82%D1%80%D0%BE%D0%B2%2B1")?.name) }
    @Test fun webQr() { assertEquals("Alice/Bob", ContactQrCodec.parse("https://go.mimir.im/u/$key/Alice%2FBob")?.name) }
    @Test fun invalidQr() { for (s in listOf("https://example.org/u/$key/A", "mimir://g/$key/1", "mimir://mm/u/abcd/A", "mimir://mm/u/$key/%xx", "mimir://mm/u/$key/A%0AB")) assertNull(ContactQrCodec.parse(s)) }
    @Test fun recentUnique() { assertEquals(listOf("😀", "👍"), ComposerEmoji.recent(listOf("👍", "😀", "invalid"), "😀")) }
    @Test fun utf16Limit() { assertTrue(ComposerEmoji.fits("abc", 1, 2, "😀", 4)); assertFalse(ComposerEmoji.fits("abc", 3, 3, "😀", 4)); assertFalse(ComposerEmoji.fits("😀", 1, 1, "👍", 10)) }
}
