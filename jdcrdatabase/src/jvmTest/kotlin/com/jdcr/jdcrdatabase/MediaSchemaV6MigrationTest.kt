package com.jdcr.jdcrdatabase

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jdcr.database.JdcrDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MediaSchemaV6MigrationTest {

    @Test
    fun freshSchemaCreatesAtVersionSix() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            JdcrDatabase.Schema.create(driver)
            assertEquals(6L, JdcrDatabase.Schema.version)
            val db = JdcrDatabase(driver)
            assertEquals(0L, db.mediaPlaybackHistoryQueries.countPlaybackHistory("local").executeAsOne())
        } finally {
            driver.close()
        }
    }

    @Test
    fun migrationFromV5CreatesAndBackfillsMediaDomains() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            createMinimalV5MediaTable(driver)
            driver.execute(
                null,
                """
                INSERT INTO media_list(
                    uuid, file_name, file_path, file_size, file_suffix, mimetype, page_url, platform,
                    content_id, download_id, user_rating, favorite_at, last_played_at,
                    watch_progress_ms, recommend_enabled, play_count, like_count, collect_count,
                    play_weight, description, duration_ms, media_width, media_height,
                    create_time, update_time, author, status
                ) VALUES (
                    'media-1', 'song.mp4', '/movies/song.mp4', 1024, 'mp4', 'video/mp4',
                    'https://example.test/video/42', 'web', '42', 'download-1',
                    8.5, 100, 200, 300, 1, 4, 5, 6, 7,
                    'plot', 90000, 1920, 1080, 10, 20, 'artist', 0
                )
                """.trimIndent(),
                0,
            )
            driver.execute(
                null,
                "INSERT INTO media_tag(media_uuid, namespace, tag, created_at, updated_at) " +
                    "VALUES ('media-1', 'genre', 'concert', 1, 1), " +
                    "('missing-media', 'genre', 'orphan', 1, 1)",
                0,
            )

            driver.execute(null, "PRAGMA foreign_keys=ON", 0)
            JdcrDatabase.Schema.migrate(driver, 5, 6)
            val db = JdcrDatabase(driver)

            val profile = db.mediaProfileQueries.selectFileProfile("media-1").executeAsOne()
            assertEquals("web:42", profile.source_key)
            assertEquals("", profile.identity_name)
            assertEquals("artist", profile.creator_name)

            val state = db.mediaUserStateQueries.selectUserState("local", "media-1").executeAsOne()
            assertEquals(8.5, state.user_rating, 0.0)
            assertEquals(300L, state.watch_progress_ms)

            assertNotNull(
                db.mediaIdentityQueries.findByExternalId("web", "content_id", "42")
                    .executeAsOneOrNull(),
            )
            assertEquals("plot", db.mediaMetadataQueries.selectMetadataProfile("media-1").executeAsOne().plot)
            assertEquals(0, db.mediaPlatformQueries.selectRenditions("media-1").executeAsList().size)
            assertNotNull(
                db.mediaSchemaStateQueries.selectSchemaState("media_v6_backfill")
                    .executeAsOneOrNull(),
            )
            assertEquals(
                listOf("concert"),
                db.mediaTagQueries.selectByMedia("media-1").executeAsList().map { it.tag },
            )
            assertEquals(
                0,
                db.mediaTagQueries.selectByMedia("missing-media").executeAsList().size,
            )

            driver.execute(null, "DELETE FROM media_list WHERE uuid='media-1'", 0)
            assertEquals(0, db.mediaTagQueries.selectByMedia("media-1").executeAsList().size)
        } finally {
            driver.close()
        }
    }

    private fun createMinimalV5MediaTable(driver: JdbcSqliteDriver) {
        driver.execute(
            null,
            """
            CREATE TABLE media_list (
                uuid TEXT NOT NULL,
                file_name TEXT NOT NULL,
                file_path TEXT NOT NULL,
                file_size INTEGER NOT NULL DEFAULT 0,
                file_suffix TEXT NOT NULL DEFAULT '',
                mimetype TEXT NOT NULL DEFAULT '',
                page_url TEXT NOT NULL DEFAULT '',
                platform TEXT NOT NULL DEFAULT '',
                content_id TEXT NOT NULL DEFAULT '',
                download_id TEXT NOT NULL DEFAULT '',
                user_rating REAL NOT NULL DEFAULT 0,
                rated_at INTEGER NOT NULL DEFAULT 0,
                favorite_at INTEGER NOT NULL DEFAULT 0,
                last_played_at INTEGER NOT NULL DEFAULT 0,
                watch_progress_ms INTEGER NOT NULL DEFAULT 0,
                recommend_enabled INTEGER NOT NULL DEFAULT 1,
                play_count INTEGER NOT NULL DEFAULT 0,
                like_count INTEGER NOT NULL DEFAULT 0,
                collect_count INTEGER NOT NULL DEFAULT 0,
                play_weight INTEGER NOT NULL DEFAULT 0,
                description TEXT,
                duration_ms INTEGER NOT NULL DEFAULT 0,
                media_width INTEGER NOT NULL DEFAULT 0,
                media_height INTEGER NOT NULL DEFAULT 0,
                create_time INTEGER NOT NULL DEFAULT 0,
                update_time INTEGER NOT NULL DEFAULT 0,
                author TEXT,
                status INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent(),
            0,
        )
        driver.execute(null, "CREATE UNIQUE INDEX media_list_uuid_idx ON media_list(uuid)", 0)
        driver.execute(
            null,
            """
            CREATE TABLE media_tag (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                media_uuid TEXT NOT NULL,
                namespace TEXT NOT NULL,
                tag TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent(),
            0,
        )
        driver.execute(
            null,
            "CREATE UNIQUE INDEX media_tag_unique_idx ON media_tag(media_uuid, namespace, tag)",
            0,
        )
        driver.execute(null, "CREATE INDEX media_tag_media_idx ON media_tag(media_uuid)", 0)
        driver.execute(
            null,
            "CREATE INDEX media_tag_lookup_idx ON media_tag(namespace, tag, media_uuid)",
            0,
        )
    }
}
