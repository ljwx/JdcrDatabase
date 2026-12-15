package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.defaultStore
import com.jdcr.jdcrdatabase.nowMillis

open class JdcrDBFeatMediaProfile internal constructor(private val store: JdcrStore) {
    companion object : JdcrDBFeatMediaProfile(defaultStore) {
        @kotlin.jvm.JvmField
        val INSTANCE: JdcrDBFeatMediaProfile = this
    }

    private val queries get() = store.db.mediaProfileQueries

    suspend fun upsert(profile: JdcrDBMediaFileProfile): Result<Unit> = store.result {
        validate(profile)
        store.withWriteTransaction { upsertInCurrentTransaction(profile) }
    }

    fun query(mediaUuid: String): Result<JdcrDBMediaFileProfile?> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectFileProfile(mediaUuid).executeAsOneOrNull()?.toModel()
    }

    fun queryBatch(mediaUuids: Collection<String>): Result<Map<String, JdcrDBMediaFileProfile>> =
        store.result {
            val ids = mediaUuids.normalizedMediaUuids()
            if (ids.isEmpty()) return@result emptyMap()
            profilesFor(ids)
        }

    internal fun profilesFor(ids: List<String>) =
        ids.chunked(QUERY_BATCH_SIZE)
            .flatMap { queries.selectFileProfiles(it).executeAsList() }
            .associate { it.media_uuid to it.toModel() }

    fun queryByFolder(
        rootId: String,
        relativePath: String = "",
        recursive: Boolean = true,
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaFileProfile>> = store.result {
        require(rootId.isNotBlank()) { "rootId cannot be blank" }
        requirePaging(limit, offset)
        val path = relativePath.trim().trim('/')
        val query = if (recursive) {
            queries.selectFileProfilesByFolder(rootId.trim(), path, limit, offset)
        } else {
            queries.selectFileProfilesByDirectFolder(rootId.trim(), path, limit, offset)
        }
        query.executeAsList()
            .asSequence()
            .map { it.toModel() }
            .toList()
    }

    fun queryBySourceKey(sourceKey: String): Result<List<JdcrDBMediaFileProfile>> = store.result {
        require(sourceKey.isNotBlank()) { "sourceKey cannot be blank" }
        queries.selectFileProfilesBySourceKey(sourceKey.trim()).executeAsList().map { it.toModel() }
    }

    fun queryByContentHash(contentHash: String): Result<List<JdcrDBMediaFileProfile>> = store.result {
        require(contentHash.isNotBlank()) { "contentHash cannot be blank" }
        queries.selectFileProfilesByContentHash(contentHash.trim().lowercase())
            .executeAsList()
            .map { it.toModel() }
    }

    fun queryByChecksum(checksumSha256: String): Result<List<JdcrDBMediaFileProfile>> = store.result {
        require(checksumSha256.isNotBlank()) { "checksumSha256 cannot be blank" }
        queries.selectFileProfilesByChecksum(checksumSha256.trim().lowercase())
            .executeAsList()
            .map { it.toModel() }
    }

    fun queryBySourceUrl(sourceUrl: String): Result<List<JdcrDBMediaFileProfile>> = store.result {
        require(sourceUrl.isNotBlank()) { "sourceUrl cannot be blank" }
        queries.selectFileProfilesBySourceUrl(sourceUrl.trim()).executeAsList().map { it.toModel() }
    }

    fun queryByIdentityName(identityName: String): Result<List<JdcrDBMediaFileProfile>> = store.result {
        require(identityName.isNotBlank()) { "identityName cannot be blank" }
        queries.selectFileProfilesByIdentityName(identityName.trim()).executeAsList().map { it.toModel() }
    }

    suspend fun setIdentity(
        mediaUuid: String,
        identityName: String,
        identitySource: String = "manual",
        updatedAt: Long = nowMillis(),
    ): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        require(identityName.isNotBlank()) { "identityName cannot be blank" }
        require(identitySource.isNotBlank()) { "identitySource cannot be blank" }
        require(updatedAt >= 0L) { "updatedAt cannot be negative" }
        store.withWriteTransaction {
            check(queries.selectFileProfile(mediaUuid).executeAsOneOrNull() != null) {
                "file profile does not exist: $mediaUuid"
            }
            queries.updateFileIdentity(identityName.trim(), identitySource.trim(), updatedAt, mediaUuid)
        }
    }

    suspend fun clearIdentity(
        mediaUuid: String,
        updatedAt: Long = nowMillis(),
    ): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        require(updatedAt >= 0L) { "updatedAt cannot be negative" }
        store.withWriteTransaction {
            queries.updateFileIdentity("", "", updatedAt, mediaUuid)
        }
    }

    suspend fun delete(mediaUuid: String): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        store.withWriteTransaction { queries.deleteFileProfile(mediaUuid) }
    }

    internal fun upsertInCurrentTransaction(profile: JdcrDBMediaFileProfile) {
        validate(profile)
        queries.updateFileProfile(
            root_id = profile.rootId,
            relative_path = profile.relativePath,
            identity_name = profile.identityName,
            identity_source = profile.identitySource,
            identity_updated_at = profile.identityUpdatedAt,
            source_key = profile.sourceKey,
            source_url = profile.sourceUrl,
            creator_name = profile.creatorName,
            content_hash = profile.contentHash.lowercase(),
            thumbnail_url = profile.thumbnailUrl,
            published_at = profile.publishedAt,
            bitrate = profile.bitrate,
            video_quality = profile.videoQuality,
            video_codec = profile.videoCodec,
            audio_language = profile.audioLanguage,
            audio_codec = profile.audioCodec,
            frame_rate = profile.frameRate,
            container_format = profile.containerFormat,
            checksum_sha256 = profile.checksumSha256.lowercase(),
            extra_data = profile.extraData,
            extension_json = profile.extensionJson,
            created_at = profile.createdAt,
            updated_at = profile.updatedAt,
            media_uuid = profile.mediaUuid,
        )
        queries.insertFileProfileIfAbsent(
            media_uuid = profile.mediaUuid,
            root_id = profile.rootId,
            relative_path = profile.relativePath,
            identity_name = profile.identityName,
            identity_source = profile.identitySource,
            identity_updated_at = profile.identityUpdatedAt,
            source_key = profile.sourceKey,
            source_url = profile.sourceUrl,
            creator_name = profile.creatorName,
            content_hash = profile.contentHash.lowercase(),
            thumbnail_url = profile.thumbnailUrl,
            published_at = profile.publishedAt,
            bitrate = profile.bitrate,
            video_quality = profile.videoQuality,
            video_codec = profile.videoCodec,
            audio_language = profile.audioLanguage,
            audio_codec = profile.audioCodec,
            frame_rate = profile.frameRate,
            container_format = profile.containerFormat,
            checksum_sha256 = profile.checksumSha256.lowercase(),
            extra_data = profile.extraData,
            extension_json = profile.extensionJson,
            created_at = profile.createdAt,
            updated_at = profile.updatedAt,
        )
    }

    internal fun upsertFromCoreInCurrentTransaction(profile: JdcrDBMediaFileProfile) {
        val current = queries.selectFileProfile(profile.mediaUuid).executeAsOneOrNull()?.toModel()
        upsertInCurrentTransaction(
            if (current == null || profile.identityName.isNotBlank()) {
                profile
            } else {
                profile.copy(
                    identityName = current.identityName,
                    identitySource = current.identitySource,
                    identityUpdatedAt = current.identityUpdatedAt,
                )
            },
        )
    }

    internal fun mergeScannedInCurrentTransaction(profile: JdcrDBMediaFileProfile) {
        val current = queries.selectFileProfile(profile.mediaUuid).executeAsOneOrNull()?.toModel()
        if (current == null) {
            upsertInCurrentTransaction(profile)
            return
        }
        upsertInCurrentTransaction(
            current.copy(
                rootId = profile.rootId.ifBlank { current.rootId },
                relativePath = profile.relativePath.ifBlank { current.relativePath },
                identityName = current.identityName,
                identitySource = current.identitySource,
                identityUpdatedAt = current.identityUpdatedAt,
                sourceKey = profile.sourceKey.ifBlank { current.sourceKey },
                sourceUrl = profile.sourceUrl.ifBlank { current.sourceUrl },
                creatorName = profile.creatorName.ifBlank { current.creatorName },
                contentHash = profile.contentHash.ifBlank { current.contentHash },
                thumbnailUrl = profile.thumbnailUrl.ifBlank { current.thumbnailUrl },
                publishedAt = profile.publishedAt.takeIf { it > 0L } ?: current.publishedAt,
                bitrate = profile.bitrate.takeIf { it > 0L } ?: current.bitrate,
                videoQuality = profile.videoQuality.ifBlank { current.videoQuality },
                videoCodec = profile.videoCodec.ifBlank { current.videoCodec },
                audioLanguage = profile.audioLanguage.ifBlank { current.audioLanguage },
                audioCodec = profile.audioCodec.ifBlank { current.audioCodec },
                frameRate = profile.frameRate.takeIf { it > 0.0 } ?: current.frameRate,
                containerFormat = profile.containerFormat.ifBlank { current.containerFormat },
                checksumSha256 = profile.checksumSha256.ifBlank { current.checksumSha256 },
                extraData = profile.extraData ?: current.extraData,
                extensionJson = profile.extensionJson.takeUnless { it == "{}" } ?: current.extensionJson,
                createdAt = current.createdAt.takeIf { it > 0L } ?: profile.createdAt,
                updatedAt = maxOf(current.updatedAt, profile.updatedAt),
            ),
        )
    }

    internal fun deleteInCurrentTransaction(mediaUuid: String) {
        queries.deleteFileProfile(mediaUuid)
    }

    private fun validate(profile: JdcrDBMediaFileProfile) {
        requireMediaUuid(profile.mediaUuid)
        require(profile.identityUpdatedAt >= 0L) { "identityUpdatedAt cannot be negative" }
        require(profile.publishedAt >= 0L) { "publishedAt cannot be negative" }
        require(profile.bitrate >= 0L) { "bitrate cannot be negative" }
        require(profile.frameRate >= 0.0) { "frameRate cannot be negative" }
        require(profile.createdAt >= 0L) { "createdAt cannot be negative" }
        require(profile.updatedAt >= 0L) { "updatedAt cannot be negative" }
        profile.extensionJson.requireStoredJson("extensionJson")
    }

    private fun Collection<String>.normalizedMediaUuids(): List<String> = distinct().onEach(::requireMediaUuid)

    private val QUERY_BATCH_SIZE = 400
}
