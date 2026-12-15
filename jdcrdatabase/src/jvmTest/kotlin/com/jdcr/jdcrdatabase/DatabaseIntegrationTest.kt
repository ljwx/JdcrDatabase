package com.jdcr.jdcrdatabase

import com.jdcr.jdcrdatabase.downloadhistory.JdcrDBDownloadHistory
import com.jdcr.jdcrdatabase.downloadhistory.JdcrDBFeatDownloadHistory
import com.jdcr.jdcrdatabase.logcache.JdcrDBFeatLog
import com.jdcr.jdcrdatabase.logcache.createLogData
import com.jdcr.jdcrdatabase.visithistory.JdcrDBFeatVisitHistory
import com.jdcr.jdcrdatabase.visithistory.JdcrDBVisitHistory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class DatabaseIntegrationTest {
    @Test
    fun parallelVisitsAccumulateOnOneRecord() = runBlocking {
        val visit = JdcrDBVisitHistory("key", "web", "https://example.org", "title", 1, 2)
        List(20) {
            launch(Dispatchers.Default) { JdcrDBFeatVisitHistory.upsert(visit).getOrThrow() }
        }.joinAll()
        val item = JdcrDBFeatVisitHistory.queryByVisitType("web", 10, 0).getOrThrow().single()
        assertEquals(20L, item.visitCount)
        assertEquals(1L, item.firstVisitedAt)
    }

    @Test
    fun downloadRoundTripKeepsExplicitHostAndExtractsMissingHost() = runBlocking {
        val item = JdcrDBDownloadHistory(
            sourceKey = "download", sourceUrl = "https://cdn.example.org/file",
            mediaKind = "video", fileName = "file", sizeBytes = 12L, completedAt = 50L,
            pageUrl = "https://user@Example.ORG.:8443/watch?id=42",
        )
        val downloads = JdcrDBFeatDownloadHistory
        downloads.upsert(item).getOrThrow()
        assertEquals("example.org", downloads.queryBySourceKey(item.sourceKey).getOrThrow()?.pageHost)
        downloads.upsert(item.copy(pageHost = "override")).getOrThrow()
        assertEquals("override", downloads.queryBySourceKey(item.sourceKey).getOrThrow()?.pageHost)
    }

    @Test
    fun logBatchAndFilterRoundTrip() = runBlocking {
        val logs = (1L..3L).map { time ->
            createLogData("app_media", "item $time", 4L, time, null, Triple("app", "media", null), 1, "v1", "extra")
        }
        JdcrDBFeatLog.write(logs).getOrThrow()
        val page = JdcrDBFeatLog.readFeature("media", 1L, 2L).getOrThrow()
        assertEquals(setOf("item 1", "item 2"), page.map { it.message }.toSet())
        assertTrue(page.all { it.extraData == "extra" })
    }

    @Test
    fun cancellingJobDuringSynchronousSqlPreventsCommit() = runBlocking {
        val visits = JdcrDBFeatVisitHistory
        val key = "in-flight"
        visits.upsert(JdcrDBVisitHistory(key, key, "target", "title", 1, 2)).getOrThrow()
        val writer = launch {
            JdcrDatabaseHelper.withWriteTransaction {
                JdcrDatabaseHelper.db.visitHistoryQueries.clearByVisitType(key)
                cancel()
            }
        }
        writer.join()
        assertTrue(writer.isCancelled)
        assertEquals(1, visits.queryByVisitType(key, 10, 0).getOrThrow().size)
    }

    @Test
    fun cancellationRollsBackAndReleasesTheWriter() = runBlocking {
        val key = "cancelled"
        val visits = JdcrDBFeatVisitHistory
        visits.upsert(JdcrDBVisitHistory(key, key, "target", "title", 1, 2)).getOrThrow()
        assertFailsWith<CancellationException> {
            dbResult {
                JdcrDatabaseHelper.withWriteTransaction {
                    JdcrDatabaseHelper.db.visitHistoryQueries.clearByVisitType(key)
                    throw CancellationException("stop")
                }
            }
        }
        assertEquals(1, visits.queryByVisitType(key, 10, 0).getOrThrow().size)
        visits.clearByVisitType(key).getOrThrow()
        assertTrue(visits.queryByVisitType(key, 10, 0).getOrThrow().isEmpty())
    }
}
