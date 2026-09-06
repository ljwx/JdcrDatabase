package com.jdcr.jdcrdatabase

import androidx.sqlite.db.SupportSQLiteDatabase
import com.jdcr.jdcrdatabase.util.JdcrDatabaseLog

/**
 * 幂等补丁：迁移文件执行后，再按表结构确保关键列/表存在。
 * 用于兼容“只改过 .sq、部分设备已有列/部分没有”的中间态，避免 ADD COLUMN 重复失败或漏列。
 */
internal object JdcrSchemaPatch {

    fun applyAndVerify(db: SupportSQLiteDatabase) {
        apply(db)
        verify(db)
        db.execSQL(
            "INSERT OR REPLACE INTO jdcr_schema_state(state_key, applied_at) VALUES (?, ?)",
            arrayOf(SCHEMA_READY, System.currentTimeMillis()),
        )
    }

    fun applyAndVerifyIfNeeded(db: SupportSQLiteDatabase) {
        if (stateExists(db, SCHEMA_READY)) return
        applyAndVerify(db)
    }

    fun apply(db: SupportSQLiteDatabase) {
        ensureDownloadHistoryColumns(db)
        ensureMediaListColumns(db)
        ensureMediaTagTable(db)
        ensureVisitHistoryTable(db)
        JdcrMediaSchemaV6Patch.apply(db)
    }

    fun verify(db: SupportSQLiteDatabase) {
        requiredColumns.forEach { (table, expected) ->
            val actual = tableColumns(db, table)
            check(actual.isNotEmpty()) { "missing database table: $table" }
            val missing = missingRequiredColumns(actual, expected)
            check(missing.isEmpty()) {
                "missing required columns in $table: $missing; actual=$actual"
            }
        }
        requiredIndexes.forEach { index ->
            check(indexExists(db, index)) { "missing database index: $index" }
        }
        check(hasForeignKey(db, "media_tag", "media_list", "media_uuid", "uuid")) {
            "media_tag.media_uuid foreign key is missing"
        }
        JdcrMediaSchemaV6Patch.verify(db)
        db.query("PRAGMA foreign_key_check").use { cursor ->
            check(!cursor.moveToFirst()) { "foreign key violations remain after database migration" }
        }
        db.query("PRAGMA quick_check").use { cursor ->
            check(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                "SQLite quick_check failed"
            }
        }
    }

    private fun ensureDownloadHistoryColumns(db: SupportSQLiteDatabase) {
        if (!tableExists(db, "download_history")) return
        addColumnIfMissing(db, "download_history", "page_host", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "creator_name", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "thumbnail_url", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "published_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "container_format", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "bitrate", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "video_codec", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "frame_rate", "REAL NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "audio_codec", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "deleted_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "download_status", "TEXT NOT NULL DEFAULT 'completed'")
        addColumnIfMissing(db, "download_history", "downloaded_bytes", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "error_message", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "retry_count", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "download_id", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "task_type", "TEXT NOT NULL DEFAULT 'download'")
        addColumnIfMissing(db, "download_history", "task_group_id", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "parent_download_id", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "task_origin", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "total_bytes", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "error_code", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "error_type", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "last_attempt_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "destination_uri", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "temporary_uri", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "cache_key", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "resume_data", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "request_method", "TEXT NOT NULL DEFAULT 'GET'")
        addColumnIfMissing(db, "download_history", "request_headers", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "response_code", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "etag", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "last_modified", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "accept_ranges", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "network_constraint", "TEXT NOT NULL DEFAULT 'any'")
        addColumnIfMissing(db, "download_history", "allow_metered", "INTEGER NOT NULL DEFAULT 1")
        addColumnIfMissing(db, "download_history", "requires_charging", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "priority", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "worker_id", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "state_reason", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "download_history", "queued_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "started_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "paused_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "failed_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "download_history", "last_progress_at", "INTEGER NOT NULL DEFAULT 0")
        execIgnoreExists(
            db,
            "CREATE INDEX download_history_page_host_idx ON download_history(page_host, last_completed_at DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX download_history_download_status_idx ON download_history(download_status, updated_at DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX download_history_deleted_at_idx ON download_history(deleted_at, last_completed_at DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX download_history_download_id_idx ON download_history(download_id)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX download_history_task_group_idx ON download_history(task_group_id, updated_at DESC)",
        )
    }

    private fun ensureMediaListColumns(db: SupportSQLiteDatabase) {
        if (!tableExists(db, "media_list")) return
        addColumnIfMissing(db, "media_list", "page_url", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "media_list", "page_host", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "media_list", "platform", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "media_list", "content_id", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "media_list", "download_id", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "media_list", "privacy", "TEXT NOT NULL DEFAULT 'public'")
        addColumnIfMissing(db, "media_list", "media_form", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "media_list", "user_rating", "REAL NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "media_list", "rated_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "media_list", "favorite_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "media_list", "last_played_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "media_list", "watch_progress_ms", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "media_list", "recommend_enabled", "INTEGER NOT NULL DEFAULT 1")
        addColumnIfMissing(db, "media_list", "series_id", "TEXT NOT NULL DEFAULT ''")
        execIgnoreExists(
            db,
            "CREATE UNIQUE INDEX IF NOT EXISTS media_list_uuid_idx ON media_list(uuid)",
        )
        execIgnoreExists(
            db,
            "CREATE UNIQUE INDEX IF NOT EXISTS media_list_path_idx ON media_list(file_path)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX IF NOT EXISTS media_list_file_name_lookup_idx ON media_list(file_name COLLATE NOCASE)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX IF NOT EXISTS media_list_page_url_lookup_idx ON media_list(page_url)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_page_host_time_idx ON media_list(page_host, status, create_time DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_content_id_idx ON media_list(platform, content_id)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_download_id_idx ON media_list(download_id)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_privacy_time_idx ON media_list(privacy, status, create_time DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_media_form_time_idx ON media_list(media_form, status, create_time DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_rating_idx ON media_list(user_rating DESC, rated_at DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_favorite_idx ON media_list(favorite_at DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_last_played_idx ON media_list(last_played_at DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_recommend_idx ON media_list(recommend_enabled, status, play_weight DESC, user_rating DESC)",
        )
        execIgnoreExists(
            db,
            "CREATE INDEX media_list_series_idx ON media_list(series_id, status, create_time DESC)",
        )
    }

    private fun ensureMediaTagTable(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS media_tag (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
                namespace TEXT NOT NULL,
                tag TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        if (!hasForeignKey(db, "media_tag", "media_list", "media_uuid", "uuid")) {
            rebuildMediaTagWithForeignKey(db)
        }
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS media_tag_unique_idx ON media_tag(media_uuid, namespace, tag)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS media_tag_media_idx ON media_tag(media_uuid)")
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS media_tag_lookup_idx ON media_tag(namespace, tag, media_uuid)",
        )
    }

    private fun rebuildMediaTagWithForeignKey(db: SupportSQLiteDatabase) {
        val ownsTransaction = !db.inTransaction()
        if (ownsTransaction) db.beginTransaction()
        try {
            db.execSQL("DROP TABLE IF EXISTS media_tag__fk_repair")
            db.execSQL(
                """
                CREATE TABLE media_tag__fk_repair (
                    id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                    media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
                    namespace TEXT NOT NULL,
                    tag TEXT NOT NULL,
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT OR IGNORE INTO media_tag__fk_repair(
                    id, media_uuid, namespace, tag, created_at, updated_at
                )
                SELECT t.id, t.media_uuid, t.namespace, t.tag, t.created_at, t.updated_at
                FROM media_tag t
                JOIN media_list m ON m.uuid = t.media_uuid
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE media_tag")
            db.execSQL("ALTER TABLE media_tag__fk_repair RENAME TO media_tag")
            if (ownsTransaction) db.setTransactionSuccessful()
        } finally {
            if (ownsTransaction) db.endTransaction()
        }
    }

    private fun hasForeignKey(
        db: SupportSQLiteDatabase,
        table: String,
        targetTable: String,
        fromColumn: String,
        toColumn: String,
    ): Boolean = db.query("PRAGMA foreign_key_list($table)").use { cursor ->
        val tableIndex = cursor.getColumnIndex("table")
        val fromIndex = cursor.getColumnIndex("from")
        val toIndex = cursor.getColumnIndex("to")
        while (cursor.moveToNext()) {
            if (
                cursor.getString(tableIndex) == targetTable &&
                cursor.getString(fromIndex) == fromColumn &&
                cursor.getString(toIndex) == toColumn
            ) {
                return@use true
            }
        }
        false
    }

    private fun ensureVisitHistoryTable(db: SupportSQLiteDatabase) {
        if (tableExists(db, "visit_history")) return
        // 完整建表语句与 1.sqm / VisitHistory.sq 保持一致的核心结构
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS visit_history (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                record_key TEXT NOT NULL,
                visit_type TEXT NOT NULL DEFAULT '',
                target_type TEXT NOT NULL DEFAULT '',
                target_id TEXT NOT NULL DEFAULT '',
                target_uri TEXT NOT NULL DEFAULT '',
                app_route TEXT NOT NULL DEFAULT '',
                app_feature TEXT NOT NULL DEFAULT '',
                app_module TEXT NOT NULL DEFAULT '',
                source_uri TEXT NOT NULL DEFAULT '',
                referrer_uri TEXT NOT NULL DEFAULT '',
                parent_id TEXT NOT NULL DEFAULT '',
                entry_method TEXT NOT NULL DEFAULT '',
                navigation_action TEXT NOT NULL DEFAULT '',
                scheme TEXT NOT NULL DEFAULT '',
                host TEXT NOT NULL DEFAULT '',
                path TEXT NOT NULL DEFAULT '',
                platform TEXT NOT NULL DEFAULT '',
                content_type TEXT NOT NULL DEFAULT '',
                content_id TEXT NOT NULL DEFAULT '',
                title TEXT NOT NULL DEFAULT '',
                subtitle TEXT NOT NULL DEFAULT '',
                description TEXT NOT NULL DEFAULT '',
                creator_name TEXT NOT NULL DEFAULT '',
                thumbnail_uri TEXT NOT NULL DEFAULT '',
                session_id TEXT NOT NULL DEFAULT '',
                user_id TEXT NOT NULL DEFAULT '',
                account_id TEXT NOT NULL DEFAULT '',
                device_id TEXT NOT NULL DEFAULT '',
                visit_status TEXT NOT NULL DEFAULT 'success',
                status_code INTEGER NOT NULL DEFAULT 0,
                error_message TEXT NOT NULL DEFAULT '',
                first_visited_at INTEGER NOT NULL,
                last_visited_at INTEGER NOT NULL,
                ended_at INTEGER NOT NULL DEFAULT 0,
                duration_ms INTEGER NOT NULL DEFAULT 0,
                visit_count INTEGER NOT NULL DEFAULT 1,
                deleted_at INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                extra_data TEXT
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS visit_history_record_key_idx ON visit_history(record_key)",
        )
    }

    private fun addColumnIfMissing(
        db: SupportSQLiteDatabase,
        table: String,
        column: String,
        typeSql: String,
    ) {
        if (columnExists(db, table, column)) return
        runCatching {
            db.execSQL("ALTER TABLE $table ADD COLUMN $column $typeSql")
            JdcrDatabaseLog.i("schema patch: added $table.$column")
        }.onFailure { error ->
            JdcrDatabaseLog.e("schema patch failed: $table.$column", error)
        }
    }

    private fun execIgnoreExists(db: SupportSQLiteDatabase, sql: String) {
        runCatching { db.execSQL(sql) }
            .onFailure { error ->
                val message = error.message.orEmpty()
                if (!message.contains("already exists", ignoreCase = true)) {
                    JdcrDatabaseLog.e("schema patch sql failed: $sql", error)
                }
            }
    }

    private fun tableExists(db: SupportSQLiteDatabase, table: String): Boolean {
        db.query(
            "SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
            arrayOf(table),
        ).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    private fun stateExists(db: SupportSQLiteDatabase, key: String): Boolean {
        if (!tableExists(db, "jdcr_schema_state")) return false
        return db.query(
            "SELECT 1 FROM jdcr_schema_state WHERE state_key=? LIMIT 1",
            arrayOf(key),
        ).use { cursor -> cursor.moveToFirst() }
    }

    private fun indexExists(db: SupportSQLiteDatabase, index: String): Boolean =
        db.query(
            "SELECT 1 FROM sqlite_master WHERE type='index' AND name=? LIMIT 1",
            arrayOf(index),
        ).use { cursor -> cursor.moveToFirst() }

    private fun columnExists(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
        db.query("PRAGMA table_info($table)").use { cursor ->
            val nameIndex = cursor.getColumnIndex("name")
            if (nameIndex < 0) return false
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex) == column) return true
            }
        }
        return false
    }

    private fun tableColumns(db: SupportSQLiteDatabase, table: String): List<String> =
        db.query("PRAGMA table_info($table)").use { cursor ->
            val nameIndex = cursor.getColumnIndex("name")
            buildList {
                while (cursor.moveToNext()) add(cursor.getString(nameIndex))
            }
        }

    private val requiredColumns = mapOf(
        "log_cache" to columns(
            "id log_tag message level timestamp throwable prefix feature suffix version_code version_name extra_data",
        ),
        "media_list" to columns(
            """id uuid file_name file_path file_size file_suffix mimetype media_type source_from page_url page_host
                platform content_id download_id privacy media_form user_rating rated_at favorite_at last_played_at
                watch_progress_ms recommend_enabled series_id media_level actor publish_date product_company title
                sub_title description cover_path duration_ms media_width media_height media_rotation
                source_created_time create_time update_time author status play_count like_count collect_count
                play_weight""",
        ),
        "media_tag" to columns("id media_uuid namespace tag created_at updated_at"),
        "download_history" to columns(
            """id source_key download_id task_type task_group_id parent_download_id task_origin source_url page_url
                page_host platform content_id content_hash media_kind title creator_name thumbnail_url published_at
                file_name mime_type container_format file_size duration_ms bitrate media_width media_height
                video_quality video_codec frame_rate audio_language audio_codec local_uri destination_uri temporary_uri
                cache_key resume_data deleted_at server_id remote_url upload_status uploaded_at request_method
                request_headers response_code etag last_modified accept_ranges download_status downloaded_bytes
                total_bytes error_message error_code error_type retry_count download_count last_attempt_at
                network_constraint allow_metered requires_charging priority worker_id state_reason first_completed_at
                last_completed_at queued_at started_at paused_at failed_at last_progress_at created_at updated_at
                extra_data""",
        ),
        "visit_history" to columns(
            """id record_key visit_type target_type target_id target_uri app_route app_feature app_module source_uri
                referrer_uri parent_id entry_method navigation_action scheme host path platform content_type content_id
                title subtitle description creator_name thumbnail_uri session_id user_id account_id device_id
                visit_status status_code error_message first_visited_at last_visited_at ended_at duration_ms visit_count
                deleted_at created_at updated_at extra_data""",
        ),
    )

    private val requiredIndexes = setOf(
        "media_list_uuid_idx",
        "media_list_path_idx",
        "media_list_file_name_lookup_idx",
        "media_list_page_url_lookup_idx",
        "media_tag_unique_idx",
        "media_tag_media_idx",
        "media_tag_lookup_idx",
    )

    private fun columns(value: String): List<String> = value.trim().split(Regex("\\s+"))

    private const val SCHEMA_READY = "jdcr_schema_ready_v6_1"
}

internal fun missingRequiredColumns(actual: List<String>, expected: List<String>): List<String> {
    val actualNames = actual.toSet()
    return expected.filterNot(actualNames::contains)
}
