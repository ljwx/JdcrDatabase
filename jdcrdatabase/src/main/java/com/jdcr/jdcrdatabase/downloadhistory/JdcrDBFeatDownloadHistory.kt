package com.jdcr.jdcrdatabase.downloadhistory

import android.net.Uri
import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import java.util.Locale
import tasksq.Download_history

object JdcrDBFeatDownloadHistory {
    private val queries by lazy { JdcrDatabaseHelper.db.downloadHistoryQueries }

    suspend fun upsert(record: JdcrDBDownloadHistory): Result<Unit> = runCatching {
        val pageHost = record.pageHost.ifBlank { extractPageHost(record.pageUrl) }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateExisting(
                source_url = record.sourceUrl,
                download_id = record.downloadId,
                task_type = record.taskType,
                task_group_id = record.taskGroupId,
                parent_download_id = record.parentDownloadId,
                task_origin = record.taskOrigin,
                page_url = record.pageUrl,
                page_host = pageHost,
                platform = record.platform,
                content_id = record.contentId,
                content_hash = record.contentHash,
                media_kind = record.mediaKind,
                title = record.title,
                creator_name = record.creatorName,
                thumbnail_url = record.thumbnailUrl,
                published_at = record.publishedAt,
                file_name = record.fileName,
                mime_type = record.mimeType,
                container_format = record.containerFormat,
                file_size = record.sizeBytes,
                duration_ms = record.durationMs,
                bitrate = record.bitrate,
                media_width = record.mediaWidth,
                media_height = record.mediaHeight,
                video_quality = record.videoQuality,
                video_codec = record.videoCodec,
                frame_rate = record.frameRate,
                audio_language = record.audioLanguage,
                audio_codec = record.audioCodec,
                local_uri = record.localUri,
                destination_uri = record.destinationUri,
                temporary_uri = record.temporaryUri,
                cache_key = record.cacheKey,
                resume_data = record.resumeData,
                deleted_at = record.deletedAt,
                request_method = record.requestMethod,
                request_headers = record.requestHeaders,
                response_code = record.responseCode,
                etag = record.etag,
                last_modified = record.lastModified,
                accept_ranges = if (record.acceptRanges) 1L else 0L,
                download_status = record.downloadStatus,
                downloaded_bytes = record.downloadedBytes,
                total_bytes = record.totalBytes,
                error_message = record.errorMessage,
                error_code = record.errorCode,
                error_type = record.errorType,
                retry_count = record.retryCount,
                download_count = record.downloadCount,
                last_attempt_at = record.lastAttemptAt,
                network_constraint = record.networkConstraint,
                allow_metered = if (record.allowMetered) 1L else 0L,
                requires_charging = if (record.requiresCharging) 1L else 0L,
                priority = record.priority,
                worker_id = record.workerId,
                state_reason = record.stateReason,
                last_completed_at = record.completedAt,
                queued_at = record.queuedAt,
                started_at = record.startedAt,
                paused_at = record.pausedAt,
                failed_at = record.failedAt,
                last_progress_at = record.lastProgressAt,
                updated_at = record.updatedAt,
                extra_data = record.extraData,
                source_key = record.sourceKey,
            )
            queries.insertIfAbsent(
                source_key = record.sourceKey,
                download_id = record.downloadId,
                task_type = record.taskType,
                task_group_id = record.taskGroupId,
                parent_download_id = record.parentDownloadId,
                task_origin = record.taskOrigin,
                source_url = record.sourceUrl,
                page_url = record.pageUrl,
                page_host = pageHost,
                platform = record.platform,
                content_id = record.contentId,
                content_hash = record.contentHash,
                media_kind = record.mediaKind,
                title = record.title,
                creator_name = record.creatorName,
                thumbnail_url = record.thumbnailUrl,
                published_at = record.publishedAt,
                file_name = record.fileName,
                mime_type = record.mimeType,
                container_format = record.containerFormat,
                file_size = record.sizeBytes,
                duration_ms = record.durationMs,
                bitrate = record.bitrate,
                media_width = record.mediaWidth,
                media_height = record.mediaHeight,
                video_quality = record.videoQuality,
                video_codec = record.videoCodec,
                frame_rate = record.frameRate,
                audio_language = record.audioLanguage,
                audio_codec = record.audioCodec,
                local_uri = record.localUri,
                destination_uri = record.destinationUri,
                temporary_uri = record.temporaryUri,
                cache_key = record.cacheKey,
                resume_data = record.resumeData,
                deleted_at = record.deletedAt,
                request_method = record.requestMethod,
                request_headers = record.requestHeaders,
                response_code = record.responseCode,
                etag = record.etag,
                last_modified = record.lastModified,
                accept_ranges = if (record.acceptRanges) 1L else 0L,
                download_status = record.downloadStatus,
                downloaded_bytes = record.downloadedBytes,
                total_bytes = record.totalBytes,
                error_message = record.errorMessage,
                error_code = record.errorCode,
                error_type = record.errorType,
                retry_count = record.retryCount,
                last_attempt_at = record.lastAttemptAt,
                network_constraint = record.networkConstraint,
                allow_metered = if (record.allowMetered) 1L else 0L,
                requires_charging = if (record.requiresCharging) 1L else 0L,
                priority = record.priority,
                worker_id = record.workerId,
                state_reason = record.stateReason,
                first_completed_at = record.firstCompletedAt,
                last_completed_at = record.completedAt,
                queued_at = record.queuedAt,
                started_at = record.startedAt,
                paused_at = record.pausedAt,
                failed_at = record.failedAt,
                last_progress_at = record.lastProgressAt,
                created_at = record.createdAt,
                updated_at = record.updatedAt,
                extra_data = record.extraData,
            )
        }
    }

    fun queryBySourceKey(sourceKey: String): Result<JdcrDBDownloadHistory?> = runCatching {
        queries.selectBySourceKey(sourceKey).executeAsOneOrNull()?.toModel()
    }

    fun queryByDownloadId(downloadId: String): Result<JdcrDBDownloadHistory?> = runCatching {
        queries.selectByDownloadId(downloadId).executeAsOneOrNull()?.toModel()
    }

    fun queryUnfinished(): Result<List<JdcrDBDownloadHistory>> = runCatching {
        queries.selectUnfinished().executeAsList().map(Download_history::toModel)
    }

    fun queryByContent(platform: String, contentId: String): Result<JdcrDBDownloadHistory?> = runCatching {
        queries.selectByContent(platform, contentId).executeAsOneOrNull()?.toModel()
    }

    fun queryByPageUrl(pageUrl: String): Result<JdcrDBDownloadHistory?> = runCatching {
        val normalized = pageUrl.trim()
        if (normalized.isBlank()) return@runCatching null
        queries.selectByPageUrl(normalized).executeAsOneOrNull()?.toModel()
            ?: queries.selectByPageUrl(normalized.trimEnd('/')).executeAsOneOrNull()?.toModel()
    }

    fun queryByExactTitle(title: String): Result<JdcrDBDownloadHistory?> = runCatching {
        val normalized = title.trim()
        if (normalized.isBlank()) return@runCatching null
        queries.selectByExactTitle(normalized).executeAsOneOrNull()?.toModel()
    }

    fun queryRecent(limit: Long, offset: Long): Result<List<JdcrDBDownloadHistory>> = runCatching {
        queries.selectRecent(limit, offset).executeAsList().map(Download_history::toModel)
    }

    fun queryByPageHost(
        pageHost: String,
        limit: Long,
        offset: Long,
    ): Result<List<JdcrDBDownloadHistory>> = runCatching {
        queries.selectByPageHost(
            pageHost = pageHost.lowercase(Locale.ROOT).trimEnd('.'),
            limit = limit,
            offset = offset,
        ).executeAsList().map(Download_history::toModel)
    }

    fun queryByDownloadStatus(
        downloadStatus: String,
        limit: Long,
        offset: Long,
    ): Result<List<JdcrDBDownloadHistory>> = runCatching {
        queries.selectByDownloadStatus(downloadStatus, limit, offset)
            .executeAsList()
            .map(Download_history::toModel)
    }

    fun queryLocalAvailable(
        limit: Long,
        offset: Long,
    ): Result<List<JdcrDBDownloadHistory>> = runCatching {
        queries.selectLocalAvailable(limit, offset)
            .executeAsList()
            .map(Download_history::toModel)
    }

    suspend fun updateDownloadProgress(
        sourceKey: String,
        downloadedBytes: Long,
        totalBytes: Long = 0,
        downloadStatus: String = "downloading",
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateDownloadProgress(
                downloadStatus = downloadStatus,
                downloadedBytes = downloadedBytes,
                totalBytes = totalBytes,
                updatedAt = updatedAt,
                sourceKey = sourceKey,
            )
        }
    }

    suspend fun markDownloadCompleted(
        sourceKey: String,
        downloadedBytes: Long,
        totalBytes: Long = downloadedBytes,
        completedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.markDownloadCompleted(
                downloadedBytes = downloadedBytes,
                totalBytes = totalBytes,
                completedAt = completedAt,
                sourceKey = sourceKey,
            )
        }
    }

    suspend fun markDownloadFailed(
        sourceKey: String,
        errorMessage: String,
        errorCode: String = "",
        errorType: String = "",
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.markDownloadFailed(
                errorMessage = errorMessage,
                errorCode = errorCode,
                errorType = errorType,
                updatedAt = updatedAt,
                sourceKey = sourceKey,
            )
        }
    }

    suspend fun retryDownload(
        sourceKey: String,
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.retryDownload(updatedAt = updatedAt, sourceKey = sourceKey)
        }
    }

    suspend fun markLocalDeleted(
        sourceKey: String,
        deletedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.markLocalDeleted(deletedAt = deletedAt, sourceKey = sourceKey)
        }
    }

    suspend fun restoreLocalFile(
        sourceKey: String,
        localUri: String,
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.restoreLocalFile(
                localUri = localUri,
                updatedAt = updatedAt,
                sourceKey = sourceKey,
            )
        }
    }

    suspend fun updateUploadStatus(
        sourceKey: String,
        uploadStatus: String,
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateUploadStatus(
                uploadStatus = uploadStatus,
                updatedAt = updatedAt,
                sourceKey = sourceKey,
            )
        }
    }

    suspend fun markUploaded(
        sourceKey: String,
        serverId: String,
        remoteUrl: String,
        uploadedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.markUploaded(serverId, remoteUrl, uploadedAt, sourceKey)
        }
    }
}

private fun Download_history.toModel() = JdcrDBDownloadHistory(
    sourceKey = source_key,
    downloadId = download_id,
    taskType = task_type,
    taskGroupId = task_group_id,
    parentDownloadId = parent_download_id,
    taskOrigin = task_origin,
    sourceUrl = source_url,
    mediaKind = media_kind,
    fileName = file_name,
    sizeBytes = file_size,
    completedAt = last_completed_at,
    pageUrl = page_url,
    pageHost = page_host,
    platform = platform,
    contentId = content_id,
    contentHash = content_hash,
    title = title,
    creatorName = creator_name,
    thumbnailUrl = thumbnail_url,
    publishedAt = published_at,
    mimeType = mime_type,
    containerFormat = container_format,
    durationMs = duration_ms,
    bitrate = bitrate,
    mediaWidth = media_width,
    mediaHeight = media_height,
    videoQuality = video_quality,
    videoCodec = video_codec,
    frameRate = frame_rate,
    audioLanguage = audio_language,
    audioCodec = audio_codec,
    localUri = local_uri,
    destinationUri = destination_uri,
    temporaryUri = temporary_uri,
    cacheKey = cache_key,
    resumeData = resume_data,
    deletedAt = deleted_at,
    serverId = server_id,
    remoteUrl = remote_url,
    uploadStatus = upload_status,
    uploadedAt = uploaded_at,
    requestMethod = request_method,
    requestHeaders = request_headers,
    responseCode = response_code,
    etag = etag,
    lastModified = last_modified,
    acceptRanges = accept_ranges != 0L,
    downloadStatus = download_status,
    downloadedBytes = downloaded_bytes,
    totalBytes = total_bytes,
    errorMessage = error_message,
    errorCode = error_code,
    errorType = error_type,
    retryCount = retry_count,
    downloadCount = download_count,
    lastAttemptAt = last_attempt_at,
    networkConstraint = network_constraint,
    allowMetered = allow_metered != 0L,
    requiresCharging = requires_charging != 0L,
    priority = priority,
    workerId = worker_id,
    stateReason = state_reason,
    firstCompletedAt = first_completed_at,
    queuedAt = queued_at,
    startedAt = started_at,
    pausedAt = paused_at,
    failedAt = failed_at,
    lastProgressAt = last_progress_at,
    createdAt = created_at,
    updatedAt = updated_at,
    extraData = extra_data,
)

private fun extractPageHost(pageUrl: String): String =
    runCatching {
        Uri.parse(pageUrl).host.orEmpty().lowercase(Locale.ROOT).trimEnd('.')
    }.getOrDefault("")
