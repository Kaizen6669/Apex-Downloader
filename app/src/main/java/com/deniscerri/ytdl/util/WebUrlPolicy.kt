package com.deniscerri.ytdl.util

import java.net.IDN
import java.net.URI
import java.util.Locale

private fun parseWebUri(value: String): URI? = runCatching { URI(value) }.getOrNull()

private fun URI.webHostOrNull(): String? {
    if (rawUserInfo != null) return null
    host?.takeIf { it.isNotBlank() }?.let { return it.lowercase(Locale.ROOT) }

    val authority = rawAuthority ?: return null
    val rawHost = if (authority.startsWith("[")) {
        authority.substringBefore("]") + "]"
    } else {
        authority.substringBefore(":")
    }
    return runCatching { IDN.toASCII(rawHost).lowercase(Locale.ROOT) }.getOrNull()
}

/**
 * Checks URLs opened by the exported cookie WebView. Only normal web navigation is accepted.
 * In particular, file:, content:, data:, javascript:, intent:, and unknown schemes are rejected.
 */
internal fun isAllowedHttpUrl(value: String): Boolean {
    val uri = parseWebUri(value) ?: return false
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    return (scheme == "http" || scheme == "https") && uri.webHostOrNull() != null
}

internal fun isAllowedHttpsUrl(value: String): Boolean {
    val uri = parseWebUri(value) ?: return false
    return uri.scheme.equals("https", ignoreCase = true) && uri.webHostOrNull() != null
}

/**
 * The proof-of-origin token login screen is only intended for YouTube sign-in and watch pages.
 * Redirect destinations are restricted to YouTube hosts; its page may still make normal HTTPS
 * authentication navigations to Google's sign-in domains.
 */
internal fun isAllowedYoutubeHttpsUrl(value: String): Boolean {
    val uri = parseWebUri(value) ?: return false
    val host = uri.webHostOrNull() ?: return false
    return uri.scheme.equals("https", ignoreCase = true) &&
        (host == "youtube.com" || host.endsWith(".youtube.com"))
}
