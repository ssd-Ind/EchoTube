package com.metrolist.shared.backup

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

private val BACKUP_TIMESTAMP_FORMAT =
    LocalDateTime.Format {
        year()
        monthNumber()
        day()
        char('-')
        hour()
        minute()
        second()
    }

const val DEFAULT_BACKUP_FILENAME_PREFIX = "echotube-backup"
const val DEFAULT_SETTINGS_FILENAME_PREFIX = "echotube-settings"

fun defaultBackupFilename(
    prefix: String = DEFAULT_BACKUP_FILENAME_PREFIX,
    instant: Instant = Clock.System.now(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String = "$prefix-${BACKUP_TIMESTAMP_FORMAT.format(instant.toLocalDateTime(timeZone))}"
