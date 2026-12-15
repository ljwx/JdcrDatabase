package com.jdcr.jdcrdatabase.media

import tasksq.Media_artwork
import tasksq.Media_collection
import tasksq.Media_collection_item
import tasksq.Media_credit
import tasksq.Media_external_id
import tasksq.Media_file_profile
import tasksq.Media_file_stream
import tasksq.Media_fingerprint
import tasksq.Media_library
import tasksq.Media_list
import tasksq.Media_localization
import tasksq.Media_metadata_extension
import tasksq.Media_metadata_profile
import tasksq.Media_playback_history
import tasksq.Media_relation
import tasksq.Media_rendition
import tasksq.Media_sync_state
import tasksq.Media_timeline_marker
import tasksq.Media_user_state

internal fun JdcrDBDataMedia.toFileProfile() = JdcrDBMediaFileProfile(
    mediaUuid = uuid,
    rootId = rootId,
    relativePath = relativePath,
    identityName = identityName,
    identitySource = identitySource,
    identityUpdatedAt = identityUpdatedAt,
    sourceKey = sourceKey,
    sourceUrl = sourceUrl.ifBlank { pageUrl },
    creatorName = creatorName.ifBlank { author.orEmpty() },
    contentHash = contentHash,
    thumbnailUrl = thumbnailUrl,
    publishedAt = publishedAt,
    bitrate = bitrate,
    videoQuality = videoQuality,
    videoCodec = videoCodec,
    audioLanguage = audioLanguage,
    audioCodec = audioCodec,
    frameRate = frameRate,
    containerFormat = containerFormat,
    checksumSha256 = checksumSha256,
    extraData = extraData,
    extensionJson = profileExtensionJson,
    createdAt = createTime,
    updatedAt = updateTime,
)

internal fun JdcrDBScannedFile.toFileProfile() = JdcrDBMediaFileProfile(
    mediaUuid = uuid,
    rootId = rootId,
    relativePath = relativePath,
    sourceKey = sourceKey,
    sourceUrl = sourceUrl.ifBlank { pageUrl },
    creatorName = creatorName,
    contentHash = contentHash,
    thumbnailUrl = thumbnailUrl,
    publishedAt = publishedAt,
    bitrate = bitrate,
    videoQuality = videoQuality,
    videoCodec = videoCodec,
    audioLanguage = audioLanguage,
    audioCodec = audioCodec,
    frameRate = frameRate,
    containerFormat = containerFormat,
    checksumSha256 = checksumSha256,
    extraData = extraData,
    extensionJson = extensionJson,
    createdAt = scannedAt,
    updatedAt = scannedAt,
)

internal fun JdcrDBDataMedia.toUserState() = JdcrDBMediaUserState(
    mediaUuid = uuid,
    userScope = userScope,
    userRating = userRating,
    ratedAt = ratedAt,
    favoriteAt = favoriteAt,
    lastPlayedAt = lastPlayedAt,
    watchProgressMs = watchProgressMs,
    recommendEnabled = recommendEnabled != 0L,
    playCount = playCount,
    likeCount = likeCount,
    collectCount = collectCount,
    playWeight = playWeight.toDouble(),
    completedCount = completedCount,
    hiddenAt = hiddenAt,
    personalTagsJson = personalTagsJson,
    note = userNote,
    extensionJson = userStateExtensionJson,
    updatedAt = userStateUpdatedAt,
)

internal fun Media_list.toDataMedia(
    profile: JdcrDBMediaFileProfile? = null,
    state: JdcrDBMediaUserState? = null,
) = JdcrDBDataMedia(
    uuid = uuid,
    fileName = file_name,
    filePath = file_path,
    fileSize = file_size,
    fileSuffix = file_suffix,
    mimeType = mimetype,
    mediaType = media_type,
    sourceFrom = source_from,
    pageUrl = page_url,
    pageHost = page_host,
    platform = platform,
    contentId = content_id,
    downloadId = download_id,
    privacy = privacy,
    mediaForm = media_form,
    userRating = state?.userRating ?: user_rating,
    ratedAt = state?.ratedAt ?: rated_at,
    favoriteAt = state?.favoriteAt ?: favorite_at,
    lastPlayedAt = state?.lastPlayedAt ?: last_played_at,
    watchProgressMs = state?.watchProgressMs ?: watch_progress_ms,
    recommendEnabled = if (state?.recommendEnabled ?: (recommend_enabled != 0L)) 1L else 0L,
    seriesId = series_id,
    mediaLevel = media_level,
    actor = actor,
    publishDate = publish_date,
    productCompany = product_company,
    title = title,
    subTitle = sub_title,
    description = description,
    coverPath = cover_path,
    durationMs = duration_ms,
    mediaWidth = media_width,
    mediaHeight = media_height,
    mediaRotation = media_rotation,
    sourceCreatedAt = source_created_time,
    createTime = create_time,
    updateTime = update_time,
    author = author,
    status = status,
    playCount = state?.playCount ?: play_count,
    likeCount = state?.likeCount ?: like_count,
    collectCount = state?.collectCount ?: collect_count,
    playWeight = (state?.playWeight ?: play_weight.toDouble()).toLong(),
    rootId = profile?.rootId.orEmpty(),
    relativePath = profile?.relativePath.orEmpty(),
    identityName = profile?.identityName.orEmpty(),
    identitySource = profile?.identitySource.orEmpty(),
    identityUpdatedAt = profile?.identityUpdatedAt ?: 0L,
    sourceKey = profile?.sourceKey.orEmpty(),
    sourceUrl = profile?.sourceUrl.orEmpty(),
    creatorName = profile?.creatorName.orEmpty(),
    contentHash = profile?.contentHash.orEmpty(),
    thumbnailUrl = profile?.thumbnailUrl.orEmpty(),
    publishedAt = profile?.publishedAt ?: 0L,
    bitrate = profile?.bitrate ?: 0L,
    videoQuality = profile?.videoQuality.orEmpty(),
    videoCodec = profile?.videoCodec.orEmpty(),
    audioLanguage = profile?.audioLanguage.orEmpty(),
    audioCodec = profile?.audioCodec.orEmpty(),
    frameRate = profile?.frameRate ?: 0.0,
    containerFormat = profile?.containerFormat.orEmpty(),
    checksumSha256 = profile?.checksumSha256.orEmpty(),
    extraData = profile?.extraData,
    profileExtensionJson = profile?.extensionJson ?: "{}",
    userScope = state?.userScope ?: JdcrMediaUserScope.LOCAL,
    completedCount = state?.completedCount ?: 0L,
    hiddenAt = state?.hiddenAt ?: 0L,
    personalTagsJson = state?.personalTagsJson ?: "[]",
    userNote = state?.note,
    userStateExtensionJson = state?.extensionJson ?: "{}",
    userStateUpdatedAt = state?.updatedAt ?: update_time,
)

internal fun Media_file_profile.toModel() = JdcrDBMediaFileProfile(
    mediaUuid = media_uuid,
    rootId = root_id,
    relativePath = relative_path,
    identityName = identity_name,
    identitySource = identity_source,
    identityUpdatedAt = identity_updated_at,
    sourceKey = source_key,
    sourceUrl = source_url,
    creatorName = creator_name,
    contentHash = content_hash,
    thumbnailUrl = thumbnail_url,
    publishedAt = published_at,
    bitrate = bitrate,
    videoQuality = video_quality,
    videoCodec = video_codec,
    audioLanguage = audio_language,
    audioCodec = audio_codec,
    frameRate = frame_rate,
    containerFormat = container_format,
    checksumSha256 = checksum_sha256,
    extraData = extra_data,
    extensionJson = extension_json,
    createdAt = created_at,
    updatedAt = updated_at,
)

internal fun Media_user_state.toModel() = JdcrDBMediaUserState(
    mediaUuid = media_uuid,
    userScope = user_scope,
    userRating = user_rating,
    ratedAt = rated_at,
    favoriteAt = favorite_at,
    lastPlayedAt = last_played_at,
    watchProgressMs = watch_progress_ms,
    recommendEnabled = recommend_enabled != 0L,
    playCount = play_count,
    likeCount = like_count,
    collectCount = collect_count,
    playWeight = play_weight,
    completedCount = completed_count,
    hiddenAt = hidden_at,
    personalTagsJson = personal_tags_json,
    note = note,
    extensionJson = extension_json,
    updatedAt = updated_at,
)

internal fun Media_external_id.toModel() = JdcrDBMediaExternalId(
    mediaUuid = media_uuid,
    provider = provider,
    idType = id_type,
    externalId = external_id,
    canonicalUrl = canonical_url,
    confidence = confidence,
    metadataJson = metadata_json,
    updatedAt = updated_at,
)

internal fun Media_fingerprint.toModel() = JdcrDBMediaFingerprint(
    mediaUuid = media_uuid,
    fingerprintType = fingerprint_type,
    algorithm = algorithm,
    algorithmVersion = algorithm_version,
    fingerprintValue = fingerprint_value,
    sampleSizeBytes = sample_size_bytes,
    confidence = confidence,
    metadataJson = metadata_json,
    createdAt = created_at,
)

internal fun Media_relation.toModel() = JdcrDBMediaRelation(
    sourceMediaUuid = source_media_uuid,
    targetMediaUuid = target_media_uuid,
    relationType = relation_type,
    confidence = confidence,
    source = source,
    metadataJson = metadata_json,
    createdAt = created_at,
)

internal fun Media_metadata_profile.toModel() = JdcrDBMediaMetadataProfile(
    mediaUuid = media_uuid,
    originalTitle = original_title,
    sortTitle = sort_title,
    alternateTitlesJson = alternate_titles_json,
    releaseDate = release_date,
    releaseYear = release_year,
    endDate = end_date,
    originalLanguage = original_language,
    spokenLanguagesJson = spoken_languages_json,
    countriesJson = countries_json,
    genresJson = genres_json,
    tagsJson = tags_json,
    keywordsJson = keywords_json,
    plot = plot,
    tagline = tagline,
    certification = certification,
    communityRating = community_rating,
    ratingCount = rating_count,
    criticRating = critic_rating,
    runtimeMs = runtime_ms,
    edition = edition,
    productionStatus = production_status,
    studiosJson = studios_json,
    networksJson = networks_json,
    directorsJson = directors_json,
    writersJson = writers_json,
    producersJson = producers_json,
    castJson = cast_json,
    album = album,
    albumArtist = album_artist,
    composer = composer,
    lyricist = lyricist,
    discNumber = disc_number,
    trackNumber = track_number,
    seasonNumber = season_number,
    episodeNumber = episode_number,
    absoluteEpisodeNumber = absolute_episode_number,
    airedOrder = aired_order,
    displayOrder = display_order,
    metadataSource = metadata_source,
    metadataLanguage = metadata_language,
    confidence = confidence,
    lockedFieldsJson = locked_fields_json,
    extensionJson = extension_json,
    updatedAt = updated_at,
)

internal fun Media_metadata_extension.toModel() = JdcrDBMediaMetadataExtension(
    mediaUuid = media_uuid,
    namespace = namespace,
    schemaVersion = schema_version,
    source = source,
    confidence = confidence,
    payloadJson = payload_json,
    updatedAt = updated_at,
)

internal fun Media_artwork.toModel() = JdcrDBMediaArtwork(
    artworkId = artwork_id,
    mediaUuid = media_uuid,
    kind = kind,
    source = source,
    remoteUrl = remote_url,
    localPath = local_path,
    language = language,
    mediaWidth = media_width,
    mediaHeight = media_height,
    score = score,
    sortOrder = sort_order,
    metadataJson = metadata_json,
    updatedAt = updated_at,
)

internal fun Media_credit.toModel() = JdcrDBMediaCredit(
    creditId = credit_id,
    mediaUuid = media_uuid,
    personName = person_name,
    roleType = role_type,
    characterName = character_name,
    provider = provider,
    externalId = external_id,
    profileUrl = profile_url,
    imageUrl = image_url,
    sortOrder = sort_order,
    metadataJson = metadata_json,
)

internal fun Media_file_stream.toModel() = JdcrDBMediaFileStream(
    mediaUuid = media_uuid,
    streamIndex = stream_index,
    streamType = stream_type,
    codec = codec,
    language = language,
    title = title,
    durationMs = duration_ms,
    bitrate = bitrate,
    channels = channels,
    sampleRate = sample_rate,
    mediaWidth = media_width,
    mediaHeight = media_height,
    frameRate = frame_rate,
    isDefault = is_default != 0L,
    isForced = is_forced != 0L,
    metadataJson = metadata_json,
)

internal fun Media_collection.toModel() = JdcrDBMediaCollection(
    collectionId = collection_id,
    ownerScope = owner_scope,
    kind = kind,
    title = title,
    sortTitle = sort_title,
    originalTitle = original_title,
    releaseYear = release_year,
    provider = provider,
    externalId = external_id,
    coverUrl = cover_url,
    metadataJson = metadata_json,
    createdAt = created_at,
    updatedAt = updated_at,
)

internal fun Media_collection_item.toModel() = JdcrDBMediaCollectionItem(
    collectionId = collection_id,
    mediaUuid = media_uuid,
    role = role,
    seasonNumber = season_number,
    episodeNumber = episode_number,
    discNumber = disc_number,
    trackNumber = track_number,
    sortOrder = sort_order,
    metadataJson = metadata_json,
)

internal fun Media_library.toModel() = JdcrDBMediaLibrary(
    libraryId = library_id,
    ownerScope = owner_scope,
    libraryType = library_type,
    displayName = display_name,
    rootUri = root_uri,
    volumeId = volume_id,
    accessMode = access_mode,
    scanPolicyJson = scan_policy_json,
    metadataJson = metadata_json,
    createdAt = created_at,
    updatedAt = updated_at,
)

internal fun Media_rendition.toModel() = JdcrDBMediaRendition(
    renditionId = rendition_id,
    mediaUuid = media_uuid,
    uri = uri,
    storageScope = storage_scope,
    mimeType = mime_type,
    containerFormat = container_format,
    fileSize = file_size,
    durationMs = duration_ms,
    bitrate = bitrate,
    mediaWidth = media_width,
    mediaHeight = media_height,
    frameRate = frame_rate,
    videoCodec = video_codec,
    audioCodec = audio_codec,
    qualityLabel = quality_label,
    audioLanguage = audio_language,
    isOriginal = is_original != 0L,
    isDownloadable = is_downloadable != 0L,
    isAvailable = is_available != 0L,
    checksumSha256 = checksum_sha256,
    drmScheme = drm_scheme,
    extensionJson = extension_json,
    createdAt = created_at,
    updatedAt = updated_at,
)

internal fun Media_localization.toModel() = JdcrDBMediaLocalization(
    mediaUuid = media_uuid,
    locale = locale,
    source = source,
    title = title,
    subtitle = subtitle,
    sortTitle = sort_title,
    description = description,
    tagline = tagline,
    priority = priority,
    metadataJson = metadata_json,
    updatedAt = updated_at,
)

internal fun Media_timeline_marker.toModel() = JdcrDBMediaTimelineMarker(
    markerId = marker_id,
    mediaUuid = media_uuid,
    ownerScope = owner_scope,
    markerType = marker_type,
    startMs = start_ms,
    endMs = end_ms,
    title = title,
    description = description,
    imageUri = image_uri,
    sortOrder = sort_order,
    metadataJson = metadata_json,
    createdAt = created_at,
    updatedAt = updated_at,
)

internal fun Media_sync_state.toModel() = JdcrDBMediaSyncState(
    mediaUuid = media_uuid,
    targetScope = target_scope,
    syncStatus = sync_status,
    remoteId = remote_id,
    remoteRevision = remote_revision,
    contentVersion = content_version,
    lastSyncedAt = last_synced_at,
    dirtySince = dirty_since,
    errorCode = error_code,
    errorMessage = error_message,
    metadataJson = metadata_json,
    updatedAt = updated_at,
)

internal fun Media_playback_history.toModel() = JdcrDBMediaPlaybackHistory(
    historyId = history_id,
    mediaUuid = media_uuid,
    userScope = user_scope,
    startedAt = started_at,
    lastEventAt = last_event_at,
    endedAt = ended_at,
    startPositionMs = start_position_ms,
    endPositionMs = end_position_ms,
    watchedDurationMs = watched_duration_ms,
    mediaDurationMs = media_duration_ms,
    playbackSpeed = playback_speed,
    completed = completed != 0L,
    deviceId = device_id,
    clientId = client_id,
    contextType = context_type,
    contextId = context_id,
    sourceUri = source_uri,
    stopReason = stop_reason,
    extensionJson = extension_json,
    deletedAt = deleted_at,
    createdAt = created_at,
    updatedAt = updated_at,
)

internal fun requireMediaUuid(value: String) {
    require(value.isNotBlank()) { "mediaUuid cannot be blank" }
}

internal fun requireScope(value: String) {
    require(value.isNotBlank()) { "userScope cannot be blank" }
}

internal fun requireConfidence(value: Double) {
    require(value in 0.0..1.0) { "confidence must be between 0 and 1" }
}

internal fun requirePaging(limit: Long, offset: Long) {
    require(limit > 0L) { "limit must be greater than 0" }
    require(offset >= 0L) { "offset cannot be negative" }
}

internal fun String.requireStoredJson(field: String) {
    require(isNotBlank()) { "$field cannot be blank; use {} or []" }
}
