package com.jdcr.jdcrdatabase.media

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JdcrDBFeatMediaTest {

    @Test
    fun syncScannedFiles_emptyBatch_returnsZeroCounts() = runBlocking {
        val result = JdcrDBFeatMedia.syncScannedFiles(emptyList()).getOrThrow()

        assertEquals(0, result.insertedCount)
        assertEquals(0, result.updatedCount)
        assertEquals(0, result.totalCount)
    }

    @Test
    fun syncScannedFiles_negativeFileSize_failsBeforeDatabaseAccess() = runBlocking {
        val result = JdcrDBFeatMedia.syncScannedFiles(
            listOf(media(uuid = "one", path = "/storage/file.mp4", size = -1L))
        )

        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun syncScannedFiles_duplicatePath_failsBeforeDatabaseAccess() = runBlocking {
        val result = JdcrDBFeatMedia.syncScannedFiles(
            listOf(
                media(uuid = "one", path = "/storage/file.mp4"),
                media(uuid = "two", path = "/storage/file.mp4")
            )
        )

        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun syncScannedFiles_duplicateUuid_failsBeforeDatabaseAccess() = runBlocking {
        val result = JdcrDBFeatMedia.syncScannedFiles(
            listOf(
                media(uuid = "same", path = "/storage/one.mp4"),
                media(uuid = "same", path = "/storage/two.mp4")
            )
        )

        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun syncScannedFiles_negativeDimensions_failBeforeDatabaseAccess() = runBlocking {
        val result = JdcrDBFeatMedia.syncScannedFiles(
            listOf(media(uuid = "one", path = "/storage/file.mp4").copy(mediaWidth = -1L))
        )

        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    private fun media(
        uuid: String,
        path: String,
        size: Long = 100L
    ) = JdcrDBScannedFile(
        uuid = uuid,
        fileName = path.substringAfterLast('/'),
        filePath = path,
        fileSize = size,
        fileSuffix = path.substringAfterLast('.', ""),
        mimeType = "video/mp4"
    )
}
