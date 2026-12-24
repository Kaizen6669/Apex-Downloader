package com.deniscerri.ytdl

import com.deniscerri.ytdl.util.isAllowedHttpUrl
import com.deniscerri.ytdl.util.isAllowedHttpsUrl
import com.deniscerri.ytdl.util.isAllowedYoutubeHttpsUrl
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebUrlPolicyTest {
    @Test
    fun cookieWebViewAllowsOnlyHttpAndHttpsUrlsWithHosts() {
        assertTrue(isAllowedHttpUrl("https://example.com/watch?v=123"))
        assertTrue(isAllowedHttpUrl("http://example.com/video"))

        assertFalse(isAllowedHttpUrl("javascript:alert(1)"))
        assertFalse(isAllowedHttpUrl("file:///data/local/tmp/page.html"))
        assertFalse(isAllowedHttpUrl("content://com.example.provider/page"))
        assertFalse(isAllowedHttpUrl("data:text/html,<script>alert(1)</script>"))
        assertFalse(isAllowedHttpUrl("https:///missing-host"))
        assertFalse(isAllowedHttpUrl("https:"))
    }

    @Test
    fun proofOfOriginLoginRequiresHttps() {
        assertTrue(isAllowedHttpsUrl("https://accounts.google.com/"))
        assertFalse(isAllowedHttpsUrl("http://accounts.google.com/"))
        assertFalse(isAllowedHttpsUrl("javascript:alert(1)"))
        assertFalse(isAllowedHttpsUrl("file:///data/local/tmp/page.html"))
    }

    @Test
    fun proofOfOriginInitialAndRedirectUrlsMustBeYoutubeHosts() {
        assertTrue(isAllowedYoutubeHttpsUrl("https://youtube.com/signin"))
        assertTrue(isAllowedYoutubeHttpsUrl("https://www.youtube.com/watch?v=aqz-KE-bpKQ"))
        assertTrue(isAllowedYoutubeHttpsUrl("https://music.youtube.com/"))

        assertFalse(isAllowedYoutubeHttpsUrl("http://youtube.com/signin"))
        assertFalse(isAllowedYoutubeHttpsUrl("https://youtube.com.evil.example/signin"))
        assertFalse(isAllowedYoutubeHttpsUrl("https://evil-youtube.com/signin"))
        assertFalse(isAllowedYoutubeHttpsUrl("https://accounts.google.com/"))
    }
}
