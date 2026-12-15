package com.jdcr.jdcrdatabase

import androidx.sqlite.db.SupportSQLiteDatabase

/** Repairs v6 tables after legacy best-effort migrations without changing normal CRUD behavior. */
internal object JdcrMediaSchemaV6Patch {

    fun apply(db: SupportSQLiteDatabase) {
        if (!tableExists(db, "media_list")) return
        createTables.forEach(db::execSQL)
        createIndexes.forEach(db::execSQL)
        if (!stateExists(db, MEDIA_V6_BACKFILL)) {
            backfills.forEach { (_, sql) -> db.execSQL(sql) }
            db.execSQL(
                "INSERT OR REPLACE INTO jdcr_schema_state(state_key, applied_at) VALUES (?, ?)",
                arrayOf<Any>(MEDIA_V6_BACKFILL, System.currentTimeMillis()),
            )
        }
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
    }

    private fun tableExists(db: SupportSQLiteDatabase, table: String): Boolean =
        db.query(
            "SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
            arrayOf(table),
        ).use { it.moveToFirst() }

    private fun stateExists(db: SupportSQLiteDatabase, key: String): Boolean =
        db.query(
            "SELECT 1 FROM jdcr_schema_state WHERE state_key=? LIMIT 1",
            arrayOf(key),
        ).use { it.moveToFirst() }

    private fun tableColumns(db: SupportSQLiteDatabase, table: String): List<String> =
        db.query("PRAGMA table_info($table)").use { cursor ->
            val nameIndex = cursor.getColumnIndex("name")
            buildList {
                while (cursor.moveToNext()) add(cursor.getString(nameIndex))
            }
        }

    private fun indexExists(db: SupportSQLiteDatabase, index: String): Boolean =
        db.query(
            "SELECT 1 FROM sqlite_master WHERE type='index' AND name=? LIMIT 1",
            arrayOf(index),
        ).use { it.moveToFirst() }

    private val requiredColumns = mapOf(
        "jdcr_schema_state" to columns("state_key applied_at"),
        "media_file_profile" to columns(
            """media_uuid root_id relative_path identity_name identity_source identity_updated_at
                source_key source_url creator_name content_hash thumbnail_url published_at bitrate
                video_quality video_codec audio_language audio_codec frame_rate container_format
                checksum_sha256 extra_data extension_json created_at updated_at""",
        ),
        "media_user_state" to columns(
            """user_scope media_uuid user_rating rated_at favorite_at last_played_at watch_progress_ms
                recommend_enabled play_count like_count collect_count play_weight completed_count hidden_at
                personal_tags_json note extension_json updated_at""",
        ),
        "media_external_id" to columns(
            "media_uuid provider id_type external_id canonical_url confidence metadata_json updated_at",
        ),
        "media_fingerprint" to columns(
            """media_uuid fingerprint_type algorithm algorithm_version fingerprint_value
                sample_size_bytes confidence metadata_json created_at""",
        ),
        "media_relation" to columns(
            "source_media_uuid target_media_uuid relation_type confidence source metadata_json created_at",
        ),
        "media_metadata_profile" to columns(
            """media_uuid original_title sort_title alternate_titles_json release_date release_year end_date
                original_language spoken_languages_json countries_json genres_json tags_json keywords_json plot
                tagline certification community_rating rating_count critic_rating runtime_ms edition
                production_status studios_json networks_json directors_json writers_json producers_json cast_json
                album album_artist composer lyricist disc_number track_number season_number episode_number
                absolute_episode_number aired_order display_order metadata_source metadata_language confidence
                locked_fields_json extension_json updated_at""",
        ),
        "media_metadata_extension" to columns(
            "media_uuid namespace schema_version source confidence payload_json updated_at",
        ),
        "media_artwork" to columns(
            """artwork_id media_uuid kind source remote_url local_path language media_width media_height
                score sort_order metadata_json updated_at""",
        ),
        "media_credit" to columns(
            """credit_id media_uuid person_name role_type character_name provider external_id profile_url
                image_url sort_order metadata_json""",
        ),
        "media_file_stream" to columns(
            """media_uuid stream_index stream_type codec language title duration_ms bitrate channels sample_rate
                media_width media_height frame_rate is_default is_forced metadata_json""",
        ),
        "media_collection" to columns(
            """collection_id owner_scope kind title sort_title original_title release_year provider external_id
                cover_url metadata_json created_at updated_at""",
        ),
        "media_collection_item" to columns(
            """collection_id media_uuid role season_number episode_number disc_number track_number sort_order
                metadata_json""",
        ),
        "media_library" to columns(
            """library_id owner_scope library_type display_name root_uri volume_id access_mode scan_policy_json
                metadata_json created_at updated_at""",
        ),
        "media_rendition" to columns(
            """rendition_id media_uuid uri storage_scope mime_type container_format file_size duration_ms bitrate
                media_width media_height frame_rate video_codec audio_codec quality_label audio_language is_original
                is_downloadable is_available checksum_sha256 drm_scheme extension_json created_at updated_at""",
        ),
        "media_localization" to columns(
            "media_uuid locale source title subtitle sort_title description tagline priority metadata_json updated_at",
        ),
        "media_timeline_marker" to columns(
            """marker_id media_uuid owner_scope marker_type start_ms end_ms title description image_uri sort_order
                metadata_json created_at updated_at""",
        ),
        "media_sync_state" to columns(
            """media_uuid target_scope sync_status remote_id remote_revision content_version last_synced_at
                dirty_since error_code error_message metadata_json updated_at""",
        ),
        "media_playback_history" to columns(
            """id history_id user_scope media_uuid started_at last_event_at ended_at start_position_ms
                end_position_ms watched_duration_ms media_duration_ms playback_speed completed device_id client_id
                context_type context_id source_uri stop_reason extension_json deleted_at created_at updated_at""",
        ),
    )

    private val requiredIndexes = setOf(
        "media_file_profile_folder_idx",
        "media_file_profile_identity_idx",
        "media_file_profile_source_key_idx",
        "media_file_profile_source_url_idx",
        "media_file_profile_content_hash_idx",
        "media_file_profile_checksum_idx",
        "media_external_id_lookup_idx",
        "media_fingerprint_lookup_idx",
        "media_collection_item_media_idx",
        "media_playback_history_id_idx",
        "media_playback_history_recent_idx",
        "media_playback_history_media_idx",
        "media_playback_history_active_idx",
        "media_playback_history_retention_idx",
    )

    private fun columns(value: String): List<String> = value.trim().split(Regex("\\s+"))

    private val createTables = listOf(
        """
        CREATE TABLE IF NOT EXISTS jdcr_schema_state (
            state_key TEXT NOT NULL PRIMARY KEY,
            applied_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_file_profile (
            media_uuid TEXT NOT NULL PRIMARY KEY REFERENCES media_list(uuid) ON DELETE CASCADE,
            root_id TEXT NOT NULL DEFAULT '', relative_path TEXT NOT NULL DEFAULT '',
            identity_name TEXT NOT NULL DEFAULT '', identity_source TEXT NOT NULL DEFAULT '',
            identity_updated_at INTEGER NOT NULL DEFAULT 0,
            source_key TEXT NOT NULL DEFAULT '', source_url TEXT NOT NULL DEFAULT '',
            creator_name TEXT NOT NULL DEFAULT '', content_hash TEXT NOT NULL DEFAULT '',
            thumbnail_url TEXT NOT NULL DEFAULT '', published_at INTEGER NOT NULL DEFAULT 0,
            bitrate INTEGER NOT NULL DEFAULT 0, video_quality TEXT NOT NULL DEFAULT '',
            video_codec TEXT NOT NULL DEFAULT '', audio_language TEXT NOT NULL DEFAULT '',
            audio_codec TEXT NOT NULL DEFAULT '', frame_rate REAL NOT NULL DEFAULT 0,
            container_format TEXT NOT NULL DEFAULT '', checksum_sha256 TEXT NOT NULL DEFAULT '',
            extra_data TEXT, extension_json TEXT NOT NULL DEFAULT '{}',
            created_at INTEGER NOT NULL DEFAULT 0, updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_user_state (
            user_scope TEXT NOT NULL DEFAULT 'local',
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            user_rating REAL NOT NULL DEFAULT 0, rated_at INTEGER NOT NULL DEFAULT 0,
            favorite_at INTEGER NOT NULL DEFAULT 0, last_played_at INTEGER NOT NULL DEFAULT 0,
            watch_progress_ms INTEGER NOT NULL DEFAULT 0, recommend_enabled INTEGER NOT NULL DEFAULT 1,
            play_count INTEGER NOT NULL DEFAULT 0, like_count INTEGER NOT NULL DEFAULT 0,
            collect_count INTEGER NOT NULL DEFAULT 0, play_weight REAL NOT NULL DEFAULT 0,
            completed_count INTEGER NOT NULL DEFAULT 0, hidden_at INTEGER NOT NULL DEFAULT 0,
            personal_tags_json TEXT NOT NULL DEFAULT '[]', note TEXT,
            extension_json TEXT NOT NULL DEFAULT '{}', updated_at INTEGER NOT NULL DEFAULT 0,
            PRIMARY KEY(user_scope, media_uuid)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_external_id (
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            provider TEXT NOT NULL, id_type TEXT NOT NULL DEFAULT 'primary', external_id TEXT NOT NULL,
            canonical_url TEXT, confidence REAL NOT NULL DEFAULT 1,
            metadata_json TEXT NOT NULL DEFAULT '{}', updated_at INTEGER NOT NULL DEFAULT 0,
            PRIMARY KEY(media_uuid, provider, id_type, external_id)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_fingerprint (
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            fingerprint_type TEXT NOT NULL, algorithm TEXT NOT NULL,
            algorithm_version TEXT NOT NULL DEFAULT '', fingerprint_value TEXT NOT NULL,
            sample_size_bytes INTEGER NOT NULL DEFAULT 0, confidence REAL NOT NULL DEFAULT 1,
            metadata_json TEXT NOT NULL DEFAULT '{}', created_at INTEGER NOT NULL DEFAULT 0,
            PRIMARY KEY(media_uuid, fingerprint_type, algorithm, algorithm_version)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_relation (
            source_media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            target_media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            relation_type TEXT NOT NULL, confidence REAL NOT NULL DEFAULT 1,
            source TEXT NOT NULL DEFAULT '', metadata_json TEXT NOT NULL DEFAULT '{}',
            created_at INTEGER NOT NULL DEFAULT 0,
            PRIMARY KEY(source_media_uuid, target_media_uuid, relation_type)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_metadata_profile (
            media_uuid TEXT NOT NULL PRIMARY KEY REFERENCES media_list(uuid) ON DELETE CASCADE,
            original_title TEXT, sort_title TEXT, alternate_titles_json TEXT NOT NULL DEFAULT '[]',
            release_date TEXT, release_year INTEGER, end_date TEXT, original_language TEXT,
            spoken_languages_json TEXT NOT NULL DEFAULT '[]', countries_json TEXT NOT NULL DEFAULT '[]',
            genres_json TEXT NOT NULL DEFAULT '[]', tags_json TEXT NOT NULL DEFAULT '[]',
            keywords_json TEXT NOT NULL DEFAULT '[]', plot TEXT, tagline TEXT, certification TEXT,
            community_rating REAL NOT NULL DEFAULT 0, rating_count INTEGER NOT NULL DEFAULT 0,
            critic_rating REAL NOT NULL DEFAULT 0, runtime_ms INTEGER NOT NULL DEFAULT 0,
            edition TEXT, production_status TEXT, studios_json TEXT NOT NULL DEFAULT '[]',
            networks_json TEXT NOT NULL DEFAULT '[]', directors_json TEXT NOT NULL DEFAULT '[]',
            writers_json TEXT NOT NULL DEFAULT '[]', producers_json TEXT NOT NULL DEFAULT '[]',
            cast_json TEXT NOT NULL DEFAULT '[]', album TEXT, album_artist TEXT, composer TEXT,
            lyricist TEXT, disc_number INTEGER, track_number INTEGER, season_number INTEGER,
            episode_number INTEGER, absolute_episode_number INTEGER, aired_order INTEGER,
            display_order TEXT, metadata_source TEXT NOT NULL DEFAULT '', metadata_language TEXT,
            confidence REAL NOT NULL DEFAULT 0, locked_fields_json TEXT NOT NULL DEFAULT '[]',
            extension_json TEXT NOT NULL DEFAULT '{}', updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_metadata_extension (
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            namespace TEXT NOT NULL, schema_version INTEGER NOT NULL DEFAULT 1,
            source TEXT NOT NULL DEFAULT '', confidence REAL NOT NULL DEFAULT 0,
            payload_json TEXT NOT NULL DEFAULT '{}', updated_at INTEGER NOT NULL DEFAULT 0,
            PRIMARY KEY(media_uuid, namespace)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_artwork (
            artwork_id TEXT NOT NULL PRIMARY KEY,
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            kind TEXT NOT NULL, source TEXT NOT NULL DEFAULT '', remote_url TEXT, local_path TEXT,
            language TEXT, media_width INTEGER NOT NULL DEFAULT 0, media_height INTEGER NOT NULL DEFAULT 0,
            score REAL NOT NULL DEFAULT 0, sort_order INTEGER NOT NULL DEFAULT 0,
            metadata_json TEXT NOT NULL DEFAULT '{}', updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_credit (
            credit_id TEXT NOT NULL PRIMARY KEY,
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            person_name TEXT NOT NULL, role_type TEXT NOT NULL, character_name TEXT,
            provider TEXT, external_id TEXT, profile_url TEXT, image_url TEXT,
            sort_order INTEGER NOT NULL DEFAULT 0, metadata_json TEXT NOT NULL DEFAULT '{}'
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_file_stream (
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            stream_index INTEGER NOT NULL, stream_type TEXT NOT NULL, codec TEXT NOT NULL DEFAULT '',
            language TEXT, title TEXT, duration_ms INTEGER NOT NULL DEFAULT 0,
            bitrate INTEGER NOT NULL DEFAULT 0, channels INTEGER NOT NULL DEFAULT 0,
            sample_rate INTEGER NOT NULL DEFAULT 0, media_width INTEGER NOT NULL DEFAULT 0,
            media_height INTEGER NOT NULL DEFAULT 0, frame_rate REAL NOT NULL DEFAULT 0,
            is_default INTEGER NOT NULL DEFAULT 0, is_forced INTEGER NOT NULL DEFAULT 0,
            metadata_json TEXT NOT NULL DEFAULT '{}', PRIMARY KEY(media_uuid, stream_index)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_collection (
            collection_id TEXT NOT NULL PRIMARY KEY, owner_scope TEXT NOT NULL DEFAULT '',
            kind TEXT NOT NULL, title TEXT NOT NULL, sort_title TEXT, original_title TEXT,
            release_year INTEGER, provider TEXT, external_id TEXT, cover_url TEXT,
            metadata_json TEXT NOT NULL DEFAULT '{}', created_at INTEGER NOT NULL DEFAULT 0,
            updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_collection_item (
            collection_id TEXT NOT NULL REFERENCES media_collection(collection_id) ON DELETE CASCADE,
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            role TEXT NOT NULL DEFAULT 'item', season_number INTEGER, episode_number INTEGER,
            disc_number INTEGER, track_number INTEGER, sort_order INTEGER NOT NULL DEFAULT 0,
            metadata_json TEXT NOT NULL DEFAULT '{}', PRIMARY KEY(collection_id, media_uuid, role)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_library (
            library_id TEXT NOT NULL PRIMARY KEY, owner_scope TEXT NOT NULL DEFAULT '',
            library_type TEXT NOT NULL, display_name TEXT NOT NULL, root_uri TEXT NOT NULL,
            volume_id TEXT NOT NULL DEFAULT '', access_mode TEXT NOT NULL DEFAULT 'read_write',
            scan_policy_json TEXT NOT NULL DEFAULT '{}', metadata_json TEXT NOT NULL DEFAULT '{}',
            created_at INTEGER NOT NULL DEFAULT 0, updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_rendition (
            rendition_id TEXT NOT NULL PRIMARY KEY,
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            uri TEXT NOT NULL, storage_scope TEXT NOT NULL DEFAULT '', mime_type TEXT NOT NULL DEFAULT '',
            container_format TEXT NOT NULL DEFAULT '', file_size INTEGER NOT NULL DEFAULT 0,
            duration_ms INTEGER NOT NULL DEFAULT 0, bitrate INTEGER NOT NULL DEFAULT 0,
            media_width INTEGER NOT NULL DEFAULT 0, media_height INTEGER NOT NULL DEFAULT 0,
            frame_rate REAL NOT NULL DEFAULT 0, video_codec TEXT NOT NULL DEFAULT '',
            audio_codec TEXT NOT NULL DEFAULT '', quality_label TEXT NOT NULL DEFAULT '',
            audio_language TEXT NOT NULL DEFAULT '', is_original INTEGER NOT NULL DEFAULT 0,
            is_downloadable INTEGER NOT NULL DEFAULT 1, is_available INTEGER NOT NULL DEFAULT 1,
            checksum_sha256 TEXT NOT NULL DEFAULT '', drm_scheme TEXT NOT NULL DEFAULT '',
            extension_json TEXT NOT NULL DEFAULT '{}', created_at INTEGER NOT NULL DEFAULT 0,
            updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_localization (
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            locale TEXT NOT NULL, source TEXT NOT NULL DEFAULT '', title TEXT, subtitle TEXT,
            sort_title TEXT, description TEXT, tagline TEXT, priority INTEGER NOT NULL DEFAULT 0,
            metadata_json TEXT NOT NULL DEFAULT '{}', updated_at INTEGER NOT NULL DEFAULT 0,
            PRIMARY KEY(media_uuid, locale, source)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_timeline_marker (
            marker_id TEXT NOT NULL PRIMARY KEY,
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            owner_scope TEXT NOT NULL DEFAULT '', marker_type TEXT NOT NULL,
            start_ms INTEGER NOT NULL DEFAULT 0, end_ms INTEGER NOT NULL DEFAULT 0,
            title TEXT, description TEXT, image_uri TEXT, sort_order INTEGER NOT NULL DEFAULT 0,
            metadata_json TEXT NOT NULL DEFAULT '{}', created_at INTEGER NOT NULL DEFAULT 0,
            updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_sync_state (
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            target_scope TEXT NOT NULL, sync_status TEXT NOT NULL DEFAULT 'pending',
            remote_id TEXT NOT NULL DEFAULT '', remote_revision TEXT NOT NULL DEFAULT '',
            content_version TEXT NOT NULL DEFAULT '', last_synced_at INTEGER NOT NULL DEFAULT 0,
            dirty_since INTEGER NOT NULL DEFAULT 0, error_code TEXT NOT NULL DEFAULT '',
            error_message TEXT NOT NULL DEFAULT '', metadata_json TEXT NOT NULL DEFAULT '{}',
            updated_at INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(media_uuid, target_scope)
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS media_playback_history (
            id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT, history_id TEXT NOT NULL,
            user_scope TEXT NOT NULL DEFAULT 'local',
            media_uuid TEXT NOT NULL REFERENCES media_list(uuid) ON DELETE CASCADE,
            started_at INTEGER NOT NULL DEFAULT 0, last_event_at INTEGER NOT NULL DEFAULT 0,
            ended_at INTEGER NOT NULL DEFAULT 0, start_position_ms INTEGER NOT NULL DEFAULT 0,
            end_position_ms INTEGER NOT NULL DEFAULT 0, watched_duration_ms INTEGER NOT NULL DEFAULT 0,
            media_duration_ms INTEGER NOT NULL DEFAULT 0, playback_speed REAL NOT NULL DEFAULT 1,
            completed INTEGER NOT NULL DEFAULT 0, device_id TEXT NOT NULL DEFAULT '',
            client_id TEXT NOT NULL DEFAULT '', context_type TEXT NOT NULL DEFAULT '',
            context_id TEXT NOT NULL DEFAULT '', source_uri TEXT NOT NULL DEFAULT '',
            stop_reason TEXT NOT NULL DEFAULT '', extension_json TEXT NOT NULL DEFAULT '{}',
            deleted_at INTEGER NOT NULL DEFAULT 0, created_at INTEGER NOT NULL DEFAULT 0,
            updated_at INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent(),
    )

    private val createIndexes = listOf(
        "CREATE INDEX IF NOT EXISTS media_list_file_name_lookup_idx ON media_list(file_name COLLATE NOCASE)",
        "CREATE INDEX IF NOT EXISTS media_list_page_url_lookup_idx ON media_list(page_url)",
        "CREATE INDEX IF NOT EXISTS media_file_profile_folder_idx ON media_file_profile(root_id, relative_path)",
        "CREATE INDEX IF NOT EXISTS media_file_profile_identity_idx ON media_file_profile(identity_name COLLATE NOCASE)",
        "CREATE INDEX IF NOT EXISTS media_file_profile_source_key_idx ON media_file_profile(source_key)",
        "CREATE INDEX IF NOT EXISTS media_file_profile_source_url_idx ON media_file_profile(source_url)",
        "CREATE INDEX IF NOT EXISTS media_file_profile_content_hash_idx ON media_file_profile(content_hash)",
        "CREATE INDEX IF NOT EXISTS media_file_profile_checksum_idx ON media_file_profile(checksum_sha256)",
        "CREATE INDEX IF NOT EXISTS media_user_state_recent_idx ON media_user_state(user_scope, last_played_at DESC)",
        "CREATE INDEX IF NOT EXISTS media_user_state_favorite_idx ON media_user_state(user_scope, favorite_at DESC)",
        "CREATE INDEX IF NOT EXISTS media_user_state_rating_idx ON media_user_state(user_scope, user_rating DESC, rated_at DESC)",
        "CREATE INDEX IF NOT EXISTS media_external_id_lookup_idx ON media_external_id(provider, id_type, external_id)",
        "CREATE INDEX IF NOT EXISTS media_fingerprint_lookup_idx ON media_fingerprint(fingerprint_type, algorithm, algorithm_version, fingerprint_value)",
        "CREATE INDEX IF NOT EXISTS media_relation_target_idx ON media_relation(target_media_uuid, relation_type)",
        "CREATE INDEX IF NOT EXISTS media_metadata_profile_year_idx ON media_metadata_profile(release_year, media_uuid)",
        "CREATE INDEX IF NOT EXISTS media_metadata_profile_sort_title_idx ON media_metadata_profile(sort_title, media_uuid)",
        "CREATE INDEX IF NOT EXISTS media_metadata_extension_source_idx ON media_metadata_extension(source, namespace)",
        "CREATE INDEX IF NOT EXISTS media_artwork_media_idx ON media_artwork(media_uuid, kind, sort_order)",
        "CREATE INDEX IF NOT EXISTS media_credit_media_idx ON media_credit(media_uuid, role_type, sort_order)",
        "CREATE INDEX IF NOT EXISTS media_credit_person_idx ON media_credit(person_name COLLATE NOCASE)",
        "CREATE INDEX IF NOT EXISTS media_collection_lookup_idx ON media_collection(kind, provider, external_id)",
        "CREATE INDEX IF NOT EXISTS media_collection_owner_idx ON media_collection(owner_scope, kind, sort_title)",
        "CREATE INDEX IF NOT EXISTS media_collection_item_media_idx ON media_collection_item(media_uuid)",
        "CREATE UNIQUE INDEX IF NOT EXISTS media_library_owner_root_idx ON media_library(owner_scope, root_uri)",
        "CREATE INDEX IF NOT EXISTS media_library_owner_type_idx ON media_library(owner_scope, library_type, display_name)",
        "CREATE UNIQUE INDEX IF NOT EXISTS media_rendition_media_uri_idx ON media_rendition(media_uuid, uri)",
        "CREATE INDEX IF NOT EXISTS media_rendition_quality_idx ON media_rendition(media_uuid, is_available, media_height, bitrate)",
        "CREATE INDEX IF NOT EXISTS media_localization_locale_idx ON media_localization(locale, title COLLATE NOCASE)",
        "CREATE INDEX IF NOT EXISTS media_timeline_marker_media_idx ON media_timeline_marker(media_uuid, owner_scope, start_ms, sort_order)",
        "CREATE INDEX IF NOT EXISTS media_sync_state_status_idx ON media_sync_state(target_scope, sync_status, updated_at)",
        "CREATE UNIQUE INDEX IF NOT EXISTS media_playback_history_id_idx ON media_playback_history(history_id)",
        "CREATE INDEX IF NOT EXISTS media_playback_history_recent_idx ON media_playback_history(user_scope, deleted_at, last_event_at DESC)",
        "CREATE INDEX IF NOT EXISTS media_playback_history_media_idx ON media_playback_history(user_scope, media_uuid, deleted_at, last_event_at DESC)",
        "CREATE INDEX IF NOT EXISTS media_playback_history_active_idx ON media_playback_history(user_scope, ended_at, deleted_at, last_event_at DESC)",
        "CREATE INDEX IF NOT EXISTS media_playback_history_retention_idx ON media_playback_history(user_scope, last_event_at)",
    )

    private val backfills = listOf(
        "media_file_profile" to """
        INSERT OR IGNORE INTO media_file_profile(
            media_uuid, source_key, source_url, creator_name, created_at, updated_at
        )
        SELECT uuid,
            CASE WHEN platform != '' AND content_id != '' THEN platform || ':' || content_id
                 WHEN download_id != '' THEN 'download:' || download_id ELSE '' END,
            page_url, IFNULL(author, ''), create_time, update_time
        FROM media_list
        """.trimIndent(),
        "media_user_state" to """
        INSERT OR IGNORE INTO media_user_state(
            user_scope, media_uuid, user_rating, rated_at, favorite_at, last_played_at,
            watch_progress_ms, recommend_enabled, play_count, like_count, collect_count,
            play_weight, updated_at
        )
        SELECT 'local', uuid, user_rating, rated_at, favorite_at, last_played_at,
            watch_progress_ms, recommend_enabled, play_count, like_count, collect_count,
            play_weight, update_time
        FROM media_list
        """.trimIndent(),
        "media_external_id" to """
        INSERT OR IGNORE INTO media_external_id(
            media_uuid, provider, id_type, external_id, canonical_url, confidence,
            metadata_json, updated_at
        )
        SELECT uuid, platform, 'content_id', content_id, page_url, 1, '{}', update_time
        FROM media_list WHERE platform != '' AND content_id != ''
        """.trimIndent(),
        "media_external_id" to """
        INSERT OR IGNORE INTO media_external_id(
            media_uuid, provider, id_type, external_id, canonical_url, confidence,
            metadata_json, updated_at
        )
        SELECT uuid, CASE WHEN platform = '' THEN 'app' ELSE platform END,
            'download_id', download_id, page_url, 1, '{}', update_time
        FROM media_list WHERE download_id != ''
        """.trimIndent(),
        "media_metadata_profile" to """
        INSERT OR IGNORE INTO media_metadata_profile(
            media_uuid, plot, runtime_ms, metadata_source, updated_at
        )
        SELECT uuid, description, duration_ms, 'legacy', update_time
        FROM media_list WHERE description IS NOT NULL OR duration_ms > 0
        """.trimIndent(),
    )

    private const val MEDIA_V6_BACKFILL = "media_v6_backfill"
}
