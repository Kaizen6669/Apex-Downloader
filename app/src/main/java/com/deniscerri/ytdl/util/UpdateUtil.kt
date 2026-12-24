package com.deniscerri.ytdl.util

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.preference.PreferenceManager
import com.deniscerri.ytdl.BuildConfig
import com.deniscerri.ytdl.R
import com.deniscerri.ytdl.core.RuntimeManager
import com.deniscerri.ytdl.core.models.YTDLRequest
import com.deniscerri.ytdl.core.packages.PackageBase.Companion.sharedClient
import com.deniscerri.ytdl.database.models.GithubRelease
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.zip.ZipFile
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.cancellation.CancellationException


internal fun selectApexReleaseApkAsset(
    assets: List<com.deniscerri.ytdl.database.models.GithubReleaseAsset>,
    supportedAbis: Array<String>
): com.deniscerri.ytdl.database.models.GithubReleaseAsset? {
    val githubApks = assets.filter { asset ->
        asset.name.endsWith(".apk", ignoreCase = true) &&
            !asset.name.contains("fdroid", ignoreCase = true) &&
            !asset.name.contains("izzy", ignoreCase = true)
    }

    supportedAbis.firstNotNullOfOrNull { abi ->
        githubApks.firstOrNull { it.name.contains("-$abi-", ignoreCase = true) }
    }?.let { return it }

    return githubApks.firstOrNull { it.name.contains("-universal-", ignoreCase = true) }
}

class UpdateUtil(var context: Context) {
    private val tag = "UpdateUtil"
    private val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)

    private val channelMap = mapOf(
        Pair<String, RuntimeManager.UpdateChannel>("stable", RuntimeManager.UpdateChannel.STABLE),
        Pair<String, RuntimeManager.UpdateChannel>("nightly", RuntimeManager.UpdateChannel.NIGHTLY),
        Pair<String, RuntimeManager.UpdateChannel>("master", RuntimeManager.UpdateChannel.MASTER)
    )

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    fun tryGetNewVersion() : Result<GithubRelease> {
        try {
            val skippedVersions = sharedPreferences.getString("skip_updates", "")?.split(",")?.distinct()?.toMutableList() ?: mutableListOf()
            val res = fetchReleases()

            if (res.isEmpty()){
                return Result.failure(Error(context.getString(R.string.network_error)))
            }
            sharedPreferences.edit().putLong(APP_LAST_CHECK_KEY, System.currentTimeMillis()).apply()

            val v = findUpdate(res)

            if (v == null || skippedVersions.contains(v.tag_name)) {
                return Result.failure(Error(context.getString(R.string.you_are_in_latest_version)))
            }
            return Result.success(v)
        }catch (e: Exception){
            e.printStackTrace()
            return Result.failure(e)
        }
    }

    private fun parseVersion(tag: String): List<Int>? =
        tag.removePrefix("v").replace("-beta", "").split(".").map { it.toIntOrNull() ?: return null }

    /** Part by part, so 1.10.0 is newer than 1.9.1.1, and 1.9.1 equals 1.9.1.0 */
    private fun compareVersions(a: List<Int>, b: List<Int>): Int {
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }

    /** The release to offer from a newest first list, null if already on the latest */
    private fun findUpdate(releases: List<GithubRelease>): GithubRelease? {
        val useBeta = sharedPreferences.getBoolean("update_beta", false)
        val useNightly = sharedPreferences.getBoolean("update_nightly", false)

        if (useNightly) {
            // nightlies share the stable version name, so a nightly is new if it was published after this app was installed/updated
            val installedAt = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
            return releases.firstOrNull { it.tag_name.startsWith("nightly-") }?.takeIf { it.published_at.time > installedAt }
        }

        val currentVersion = BuildConfig.VERSION_NAME

        val current = parseVersion(currentVersion) ?: return null
        fun GithubRelease.isNewer() = compareVersions(parseVersion(tag_name)!!, current) > 0
        // old beta tags aren't all flagged as pre-releases on GitHub, so check the name too
        fun GithubRelease.isPreRelease() = prerelease || tag_name.contains("beta", true)

        val versioned = releases.filter { parseVersion(it.tag_name) != null }
        val stable = versioned.firstOrNull { !it.isPreRelease() } ?: return null

        if (useBeta) {
            if (stable.isNewer()) return stable
            return (versioned.firstOrNull { it.isPreRelease() } ?: stable).takeIf { it.isNewer() }
        }

        //if current version is beta but wants to downgrade to stable, allow it
        if (currentVersion.contains("beta", true)) return stable
        return stable.takeIf { it.isNewer() }
    }

    private fun fetchReleases(): List<GithubRelease> {
        var connection: HttpURLConnection? = null
        return try {
            val conn = URL(RELEASES_URL).openConnection() as HttpURLConnection
            connection = conn
            conn.requestMethod = "GET"
            conn.connectTimeout = 10_000
            conn.readTimeout = 5_000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "Apex-Downloader")

            val myType = object : TypeToken<List<GithubRelease>>() {}.type
            if (conn.responseCode !in 200..299) {
                val detail = conn.errorStream?.bufferedReader()?.use { it.readText() }?.take(500)
                Log.w(tag, "GitHub release request failed: HTTP ${conn.responseCode} ${detail.orEmpty()}")
                emptyList()
            } else {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    Gson().fromJson<List<GithubRelease>>(reader, myType).orEmpty()
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Could not fetch Apex releases", e)
            emptyList()
        } finally {
            connection?.disconnect()
        }
    }

    data class YTDLPUpdateResponse (
        val status: YTDLPUpdateStatus,
        val message: String = ""
    )

    enum class YTDLPUpdateStatus {
        DONE, ALREADY_UP_TO_DATE, PROCESSING, ERROR
    }

    suspend fun updateYTDL(c: String? = null) : YTDLPUpdateResponse =
        withContext(Dispatchers.IO){
            val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
            if (updatingYTDL) {
                return@withContext YTDLPUpdateResponse(YTDLPUpdateStatus.PROCESSING)
            }

            updatingYTDL = true

            try {
                val channel = if (c.isNullOrBlank()) sharedPreferences.getString("ytdlp_source", "nightly") else c

                val response = when(channel) {
                    "stable", "nightly", "master" -> {
                        val res = RuntimeManager.getInstance().updateYTDL(context, channelMap[channel]!!)
                        if (res != RuntimeManager.UpdateStatus.DONE) {
                            YTDLPUpdateResponse(YTDLPUpdateStatus.ALREADY_UP_TO_DATE)
                        }else {
                            val version = RuntimeManager.getInstance().version(context)
                            YTDLPUpdateResponse(YTDLPUpdateStatus.DONE, "Updated yt-dlp to ${channel}@${version}")
                        }
                    }
                    else -> {
                        val request = YTDLRequest(emptyList())
                        request.addOption("--update-to", "$channel")

                        val res = RuntimeManager.getInstance().execute(request)
                        val out = res.out.lines().last { it.isNotBlank() }

                        when {
                            out.contains("ERROR") -> YTDLPUpdateResponse(YTDLPUpdateStatus.ERROR, out)
                            out.contains("yt-dlp is up to date") -> YTDLPUpdateResponse(YTDLPUpdateStatus.ALREADY_UP_TO_DATE, out)
                            else -> YTDLPUpdateResponse(YTDLPUpdateStatus.DONE, out)
                        }
                    }
                }

                if (response.status == YTDLPUpdateStatus.DONE || response.status == YTDLPUpdateStatus.ALREADY_UP_TO_DATE) {
                    sharedPreferences.edit().putLong(YTDLP_LAST_CHECK_KEY, System.currentTimeMillis()).apply()
                }
                response
            } finally {
                updatingYTDL = false
            }
        }

    @SuppressLint("Range", "UnspecifiedRegisterReceiverFlag")
    suspend fun downloadReleaseApk(release: GithubRelease, onProgress: (Long) -> Unit): Result<File> =
        withContext(Dispatchers.IO) {
            var partialApk: File? = null
            try {
                val asset = selectApexReleaseApkAsset(release.assets, Build.SUPPORTED_ABIS)
                    ?: throw IOException("No compatible Apex APK was found for this device.")

                val fileName = asset.name
                if (!fileName.endsWith(".apk", ignoreCase = true) ||
                    fileName != File(fileName).name ||
                    fileName.contains('\\')
                ) {
                    throw IOException("The release contains an invalid APK filename.")
                }

                val downloadUrl = URL(asset.browser_download_url)
                if (!downloadUrl.protocol.equals("https", ignoreCase = true) ||
                    !downloadUrl.host.equals("github.com", ignoreCase = true) ||
                    !downloadUrl.path.startsWith("/Kaizen6669/Apex-Downloader/releases/download/")
                ) {
                    throw IOException("The release APK URL is not an approved Apex GitHub release asset.")
                }
                if (asset.size <= 0L || asset.size > MAX_APEX_APK_BYTES) {
                    throw IOException("The release APK has an invalid or excessive file size.")
                }

                val apkDirectory = File(FileUtil.getDefaultApksPath())
                if ((!apkDirectory.exists() && !apkDirectory.mkdirs()) || !apkDirectory.isDirectory) {
                    throw IOException("Could not create the Apex APK download folder.")
                }

                val destination = File(apkDirectory, fileName)
                val downloadFile = File(apkDirectory, ".$fileName.download")
                partialApk = downloadFile
                if (downloadFile.exists() && !downloadFile.delete()) {
                    throw IOException("Could not remove an incomplete previous APK download.")
                }

                val request = Request.Builder()
                    .url(downloadUrl.toString())
                    .header("Accept", "application/octet-stream")
                    .build()

                var bytesDownloaded = 0L
                sharedClient.newCall(request).execute().use { response ->
                    val finalUrl = response.request.url
                    val finalHost = finalUrl.host
                    if (!finalUrl.isHttps ||
                        (!finalHost.equals("github.com", ignoreCase = true) &&
                            !finalHost.endsWith(".githubusercontent.com", ignoreCase = true))
                    ) {
                        throw IOException("The Apex APK download redirected to an untrusted host.")
                    }
                    if (!response.isSuccessful) {
                        val detail = response.body.string().take(500)
                        val message = detail.ifBlank { "APK download failed with HTTP " + response.code + "." }
                        throw IOException(message)
                    }

                    val body = response.body
                    val totalBytes = body.contentLength()
                    body.byteStream().use { inputStream ->
                        downloadFile.outputStream().buffered().use { outputStream ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                val bytesRead = inputStream.read(buffer)
                                if (bytesRead == -1) break
                                if (!isActive) throw CancellationException("APK download cancelled.")

                                outputStream.write(buffer, 0, bytesRead)
                                bytesDownloaded += bytesRead
                                if (totalBytes > 0L) {
                                    onProgress(((bytesDownloaded * 100L) / totalBytes).coerceIn(0L, 99L))
                                } else {
                                    // Some release/CDN responses do not provide Content-Length.
                                    onProgress(0L)
                                }
                            }
                            outputStream.flush()
                        }
                    }

                    if (bytesDownloaded != asset.size ||
                        (totalBytes > 0L && bytesDownloaded != totalBytes)
                    ) {
                        throw IOException("The downloaded APK is incomplete or does not match the release asset size.")
                    }
                }

                ZipFile(downloadFile).use { apk ->
                    if (apk.getEntry("AndroidManifest.xml") == null) {
                        throw IOException("The downloaded file is not a valid Android APK.")
                    }
                }
                val archiveInfo = context.packageManager.getPackageArchiveInfo(downloadFile.absolutePath, 0)
                if (archiveInfo?.packageName != BuildConfig.APPLICATION_ID) {
                    throw IOException("The downloaded package is not an Apex update.")
                }

                if (destination.exists() && !destination.delete()) {
                    throw IOException("Could not replace the previous APK file.")
                }
                if (!downloadFile.renameTo(destination)) {
                    throw IOException("Could not finalize the downloaded APK.")
                }
                partialApk = null
                onProgress(100L)
                Result.success(destination)
            } catch (e: CancellationException) {
                partialApk?.delete()
                throw e
            } catch (e: Exception) {
                partialApk?.delete()
                Result.failure(e)
            }
        }

    companion object {
        private const val MAX_APEX_APK_BYTES = 512L * 1024L * 1024L
        const val RELEASES_URL = "https://api.github.com/repos/Kaizen6669/Apex-Downloader/releases"
        const val APP_LAST_CHECK_KEY = "app_last_update_check"
        const val YTDLP_LAST_CHECK_KEY = "ytdlp_last_update_check"
        var updatingYTDL = false
        var updatingApp = false
    }
}