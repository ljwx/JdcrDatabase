package com.jdcr.jdcrdatabase

import com.jdcr.jdcrdatabase.media.JdcrDBDataMedia
import com.jdcr.jdcrdatabase.media.JdcrDBMediaMetadataProfile
import com.jdcr.jdcrdatabase.media.JdcrDBMediaUserStatePatch
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMedia.RoundMode
import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame

class StoreTest {
    private fun failingClose(error: Throwable): JdcrStore {
        val delegate = openDriver(":memory:")
        val driver = object : SqlDriver by delegate {
            override fun close() {
                delegate.close()
                throw error
            }
        }
        return JdcrStore(lazyOf(driver))
    }

    @Test
    fun closeFailureCanBeObservedWithoutThrowingOrRetrying() = runBlocking {
        val failure = IllegalStateException("driver close")
        val store = failingClose(failure)
        assertSame(failure, store.closeAndAwait().exceptionOrNull())
        assertSame(failure, store.closeAndAwait().exceptionOrNull())
        assertTrue(store.media.page(1, 0).isFailure)
        assertSame(failure, assertFailsWith<IllegalStateException> { failingClose(failure).close() })
        assertTrue(JdcrStore(":memory:").closeAndAwait().isSuccess)
    }

    @Test
    fun deferredCloseDoesNotReplaceWriteResult() = runBlocking {
        val failure = IllegalStateException("driver close")
        val store = failingClose(failure)
        val result = store.result {
            store.media.upsert(video).getOrThrow()
            val waiter = async(start = CoroutineStart.UNDISPATCHED) { store.closeAndAwait() }
            assertFalse(waiter.isCompleted)
            assertTrue(store.media.find(video.uuid).isFailure)
            waiter
        }
        assertSame(failure, result.getOrThrow().await().exceptionOrNull())
    }

    @Test
    fun cancellingAWaiterDoesNotReopenTheStoreOrCancelClose() = runBlocking {
        val store = JdcrStore(":memory:")
        store.result {
            val waiter = async(start = CoroutineStart.UNDISPATCHED) { store.closeAndAwait() }
            waiter.cancel()
            waiter.join()
            assertTrue(waiter.isCancelled)
            assertTrue(store.media.find(video.uuid).isFailure)
        }.getOrThrow()
        assertTrue(store.closeAndAwait().isSuccess)
    }

    @Test
    fun deferredClosePreservesCancellationAndFatalErrorsEscape() = runBlocking {
        val store = failingClose(IllegalStateException("driver close"))
        assertFailsWith<CancellationException> {
            store.result<Unit> {
                store.close()
                throw CancellationException("stop")
            }
        }
        assertTrue(store.closeAndAwait().isFailure)
        assertFailsWith<AssertionError> { failingClose(AssertionError()).closeAndAwait() }
        Unit
    }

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
    fun acceptedBatchFinishesWhenStoreClosesDuringIdCollection() = runBlocking {
        JdcrStore(":memory:").use { store ->
            store.media.upsert(video).getOrThrow()
            val metadata = JdcrDBMediaMetadataProfile(video.uuid, originalTitle = "original")
            store.mediaMetadata.upsertProfile(metadata).getOrThrow()
            val ids = object : AbstractCollection<String>() {
                override val size = 1
                override fun iterator(): Iterator<String> {
                    store.close()
                    return listOf(video.uuid).iterator()
                }
            }
            val batch = store.mediaDetails.queryBasicBatch(ids).getOrThrow()
            assertEquals(metadata, batch.getValue(video.uuid).metadataProfile)
            assertTrue(store.mediaMetadata.queryProfiles(ids).isFailure)
        }
    }

    @Test
    fun resetRoundKeepsLocalCountsInSyncAndOtherScopesIntact() = runBlocking {
        JdcrStore(":memory:").use { store ->
            store.media.upsert(video).getOrThrow()
            val inactive = video.copy(uuid = "hidden", filePath = "/hidden.mp4", status = 1)
            store.media.upsert(inactive).getOrThrow()
            store.mediaUserState.patch(video.uuid, "other", JdcrDBMediaUserStatePatch(playCount = 9)).getOrThrow()
            store.media.setRoundMode(RoundMode.RESET_PLAY_COUNT)
            store.media.pickRandomPlayable(1).getOrThrow()
            val item = store.media.find(video.uuid).getOrThrow()
            assertEquals(0L, item?.playCount)
            assertEquals(video.favoriteAt, item?.favoriteAt)
            assertEquals(9L, store.media.find(video.uuid, "other").getOrThrow()?.playCount)
            assertEquals(1L, store.mediaUserState.query(inactive.uuid).getOrThrow()?.playCount)
            store.mediaUserState.patch(video.uuid, patch = JdcrDBMediaUserStatePatch(favoriteAt = 42)).getOrThrow()
            assertEquals(0L, store.media.queryByUuid(video.uuid).getOrThrow()?.play_count)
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
