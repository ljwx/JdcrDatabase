package com.jdcr.jdcrdatabase

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaDetails
import com.jdcr.jdcrdatabase.media.JdcrMediaUserScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaQuerySqlTest {

    @Test
    fun searchesFilenamePathSourceUrlAndManualIdentity() {
        withDatabase { driver, db ->
            insertMedia(
                driver,
                "song",
                "周杰伦-稻香-演唱会-高清.mp4",
                "/media/concert/周杰伦-稻香-演唱会-高清.mp4",
                "https://source.test/watch/42",
            )
            insertProfile(
                driver,
                "song",
                "library",
                "concert/周杰伦-稻香-演唱会-高清.mp4",
                "稻香.mp4",
                "https://cdn.test/source/42",
            )

            assertEquals(
                "song",
                db.mediaListQueries.searchMedia("", "", "file_name", "稻香", 20, 0)
                    .executeAsOne().uuid,
            )
            assertEquals(
                "song",
                db.mediaListQueries.searchMedia("", "", "file_path", "concert", 20, 0)
                    .executeAsOne().uuid,
            )
            assertEquals(
                "song",
                db.mediaListQueries.searchMedia("", "", "source_url", "cdn.test", 20, 0)
                    .executeAsOne().uuid,
            )
            assertEquals(
                "song",
                db.mediaListQueries.searchMedia("", "", "identity", "稻香.mp4", 20, 0)
                    .executeAsOne().uuid,
            )
            assertEquals(
                "song",
                db.mediaListQueries.selectByFileName("周杰伦-稻香-演唱会-高清.mp4", 20, 0)
                    .executeAsOne().uuid,
            )
            assertEquals(
                "song",
                db.mediaListQueries.selectBySourceUrl("https://source.test/watch/42", 20, 0)
                    .executeAsOne().uuid,
            )
            assertEquals(
                "song",
                db.mediaListQueries.selectBySourceUrl("https://cdn.test/source/42", 20, 0)
                    .executeAsOne().uuid,
            )
            assertEquals(1L, db.mediaListQueries.countSearchMedia("", "", "any", "稻香").executeAsOne())
        }
    }

    @Test
    fun containsSearchTreatsSqlWildcardsAsLiteralCharacters() {
        withDatabase { driver, db ->
            insertMedia(driver, "encoded", "encoded.mp4", "/media/encoded.mp4", "https://source.test/a%20b")
            insertMedia(driver, "plain", "plain.mp4", "/media/plain.mp4", "https://source.test/a20b")
            insertProfile(driver, "encoded", "library", "encoded.mp4", "cut_01.mp4", "")
            insertProfile(driver, "plain", "library", "plain.mp4", "cutX01.mp4", "")

            assertEquals(
                listOf("encoded"),
                db.mediaListQueries.searchMedia("", "", "source_url", "%20", 20, 0)
                    .executeAsList().map { it.uuid },
            )
            assertEquals(
                listOf("encoded"),
                db.mediaListQueries.searchMedia("", "", "identity", "_01", 20, 0)
                    .executeAsList().map { it.uuid },
            )
        }
    }

    @Test
    fun folderQueryDistinguishesDirectAndRecursiveChildren() {
        withDatabase { driver, db ->
            insertMedia(driver, "direct", "one.mp4", "/media/concert/one.mp4", "")
            insertMedia(driver, "nested", "two.mp4", "/media/concert/live/two.mp4", "")
            insertProfile(driver, "direct", "library", "concert/one.mp4", "", "")
            insertProfile(driver, "nested", "library", "concert/live/two.mp4", "", "")

            val direct = db.mediaListQueries.selectMediaByFolder("library", 0, "concert", 20, 0)
                .executeAsList()
            val recursive = db.mediaListQueries.selectMediaByFolder("library", 1, "concert", 20, 0)
                .executeAsList()

            assertEquals(listOf("direct"), direct.map { it.uuid })
            assertEquals(setOf("direct", "nested"), recursive.map { it.uuid }.toSet())
            assertEquals(2L, db.mediaListQueries.countMediaByFolder("library", 1, "concert").executeAsOne())
        }
    }

    @Test
    fun folderQueryTreatsSqlWildcardCharactersLiterally() {
        withDatabase { driver, db ->
            insertMedia(driver, "underscore", "one.mp4", "/media/Season_1/one.mp4", "")
            insertMedia(driver, "underscore-lookalike", "two.mp4", "/media/SeasonX1/two.mp4", "")
            insertMedia(driver, "percent", "three.mp4", "/media/100%/three.mp4", "")
            insertMedia(driver, "percent-lookalike", "four.mp4", "/media/100abc/four.mp4", "")
            insertProfile(driver, "underscore", "library", "Season_1/one.mp4", "", "")
            insertProfile(driver, "underscore-lookalike", "library", "SeasonX1/two.mp4", "", "")
            insertProfile(driver, "percent", "library", "100%/three.mp4", "", "")
            insertProfile(driver, "percent-lookalike", "library", "100abc/four.mp4", "", "")

            assertEquals(
                listOf("underscore"),
                db.mediaListQueries.selectMediaByFolder("library", 1, "Season_1", 20, 0)
                    .executeAsList().map { it.uuid },
            )
            assertEquals(
                listOf("percent"),
                db.mediaListQueries.selectMediaByFolder("library", 1, "100%", 20, 0)
                    .executeAsList().map { it.uuid },
            )
            assertEquals(
                listOf("Season_1/one.mp4"),
                db.mediaProfileQueries.selectFileProfilesByDirectFolder("library", "Season_1", 20, 0)
                    .executeAsList().map { it.relative_path },
            )
        }
    }

    @Test
    fun rescanningPreservesFirstDatabaseInsertTime() {
        withDatabase { driver, db ->
            insertMedia(driver, "song", "song.mp4", "/media/song.mp4", "")

            db.mediaListQueries.updateScannedFileByPath(
                fileName = "song-renamed.mp4",
                fileSize = 200,
                fileSuffix = "mp4",
                mimeType = "video/mp4",
                mediaType = "video",
                sourceFrom = "local",
                durationMs = 1_000,
                mediaWidth = 1_920,
                mediaHeight = 1_080,
                mediaRotation = 0,
                sourceCreatedTime = 222,
                updateTime = 333,
                filePath = "/media/song.mp4",
            )

            val row = db.mediaListQueries.selectByUuid("song").executeAsOne()
            assertEquals(1L, row.create_time)
            assertEquals(222L, row.source_created_time)
            assertEquals(333L, row.update_time)
        }
    }

    @Test
    fun batchDetailsMapsChildrenAndRelationsToTheCorrectMedia() {
        withDatabase { driver, db ->
            insertMedia(driver, "source", "source.mp4", "/media/source.mp4", "")
            insertMedia(driver, "target", "target.mp4", "/media/target.mp4", "")
            insertProfile(driver, "source", "library", "source.mp4", "manual-source.mp4", "")
            insertProfile(driver, "target", "library", "target.mp4", "", "")
            driver.execute(
                null,
                "INSERT INTO media_tag(media_uuid, namespace, tag, created_at, updated_at) " +
                    "VALUES ('source', 'genre', 'concert', 1, 1)",
                0,
            )
            driver.execute(
                null,
                "INSERT INTO media_external_id(media_uuid, provider, id_type, external_id) " +
                    "VALUES ('source', 'provider', 'primary', 'external-1')",
                0,
            )
            driver.execute(
                null,
                "INSERT INTO media_relation(source_media_uuid, target_media_uuid, relation_type) " +
                    "VALUES ('source', 'target', 'version_of')",
                0,
            )
            driver.execute(
                null,
                "INSERT INTO media_collection(collection_id, kind, title) " +
                    "VALUES ('collection-1', 'album', 'Live')",
                0,
            )
            driver.execute(
                null,
                "INSERT INTO media_collection_item(collection_id, media_uuid, role) " +
                    "VALUES ('collection-1', 'source', 'track')",
                0,
            )

            val details = JdcrDBFeatMediaDetails.queryBatchInCurrentTransaction(
                mediaUuids = listOf("source", "target"),
                userScope = JdcrMediaUserScope.LOCAL,
                db = db,
            )

            assertEquals("manual-source.mp4", details.getValue("source").fileProfile?.identityName)
            assertEquals(listOf("concert"), details.getValue("source").tags.map { it.tag })
            assertEquals(listOf("external-1"), details.getValue("source").externalIds.map { it.externalId })
            assertEquals(1, details.getValue("source").relations.size)
            assertEquals(1, details.getValue("target").relations.size)
            assertEquals(listOf("collection-1"), details.getValue("source").collections.map { it.collectionId })
            assertTrue(details.getValue("target").collections.isEmpty())
        }
    }

    @Test
    fun snapshotDetailBatchIncludesEveryUserScopeAndTimelineOwner() {
        withDatabase { driver, db ->
            insertMedia(driver, "movie", "movie.mp4", "/media/movie.mp4", "")
            driver.execute(
                null,
                "INSERT INTO media_user_state(user_scope, media_uuid, user_rating, updated_at) " +
                    "VALUES ('local', 'movie', 7, 1), ('family', 'movie', 9, 1)",
                0,
            )
            driver.execute(
                null,
                "INSERT INTO media_timeline_marker(marker_id, media_uuid, owner_scope, marker_type) " +
                    "VALUES ('global', 'movie', '', 'chapter'), " +
                    "('local-only', 'movie', 'local', 'bookmark'), " +
                    "('family-only', 'movie', 'family', 'bookmark')",
                0,
            )
            driver.execute(
                null,
                "INSERT INTO media_playback_history(history_id, user_scope, media_uuid) " +
                    "VALUES ('guest-history', 'guest', 'movie')",
                0,
            )

            val details = JdcrDBFeatMediaDetails.queryBatchInCurrentTransaction(
                mediaUuids = listOf("movie"),
                userScope = JdcrMediaUserScope.LOCAL,
                includeAllUserScopes = true,
                db = db,
            ).getValue("movie")

            assertEquals("local", details.userState?.userScope)
            assertEquals(setOf("family", "local"), details.userStates.map { it.userScope }.toSet())
            assertEquals(
                setOf("family-only", "global", "local-only"),
                details.timelineMarkers.map { it.markerId }.toSet(),
            )
            assertEquals(
                listOf("family", "guest", "local"),
                db.mediaUserStateQueries.selectUserScopes().executeAsList(),
            )

            db.mediaPlatformQueries.deleteTimelineMarkersForMediaAndOwnerScope("movie", "local")
            assertEquals(
                setOf("family-only", "global"),
                db.mediaPlatformQueries.selectTimelineMarkers("movie", "")
                    .executeAsList().map { it.marker_id }.toSet(),
            )
        }
    }

    @Test
    fun snapshotQueriesHonorCapturedMaximumCursor() {
        withDatabase { driver, db ->
            insertMedia(driver, "first", "first.mp4", "/media/first.mp4", "")
            insertMedia(driver, "second", "second.mp4", "/media/second.mp4", "")
            val mediaMax = db.mediaListQueries.selectMaxMediaSnapshotCursor().executeAsOne()
            insertMedia(driver, "later", "later.mp4", "/media/later.mp4", "")

            assertEquals(
                listOf("first", "second"),
                db.mediaListQueries.selectMediaForSnapshotExport(0, mediaMax, 20)
                    .executeAsList().map { it.uuid },
            )

            driver.execute(
                null,
                "INSERT INTO media_playback_history(history_id, media_uuid) " +
                    "VALUES ('history-1', 'first'), ('history-2', 'second')",
                0,
            )
            driver.execute(
                null,
                "INSERT INTO media_playback_history(history_id, user_scope, media_uuid) " +
                    "VALUES ('history-family', 'family', 'first')",
                0,
            )
            val historyMax = db.mediaPlaybackHistoryQueries
                .selectMaxPlaybackHistorySnapshotCursor("local").executeAsOne()
            assertEquals(2L, db.mediaPlaybackHistoryQueries.countPlaybackHistoryForSnapshotExport("local").executeAsOne())
            assertEquals(1L, db.mediaPlaybackHistoryQueries.countPlaybackHistoryForSnapshotExport("family").executeAsOne())
            driver.execute(
                null,
                "INSERT INTO media_playback_history(history_id, media_uuid) VALUES ('history-later', 'later')",
                0,
            )
            assertEquals(
                listOf("history-1", "history-2"),
                db.mediaPlaybackHistoryQueries.selectPlaybackHistoryForSnapshotExport("local", 0, historyMax, 20)
                    .executeAsList().map { it.history_id },
            )
        }
    }

    @Test
    fun playbackHistorySupportsRecentActiveAndSoftDeleteQueries() {
        withDatabase { driver, db ->
            insertMedia(driver, "song", "song.mp4", "/media/song.mp4", "")
            driver.execute(
                null,
                """
                INSERT INTO media_playback_history(
                    history_id, user_scope, media_uuid, started_at, last_event_at,
                    end_position_ms, watched_duration_ms, media_duration_ms,
                    playback_speed, completed, created_at, updated_at
                ) VALUES ('history-1', 'local', 'song', 100, 200, 300, 150, 1000, 1, 0, 100, 200)
                """.trimIndent(),
                0,
            )

            assertEquals(1L, db.mediaPlaybackHistoryQueries.countPlaybackHistory("local").executeAsOne())
            assertEquals(
                "history-1",
                db.mediaPlaybackHistoryQueries.selectRecentPlaybackHistory("local", "video", 20, 0)
                    .executeAsOne().history_id,
            )
            assertEquals(1, db.mediaPlaybackHistoryQueries.selectActivePlaybackHistory("local", 20, 0).executeAsList().size)

            db.mediaPlaybackHistoryQueries.softDeletePlaybackHistory(300, "history-1")
            assertTrue(db.mediaPlaybackHistoryQueries.selectRecentPlaybackHistory("local", "", 20, 0).executeAsList().isEmpty())
        }
    }

    private fun withDatabase(block: (JdbcSqliteDriver, JdcrDatabase) -> Unit) {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            JdcrDatabase.Schema.create(driver)
            block(driver, JdcrDatabase(driver))
        } finally {
            driver.close()
        }
    }

    private fun insertMedia(
        driver: JdbcSqliteDriver,
        uuid: String,
        fileName: String,
        filePath: String,
        pageUrl: String,
    ) {
        driver.execute(
            null,
            """
            INSERT INTO media_list(
                uuid, file_name, file_path, file_size, file_suffix, mimetype,
                media_type, page_url, create_time, update_time
            ) VALUES (?, ?, ?, 100, 'mp4', 'video/mp4', 'video', ?, 1, 1)
            """.trimIndent(),
            4,
        ) {
            bindString(0, uuid)
            bindString(1, fileName)
            bindString(2, filePath)
            bindString(3, pageUrl)
        }
    }

    private fun insertProfile(
        driver: JdbcSqliteDriver,
        mediaUuid: String,
        rootId: String,
        relativePath: String,
        identityName: String,
        sourceUrl: String,
    ) {
        driver.execute(
            null,
            """
            INSERT INTO media_file_profile(
                media_uuid, root_id, relative_path, identity_name, identity_source,
                identity_updated_at, source_url
            ) VALUES (?, ?, ?, ?, 'manual', 1, ?)
            """.trimIndent(),
            5,
        ) {
            bindString(0, mediaUuid)
            bindString(1, rootId)
            bindString(2, relativePath)
            bindString(3, identityName)
            bindString(4, sourceUrl)
        }
    }
}
