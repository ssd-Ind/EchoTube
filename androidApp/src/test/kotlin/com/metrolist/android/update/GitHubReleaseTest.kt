package com.metrolist.android.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubReleaseTest {
    @Test
    fun echoTubeTaggedReleaseResolvesVersionStabilityAndApk() {
        val release =
            GitHubRelease(
                tagName = "v14.0.1-echotube",
                htmlUrl = "https://github.com/ssd-Ind/EchoTube/releases/tag/v14.0.1-echotube",
                assets =
                    listOf(
                        GitHubReleaseAsset(
                            name = "EchoTube_14.0.1.apk",
                            state = "uploaded",
                            size = 15_856_167L,
                            digest = "sha256:92c5c5fa4efa983ecf37d09b19fd5f2017b019ccbe07e14a7705b1d4a91114d9",
                            downloadUrl = "https://github.com/ssd-Ind/EchoTube/releases/download/v14.0.1-echotube/EchoTube_14.0.1.apk",
                        ),
                    ),
            )

        assertEquals("14.0.1", release.version)
        assertTrue(release.isPublishedStable)
        assertNotNull(release.apk)
        assertEquals("EchoTube_14.0.1.apk", release.apk?.name)
        assertEquals(0, AppUpdateManager.compareVersions(release.version, "14.0.1"))
    }

    @Test
    fun apkSelectionSkipsBlockedVariantsAndPrefersReleaseApk() {
        val release =
            GitHubRelease(
                tagName = "v14.0.2",
                htmlUrl = "https://github.com/ssd-Ind/EchoTube/releases/tag/v14.0.2",
                assets =
                    listOf(
                        GitHubReleaseAsset(
                            name = "EchoTube_14.0.2_debug.apk",
                            state = "uploaded",
                            size = 10_000_000L,
                            downloadUrl = "https://example.invalid/debug.apk",
                        ),
                        GitHubReleaseAsset(
                            name = "EchoTube_14.0.2.apk",
                            state = "uploaded",
                            size = 16_000_000L,
                            downloadUrl = "https://example.invalid/release.apk",
                        ),
                    ),
            )

        assertEquals("14.0.2", release.version)
        assertTrue(release.isPublishedStable)
        assertEquals("EchoTube_14.0.2.apk", release.apk?.name)
        assertTrue(AppUpdateManager.compareVersions(release.version, "14.0.1") > 0)
    }

    @Test
    fun prereleaseSuffixRemainsPrereleaseAfterStrippingEchoTubeSuffix() {
        val release =
            GitHubRelease(
                tagName = "v14.0.2-beta.1-echotube",
                htmlUrl = "https://github.com/ssd-Ind/EchoTube/releases/tag/v14.0.2-beta.1-echotube",
            )

        assertEquals("14.0.2-beta.1", release.version)
        assertFalse(release.isPublishedStable)
    }
}
