package com.deniscerri.ytdl

import com.deniscerri.ytdl.database.models.GithubReleaseAsset
import com.deniscerri.ytdl.util.selectApexReleaseApkAsset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApexReleaseAssetTest {
    private fun asset(name: String) = GithubReleaseAsset(
        name = name,
        browser_download_url = "https://github.com/Kaizen6669/Apex-Downloader/releases/download/v1.0.0/$name",
        size = 1L
    )

    @Test
    fun prefersFirstSupportedAbiInDeviceOrder() {
        val assets = listOf(
            asset("Apex-1.0.0-x86-release-github.apk"),
            asset("Apex-1.0.0-armeabi-v7a-release-github.apk"),
            asset("Apex-1.0.0-arm64-v8a-release-github.apk")
        )

        assertEquals(
            "Apex-1.0.0-arm64-v8a-release-github.apk",
            selectApexReleaseApkAsset(assets, arrayOf("arm64-v8a", "armeabi-v7a"))?.name
        )
    }

    @Test
    fun fallsBackToUniversalApkWhenDeviceAbiIsNotPublished() {
        val assets = listOf(
            asset("Apex-1.0.0-x86-release-github.apk"),
            asset("Apex-1.0.0-universal-release-github.apk"),
            asset("Apex-1.0.0-arm64-v8a-fdroid.apk")
        )

        assertEquals(
            "Apex-1.0.0-universal-release-github.apk",
            selectApexReleaseApkAsset(assets, arrayOf("riscv64"))?.name
        )
    }

    @Test
    fun ignoresOtherFlavorsAndNonApkAssets() {
        val assets = listOf(
            asset("Apex-1.0.0-arm64-v8a-fdroid.apk"),
            asset("Apex-1.0.0-arm64-v8a-izzy.apk"),
            asset("Apex-1.0.0-arm64-v8a-release-github.txt")
        )

        assertNull(selectApexReleaseApkAsset(assets, arrayOf("arm64-v8a")))
    }
}
