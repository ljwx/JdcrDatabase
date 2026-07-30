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
                deleted_at = record.deletedAt,
                download_status = record.downloadStatus,
                downloaded_bytes = record.downloadedBytes,
                error_message = record.errorMessage,
                retry_count = record.retryCount,
                last_completed_at = record.completedAt,
                updated_at = record.updatedAt,
                extra_data = record.extraData,
                source_key = record.sourceKey,
            )
            queries.insertIfAbsent(
                source_key = record.sourceKey,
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
                deleted_at = record.deletedAt,
                download_status = record.downloadStatus,
                downloaded_bytes = record.downloadedBytes,
                error_message = record.errorMessage,
                retry_count = record.retryCount,
                first_completed_at = record.firstCompletedAt,
                last_completed_at = record.completedAt,
                created_at = record.createdAt,
                updated_at = record.updatedAt,
                extra_data = record.extraData,
            )
        }
    }

    fun queryBySourceKey(sourceKey: String): Result<JdcrDBDownloadHistory?> = runCatching {
        queries.selectBySourceKey(sourceKey).executeAsOneOrNull()?.toModel()
    }

    fun queryByContent(platform: String, contentId: String): Result<JdcrDBDownloadHistory?> = runCatching {
        queries.selectByContent(platform, contentId).executeAsOneOrNull()?.toModel()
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
        downloadStatus: String = "downloading",
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateDownloadProgress(
                downloadStatus = downloadStatus,
                downloadedBytes = downloadedBytes,
                updatedAt = updatedAt,
                sourceKey = sourceKey,
            )
        }
    }

    suspend fun markDownloadCompleted(
        sourceKey: String,
        downloadedBytes: Long,
        completedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.markDownloadCompleted(
                downloadedBytes = downloadedBytes,
                completedAt = completedAt,
                sourceKey = sourceKey,
            )
        }
    }

    suspend fun markDownloadFailed(
        sourceKey: String,
        errorMessage: String,
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.markDownloadFailed(
                errorMessage = errorMessage,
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
    deletedAt = deleted_at,
    serverId = server_id,
    remoteUrl = remote_url,
    uploadStatus = upload_status,
    uploadedAt = uploaded_at,
    downloadStatus = download_status,
    downloadedBytes = downloaded_bytes,
    errorMessage = error_message,
    retryCount = retry_count,
    downloadCount = download_count,
    firstCompletedAt = first_completed_at,
    createdAt = created_at,
    updatedAt = updated_at,
    extraData = extra_data,
)

private fun extractPageHost(pageUrl: String): String =
    runCatching {
        Uri.parse(pageUrl).host.orEmpty().lowercase(Locale.ROOT).trimEnd('.')
    }.getOrDefault("")
