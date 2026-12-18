package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMedia.ScanSyncResult

/** 一次扫描只开一个写事务，主表、文件详情和用户状态一起提交。 */
internal class MediaScanSync(private val store: JdcrStore) {
    private val queries get() = store.db.mediaListQueries

    suspend fun sync(
        payloadList: List<JdcrDBScannedFile>
    ): Result<ScanSyncResult> {
        if (payloadList.isEmpty()) return Result.success(ScanSyncResult(0, 0))

        return store.result {
            validateScannedFiles(payloadList)
            store.withWriteTransaction {
                var insertedCount = 0
                var updatedCount = 0

                payloadList.forEach { payload ->
                    val existingByPath =
                        queries.selectByPath(payload.filePath).executeAsOneOrNull()
                    if (existingByPath != null) {
                        queries.updateScannedFileByPath(
                            fileName = payload.fileName,
                            fileSize = payload.fileSize,
                            fileSuffix = payload.fileSuffix,
                            mimeType = payload.mimeType,
                            mediaType = payload.mediaType,
                            sourceFrom = payload.sourceFrom,
                            durationMs = payload.durationMs,
                            mediaWidth = payload.mediaWidth,
                            mediaHeight = payload.mediaHeight,
                            mediaRotation = payload.mediaRotation,
                            sourceCreatedTime = payload.sourceCreatedAt,
                            updateTime = payload.scannedAt,
                            filePath = payload.filePath
                        )
                        store.mediaProfile.mergeScannedInCurrentTransaction(
                            payload.copy(uuid = existingByPath.uuid).toFileProfile(),
                        )
                        updatedCount++
                    } else {
                        val existingByUuid =
                            queries.selectByUuid(payload.uuid).executeAsOneOrNull()
                        check(existingByUuid == null) {
                            "媒体 UUID ${payload.uuid} 已绑定其他路径: ${existingByUuid?.file_path}"
                        }
                        insertScannedFile(payload)
                        store.mediaProfile.mergeScannedInCurrentTransaction(payload.toFileProfile())
                        store.mediaUserState.syncFromLegacyInCurrentTransaction(payload.uuid)
                        insertedCount++
                    }
                }

                ScanSyncResult(
                    insertedCount = insertedCount,
                    updatedCount = updatedCount
                )
            }
        }
    }

    private fun validateScannedFiles(payloadList: List<JdcrDBScannedFile>) {
        payloadList.forEachIndexed { index, payload ->
            require(payload.uuid.isNotBlank()) { "第 ${index + 1} 条媒体数据的 uuid 不能为空" }
            require(payload.fileName.isNotBlank()) { "第 ${index + 1} 条媒体数据的 fileName 不能为空" }
            require(payload.filePath.isNotBlank()) { "第 ${index + 1} 条媒体数据的 filePath 不能为空" }
            require(payload.fileSize >= 0L) { "媒体文件大小不能为负数: ${payload.filePath}" }
            require(payload.mimeType.isNotBlank()) { "媒体 MIME 类型不能为空: ${payload.filePath}" }
            require(payload.sourceFrom.isNotBlank()) { "媒体来源不能为空: ${payload.filePath}" }
            require(payload.durationMs >= 0L) { "媒体时长不能为负数: ${payload.filePath}" }
            require(payload.mediaWidth >= 0L) { "媒体宽度不能为负数: ${payload.filePath}" }
            require(payload.mediaHeight >= 0L) { "媒体高度不能为负数: ${payload.filePath}" }
            require(payload.mediaRotation in 0L..359L) { "媒体旋转角度必须在 0..359: ${payload.filePath}" }
            require(payload.sourceCreatedAt >= 0L) { "媒体原始创建时间不能为负数: ${payload.filePath}" }
            require(payload.scannedAt >= 0L) { "媒体扫描时间不能为负数: ${payload.filePath}" }
        }

        val duplicatePath = payloadList.groupingBy { it.filePath }
            .eachCount()
            .entries
            .firstOrNull { it.value > 1 }
            ?.key
        require(duplicatePath == null) { "同一批数据中存在重复文件路径: $duplicatePath" }

        val duplicateUuid = payloadList.groupingBy { it.uuid }
            .eachCount()
            .entries
            .firstOrNull { it.value > 1 }
            ?.key
        require(duplicateUuid == null) { "同一批数据中存在重复 UUID: $duplicateUuid" }
    }

    private fun insertScannedFile(payload: JdcrDBScannedFile) {
        queries.insertMediaIfAbsent(
            uuid = payload.uuid,
            file_name = payload.fileName,
            file_path = payload.filePath,
            file_size = payload.fileSize,
            file_suffix = payload.fileSuffix,
            mimetype = payload.mimeType,
            media_type = payload.mediaType,
            source_from = payload.sourceFrom,
            page_url = payload.pageUrl,
            page_host = payload.pageHost,
            platform = payload.platform,
            content_id = payload.contentId,
            download_id = payload.downloadId,
            privacy = JdcrMediaCatalog.Privacy.PUBLIC,
            media_form = "",
            user_rating = 0.0,
            rated_at = 0L,
            favorite_at = 0L,
            last_played_at = 0L,
            watch_progress_ms = 0L,
            recommend_enabled = 1L,
            series_id = "",
            media_level = 0L,
            actor = null,
            publish_date = null,
            product_company = null,
            title = null,
            sub_title = null,
            description = null,
            cover_path = null,
            duration_ms = payload.durationMs,
            media_width = payload.mediaWidth,
            media_height = payload.mediaHeight,
            media_rotation = payload.mediaRotation,
            source_created_time = payload.sourceCreatedAt,
            create_time = payload.scannedAt,
            update_time = payload.scannedAt,
            author = null,
            status = 0L,
            play_count = 0L,
            like_count = 0L,
            collect_count = 0L,
            play_weight = 0L
        )
    }
}
