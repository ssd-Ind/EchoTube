package com.metrolist.shared.settings

import com.metrolist.shared.backup.BackupArchiveLimits
import com.metrolist.shared.backup.BackupValidationException
import com.metrolist.shared.backup.BackupValidationFailure
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream

/** Writes portable settings JSON to [output] and flushes any pending preference writes first. */
fun Settings.exportPortableSettingsToStream(output: OutputStream) {
    flush()
    val payload = exportPortableSettingsJson().encodeToByteArray()
    output.write(payload)
    output.flush()
}

/** Reads size-bounded portable settings JSON from [input], applies it, and flushes preferences. */
fun Settings.importPortableSettingsFromStream(input: InputStream): Int {
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    val collected = ByteArrayOutputStream()
    var totalBytes = 0L
    while (true) {
        val read = input.read(buffer)
        if (read < 0) break
        totalBytes += read
        if (totalBytes > BackupArchiveLimits.SETTINGS_BYTES) {
            throw BackupValidationException(BackupValidationFailure.TOO_LARGE, message = "Settings file is too large")
        }
        collected.write(buffer, 0, read)
    }
    val importedCount = importPortableSettingsJson(collected.toByteArray().decodeToString())
    flush()
    return importedCount
}
