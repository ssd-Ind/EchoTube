package com.metrolist.shared.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReleaseUpdateTest {
    @Test
    fun updateEndpointsPointOnlyToEchoTubeRepo() {
        assertEquals("https://api.github.com/repos/ssd-Ind/EchoTube/releases?per_page=50", ECHOTUBE_RELEASES_API_URL)
        assertEquals("https://api.github.com/repos/ssd-Ind/EchoTube/releases/latest", LATEST_RELEASE_URL)
        assertEquals("https://api.github.com/repos/ssd-Ind/EchoTube/releases/tags/nightly", ECHOTUBE_NIGHTLY_RELEASE_API_URL)
        assertTrue("MetrolistGroup" !in ECHOTUBE_RELEASES_API_URL)
        assertTrue("MetrolistGroup" !in LATEST_RELEASE_URL)
    }

    @Test
    fun normalizeReleaseTagVersionStripsPrefixAndEchoTubeSuffix() {
        assertEquals("14.0.1", normalizeReleaseTagVersion("v14.0.1-echotube"))
        assertEquals("14.0.2", normalizeReleaseTagVersion("v14.0.2"))
        assertEquals("14.0.2-beta.1", normalizeReleaseTagVersion("v14.0.2-beta.1-echotube"))
        assertEquals("nightly", normalizeReleaseTagVersion("nightly"))
    }

    @Test
    fun newerLatestReleaseDetectsNewerEchoTubeRelease() {
        val json =
            """{"tag_name":"v14.0.2-echotube","html_url":"https://github.com/ssd-Ind/EchoTube/releases/tag/v14.0.2-echotube"}"""
        val update = newerLatestRelease(json, "14.0.1")
        assertNotNull(update)
        assertEquals("14.0.2", update.version)
        assertNull(newerLatestRelease(json, "14.0.2"))
    }
}
