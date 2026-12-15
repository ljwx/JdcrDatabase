package com.jdcr.jdcrdatabase

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrdatabase.logcache.JdcrDBFeatLog
import com.jdcr.jdcrdatabase.logcache.JdcrDBLogFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogCacheSqlTest {

    @Test
    fun filteredPageCombinesFiltersAndReturnsStableTotal() {
        withDatabase { db ->
            insertLog(db, "net.request", "connected", 4, 100, "app", "network", "request", 1)
            insertLog(
                db,
                "net.request",
                "request failed",
                6,
                200,
                "app",
                "network",
                "request",
                1,
                throwable = "Socket timeout_100%",
            )
            insertLog(db, "db.query", "slow query", 5, 300, "app", "database", "query", 1)
            insertLog(db, "net.request", "same timestamp", 3, 300, "sdk", "network", "request", 2)

            val allPage = JdcrDBFeatLog.queryPageInCurrentTransaction(
                db = db,
                filter = JdcrDBLogFilter(),
                limit = 2,
                offset = 0,
            )
            assertEquals(4L, allPage.total)
            assertEquals(listOf("same timestamp", "slow query"), allPage.items.map { it.message })
            assertTrue(allPage.hasMore)

            val filtered = JdcrDBFeatLog.queryPageInCurrentTransaction(
                db = db,
                filter = JdcrDBLogFilter(
                    logTag = " net.request ",
                    prefix = "app",
                    feature = "network",
                    suffix = "request",
                    minLevel = 5,
                    startTimestamp = 150,
                    endTimestamp = 250,
                    versionCode = 1,
                    versionName = "1.0",
                    keyword = "_100%",
                ),
                limit = 20,
                offset = 0,
            )

            assertEquals(1L, filtered.total)
            assertEquals("request failed", filtered.items.single().message)
            assertEquals("Socket timeout_100%", filtered.items.single().throwable.toString())
            assertFalse(filtered.hasMore)
            assertEquals(1L, JdcrDBFeatLog.countInCurrentTransaction(db, JdcrDBLogFilter(feature = "database")))
        }
    }

    @Test
    fun cleanupAndTargetedClearReportDeletedRows() {
        withDatabase { db ->
            insertLog(db, "old.one", "old one", 3, 100, "app", "legacy", "", 1)
            insertLog(db, "old.two", "old two", 3, 200, "app", "legacy", "", 1)
            insertLog(db, "keep.one", "keep one", 4, 300, "app", "network", "", 1)
            insertLog(db, "keep.two", "keep two", 5, 400, "sdk", "network", "", 1)

            val cleanup = db.transactionWithResult {
                JdcrDBFeatLog.cleanupInCurrentTransaction(db, cutoffTimestamp = 250, maxRows = 1)
            }
            assertEquals(2L, cleanup.deletedByAge)
            assertEquals(1L, cleanup.deletedByLimit)
            assertEquals(3L, cleanup.totalDeleted)
            assertEquals(
                listOf("keep.two"),
                db.logCacheQueries.selectLogs(20, 0).executeAsList().map { it.log_tag },
            )

            insertLog(db, "tag.clear", "tag", 3, 500, "app", "feature-a", "", 1)
            insertLog(db, "tag.keep", "prefix", 3, 600, "prefix-clear", "feature-b", "", 1)
            insertLog(db, "tag.keep", "feature", 3, 700, "app", "feature-clear", "", 1)

            assertEquals(1L, JdcrDBFeatLog.clearByTagInCurrentTransaction(db, "tag.clear"))
            assertEquals(1L, JdcrDBFeatLog.clearByPrefixInCurrentTransaction(db, "prefix-clear"))
            assertEquals(1L, JdcrDBFeatLog.clearByFeatureInCurrentTransaction(db, "feature-clear"))
            assertEquals(1L, JdcrDBFeatLog.countInCurrentTransaction(db, JdcrDBLogFilter()))
        }
    }

    @Test
    fun invalidPagingRangeAndCleanupAreRejected() {
        withDatabase { db ->
            assertTrue(
                runCatching {
                    JdcrDBFeatLog.queryPageInCurrentTransaction(db, JdcrDBLogFilter(), 0, 0)
                }.isFailure,
            )
            assertTrue(
                runCatching {
                    JdcrDBFeatLog.countInCurrentTransaction(
                        db,
                        JdcrDBLogFilter(startTimestamp = 10, endTimestamp = 9),
                    )
                }.isFailure,
            )
            assertTrue(
                runCatching {
                    JdcrDBFeatLog.cleanupInCurrentTransaction(db, cutoffTimestamp = 0, maxRows = 0)
                }.isFailure,
            )
        }
    }

    private fun withDatabase(block: (JdcrDatabase) -> Unit) {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            JdcrDatabase.Schema.create(driver)
            block(JdcrDatabase(driver))
        } finally {
            driver.close()
        }
    }

    private fun insertLog(
        db: JdcrDatabase,
        tag: String,
        message: String,
        level: Long,
        timestamp: Long,
        prefix: String,
        feature: String,
        suffix: String,
        versionCode: Long,
        throwable: String? = null,
    ) {
        db.logCacheQueries.insertLog(
            log_tag = tag,
            message = message,
            level = level,
            timestamp = timestamp,
            throwable = throwable,
            prefix = prefix,
            feature = feature,
            suffix = suffix,
            version_code = versionCode,
            version_name = "1.0",
            extra_data = null,
        )
    }
}
