package com.revertron.mimir

import java.net.URLDecoder

/** Same contact wire format as the original QR generator; no external URL is opened. */
object ContactQrCodec {
    data class Contact(val key: String, val name: String?)
    private val keyPattern = Regex("[0-9a-fA-F]{64}")
    fun parse(raw: String): Contact? {
        val text = raw.trim()
        if (text.length > 8192) return null
        if (keyPattern.matches(text)) return Contact(text.lowercase(), null)
        val prefix = listOf("mimir://mm/u/", "https://go.mimir.im/u/").firstOrNull { text.startsWith(it) }
            ?: return null
        val parts = text.removePrefix(prefix).split('/', limit = 2)
        val key = parts[0]
        if (!keyPattern.matches(key)) return null
        val name = try { parts.getOrNull(1)?.let { URLDecoder.decode(it, "UTF-8") }?.trim()?.takeIf { it.isNotEmpty() } }
        catch (_: IllegalArgumentException) { return null }
        if (name != null && (name.length > 256 || name.any { it.isISOControl() })) return null
        return Contact(key.lowercase(), name)
    }
}
