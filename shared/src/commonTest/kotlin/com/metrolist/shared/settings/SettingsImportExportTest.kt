package com.metrolist.shared.settings

import com.metrolist.shared.backup.BackupValidationException
import com.metrolist.shared.backup.BackupValidationFailure
import com.metrolist.shared.backup.DEFAULT_SETTINGS_FILENAME_PREFIX
import com.metrolist.shared.backup.defaultBackupFilename
import com.russhwolf.settings.MapSettings
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

class SettingsImportExportTest {
    @Test
    fun exportAndImportPortableSettingsRoundTripWithoutTouchingCredentials() {
        val sourceBackend = MapSettings()
        val source = Settings(sourceBackend)
        source.themeMode = ThemeMode.PURE_BLACK
        source.autoPureBlack = true
        source.autoLoadMore = false
        source.playbackSpeed = 1.25f
        source.innerTubeCookie = "SAPISID=secret-source-cookie"
        source.lastFmSession = "secret-lastfm-session"

        val exportedJson = source.exportPortableSettingsJson()
        assertFalse("SAPISID" in exportedJson)
        assertFalse("secret-lastfm-session" in exportedJson)

        val targetBackend = MapSettings()
        val target = Settings(targetBackend)
        target.themeMode = ThemeMode.LIGHT
        target.autoLoadMore = true
        target.skipSilence = true
        target.innerTubeCookie = "SAPISID=secret-target-cookie"
        target.lastFmSession = "target-lastfm-session"

        val importedCount = target.importPortableSettingsJson(exportedJson)
        assertTrue(importedCount > 0)
        assertEquals(ThemeMode.PURE_BLACK, target.themeMode)
        assertTrue(target.autoPureBlack)
        assertFalse(target.autoLoadMore)
        assertEquals(1.25f, target.playbackSpeed)
        // Portable settings absent from the source snapshot return to defaults.
        assertFalse(target.skipSilence)
        // Credentials and device-local secrets remain untouched.
        assertEquals("SAPISID=secret-target-cookie", target.innerTubeCookie)
        assertEquals("target-lastfm-session", target.lastFmSession)
    }

    @Test
    fun importPortableSettingsRejectsInvalidVersionAndPreservesExistingValues() {
        val settings = Settings(MapSettings())
        settings.themeMode = ThemeMode.DARK

        val failure =
            assertFailsWith<IllegalArgumentException> {
                settings.importPortableSettingsJson("""{"formatVersion":99,"entries":[]}""")
            }
        assertTrue(failure.message?.contains("Unsupported") == true)
        assertEquals(ThemeMode.DARK, settings.themeMode)
    }

    @Test
    fun importPortableSettingsRejectsOversizedPayload() {
        val settings = Settings(MapSettings())
        val oversized = "x".repeat(10 * 1024 * 1024 + 16)
        val exception =
            assertFailsWith<BackupValidationException> {
                settings.importPortableSettingsJson(oversized)
            }
        assertEquals(BackupValidationFailure.TOO_LARGE, exception.reason)
    }

    @Test
    fun settingsExportFilenameUsesEchoTubeSettingsPrefix() {
        assertEquals(
            "echotube-settings-20261209-003000",
            defaultBackupFilename(
                DEFAULT_SETTINGS_FILENAME_PREFIX,
                Instant.parse("2026-12-09T00:30:00Z"),
                TimeZone.UTC,
            ),
        )
    }
}
