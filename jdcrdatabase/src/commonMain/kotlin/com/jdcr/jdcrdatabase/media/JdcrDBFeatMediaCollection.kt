package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.dbResult

object JdcrDBFeatMediaCollection {
    private val queries by lazy { JdcrDatabaseHelper.db.mediaCollectionQueries }

    suspend fun upsert(value: JdcrDBMediaCollection): Result<Unit> = dbResult {
        validate(value)
        JdcrDatabaseHelper.withWriteTransaction { upsertInCurrentTransaction(value) }
    }

    fun query(collectionId: String): Result<JdcrDBMediaCollection?> = dbResult {
        require(collectionId.isNotBlank()) { "collectionId cannot be blank" }
        queries.selectCollection(collectionId).executeAsOneOrNull()?.toModel()
    }

    fun queryAll(
        ownerScope: String = "",
        kind: String = "",
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaCollection>> = dbResult {
        requirePaging(limit, offset)
        queries.selectCollections(ownerScope.trim(), kind.trim(), limit, offset)
            .executeAsList()
            .map { it.toModel() }
    }

    fun queryForMedia(mediaUuid: String): Result<List<JdcrDBMediaCollection>> = dbResult {
        requireMediaUuid(mediaUuid)
        queries.selectCollectionsForMedia(mediaUuid).executeAsList().map { it.toModel() }
    }

    suspend fun delete(collectionId: String): Result<Unit> = dbResult {
        require(collectionId.isNotBlank()) { "collectionId cannot be blank" }
        JdcrDatabaseHelper.withWriteTransaction { queries.deleteCollection(collectionId) }
    }

    suspend fun upsertItem(value: JdcrDBMediaCollectionItem): Result<Unit> = dbResult {
        validate(value)
        JdcrDatabaseHelper.withWriteTransaction { upsertItemInCurrentTransaction(value) }
    }

    fun queryItems(collectionId: String): Result<List<JdcrDBMediaCollectionItem>> = dbResult {
        require(collectionId.isNotBlank()) { "collectionId cannot be blank" }
        queries.selectCollectionItems(collectionId).executeAsList().map { it.toModel() }
    }

    fun queryItemsForMedia(mediaUuid: String): Result<List<JdcrDBMediaCollectionItem>> = dbResult {
        requireMediaUuid(mediaUuid)
        queries.selectCollectionItemsForMedia(mediaUuid).executeAsList().map { it.toModel() }
    }

    suspend fun replaceItems(
        collectionId: String,
        values: Collection<JdcrDBMediaCollectionItem>,
    ): Result<Unit> = dbResult {
        require(collectionId.isNotBlank()) { "collectionId cannot be blank" }
        require(values.all { it.collectionId == collectionId }) { "collectionId mismatch" }
        require(values.map { Triple(it.collectionId, it.mediaUuid, it.role) }.distinct().size == values.size) {
            "collection item key must be unique"
        }
        values.forEach(::validate)
        JdcrDatabaseHelper.withWriteTransaction {
            queries.deleteCollectionItems(collectionId)
            values.forEach(::upsertItemInCurrentTransaction)
        }
    }

    suspend fun deleteItem(
        collectionId: String,
        mediaUuid: String,
        role: String = "item",
    ): Result<Unit> = dbResult {
        require(collectionId.isNotBlank()) { "collectionId cannot be blank" }
        requireMediaUuid(mediaUuid)
        require(role.isNotBlank()) { "role cannot be blank" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.deleteCollectionItem(collectionId, mediaUuid, role)
        }
    }

    internal fun upsertInCurrentTransaction(value: JdcrDBMediaCollection) {
        validate(value)
        queries.updateCollection(
            owner_scope = value.ownerScope,
            kind = value.kind,
            title = value.title,
            sort_title = value.sortTitle,
            original_title = value.originalTitle,
            release_year = value.releaseYear,
            provider = value.provider,
            external_id = value.externalId,
            cover_url = value.coverUrl,
            metadata_json = value.metadataJson,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
            collection_id = value.collectionId,
        )
        queries.insertCollectionIfAbsent(
            collection_id = value.collectionId,
            owner_scope = value.ownerScope,
            kind = value.kind,
            title = value.title,
            sort_title = value.sortTitle,
            original_title = value.originalTitle,
            release_year = value.releaseYear,
            provider = value.provider,
            external_id = value.externalId,
            cover_url = value.coverUrl,
            metadata_json = value.metadataJson,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
        )
    }

    internal fun upsertItemInCurrentTransaction(value: JdcrDBMediaCollectionItem) {
        validate(value)
        queries.updateCollectionItem(
            season_number = value.seasonNumber,
            episode_number = value.episodeNumber,
            disc_number = value.discNumber,
            track_number = value.trackNumber,
            sort_order = value.sortOrder,
            metadata_json = value.metadataJson,
            collection_id = value.collectionId,
            media_uuid = value.mediaUuid,
            role = value.role,
        )
        queries.insertCollectionItemIfAbsent(
            collection_id = value.collectionId,
            media_uuid = value.mediaUuid,
            role = value.role,
            season_number = value.seasonNumber,
            episode_number = value.episodeNumber,
            disc_number = value.discNumber,
            track_number = value.trackNumber,
            sort_order = value.sortOrder,
            metadata_json = value.metadataJson,
        )
    }

    internal fun deleteItemsForMediaInCurrentTransaction(mediaUuid: String) {
        queries.deleteCollectionItemsForMedia(mediaUuid)
    }

    private fun validate(value: JdcrDBMediaCollection) {
        require(value.collectionId.isNotBlank()) { "collectionId cannot be blank" }
        require(value.kind.isNotBlank()) { "collection kind cannot be blank" }
        require(value.title.isNotBlank()) { "collection title cannot be blank" }
        value.releaseYear?.let { require(it >= 0L) { "releaseYear cannot be negative" } }
        require(value.createdAt >= 0L && value.updatedAt >= 0L) {
            "collection timestamps cannot be negative"
        }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun validate(value: JdcrDBMediaCollectionItem) {
        require(value.collectionId.isNotBlank()) { "collectionId cannot be blank" }
        requireMediaUuid(value.mediaUuid)
        require(value.role.isNotBlank()) { "role cannot be blank" }
        listOf(value.seasonNumber, value.episodeNumber, value.discNumber, value.trackNumber)
            .filterNotNull()
            .forEach { require(it >= 0L) { "collection indexes cannot be negative" } }
        value.metadataJson.requireStoredJson("metadataJson")
    }
}
