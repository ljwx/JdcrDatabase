package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.defaultStore

/** Optional storage for clients that need libraries, alternate renditions, localization or sync data. */

open class JdcrDBFeatMediaPlatform internal constructor(private val store: JdcrStore) {
    companion object : JdcrDBFeatMediaPlatform(defaultStore) {
        @kotlin.jvm.JvmField
        val INSTANCE: JdcrDBFeatMediaPlatform = this
    }

    private val queries get() = store.db.mediaPlatformQueries

    suspend fun upsertLibrary(value: JdcrDBMediaLibrary): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertLibraryInCurrentTransaction(value) }
    }

    fun queryLibrary(libraryId: String): Result<JdcrDBMediaLibrary?> = store.result {
        require(libraryId.isNotBlank()) { "libraryId cannot be blank" }
        queries.selectLibrary(libraryId).executeAsOneOrNull()?.toModel()
    }

    fun queryLibraries(
        ownerScope: String = "",
        libraryType: String = "",
    ): Result<List<JdcrDBMediaLibrary>> = store.result {
        queries.selectLibraries(ownerScope.trim(), libraryType.trim())
            .executeAsList()
            .map { it.toModel() }
    }

    suspend fun deleteLibrary(libraryId: String): Result<Unit> = store.result {
        require(libraryId.isNotBlank()) { "libraryId cannot be blank" }
        store.withWriteTransaction { queries.deleteLibrary(libraryId) }
    }

    suspend fun upsertRendition(value: JdcrDBMediaRendition): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertRenditionInCurrentTransaction(value) }
    }

    fun queryRendition(renditionId: String): Result<JdcrDBMediaRendition?> = store.result {
        require(renditionId.isNotBlank()) { "renditionId cannot be blank" }
        queries.selectRendition(renditionId).executeAsOneOrNull()?.toModel()
    }

    fun queryRenditions(mediaUuid: String): Result<List<JdcrDBMediaRendition>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectRenditions(mediaUuid).executeAsList().map { it.toModel() }
    }

    suspend fun deleteRendition(renditionId: String): Result<Unit> = store.result {
        require(renditionId.isNotBlank()) { "renditionId cannot be blank" }
        store.withWriteTransaction { queries.deleteRendition(renditionId) }
    }

    suspend fun upsertLocalization(value: JdcrDBMediaLocalization): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertLocalizationInCurrentTransaction(value) }
    }

    fun queryLocalizations(mediaUuid: String): Result<List<JdcrDBMediaLocalization>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectLocalizations(mediaUuid).executeAsList().map { it.toModel() }
    }

    fun queryLocalization(
        mediaUuid: String,
        locale: String,
    ): Result<JdcrDBMediaLocalization?> = store.result {
        requireMediaUuid(mediaUuid)
        require(locale.isNotBlank()) { "locale cannot be blank" }
        queries.selectLocalizationForLocale(mediaUuid, locale.trim())
            .executeAsOneOrNull()
            ?.toModel()
    }

    suspend fun deleteLocalization(
        mediaUuid: String,
        locale: String,
        source: String = "",
    ): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        require(locale.isNotBlank()) { "locale cannot be blank" }
        store.withWriteTransaction {
            queries.deleteLocalization(mediaUuid, locale.trim(), source.trim())
        }
    }

    suspend fun upsertTimelineMarker(value: JdcrDBMediaTimelineMarker): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertTimelineMarkerInCurrentTransaction(value) }
    }

    fun queryTimelineMarkers(
        mediaUuid: String,
        ownerScope: String = "",
    ): Result<List<JdcrDBMediaTimelineMarker>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectTimelineMarkers(mediaUuid, ownerScope.trim())
            .executeAsList()
            .map { it.toModel() }
    }

    suspend fun deleteTimelineMarker(markerId: String): Result<Unit> = store.result {
        require(markerId.isNotBlank()) { "markerId cannot be blank" }
        store.withWriteTransaction { queries.deleteTimelineMarker(markerId) }
    }

    suspend fun upsertSyncState(value: JdcrDBMediaSyncState): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertSyncStateInCurrentTransaction(value) }
    }

    fun querySyncState(
        mediaUuid: String,
        targetScope: String,
    ): Result<JdcrDBMediaSyncState?> = store.result {
        requireMediaUuid(mediaUuid)
        require(targetScope.isNotBlank()) { "targetScope cannot be blank" }
        queries.selectSyncState(mediaUuid, targetScope.trim()).executeAsOneOrNull()?.toModel()
    }

    fun querySyncStates(mediaUuid: String): Result<List<JdcrDBMediaSyncState>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectSyncStates(mediaUuid).executeAsList().map { it.toModel() }
    }

    fun queryPendingSyncStates(
        targetScope: String,
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaSyncState>> = store.result {
        require(targetScope.isNotBlank()) { "targetScope cannot be blank" }
        requirePaging(limit, offset)
        queries.selectPendingSyncStates(targetScope.trim(), limit, offset)
            .executeAsList()
            .map { it.toModel() }
    }

    suspend fun deleteSyncState(mediaUuid: String, targetScope: String): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        require(targetScope.isNotBlank()) { "targetScope cannot be blank" }
        store.withWriteTransaction {
            queries.deleteSyncState(mediaUuid, targetScope.trim())
        }
    }

    internal fun upsertLibraryInCurrentTransaction(value: JdcrDBMediaLibrary) {
        validate(value)
        queries.updateLibrary(
            owner_scope = value.ownerScope,
            library_type = value.libraryType,
            display_name = value.displayName,
            root_uri = value.rootUri,
            volume_id = value.volumeId,
            access_mode = value.accessMode,
            scan_policy_json = value.scanPolicyJson,
            metadata_json = value.metadataJson,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
            library_id = value.libraryId,
        )
        queries.insertLibraryIfAbsent(
            library_id = value.libraryId,
            owner_scope = value.ownerScope,
            library_type = value.libraryType,
            display_name = value.displayName,
            root_uri = value.rootUri,
            volume_id = value.volumeId,
            access_mode = value.accessMode,
            scan_policy_json = value.scanPolicyJson,
            metadata_json = value.metadataJson,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
        )
    }

    internal fun upsertRenditionInCurrentTransaction(value: JdcrDBMediaRendition) {
        validate(value)
        val checksum = value.checksumSha256.lowercase()
        queries.updateRendition(
            media_uuid = value.mediaUuid,
            uri = value.uri,
            storage_scope = value.storageScope,
            mime_type = value.mimeType,
            container_format = value.containerFormat,
            file_size = value.fileSize,
            duration_ms = value.durationMs,
            bitrate = value.bitrate,
            media_width = value.mediaWidth,
            media_height = value.mediaHeight,
            frame_rate = value.frameRate,
            video_codec = value.videoCodec,
            audio_codec = value.audioCodec,
            quality_label = value.qualityLabel,
            audio_language = value.audioLanguage,
            is_original = value.isOriginal.asLong(),
            is_downloadable = value.isDownloadable.asLong(),
            is_available = value.isAvailable.asLong(),
            checksum_sha256 = checksum,
            drm_scheme = value.drmScheme,
            extension_json = value.extensionJson,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
            rendition_id = value.renditionId,
        )
        queries.insertRenditionIfAbsent(
            rendition_id = value.renditionId,
            media_uuid = value.mediaUuid,
            uri = value.uri,
            storage_scope = value.storageScope,
            mime_type = value.mimeType,
            container_format = value.containerFormat,
            file_size = value.fileSize,
            duration_ms = value.durationMs,
            bitrate = value.bitrate,
            media_width = value.mediaWidth,
            media_height = value.mediaHeight,
            frame_rate = value.frameRate,
            video_codec = value.videoCodec,
            audio_codec = value.audioCodec,
            quality_label = value.qualityLabel,
            audio_language = value.audioLanguage,
            is_original = value.isOriginal.asLong(),
            is_downloadable = value.isDownloadable.asLong(),
            is_available = value.isAvailable.asLong(),
            checksum_sha256 = checksum,
            drm_scheme = value.drmScheme,
            extension_json = value.extensionJson,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
        )
    }

    internal fun upsertLocalizationInCurrentTransaction(value: JdcrDBMediaLocalization) {
        validate(value)
        queries.updateLocalization(
            title = value.title,
            subtitle = value.subtitle,
            sort_title = value.sortTitle,
            description = value.description,
            tagline = value.tagline,
            priority = value.priority,
            metadata_json = value.metadataJson,
            updated_at = value.updatedAt,
            media_uuid = value.mediaUuid,
            locale = value.locale,
            source = value.source,
        )
        queries.insertLocalizationIfAbsent(
            media_uuid = value.mediaUuid,
            locale = value.locale,
            source = value.source,
            title = value.title,
            subtitle = value.subtitle,
            sort_title = value.sortTitle,
            description = value.description,
            tagline = value.tagline,
            priority = value.priority,
            metadata_json = value.metadataJson,
            updated_at = value.updatedAt,
        )
    }

    internal fun upsertTimelineMarkerInCurrentTransaction(value: JdcrDBMediaTimelineMarker) {
        validate(value)
        queries.updateTimelineMarker(
            media_uuid = value.mediaUuid,
            owner_scope = value.ownerScope,
            marker_type = value.markerType,
            start_ms = value.startMs,
            end_ms = value.endMs,
            title = value.title,
            description = value.description,
            image_uri = value.imageUri,
            sort_order = value.sortOrder,
            metadata_json = value.metadataJson,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
            marker_id = value.markerId,
        )
        queries.insertTimelineMarkerIfAbsent(
            marker_id = value.markerId,
            media_uuid = value.mediaUuid,
            owner_scope = value.ownerScope,
            marker_type = value.markerType,
            start_ms = value.startMs,
            end_ms = value.endMs,
            title = value.title,
            description = value.description,
            image_uri = value.imageUri,
            sort_order = value.sortOrder,
            metadata_json = value.metadataJson,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
        )
    }

    internal fun upsertSyncStateInCurrentTransaction(value: JdcrDBMediaSyncState) {
        validate(value)
        queries.updateSyncState(
            sync_status = value.syncStatus,
            remote_id = value.remoteId,
            remote_revision = value.remoteRevision,
            content_version = value.contentVersion,
            last_synced_at = value.lastSyncedAt,
            dirty_since = value.dirtySince,
            error_code = value.errorCode,
            error_message = value.errorMessage,
            metadata_json = value.metadataJson,
            updated_at = value.updatedAt,
            media_uuid = value.mediaUuid,
            target_scope = value.targetScope,
        )
        queries.insertSyncStateIfAbsent(
            media_uuid = value.mediaUuid,
            target_scope = value.targetScope,
            sync_status = value.syncStatus,
            remote_id = value.remoteId,
            remote_revision = value.remoteRevision,
            content_version = value.contentVersion,
            last_synced_at = value.lastSyncedAt,
            dirty_since = value.dirtySince,
            error_code = value.errorCode,
            error_message = value.errorMessage,
            metadata_json = value.metadataJson,
            updated_at = value.updatedAt,
        )
    }

    internal fun deleteAllForMediaInCurrentTransaction(mediaUuid: String) {
        queries.deleteSyncStatesForMedia(mediaUuid)
        queries.deleteTimelineMarkersForMedia(mediaUuid)
        queries.deleteLocalizationsForMedia(mediaUuid)
        queries.deleteRenditionsForMedia(mediaUuid)
    }

    internal fun deleteNonScopedDetailsForMediaInCurrentTransaction(mediaUuid: String) {
        queries.deleteSyncStatesForMedia(mediaUuid)
        queries.deleteLocalizationsForMedia(mediaUuid)
        queries.deleteRenditionsForMedia(mediaUuid)
    }

    internal fun deleteTimelineMarkersForScopeInCurrentTransaction(
        mediaUuid: String,
        ownerScope: String,
    ) {
        queries.deleteTimelineMarkersForMediaAndOwnerScope(mediaUuid, ownerScope)
    }

    private fun validate(value: JdcrDBMediaLibrary) {
        require(value.libraryId.isNotBlank()) { "libraryId cannot be blank" }
        require(value.libraryType.isNotBlank()) { "libraryType cannot be blank" }
        require(value.displayName.isNotBlank()) { "displayName cannot be blank" }
        require(value.rootUri.isNotBlank()) { "rootUri cannot be blank" }
        require(value.createdAt >= 0L && value.updatedAt >= 0L) { "timestamps cannot be negative" }
        value.scanPolicyJson.requireStoredJson("scanPolicyJson")
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun validate(value: JdcrDBMediaRendition) {
        require(value.renditionId.isNotBlank()) { "renditionId cannot be blank" }
        requireMediaUuid(value.mediaUuid)
        require(value.uri.isNotBlank()) { "rendition uri cannot be blank" }
        require(
            value.fileSize >= 0L && value.durationMs >= 0L && value.bitrate >= 0L &&
                value.mediaWidth >= 0L && value.mediaHeight >= 0L && value.frameRate >= 0.0 &&
                value.createdAt >= 0L && value.updatedAt >= 0L
        ) { "rendition values cannot be negative" }
        value.extensionJson.requireStoredJson("extensionJson")
    }

    private fun validate(value: JdcrDBMediaLocalization) {
        requireMediaUuid(value.mediaUuid)
        require(value.locale.isNotBlank()) { "locale cannot be blank" }
        require(value.updatedAt >= 0L) { "updatedAt cannot be negative" }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun validate(value: JdcrDBMediaTimelineMarker) {
        require(value.markerId.isNotBlank()) { "markerId cannot be blank" }
        requireMediaUuid(value.mediaUuid)
        require(value.markerType.isNotBlank()) { "markerType cannot be blank" }
        require(value.startMs >= 0L && value.endMs >= value.startMs) {
            "timeline range is invalid"
        }
        require(value.createdAt >= 0L && value.updatedAt >= 0L) { "timestamps cannot be negative" }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun validate(value: JdcrDBMediaSyncState) {
        requireMediaUuid(value.mediaUuid)
        require(value.targetScope.isNotBlank()) { "targetScope cannot be blank" }
        require(value.syncStatus.isNotBlank()) { "syncStatus cannot be blank" }
        require(
            value.lastSyncedAt >= 0L && value.dirtySince >= 0L && value.updatedAt >= 0L
        ) { "sync timestamps cannot be negative" }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun Boolean.asLong() = if (this) 1L else 0L
}
