package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JdcrDBFeatMediaTest {
    @Test
    fun rescanPreservesUserDataAndDoesNotCopyItToAnotherScope() = runBlocking {
        JdcrStore(":memory:").use { store ->
            val media = store.media
            val file = JdcrDBScannedFile("one", "a.mp4", "/a.mp4", 12, "mp4", "video/mp4")
            media.syncScannedFiles(listOf(file)).getOrThrow()
            media.markFavorite(file.uuid, 42).getOrThrow()
            media.updateWatchProgress(file.uuid, 321, 99).getOrThrow()
            media.syncScannedFiles(listOf(file.copy(uuid = "two", fileSize = 15))).getOrThrow()
            val saved = requireNotNull(media.find(file.uuid).getOrThrow())
            assertEquals(42L, saved.favoriteAt)
            assertEquals(321L, saved.watchProgressMs)
            assertEquals(0L, media.find(file.uuid, "other").getOrThrow()?.favoriteAt)
            assertEquals(null, media.find("two").getOrThrow())
        }
    }

    @Test
    fun scanKeepsPathIdentityAndRollsBackEarlierUpdatesOnConflict() = runBlocking {
        JdcrStore(":memory:").use { store ->
            val media = store.media
            val item = JdcrDBScannedFile("scan-stable", "a.mp4", "/scan/a.mp4", 5, "mp4", "video/mp4")
            assertEquals(1, media.syncScannedFiles(listOf(item)).getOrThrow().insertedCount)
            val rescan = item.copy(uuid = "scan-new", fileSize = 10)
            assertEquals(1, media.syncScannedFiles(listOf(rescan)).getOrThrow().updatedCount)
            val conflict = item.copy(filePath = "/scan/other.mp4")
            val failed = media.syncScannedFiles(listOf(rescan.copy(fileSize = 20), conflict))
            assertTrue(failed.exceptionOrNull() is IllegalStateException)
            val saved = media.queryByPath(item.filePath).getOrThrow()
            assertEquals(item.uuid, saved?.uuid)
            assertEquals(10L, saved?.file_size)
        }
    }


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
