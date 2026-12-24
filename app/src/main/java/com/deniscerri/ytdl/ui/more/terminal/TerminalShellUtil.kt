package com.deniscerri.ytdl.ui.more.terminal

/**
 * Returns one POSIX-shell argument with all input treated literally.
 * Single-quote escaping prevents variable expansion, command substitution, and separators
 * in text received from another app from becoming shell syntax.
 */
internal fun quoteShellArgument(value: String): String =
    "'" + value.replace("'", "'\\''") + "'"
