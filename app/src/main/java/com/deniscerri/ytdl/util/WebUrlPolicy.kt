package com.deniscerri.ytdl.util

import android.net.Uri
import java.util.Locale

/**
 * Checks URLs opened by the exported cookie WebView. Only normal web navigation is accepted.
 * In particular, file:, content:, data:, javascript:, intent:, and unknown schemes are rejected.
 */
internal fun isAllowedHttpUrl(value: String): Boolean = runCatching {
    val uri = Uri.parse(value)
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
}.getOrDefault(false)

internal fun isAllowedHttpsUrl(value: String): Boolean = runCatching {
    val uri = Uri.parse(value)
    uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
}.getOrDefault(false)

/**
 * The proof-of-origin token login screen is only intended for YouTube sign-in and watch pages.
 * Redirect destinations are restricted to YouTube hosts; its page may still make normal HTTPS
 * authentication navigations to Google's sign-in domains.
 */
internal fun isAllowedYoutubeHttpsUrl(value: String): Boolean = runCatching {
    val uri = Uri.parse(value)
    val host = uri.host?.lowercase(Locale.ROOT) ?: return@runCatching false
    uri.scheme.equals("https", ignoreCase = true) &&
        (host == "youtube.com" || host.endsWith(".youtube.com"))
}.getOrDefault(false)
