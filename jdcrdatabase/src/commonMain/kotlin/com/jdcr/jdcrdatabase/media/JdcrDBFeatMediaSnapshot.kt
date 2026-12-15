package com.jdcr.jdcrdatabase.media

import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.defaultStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Read-only snapshot API. It can be removed without changing media persistence behavior. */

open class JdcrDBFeatMediaSnapshot internal constructor(private val store: JdcrStore) {
    companion object : JdcrDBFeatMediaSnapshot(defaultStore) {
        @kotlin.jvm.JvmField
        val INSTANCE: JdcrDBFeatMediaSnapshot = this
    }


    /**
     * Exports a consistent newline-delimited JSON snapshot without retaining all records in memory.
     * The callback must only write locally; perform network upload after this method returns.
     */
    suspend fun exportConsistentJsonLines(
        onLine: (String) -> Unit,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<JdcrDBMediaSnapshotManifest> = exportConsistent(
        onManifest = { manifest ->
            onLine(JdcrMediaSnapshotCodec.encode(JdcrMediaSnapshotFrame.manifest(manifest)))
        },
        onMediaPage = { page ->
            onLine(JdcrMediaSnapshotCodec.encode(JdcrMediaSnapshotFrame.mediaPage(page)))
        },
        onPlaybackHistoryPage = { page ->
            onLine(
                JdcrMediaSnapshotCodec.encode(
                    JdcrMediaSnapshotFrame.playbackHistoryPage(page),
                ),
            )
        },
        pageSize = pageSize,
        userScope = userScope,
    )

    suspend fun createManifest(
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<JdcrDBMediaSnapshotManifest> = withContext(Dispatchers.IO) {
        store.result {
            requireScope(userScope)
            val db = store.db
            db.transactionWithResult { createManifestInCurrentTransaction(db, userScope) }
        }
    }

    suspend fun exportPlaybackHistoryPage(
        afterCursor: Long = 0L,
        maxCursorInclusive: Long = Long.MAX_VALUE,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<JdcrDBMediaPlaybackSnapshotPage> = withContext(Dispatchers.IO) {
        store.result {
            validatePage(afterCursor, maxCursorInclusive, pageSize)
            requireScope(userScope)
            val db = store.db
            db.transactionWithResult {
                exportPlaybackHistoryPageInCurrentTransaction(
                    db,
                    afterCursor,
                    maxCursorInclusive,
                    pageSize,
                    userScope,
                )
            }
        }
    }

    suspend fun exportPage(
        afterCursor: Long = 0L,
        maxCursorInclusive: Long = Long.MAX_VALUE,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<JdcrDBMediaSnapshotPage> = withContext(Dispatchers.IO) {
        store.result {
            validatePage(afterCursor, maxCursorInclusive, pageSize)
            requireScope(userScope)
            val db = store.db
            db.transactionWithResult {
                exportMediaPageInCurrentTransaction(
                    db,
                    afterCursor,
                    maxCursorInclusive,
                    pageSize,
                    userScope,
                )
            }
        }
    }

    /**
     * Exports one point-in-time view in a single read transaction.
     * Callbacks must only copy or serialize locally; upload after this method returns.
     */
    suspend fun exportConsistent(
        onMediaPage: (JdcrDBMediaSnapshotPage) -> Unit,
        onPlaybackHistoryPage: (JdcrDBMediaPlaybackSnapshotPage) -> Unit,
        onManifest: (JdcrDBMediaSnapshotManifest) -> Unit = {},
        pageSize: Int = DEFAULT_PAGE_SIZE,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<JdcrDBMediaSnapshotManifest> = withContext(Dispatchers.IO) {
        store.result {
            require(pageSize in 1..MAX_PAGE_SIZE) {
                "pageSize must be between 1 and $MAX_PAGE_SIZE"
            }
            requireScope(userScope)
            val db = store.db
            val context = coroutineContext
            db.transactionWithResult {
                val manifest = createManifestInCurrentTransaction(db, userScope)
                onManifest(manifest)

                var mediaCursor = 0L
                do {
                    context.ensureActive()
                    val page = exportMediaPageInCurrentTransaction(
                        db,
                        mediaCursor,
                        manifest.maxMediaCursor,
                        pageSize,
                        userScope,
                    )
                    if (page.records.isNotEmpty()) onMediaPage(page)
                    mediaCursor = page.nextCursor ?: break
                } while (true)

                var historyCursor = 0L
                do {
                    context.ensureActive()
                    val page = exportPlaybackHistoryPageInCurrentTransaction(
                        db,
                        historyCursor,
                        manifest.maxPlaybackHistoryCursor,
                        pageSize,
                        userScope,
                    )
                    if (page.records.isNotEmpty()) onPlaybackHistoryPage(page)
                    historyCursor = page.nextCursor ?: break
                } while (true)

                manifest
            }
        }
    }

    private fun createManifestInCurrentTransaction(db: JdcrDatabase, userScope: String) =
        JdcrDBMediaSnapshotManifest(
            mediaCount = db.mediaListQueries.countMediaForSnapshotExport().executeAsOne(),
            playbackHistoryCount = db.mediaPlaybackHistoryQueries
                .countPlaybackHistoryForSnapshotExport(userScope)
                .executeAsOne(),
            maxMediaCursor = db.mediaListQueries.selectMaxMediaSnapshotCursor().executeAsOne(),
            maxPlaybackHistoryCursor = db.mediaPlaybackHistoryQueries
                .selectMaxPlaybackHistorySnapshotCursor(userScope)
                .executeAsOne(),
            selectedUserScope = userScope,
            userScopes = listOf(userScope),
            libraries = db.mediaPlatformQueries.selectLibraries("", "")
                .executeAsList()
                .map { it.toModel() },
        )

    private fun exportMediaPageInCurrentTransaction(
        db: JdcrDatabase,
        afterCursor: Long,
        maxCursorInclusive: Long,
        pageSize: Int,
        userScope: String,
    ): JdcrDBMediaSnapshotPage {
        val rows = db.mediaListQueries.selectMediaForSnapshotExport(
            afterRowId = afterCursor,
            maxRowIdInclusive = maxCursorInclusive,
            limit = pageSize.toLong() + 1L,
        ).executeAsList()
        val hasMore = rows.size > pageSize
        val pageRows = rows.take(pageSize)
        val detailsByMedia = store.mediaDetails.queryBatchInCurrentTransaction(
            mediaUuids = pageRows.map { it.uuid },
            userScope = userScope,
            includeAllUserScopes = false,
            db = db,
        )
        val records = pageRows.map { row ->
            val details = checkNotNull(detailsByMedia[row.uuid]) {
                "media details missing during snapshot: ${row.uuid}"
            }
            JdcrDBMediaSnapshotRecord(
                rowCursor = row.id,
                media = row.toDataMedia(details.fileProfile, details.userState),
                details = details,
            )
        }
        return JdcrDBMediaSnapshotPage(
            records = records,
            nextCursor = if (hasMore) pageRows.lastOrNull()?.id else null,
        )
    }

    private fun exportPlaybackHistoryPageInCurrentTransaction(
        db: JdcrDatabase,
        afterCursor: Long,
        maxCursorInclusive: Long,
        pageSize: Int,
        userScope: String,
    ): JdcrDBMediaPlaybackSnapshotPage {
        val rows = db.mediaPlaybackHistoryQueries.selectPlaybackHistoryForSnapshotExport(
            userScope = userScope,
            afterRowId = afterCursor,
            maxRowIdInclusive = maxCursorInclusive,
            limit = pageSize.toLong() + 1L,
        ).executeAsList()
        val hasMore = rows.size > pageSize
        val pageRows = rows.take(pageSize)
        return JdcrDBMediaPlaybackSnapshotPage(
            records = pageRows.map { row ->
                JdcrDBMediaPlaybackSnapshotRecord(rowCursor = row.id, history = row.toModel())
            },
            nextCursor = if (hasMore) pageRows.lastOrNull()?.id else null,
        )
    }

    private fun validatePage(afterCursor: Long, maxCursorInclusive: Long, pageSize: Int) {
        require(afterCursor >= 0L) { "afterCursor cannot be negative" }
        require(maxCursorInclusive >= 0L) { "maxCursorInclusive cannot be negative" }
        require(pageSize in 1..MAX_PAGE_SIZE) { "pageSize must be between 1 and $MAX_PAGE_SIZE" }
    }

    private val DEFAULT_PAGE_SIZE = 50
    private val MAX_PAGE_SIZE = 500
}
