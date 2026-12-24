package com.deniscerri.ytdl.ui.more.terminal

/**
 * Escapes untrusted text for insertion as one double-quoted POSIX shell argument.
 * Backslashes are escaped first; quotes, command substitutions, and variable expansions
 * are then made literal. The caller must still add the surrounding double quotes.
 */
internal fun escapeForDoubleQuotedShellArgument(value: String): String =
    value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\$", "\\\$")
        .replace(96.toChar().toString(), "\\" + 96.toChar())
