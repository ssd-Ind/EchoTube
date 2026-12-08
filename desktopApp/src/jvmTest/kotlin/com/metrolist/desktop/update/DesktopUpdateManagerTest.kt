package com.metrolist.desktop.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DesktopUpdateManagerTest {
    @Test
    fun releasesUrlTargetsEchoTubeRepo() {
        assertEquals("https://api.github.com/repos/ssd-Ind/EchoTube/releases?per_page=50", DesktopUpdateManager.RELEASES_URL)
        assertTrue("MetrolistGroup" !in DesktopUpdateManager.RELEASES_URL)
    }

    @Test
    fun parseAndFindUpdateSupportsEchoTubeTags() {
        val json =
            """
            [
              {
                "tag_name": "v14.0.1-echotube",
                "draft": false,
                "prerelease": false,
                "assets": []
              },
              {
                "tag_name": "v14.0.2-echotube",
                "draft": false,
                "prerelease": false,
                "assets": []
              }
            ]
            """.trimIndent()

        val releases = DesktopUpdateManager.parseReleases(json)
        assertEquals(listOf("14.0.2", "14.0.1"), releases.map { it.version })

        val update = DesktopUpdateManager.findUpdate(json, "14.0.1")
        assertNotNull(update)
        assertEquals("14.0.2", update.version)
        assertEquals("https://github.com/ssd-Ind/EchoTube/releases/tag/v14.0.2-echotube", update.url)
    }
}
