package com.deniscerri.ytdl.ui.more.terminal

import org.junit.Assert.assertEquals
import org.junit.Test

class TerminalShellUtilTest {
    @Test
    fun escapesDoubleQuotesCommandSubstitutionVariablesAndBackslashes() {
        val input = "url\"; \$(touch /tmp/apex-pwned) \u0060id\u0060 \$HOME \\\\ tail"
        val expected = "url\\\"; \\\$(touch /tmp/apex-pwned) \\\u0060id\\\u0060 \\\$HOME \\\\\\\\ tail"

        assertEquals(expected, escapeForDoubleQuotedShellArgument(input))
    }

    @Test
    fun leavesOrdinaryUrlTextUnchanged() {
        val url = "https://www.youtube.com/watch?v=aqz-KE-bpKQ"
        assertEquals(url, escapeForDoubleQuotedShellArgument(url))
    }
}
