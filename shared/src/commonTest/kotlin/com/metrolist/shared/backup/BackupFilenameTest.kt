package com.metrolist.shared.backup

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class BackupFilenameTest {
    @Test
    fun defaultPrefixIsEchoTubeBackup() {
        assertEquals("echotube-backup", DEFAULT_BACKUP_FILENAME_PREFIX)
    }

    @Test
    fun timestampPadsEveryFieldAndOmitsFractionalSeconds() {
        assertEquals(
            "echotube-backup-20260203-040506",
            defaultBackupFilename(instant = Instant.parse("2026-02-03T04:05:06.789Z"), timeZone = TimeZone.UTC),
        )
    }

    @Test
    fun timestampUsesLocalDateAcrossTheYearBoundary() {
        assertEquals(
            "echotube-backup-20270101-000203",
            defaultBackupFilename(instant = Instant.parse("2026-12-31T23:02:03Z"), timeZone = TimeZone.of("Europe/Warsaw")),
        )
    }
}
