package com.jdcr.jdcrdatabase

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jdcr.database.JdcrDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyMediaLayoutCompatibilityTest {

    @Test
    fun requiredColumnCheckAcceptsReorderedAndAdditionalLegacyColumns() {
        val expected = listOf("id", "uuid", "file_name", "page_url")

        assertTrue(
            missingRequiredColumns(
                actual = listOf("id", "uuid", "file_name", "category", "tag_root", "page_url"),
                expected = expected,
            ).isEmpty(),
        )
        assertEquals(
            listOf("page_url"),
            missingRequiredColumns(listOf("id", "uuid", "file_name"), expected),
        )
    }

    @Test
    fun mediaQueriesMapLegacyPhysicalColumnOrderSafely() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            createLegacyTables(driver)
            insertLegacyMedia(driver)
            val db = JdcrDatabase(driver)

            val rows = listOf(
                db.mediaListQueries.selectMediaForSnapshotExport(0, 10, 10).executeAsOne(),
                db.mediaListQueries.searchMedia("", "", "file_name", "legacy", 10, 0).executeAsOne(),
                db.mediaListQueries.selectMediaByFolder("disk-a", 1, "", 10, 0).executeAsOne(),
                db.mediaListQueries.selectByFileName("legacy.mp4", 10, 0).executeAsOne(),
                db.mediaListQueries.selectBySourceUrl("https://example.test/legacy", 10, 0).executeAsOne(),
            )

            rows.forEach { row ->
                assertEquals("legacy-id", row.uuid)
                assertEquals("https://example.test/legacy", row.page_url)
                assertEquals("private", row.privacy)
                assertEquals(7L, row.media_level)
                assertEquals("Legacy title", row.title)
                assertEquals(9L, row.play_weight)
            }
        } finally {
            driver.close()
        }
    }

    private fun createLegacyTables(driver: JdbcSqliteDriver) {
        driver.execute(
            null,
            """
            CREATE TABLE media_list (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                uuid TEXT NOT NULL,
                file_name TEXT NOT NULL,
                file_path TEXT NOT NULL,
                file_size INTEGER NOT NULL,
                file_suffix TEXT NOT NULL,
                mimetype TEXT NOT NULL,
                media_type TEXT NOT NULL DEFAULT '',
                source_from TEXT NOT NULL DEFAULT '',
                media_level INTEGER NOT NULL DEFAULT 0,
                actor TEXT,
                publish_date TEXT,
                product_company TEXT,
                title TEXT,
                sub_title TEXT,
                description TEXT,
                cover_path TEXT,
                duration_ms INTEGER NOT NULL DEFAULT 0,
                media_width INTEGER NOT NULL DEFAULT 0,
                media_height INTEGER NOT NULL DEFAULT 0,
                media_rotation INTEGER NOT NULL DEFAULT 0,
                source_created_time INTEGER NOT NULL DEFAULT 0,
                create_time INTEGER NOT NULL,
                update_time INTEGER NOT NULL,
                category TEXT,
                category_child TEXT,
                tag_root TEXT,
                tag_main TEXT,
                tag_sub TEXT,
                author TEXT,
                status INTEGER NOT NULL DEFAULT 0,
                play_count INTEGER NOT NULL DEFAULT 0,
                like_count INTEGER NOT NULL DEFAULT 0,
                collect_count INTEGER NOT NULL DEFAULT 0,
                play_weight INTEGER NOT NULL DEFAULT 0,
                page_url TEXT NOT NULL DEFAULT '',
                page_host TEXT NOT NULL DEFAULT '',
                platform TEXT NOT NULL DEFAULT '',
                content_id TEXT NOT NULL DEFAULT '',
                download_id TEXT NOT NULL DEFAULT '',
                privacy TEXT NOT NULL DEFAULT 'public',
                media_form TEXT NOT NULL DEFAULT '',
                user_rating REAL NOT NULL DEFAULT 0,
                rated_at INTEGER NOT NULL DEFAULT 0,
                favorite_at INTEGER NOT NULL DEFAULT 0,
                last_played_at INTEGER NOT NULL DEFAULT 0,
                watch_progress_ms INTEGER NOT NULL DEFAULT 0,
                recommend_enabled INTEGER NOT NULL DEFAULT 1,
                series_id TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent(),
            0,
        )
        driver.execute(
            null,
            """
            CREATE TABLE media_file_profile (
                media_uuid TEXT NOT NULL PRIMARY KEY,
                root_id TEXT NOT NULL DEFAULT '',
                relative_path TEXT NOT NULL DEFAULT '',
                identity_name TEXT NOT NULL DEFAULT '',
                source_url TEXT NOT NULL DEFAULT '',
                creator_name TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent(),
            0,
        )
        driver.execute(
            null,
            """
            CREATE TABLE media_metadata_profile (
                media_uuid TEXT NOT NULL PRIMARY KEY,
                original_title TEXT,
                sort_title TEXT
            )
            """.trimIndent(),
            0,
        )
        driver.execute(
            null,
            """
            CREATE TABLE media_external_id (
                media_uuid TEXT NOT NULL,
                external_id TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent(),
            0,
        )
    }

    private fun insertLegacyMedia(driver: JdbcSqliteDriver) {
        driver.execute(
            null,
            """
            INSERT INTO media_list(
                uuid, file_name, file_path, file_size, file_suffix, mimetype, media_type, source_from,
                media_level, title, create_time, update_time, play_weight, page_url, page_host,
                platform, content_id, download_id, privacy, user_rating
            ) VALUES (
                'legacy-id', 'legacy.mp4', '/media/legacy.mp4', 1024, 'mp4', 'video/mp4', 'video',
                'download', 7, 'Legacy title', 100, 200, 9, 'https://example.test/legacy',
                'example.test', 'web', 'legacy', 'download-1', 'private', 8.5
            )
            """.trimIndent(),
            0,
        )
        driver.execute(
            null,
            "INSERT INTO media_file_profile(media_uuid, root_id, relative_path) " +
                "VALUES ('legacy-id', 'disk-a', 'legacy.mp4')",
            0,
        )
        driver.execute(
            null,
            "INSERT INTO media_metadata_profile(media_uuid, original_title, sort_title) " +
                "VALUES ('legacy-id', 'Legacy title', 'Legacy title')",
            0,
        )
    }
}
