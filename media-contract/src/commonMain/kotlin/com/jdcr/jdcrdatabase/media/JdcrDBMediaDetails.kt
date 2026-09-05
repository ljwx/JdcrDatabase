package com.jdcr.jdcrdatabase.media

import kotlinx.serialization.Serializable

@Serializable
data class JdcrDBMediaFileProfile(
    val mediaUuid: String,
    val rootId: String = "",
    val relativePath: String = "",
    val identityName: String = "",
    val identitySource: String = "",
    val identityUpdatedAt: Long = 0L,
    val sourceKey: String = "",
    val sourceUrl: String = "",
    val creatorName: String = "",
    val contentHash: String = "",
    val thumbnailUrl: String = "",
    val publishedAt: Long = 0L,
    val bitrate: Long = 0L,
    val videoQuality: String = "",
    val videoCodec: String = "",
    val audioLanguage: String = "",
    val audioCodec: String = "",
    val frameRate: Double = 0.0,
    val containerFormat: String = "",
    val checksumSha256: String = "",
    val extraData: String? = null,
    val extensionJson: String = "{}",
    val createdAt: Long = 0L,
    val updatedAt: Long = createdAt,
)

@Serializable
data class JdcrDBMediaUserState(
    val mediaUuid: String,
    val userScope: String = JdcrMediaUserScope.LOCAL,
    val userRating: Double = 0.0,
    val ratedAt: Long = 0L,
    val favoriteAt: Long = 0L,
    val lastPlayedAt: Long = 0L,
    val watchProgressMs: Long = 0L,
    val recommendEnabled: Boolean = true,
    val playCount: Long = 0L,
    val likeCount: Long = 0L,
    val collectCount: Long = 0L,
    val playWeight: Double = 0.0,
    val completedCount: Long = 0L,
    val hiddenAt: Long = 0L,
    val personalTagsJson: String = "[]",
    val note: String? = null,
    val extensionJson: String = "{}",
    val updatedAt: Long = 0L,
)

@Serializable
data class JdcrDBMediaUserStatePatch(
    val userRating: Double? = null,
    val ratedAt: Long? = null,
    val favoriteAt: Long? = null,
    val lastPlayedAt: Long? = null,
    val watchProgressMs: Long? = null,
    val recommendEnabled: Boolean? = null,
    val playCount: Long? = null,
    val likeCount: Long? = null,
    val collectCount: Long? = null,
    val playWeight: Double? = null,
    val completedCount: Long? = null,
    val hiddenAt: Long? = null,
    val personalTagsJson: String? = null,
    val note: String? = null,
    val clearNote: Boolean = false,
    val extensionJson: String? = null,
    val updatedAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaExternalId(
    val mediaUuid: String,
    val provider: String,
    val idType: String = "primary",
    val externalId: String,
    val canonicalUrl: String? = null,
    val confidence: Double = 1.0,
    val metadataJson: String = "{}",
    val updatedAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaFingerprint(
    val mediaUuid: String,
    val fingerprintType: String,
    val algorithm: String,
    val algorithmVersion: String = "",
    val fingerprintValue: String,
    val sampleSizeBytes: Long = 0L,
    val confidence: Double = 1.0,
    val metadataJson: String = "{}",
    val createdAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaRelation(
    val sourceMediaUuid: String,
    val targetMediaUuid: String,
    val relationType: String,
    val confidence: Double = 1.0,
    val source: String = "",
    val metadataJson: String = "{}",
    val createdAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaMetadataProfile(
    val mediaUuid: String,
    val originalTitle: String? = null,
    val sortTitle: String? = null,
    val alternateTitlesJson: String = "[]",
    val releaseDate: String? = null,
    val releaseYear: Long? = null,
    val endDate: String? = null,
    val originalLanguage: String? = null,
    val spokenLanguagesJson: String = "[]",
    val countriesJson: String = "[]",
    val genresJson: String = "[]",
    val tagsJson: String = "[]",
    val keywordsJson: String = "[]",
    val plot: String? = null,
    val tagline: String? = null,
    val certification: String? = null,
    val communityRating: Double = 0.0,
    val ratingCount: Long = 0L,
    val criticRating: Double = 0.0,
    val runtimeMs: Long = 0L,
    val edition: String? = null,
    val productionStatus: String? = null,
    val studiosJson: String = "[]",
    val networksJson: String = "[]",
    val directorsJson: String = "[]",
    val writersJson: String = "[]",
    val producersJson: String = "[]",
    val castJson: String = "[]",
    val album: String? = null,
    val albumArtist: String? = null,
    val composer: String? = null,
    val lyricist: String? = null,
    val discNumber: Long? = null,
    val trackNumber: Long? = null,
    val seasonNumber: Long? = null,
    val episodeNumber: Long? = null,
    val absoluteEpisodeNumber: Long? = null,
    val airedOrder: Long? = null,
    val displayOrder: String? = null,
    val metadataSource: String = "",
    val metadataLanguage: String? = null,
    val confidence: Double = 0.0,
    val lockedFieldsJson: String = "[]",
    val extensionJson: String = "{}",
    val updatedAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaMetadataExtension(
    val mediaUuid: String,
    val namespace: String,
    val schemaVersion: Long = 1L,
    val source: String = "",
    val confidence: Double = 0.0,
    val payloadJson: String = "{}",
    val updatedAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaArtwork(
    val artworkId: String,
    val mediaUuid: String,
    val kind: String,
    val source: String = "",
    val remoteUrl: String? = null,
    val localPath: String? = null,
    val language: String? = null,
    val mediaWidth: Long = 0L,
    val mediaHeight: Long = 0L,
    val score: Double = 0.0,
    val sortOrder: Long = 0L,
    val metadataJson: String = "{}",
    val updatedAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaCredit(
    val creditId: String,
    val mediaUuid: String,
    val personName: String,
    val roleType: String,
    val characterName: String? = null,
    val provider: String? = null,
    val externalId: String? = null,
    val profileUrl: String? = null,
    val imageUrl: String? = null,
    val sortOrder: Long = 0L,
    val metadataJson: String = "{}",
)

@Serializable
data class JdcrDBMediaFileStream(
    val mediaUuid: String,
    val streamIndex: Long,
    val streamType: String,
    val codec: String = "",
    val language: String? = null,
    val title: String? = null,
    val durationMs: Long = 0L,
    val bitrate: Long = 0L,
    val channels: Long = 0L,
    val sampleRate: Long = 0L,
    val mediaWidth: Long = 0L,
    val mediaHeight: Long = 0L,
    val frameRate: Double = 0.0,
    val isDefault: Boolean = false,
    val isForced: Boolean = false,
    val metadataJson: String = "{}",
)

@Serializable
data class JdcrDBMediaCollection(
    val collectionId: String,
    val ownerScope: String = "",
    val kind: String,
    val title: String,
    val sortTitle: String? = null,
    val originalTitle: String? = null,
    val releaseYear: Long? = null,
    val provider: String? = null,
    val externalId: String? = null,
    val coverUrl: String? = null,
    val metadataJson: String = "{}",
    val createdAt: Long = currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

@Serializable
data class JdcrDBMediaCollectionItem(
    val collectionId: String,
    val mediaUuid: String,
    val role: String = "item",
    val seasonNumber: Long? = null,
    val episodeNumber: Long? = null,
    val discNumber: Long? = null,
    val trackNumber: Long? = null,
    val sortOrder: Long = 0L,
    val metadataJson: String = "{}",
)

@Serializable
data class JdcrDBMediaLibrary(
    val libraryId: String,
    val ownerScope: String = "",
    val libraryType: String,
    val displayName: String,
    val rootUri: String,
    val volumeId: String = "",
    val accessMode: String = "read_write",
    val scanPolicyJson: String = "{}",
    val metadataJson: String = "{}",
    val createdAt: Long = currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

@Serializable
data class JdcrDBMediaRendition(
    val renditionId: String,
    val mediaUuid: String,
    val uri: String,
    val storageScope: String = "",
    val mimeType: String = "",
    val containerFormat: String = "",
    val fileSize: Long = 0L,
    val durationMs: Long = 0L,
    val bitrate: Long = 0L,
    val mediaWidth: Long = 0L,
    val mediaHeight: Long = 0L,
    val frameRate: Double = 0.0,
    val videoCodec: String = "",
    val audioCodec: String = "",
    val qualityLabel: String = "",
    val audioLanguage: String = "",
    val isOriginal: Boolean = false,
    val isDownloadable: Boolean = true,
    val isAvailable: Boolean = true,
    val checksumSha256: String = "",
    val drmScheme: String = "",
    val extensionJson: String = "{}",
    val createdAt: Long = currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

@Serializable
data class JdcrDBMediaLocalization(
    val mediaUuid: String,
    val locale: String,
    val source: String = "",
    val title: String? = null,
    val subtitle: String? = null,
    val sortTitle: String? = null,
    val description: String? = null,
    val tagline: String? = null,
    val priority: Long = 0L,
    val metadataJson: String = "{}",
    val updatedAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaTimelineMarker(
    val markerId: String,
    val mediaUuid: String,
    val ownerScope: String = "",
    val markerType: String,
    val startMs: Long,
    val endMs: Long = startMs,
    val title: String? = null,
    val description: String? = null,
    val imageUri: String? = null,
    val sortOrder: Long = 0L,
    val metadataJson: String = "{}",
    val createdAt: Long = currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

@Serializable
data class JdcrDBMediaSyncState(
    val mediaUuid: String,
    val targetScope: String,
    val syncStatus: String = JdcrMediaSyncStatus.PENDING,
    val remoteId: String = "",
    val remoteRevision: String = "",
    val contentVersion: String = "",
    val lastSyncedAt: Long = 0L,
    val dirtySince: Long = 0L,
    val errorCode: String = "",
    val errorMessage: String = "",
    val metadataJson: String = "{}",
    val updatedAt: Long = currentTimeMillis(),
)

@Serializable
data class JdcrDBMediaBasicDetails(
    val fileProfile: JdcrDBMediaFileProfile? = null,
    val userState: JdcrDBMediaUserState? = null,
    val metadataProfile: JdcrDBMediaMetadataProfile? = null,
)

@Serializable
data class JdcrDBMediaDetails(
    val mediaUuid: String,
    val fileProfile: JdcrDBMediaFileProfile? = null,
    val userState: JdcrDBMediaUserState? = null,
    val userStates: List<JdcrDBMediaUserState> = emptyList(),
    val metadataProfile: JdcrDBMediaMetadataProfile? = null,
    val tags: List<JdcrDBMediaTag> = emptyList(),
    val externalIds: List<JdcrDBMediaExternalId> = emptyList(),
    val fingerprints: List<JdcrDBMediaFingerprint> = emptyList(),
    val relations: List<JdcrDBMediaRelation> = emptyList(),
    val extensions: List<JdcrDBMediaMetadataExtension> = emptyList(),
    val artwork: List<JdcrDBMediaArtwork> = emptyList(),
    val credits: List<JdcrDBMediaCredit> = emptyList(),
    val fileStreams: List<JdcrDBMediaFileStream> = emptyList(),
    val collections: List<JdcrDBMediaCollection> = emptyList(),
    val collectionItems: List<JdcrDBMediaCollectionItem> = emptyList(),
    val renditions: List<JdcrDBMediaRendition> = emptyList(),
    val localizations: List<JdcrDBMediaLocalization> = emptyList(),
    val timelineMarkers: List<JdcrDBMediaTimelineMarker> = emptyList(),
    val syncStates: List<JdcrDBMediaSyncState> = emptyList(),
)

@Serializable
data class JdcrDBMediaWriteBundle(
    val media: JdcrDBDataMedia,
    val details: JdcrDBMediaDetails = JdcrDBMediaDetails(media.uuid),
    val replaceChildLists: Boolean = true,
    val timelineMarkerScopesToReplace: Set<String> = emptySet(),
)

@Serializable
data class JdcrDBMediaSnapshotRecord(
    val rowCursor: Long,
    val media: JdcrDBDataMedia,
    val details: JdcrDBMediaDetails,
)

@Serializable
data class JdcrDBMediaSnapshotPage(
    val formatVersion: Int = JdcrMediaSnapshotFormat.CURRENT_VERSION,
    val records: List<JdcrDBMediaSnapshotRecord>,
    val nextCursor: Long?,
)

@Serializable
data class JdcrDBMediaSnapshotManifest(
    val formatVersion: Int = JdcrMediaSnapshotFormat.CURRENT_VERSION,
    val createdAt: Long = currentTimeMillis(),
    val mediaCount: Long,
    val playbackHistoryCount: Long,
    val maxMediaCursor: Long,
    val maxPlaybackHistoryCursor: Long,
    val selectedUserScope: String = JdcrMediaUserScope.LOCAL,
    val userScopes: List<String> = emptyList(),
    val libraries: List<JdcrDBMediaLibrary> = emptyList(),
)

@Serializable
data class JdcrDBMediaPlaybackHistory(
    val historyId: String,
    val mediaUuid: String,
    val userScope: String = JdcrMediaUserScope.LOCAL,
    val startedAt: Long = 0L,
    val lastEventAt: Long = startedAt,
    val endedAt: Long = 0L,
    val startPositionMs: Long = 0L,
    val endPositionMs: Long = startPositionMs,
    val watchedDurationMs: Long = 0L,
    val mediaDurationMs: Long = 0L,
    val playbackSpeed: Double = 1.0,
    val completed: Boolean = false,
    val deviceId: String = "",
    val clientId: String = "",
    val contextType: String = "",
    val contextId: String = "",
    val sourceUri: String = "",
    val stopReason: String = "",
    val extensionJson: String = "{}",
    val deletedAt: Long = 0L,
    val createdAt: Long = startedAt,
    val updatedAt: Long = lastEventAt,
)

@Serializable
data class JdcrDBMediaPlaybackWrite(
    val history: JdcrDBMediaPlaybackHistory,
    val userStatePatch: JdcrDBMediaUserStatePatch? = null,
)

@Serializable
data class JdcrDBMediaPlaybackSnapshotRecord(
    val rowCursor: Long,
    val history: JdcrDBMediaPlaybackHistory,
)

@Serializable
data class JdcrDBMediaPlaybackSnapshotPage(
    val formatVersion: Int = JdcrMediaSnapshotFormat.CURRENT_VERSION,
    val records: List<JdcrDBMediaPlaybackSnapshotRecord>,
    val nextCursor: Long?,
)

object JdcrMediaSnapshotFormat {
    const val CURRENT_VERSION = 1
}

@Serializable
data class JdcrDBMediaSearchQuery(
    val keyword: String,
    val field: String = JdcrMediaSearchField.ANY,
    val mediaType: String = "",
    val rootId: String = "",
    val limit: Long = 100L,
    val offset: Long = 0L,
)

object JdcrMediaSearchField {
    const val ANY = "any"
    const val FILE_NAME = "file_name"
    const val FILE_PATH = "file_path"
    const val IDENTITY = "identity"
    const val SOURCE_URL = "source_url"
    const val TITLE = "title"
    const val CREATOR = "creator"
    const val EXTERNAL_ID = "external_id"

    val all = setOf(ANY, FILE_NAME, FILE_PATH, IDENTITY, SOURCE_URL, TITLE, CREATOR, EXTERNAL_ID)
}

object JdcrMediaUserScope {
    const val LOCAL = "local"
}

object JdcrMediaFingerprintType {
    const val CONTENT = "content"
    const val FILE = "file"
    const val VIDEO = "video"
    const val AUDIO = "audio"
    const val PERCEPTUAL_IMAGE = "perceptual_image"
}

object JdcrMediaRelationType {
    const val DUPLICATE = "duplicate"
    const val EQUIVALENT = "equivalent"
    const val VERSION_OF = "version_of"
    const val PART_OF = "part_of"
    const val NEXT = "next"
    const val PREVIOUS = "previous"
}

object JdcrMediaCollectionKind {
    const val SERIES = "series"
    const val SEASON = "season"
    const val MOVIE_SET = "movie_set"
    const val ALBUM = "album"
    const val PLAYLIST = "playlist"
}

object JdcrMediaLibraryType {
    const val LOCAL = "local"
    const val REMOVABLE = "removable"
    const val NAS = "nas"
    const val CLOUD = "cloud"
    const val WEB = "web"
}

object JdcrMediaTimelineMarkerType {
    const val CHAPTER = "chapter"
    const val INTRO = "intro"
    const val CREDITS = "credits"
    const val BOOKMARK = "bookmark"
    const val NOTE = "note"
}

object JdcrMediaSyncStatus {
    const val PENDING = "pending"
    const val SYNCING = "syncing"
    const val SYNCED = "synced"
    const val CONFLICT = "conflict"
    const val FAILED = "failed"
}
