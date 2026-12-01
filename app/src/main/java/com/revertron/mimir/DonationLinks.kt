package com.revertron.mimir

/** Configure verified HTTPS payment pages here. Empty entries are not displayed. */
object DonationLinks {
    const val PAYPAL = ""
    const val KO_FI = ""
    const val GITHUB_SPONSORS = ""
    internal fun validUrl(url: String): Boolean = runCatching {
        val uri = java.net.URI(url)
        uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.userInfo == null
    }.getOrDefault(false)
    fun configured(): List<Pair<String, String>> = listOf(
        "PayPal" to PAYPAL, "Ko-fi" to KO_FI, "GitHub Sponsors" to GITHUB_SPONSORS
    ).filter { (_, url) -> validUrl(url) }
}
