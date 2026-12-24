package com.deniscerri.ytdl

import com.deniscerri.ytdl.util.extractBgUtilsArchive
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BgUtilsArchiveExtractorTest {
    private fun createArchive(root: File, vararg entries: Pair<String, String>): File {
        val archive = File(root, "source.zip")
        ZipOutputStream(archive.outputStream().buffered()).use { zip ->
            entries.forEach { (name, content) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
        return archive
    }

    @Test
    fun extractsFilesInsideExpectedRepositoryRoot() {
        val root = Files.createTempDirectory("apex-bgutils-safe").toFile()
        try {
            val archive = createArchive(
                root,
                "bgutil-ytdlp-pot-provider/README.md" to "readme",
                "bgutil-ytdlp-pot-provider/server/src/main.ts" to "export {}"
            )
            val destination = File(root, "output")

            extractBgUtilsArchive(archive, destination)

            assertEquals("readme", File(destination, "README.md").readText())
            assertEquals("export {}", File(destination, "server/src/main.ts").readText())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun rejectsZipSlipEntriesBeforeWritingOutsideDestination() {
        val root = Files.createTempDirectory("apex-bgutils-slip").toFile()
        try {
            val archive = createArchive(
                root,
                "bgutil-ytdlp-pot-provider/README.md" to "safe",
                "bgutil-ytdlp-pot-provider/../../escaped.txt" to "unsafe"
            )
            val destination = File(root, "output")
            val escaped = File(root.parentFile, "escaped.txt")

            try {
                extractBgUtilsArchive(archive, destination)
                throw AssertionError("Expected unsafe archive path to be rejected.")
            } catch (_: IOException) {
                // Expected: invalid archive paths must stop extraction.
            }

            assertFalse(escaped.exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun rejectsWindowsStyleTraversalPaths() {
        val root = Files.createTempDirectory("apex-bgutils-windows-slip").toFile()
        try {
            val archive = createArchive(
                root,
                "bgutil-ytdlp-pot-provider/..\\..\\escaped.txt" to "unsafe"
            )

            try {
                extractBgUtilsArchive(archive, File(root, "output"))
                throw AssertionError("Expected Windows-style traversal to be rejected.")
            } catch (_: IOException) {
                // Expected.
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun rejectsArchiveWithoutSingleExpectedRoot() {
        val root = Files.createTempDirectory("apex-bgutils-root").toFile()
        try {
            val archive = createArchive(
                root,
                "first/README.md" to "one",
                "second/server/main.ts" to "two"
            )

            try {
                extractBgUtilsArchive(archive, File(root, "output"))
                throw AssertionError("Expected mixed archive roots to be rejected.")
            } catch (_: IOException) {
                // Expected.
            }
        } finally {
            root.deleteRecursively()
        }
    }
}
