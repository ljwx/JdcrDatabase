package com.jdcr.jdcrdatabase.downloadhistory

import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import tasksq.Download_history

object JdcrDBFeatDownloadHistory {
    private val queries by lazy { JdcrDatabaseHelper.db.downloadHistoryQueries }

    suspend fun upsert(record: JdcrDBDownloadHistory): Result<Unit> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateExisting(
                source_url = record.sourceUrl,
                page_url = record.pageUrl,
                platform = record.platform,
                content_id = record.contentId,
                content_hash = record.contentHash,
                media_kind = record.mediaKind,
                title = record.title,
                file_name = record.fileName,
                mime_type = record.mimeType,
                file_size = record.sizeBytes,
                duration_ms = record.durationMs,
                media_width = record.mediaWidth,
                media_height = record.mediaHeight,
                video_quality = record.videoQuality,
                audio_language = record.audioLanguage,
                local_uri = record.localUri,
                last_completed_at = record.completedAt,
                updated_at = record.updatedAt,
                extra_data = record.extraData,
                source_key = record.sourceKey,
            )
            queries.insertIfAbsent(
                source_key = record.sourceKey,
                source_url = record.sourceUrl,
                page_url = record.pageUrl,
                platform = record.platform,
                content_id = record.contentId,
                content_hash = record.contentHash,
                media_kind = record.mediaKind,
                title = record.title,
                file_name = record.fileName,
                mime_type = record.mimeType,
                file_size = record.sizeBytes,
                duration_ms = record.durationMs,
                media_width = record.mediaWidth,
                media_height = record.mediaHeight,
                video_quality = record.videoQuality,
                audio_language = record.audioLanguage,
                local_uri = record.localUri,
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
    platform = platform,
    contentId = content_id,
    contentHash = content_hash,
    title = title,
    mimeType = mime_type,
    durationMs = duration_ms,
    mediaWidth = media_width,
    mediaHeight = media_height,
    videoQuality = video_quality,
    audioLanguage = audio_language,
    localUri = local_uri,
    serverId = server_id,
    remoteUrl = remote_url,
    uploadStatus = upload_status,
    uploadedAt = uploaded_at,
    downloadCount = download_count,
    firstCompletedAt = first_completed_at,
    createdAt = created_at,
    updatedAt = updated_at,
    extraData = extra_data,
)
