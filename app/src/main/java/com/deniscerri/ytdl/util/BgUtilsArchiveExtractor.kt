package com.deniscerri.ytdl.util

import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

private const val MAX_BGUTILS_ARCHIVE_ENTRIES = 20_000
private const val MAX_BGUTILS_EXTRACTED_BYTES = 256L * 1024L * 1024L

/**
 * Extracts the single top-level folder produced by GitHub's source archive.
 * Entry paths are validated before any file is written to prevent ZIP path traversal.
 */
internal fun extractBgUtilsArchive(zipFile: File, destinationDir: File) {
    val destination = destinationDir.canonicalFile
    if ((!destination.exists() && !destination.mkdirs()) || !destination.isDirectory) {
        throw IOException("Could not create the BgUtils server directory.")
    }
    val destinationPath = destination.path
    val destinationPrefix = destinationPath + File.separator

    ZipFile(zipFile).use { zip ->
        val entries = mutableListOf<ZipEntry>()
        val enumeration = zip.entries()
        while (enumeration.hasMoreElements()) {
            entries += enumeration.nextElement()
            if (entries.size > MAX_BGUTILS_ARCHIVE_ENTRIES) {
                throw IOException("The BgUtils archive contains too many entries.")
            }
        }
        if (entries.isEmpty()) {
            throw IOException("The BgUtils archive is empty.")
        }

        val firstName = entries.first().name.replace('\\', '/')
        if (firstName.startsWith('/')) {
            throw IOException("The BgUtils archive contains an absolute path.")
        }
        val archiveRoot = firstName.substringBefore('/')
        if (archiveRoot.isBlank() || archiveRoot == "." || archiveRoot == ".." || archiveRoot.contains(':')) {
            throw IOException("The BgUtils archive has an invalid root folder.")
        }

        var extractedBytes = 0L
        for (entry in entries) {
            val entryName = entry.name.replace('\\', '/')
            if (entryName.startsWith('/') || !entryName.startsWith("$archiveRoot/")) {
                throw IOException("The BgUtils archive contains an unexpected path.")
            }

            val relativePath = entryName.removePrefix("$archiveRoot/")
            if (relativePath.isBlank()) continue

            val segments = relativePath.split('/').filter { it.isNotEmpty() }
            if (segments.isEmpty() || segments.any { it == "." || it == ".." } || relativePath.contains('\u0000')) {
                throw IOException("The BgUtils archive contains an unsafe path.")
            }

            val outputFile = File(destination, relativePath).canonicalFile
            if (!outputFile.path.startsWith(destinationPrefix)) {
                throw IOException("The BgUtils archive entry escapes its destination.")
            }

            if (entry.isDirectory) {
                if (!outputFile.exists() && !outputFile.mkdirs()) {
                    throw IOException("Could not create a BgUtils archive directory.")
                }
                continue
            }

            val parent = outputFile.parentFile
                ?: throw IOException("The BgUtils archive contains an invalid file path.")
            if (!parent.exists() && !parent.mkdirs()) {
                throw IOException("Could not create a BgUtils archive directory.")
            }

            zip.getInputStream(entry).use { input ->
                outputFile.outputStream().buffered().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count == -1) break
                        extractedBytes += count
                        if (extractedBytes > MAX_BGUTILS_EXTRACTED_BYTES) {
                            throw IOException("The BgUtils archive expands beyond the allowed size.")
                        }
                        output.write(buffer, 0, count)
                    }
                }
            }
        }
    }
}
