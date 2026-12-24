package com.deniscerri.ytdl.ui.more.terminal

import org.junit.Assert.assertEquals
import org.junit.Test

class TerminalShellUtilTest {
    @Test
    fun wrapsInputAsOneLiteralShellArgument() {
        assertEquals("'plain'", quoteShellArgument("plain"))
        assertEquals("''", quoteShellArgument(""))
        assertEquals("'url with spaces; \$(id); \$HOME'", quoteShellArgument("url with spaces; \$(id); \$HOME"))
        assertEquals("'path\\file'", quoteShellArgument("path\\file"))
    }

    @Test
    fun escapesEmbeddedSingleQuotes() {
        assertEquals("'O'\\''Reilly'", quoteShellArgument("O'Reilly"))
    }
}
