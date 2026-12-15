package com.jdcr.jdcrdatabase

import com.jdcr.jdcrdatabase.media.JdcrDBDataMedia
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMedia.RoundMode
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StoreTest {
    private val video = JdcrDBDataMedia(
        uuid = "shared", fileName = "film", filePath = "/film.mp4",
        fileSize = 1024, fileSuffix = "mp4", mimeType = "video/mp4",
        favoriteAt = 7L, sourceUrl = "https://example.org/file", playCount = 1L,
    )

    @Test
    fun twoDatabasesKeepProfilesUserStatesAndPoliciesSeparate() = runBlocking {
        JdcrStore(":memory:").use { a ->
            JdcrStore(":memory:").use { b ->
                a.media.upsert(video).getOrThrow()
                b.media.upsert(video.copy(sourceUrl = "other")).getOrThrow()
                assertEquals(video.sourceUrl, a.media.find(video.uuid).getOrThrow()?.sourceUrl)
                assertEquals("other", b.media.page(10, 0).getOrThrow().single().sourceUrl)
                assertEquals(7L, a.media.find(video.uuid).getOrThrow()?.favoriteAt)
                assertEquals(0L, a.media.find(video.uuid, "other").getOrThrow()?.favoriteAt)
                a.media.setRoundMode(RoundMode.RESET_PLAY_COUNT)
                assertEquals("reset_all_play_count", a.media.pickRandomPlayable(1).getOrThrow().strategyApplied)
                assertEquals("increase_round_target", b.media.pickRandomPlayable(1).getOrThrow().strategyApplied)
            }
        }
    }

    @Test
    fun closingDoesNotReopenOrDeleteTheFile() = runBlocking {
        val file = File.createTempFile("jdcr-store", ".db")
        try {
            val store = JdcrStore(file.path)
            val media = store.media
            media.upsert(video).getOrThrow()
            store.close()
            store.close()
            assertTrue(media.find(video.uuid).isFailure)
            JdcrStore(file.path).use {
                assertEquals(video.filePath, it.media.find(video.uuid).getOrThrow()?.filePath)
            }
        } finally {
            file.delete()
        }
    }

    @Test
    fun closingDuringAnOperationAllowsThatOperationToComplete() {
        val store = JdcrStore(":memory:")
        store.result {
            store.close()
            assertTrue(store.media.page(1, 0).isFailure)
            assertTrue(store.db.mediaListQueries.selectAllValid(1, 0).executeAsList().isEmpty())
        }.getOrThrow()
    }
}
