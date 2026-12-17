package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.defaultStore

open class JdcrDBFeatMediaMetadata internal constructor(private val store: JdcrStore) {
    companion object : JdcrDBFeatMediaMetadata(defaultStore) {
        @kotlin.jvm.JvmField
        val INSTANCE: JdcrDBFeatMediaMetadata = this
    }

    private val queries get() = store.db.mediaMetadataQueries

    suspend fun upsertProfile(value: JdcrDBMediaMetadataProfile): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertProfileInCurrentTransaction(value) }
    }

    fun queryProfile(mediaUuid: String): Result<JdcrDBMediaMetadataProfile?> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectMetadataProfile(mediaUuid).executeAsOneOrNull()?.toModel()
    }

    fun queryProfiles(mediaUuids: Collection<String>): Result<Map<String, JdcrDBMediaMetadataProfile>> =
        store.result {
            val ids = mediaUuids.distinct().onEach(::requireMediaUuid)
            if (ids.isEmpty()) return@result emptyMap()
            profilesFor(ids)
        }

    internal fun profilesFor(ids: List<String>) =
        ids.chunked(QUERY_BATCH_SIZE)
            .flatMap { queries.selectMetadataProfiles(it).executeAsList() }
            .associate { it.media_uuid to it.toModel() }

    suspend fun deleteProfile(mediaUuid: String): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        store.withWriteTransaction { queries.deleteMetadataProfile(mediaUuid) }
    }

    suspend fun upsertExtension(value: JdcrDBMediaMetadataExtension): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertExtensionInCurrentTransaction(value) }
    }

    fun queryExtension(mediaUuid: String, namespace: String): Result<JdcrDBMediaMetadataExtension?> =
        store.result {
            requireMediaUuid(mediaUuid)
            require(namespace.isNotBlank()) { "namespace cannot be blank" }
            queries.selectMetadataExtension(mediaUuid, namespace.trim())
                .executeAsOneOrNull()
                ?.toModel()
        }

    fun queryExtensions(mediaUuid: String): Result<List<JdcrDBMediaMetadataExtension>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectMetadataExtensions(mediaUuid).executeAsList().map { it.toModel() }
    }

    suspend fun deleteExtension(mediaUuid: String, namespace: String): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        require(namespace.isNotBlank()) { "namespace cannot be blank" }
        store.withWriteTransaction {
            queries.deleteMetadataExtension(mediaUuid, namespace.trim())
        }
    }

    suspend fun upsertArtwork(value: JdcrDBMediaArtwork): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertArtworkInCurrentTransaction(value) }
    }

    fun queryArtwork(mediaUuid: String): Result<List<JdcrDBMediaArtwork>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectArtwork(mediaUuid).executeAsList().map { it.toModel() }
    }

    suspend fun replaceArtwork(
        mediaUuid: String,
        values: Collection<JdcrDBMediaArtwork>,
    ): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        require(values.all { it.mediaUuid == mediaUuid }) { "artwork mediaUuid mismatch" }
        require(values.map { it.artworkId }.distinct().size == values.size) {
            "artworkId must be unique"
        }
        values.forEach(::validate)
        store.withWriteTransaction {
            queries.deleteArtworkForMedia(mediaUuid)
            values.forEach(::upsertArtworkInCurrentTransaction)
        }
    }

    suspend fun deleteArtwork(artworkId: String): Result<Unit> = store.result {
        require(artworkId.isNotBlank()) { "artworkId cannot be blank" }
        store.withWriteTransaction { queries.deleteArtwork(artworkId) }
    }

    suspend fun upsertCredit(value: JdcrDBMediaCredit): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertCreditInCurrentTransaction(value) }
    }

    fun queryCredits(mediaUuid: String): Result<List<JdcrDBMediaCredit>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectCredits(mediaUuid).executeAsList().map { it.toModel() }
    }

    suspend fun replaceCredits(
        mediaUuid: String,
        values: Collection<JdcrDBMediaCredit>,
    ): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        require(values.all { it.mediaUuid == mediaUuid }) { "credit mediaUuid mismatch" }
        require(values.map { it.creditId }.distinct().size == values.size) {
            "creditId must be unique"
        }
        values.forEach(::validate)
        store.withWriteTransaction {
            queries.deleteCreditsForMedia(mediaUuid)
            values.forEach(::upsertCreditInCurrentTransaction)
        }
    }

    suspend fun deleteCredit(creditId: String): Result<Unit> = store.result {
        require(creditId.isNotBlank()) { "creditId cannot be blank" }
        store.withWriteTransaction { queries.deleteCredit(creditId) }
    }

    suspend fun upsertFileStream(value: JdcrDBMediaFileStream): Result<Unit> = store.result {
        validate(value)
        store.withWriteTransaction { upsertFileStreamInCurrentTransaction(value) }
    }

    fun queryFileStreams(mediaUuid: String): Result<List<JdcrDBMediaFileStream>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectFileStreams(mediaUuid).executeAsList().map { it.toModel() }
    }

    suspend fun replaceFileStreams(
        mediaUuid: String,
        values: Collection<JdcrDBMediaFileStream>,
    ): Result<Unit> = store.result {
        requireMediaUuid(mediaUuid)
        require(values.all { it.mediaUuid == mediaUuid }) { "file stream mediaUuid mismatch" }
        require(values.map { it.streamIndex }.distinct().size == values.size) {
            "streamIndex must be unique for a media item"
        }
        values.forEach(::validate)
        store.withWriteTransaction {
            queries.deleteFileStreams(mediaUuid)
            values.forEach(::upsertFileStreamInCurrentTransaction)
        }
    }

    internal fun upsertProfileInCurrentTransaction(value: JdcrDBMediaMetadataProfile) {
        validate(value)
        insertProfile(value)
        queries.updateMetadataProfile(
            original_title = value.originalTitle,
            sort_title = value.sortTitle,
            alternate_titles_json = value.alternateTitlesJson,
            release_date = value.releaseDate,
            release_year = value.releaseYear,
            end_date = value.endDate,
            original_language = value.originalLanguage,
            spoken_languages_json = value.spokenLanguagesJson,
            countries_json = value.countriesJson,
            genres_json = value.genresJson,
            tags_json = value.tagsJson,
            keywords_json = value.keywordsJson,
            plot = value.plot,
            tagline = value.tagline,
            certification = value.certification,
            community_rating = value.communityRating,
            rating_count = value.ratingCount,
            critic_rating = value.criticRating,
            runtime_ms = value.runtimeMs,
            edition = value.edition,
            production_status = value.productionStatus,
            studios_json = value.studiosJson,
            networks_json = value.networksJson,
            directors_json = value.directorsJson,
            writers_json = value.writersJson,
            producers_json = value.producersJson,
            cast_json = value.castJson,
            album = value.album,
            album_artist = value.albumArtist,
            composer = value.composer,
            lyricist = value.lyricist,
            disc_number = value.discNumber,
            track_number = value.trackNumber,
            season_number = value.seasonNumber,
            episode_number = value.episodeNumber,
            absolute_episode_number = value.absoluteEpisodeNumber,
            aired_order = value.airedOrder,
            display_order = value.displayOrder,
            metadata_source = value.metadataSource,
            metadata_language = value.metadataLanguage,
            confidence = value.confidence,
            locked_fields_json = value.lockedFieldsJson,
            extension_json = value.extensionJson,
            updated_at = value.updatedAt,
            media_uuid = value.mediaUuid,
        )
    }

    private fun insertProfile(value: JdcrDBMediaMetadataProfile) {
        queries.insertMetadataProfileIfAbsent(
            media_uuid = value.mediaUuid,
            original_title = value.originalTitle,
            sort_title = value.sortTitle,
            alternate_titles_json = value.alternateTitlesJson,
            release_date = value.releaseDate,
            release_year = value.releaseYear,
            end_date = value.endDate,
            original_language = value.originalLanguage,
            spoken_languages_json = value.spokenLanguagesJson,
            countries_json = value.countriesJson,
            genres_json = value.genresJson,
            tags_json = value.tagsJson,
            keywords_json = value.keywordsJson,
            plot = value.plot,
            tagline = value.tagline,
            certification = value.certification,
            community_rating = value.communityRating,
            rating_count = value.ratingCount,
            critic_rating = value.criticRating,
            runtime_ms = value.runtimeMs,
            edition = value.edition,
            production_status = value.productionStatus,
            studios_json = value.studiosJson,
            networks_json = value.networksJson,
            directors_json = value.directorsJson,
            writers_json = value.writersJson,
            producers_json = value.producersJson,
            cast_json = value.castJson,
            album = value.album,
            album_artist = value.albumArtist,
            composer = value.composer,
            lyricist = value.lyricist,
            disc_number = value.discNumber,
            track_number = value.trackNumber,
            season_number = value.seasonNumber,
            episode_number = value.episodeNumber,
            absolute_episode_number = value.absoluteEpisodeNumber,
            aired_order = value.airedOrder,
            display_order = value.displayOrder,
            metadata_source = value.metadataSource,
            metadata_language = value.metadataLanguage,
            confidence = value.confidence,
            locked_fields_json = value.lockedFieldsJson,
            extension_json = value.extensionJson,
            updated_at = value.updatedAt,
        )
    }

    internal fun upsertExtensionInCurrentTransaction(value: JdcrDBMediaMetadataExtension) {
        validate(value)
        queries.updateMetadataExtension(
            schema_version = value.schemaVersion,
            source = value.source,
            confidence = value.confidence,
            payload_json = value.payloadJson,
            updated_at = value.updatedAt,
            media_uuid = value.mediaUuid,
            namespace = value.namespace,
        )
        queries.insertMetadataExtensionIfAbsent(
            media_uuid = value.mediaUuid,
            namespace = value.namespace,
            schema_version = value.schemaVersion,
            source = value.source,
            confidence = value.confidence,
            payload_json = value.payloadJson,
            updated_at = value.updatedAt,
        )
    }

    internal fun upsertArtworkInCurrentTransaction(value: JdcrDBMediaArtwork) {
        validate(value)
        queries.updateArtwork(
            media_uuid = value.mediaUuid,
            kind = value.kind,
            source = value.source,
            remote_url = value.remoteUrl,
            local_path = value.localPath,
            language = value.language,
            media_width = value.mediaWidth,
            media_height = value.mediaHeight,
            score = value.score,
            sort_order = value.sortOrder,
            metadata_json = value.metadataJson,
            updated_at = value.updatedAt,
            artwork_id = value.artworkId,
        )
        queries.insertArtworkIfAbsent(
            artwork_id = value.artworkId,
            media_uuid = value.mediaUuid,
            kind = value.kind,
            source = value.source,
            remote_url = value.remoteUrl,
            local_path = value.localPath,
            language = value.language,
            media_width = value.mediaWidth,
            media_height = value.mediaHeight,
            score = value.score,
            sort_order = value.sortOrder,
            metadata_json = value.metadataJson,
            updated_at = value.updatedAt,
        )
    }

    internal fun upsertCreditInCurrentTransaction(value: JdcrDBMediaCredit) {
        validate(value)
        queries.updateCredit(
            media_uuid = value.mediaUuid,
            person_name = value.personName,
            role_type = value.roleType,
            character_name = value.characterName,
            provider = value.provider,
            external_id = value.externalId,
            profile_url = value.profileUrl,
            image_url = value.imageUrl,
            sort_order = value.sortOrder,
            metadata_json = value.metadataJson,
            credit_id = value.creditId,
        )
        queries.insertCreditIfAbsent(
            credit_id = value.creditId,
            media_uuid = value.mediaUuid,
            person_name = value.personName,
            role_type = value.roleType,
            character_name = value.characterName,
            provider = value.provider,
            external_id = value.externalId,
            profile_url = value.profileUrl,
            image_url = value.imageUrl,
            sort_order = value.sortOrder,
            metadata_json = value.metadataJson,
        )
    }

    internal fun upsertFileStreamInCurrentTransaction(value: JdcrDBMediaFileStream) {
        validate(value)
        queries.updateFileStream(
            stream_type = value.streamType,
            codec = value.codec,
            language = value.language,
            title = value.title,
            duration_ms = value.durationMs,
            bitrate = value.bitrate,
            channels = value.channels,
            sample_rate = value.sampleRate,
            media_width = value.mediaWidth,
            media_height = value.mediaHeight,
            frame_rate = value.frameRate,
            is_default = value.isDefault.asLong(),
            is_forced = value.isForced.asLong(),
            metadata_json = value.metadataJson,
            media_uuid = value.mediaUuid,
            stream_index = value.streamIndex,
        )
        queries.insertFileStreamIfAbsent(
            media_uuid = value.mediaUuid,
            stream_index = value.streamIndex,
            stream_type = value.streamType,
            codec = value.codec,
            language = value.language,
            title = value.title,
            duration_ms = value.durationMs,
            bitrate = value.bitrate,
            channels = value.channels,
            sample_rate = value.sampleRate,
            media_width = value.mediaWidth,
            media_height = value.mediaHeight,
            frame_rate = value.frameRate,
            is_default = value.isDefault.asLong(),
            is_forced = value.isForced.asLong(),
            metadata_json = value.metadataJson,
        )
    }

    internal fun deleteAllInCurrentTransaction(mediaUuid: String) {
        deleteChildListsInCurrentTransaction(mediaUuid)
        queries.deleteMetadataProfile(mediaUuid)
    }

    internal fun deleteChildListsInCurrentTransaction(mediaUuid: String) {
        queries.deleteFileStreams(mediaUuid)
        queries.deleteCreditsForMedia(mediaUuid)
        queries.deleteArtworkForMedia(mediaUuid)
        queries.deleteMetadataExtensionsForMedia(mediaUuid)
    }

    private fun validate(value: JdcrDBMediaMetadataProfile) {
        requireMediaUuid(value.mediaUuid)
        value.releaseYear?.let { require(it >= 0L) { "releaseYear cannot be negative" } }
        require(value.communityRating >= 0.0 && value.criticRating >= 0.0) {
            "ratings cannot be negative"
        }
        require(value.ratingCount >= 0L && value.runtimeMs >= 0L && value.updatedAt >= 0L) {
            "metadata values cannot be negative"
        }
        requireConfidence(value.confidence)
        listOf(
            value.alternateTitlesJson, value.spokenLanguagesJson, value.countriesJson,
            value.genresJson, value.tagsJson, value.keywordsJson, value.studiosJson,
            value.networksJson, value.directorsJson, value.writersJson, value.producersJson,
            value.castJson, value.lockedFieldsJson, value.extensionJson,
        ).forEach { it.requireStoredJson("metadata JSON") }
    }

    private fun validate(value: JdcrDBMediaMetadataExtension) {
        requireMediaUuid(value.mediaUuid)
        require(value.namespace.isNotBlank()) { "namespace cannot be blank" }
        require(value.schemaVersion > 0L) { "schemaVersion must be positive" }
        requireConfidence(value.confidence)
        value.payloadJson.requireStoredJson("payloadJson")
        require(value.updatedAt >= 0L) { "updatedAt cannot be negative" }
    }

    private fun validate(value: JdcrDBMediaArtwork) {
        require(value.artworkId.isNotBlank()) { "artworkId cannot be blank" }
        requireMediaUuid(value.mediaUuid)
        require(value.kind.isNotBlank()) { "artwork kind cannot be blank" }
        require(!value.remoteUrl.isNullOrBlank() || !value.localPath.isNullOrBlank()) {
            "artwork requires remoteUrl or localPath"
        }
        require(value.mediaWidth >= 0L && value.mediaHeight >= 0L && value.updatedAt >= 0L) {
            "artwork values cannot be negative"
        }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun validate(value: JdcrDBMediaCredit) {
        require(value.creditId.isNotBlank()) { "creditId cannot be blank" }
        requireMediaUuid(value.mediaUuid)
        require(value.personName.isNotBlank()) { "personName cannot be blank" }
        require(value.roleType.isNotBlank()) { "roleType cannot be blank" }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun validate(value: JdcrDBMediaFileStream) {
        requireMediaUuid(value.mediaUuid)
        require(value.streamIndex >= 0L) { "streamIndex cannot be negative" }
        require(value.streamType.isNotBlank()) { "streamType cannot be blank" }
        require(
            value.durationMs >= 0L && value.bitrate >= 0L && value.channels >= 0L &&
                value.sampleRate >= 0L && value.mediaWidth >= 0L && value.mediaHeight >= 0L &&
                value.frameRate >= 0.0
        ) { "file stream values cannot be negative" }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun Boolean.asLong() = if (this) 1L else 0L

    private val QUERY_BATCH_SIZE = 400
}
