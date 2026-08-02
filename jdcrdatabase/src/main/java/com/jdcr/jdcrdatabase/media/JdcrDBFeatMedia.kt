package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.exception.JdcrDBException
import tasksq.Media_list

object JdcrDBFeatMedia {
    private val queries by lazy { JdcrDatabaseHelper.db.mediaListQueries }

    enum class RoundMode {
        RESET_PLAY_COUNT,
        ACCUMULATE_TARGET
    }

    @Volatile
    private var roundMode = RoundMode.ACCUMULATE_TARGET

    data class RoundPickResult(
        val item: Media_list?,
        val usedRoundTarget: Long,
        val nextRoundTarget: Long,
        val strategyApplied: String
    )

    data class ScanSyncResult(
        val insertedCount: Int,
        val updatedCount: Int
    ) {
        val totalCount: Int
            get() = insertedCount + updatedCount
    }

    fun setRoundMode(mode: RoundMode) {
        this.roundMode = mode
    }

    suspend fun upsert(payload: JdcrDBDataMedia): Result<Unit> {
        // 单条写统一走写事务入口，避免未来并发策略分叉
        return runCatching {
            JdcrDatabaseHelper.withWriteTransaction {
                queries.updateMediaByUuid(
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
                    privacy = payload.privacy,
                    media_form = payload.mediaForm,
                    user_rating = payload.userRating,
                    rated_at = payload.ratedAt,
                    favorite_at = payload.favoriteAt,
                    last_played_at = payload.lastPlayedAt,
                    watch_progress_ms = payload.watchProgressMs,
                    recommend_enabled = payload.recommendEnabled,
                    series_id = payload.seriesId,
                    media_level = payload.mediaLevel,
                    actor = payload.actor,
                    publish_date = payload.publishDate,
                    product_company = payload.productCompany,
                    title = payload.title,
                    sub_title = payload.subTitle,
                    description = payload.description,
                    cover_path = payload.coverPath,
                    duration_ms = payload.durationMs,
                    media_width = payload.mediaWidth,
                    media_height = payload.mediaHeight,
                    media_rotation = payload.mediaRotation,
                    source_created_time = payload.sourceCreatedAt,
                    create_time = payload.createTime,
                    update_time = payload.updateTime,
                    author = payload.author,
                    status = payload.status,
                    play_count = payload.playCount,
                    like_count = payload.likeCount,
                    collect_count = payload.collectCount,
                    play_weight = payload.playWeight
                )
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
                    privacy = payload.privacy,
                    media_form = payload.mediaForm,
                    user_rating = payload.userRating,
                    rated_at = payload.ratedAt,
                    favorite_at = payload.favoriteAt,
                    last_played_at = payload.lastPlayedAt,
                    watch_progress_ms = payload.watchProgressMs,
                    recommend_enabled = payload.recommendEnabled,
                    series_id = payload.seriesId,
                    media_level = payload.mediaLevel,
                    actor = payload.actor,
                    publish_date = payload.publishDate,
                    product_company = payload.productCompany,
                    title = payload.title,
                    sub_title = payload.subTitle,
                    description = payload.description,
                    cover_path = payload.coverPath,
                    duration_ms = payload.durationMs,
                    media_width = payload.mediaWidth,
                    media_height = payload.mediaHeight,
                    media_rotation = payload.mediaRotation,
                    source_created_time = payload.sourceCreatedAt,
                    create_time = payload.createTime,
                    update_time = payload.updateTime,
                    author = payload.author,
                    status = payload.status,
                    play_count = payload.playCount,
                    like_count = payload.likeCount,
                    collect_count = payload.collectCount,
                    play_weight = payload.playWeight
                )
            }
        }
    }

    suspend fun upsertBatch(payloadList: List<JdcrDBDataMedia>): Result<Unit> {
        if (payloadList.isEmpty()) return Result.failure(JdcrDBException.DataEmpty)
        // 批量同步单事务提交：要么全成功，要么全回滚
        return runCatching {
            JdcrDatabaseHelper.withWriteTransaction {
                payloadList.forEach { payload ->
                    queries.updateMediaByUuid(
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
                        privacy = payload.privacy,
                        media_form = payload.mediaForm,
                        user_rating = payload.userRating,
                        rated_at = payload.ratedAt,
                        favorite_at = payload.favoriteAt,
                        last_played_at = payload.lastPlayedAt,
                        watch_progress_ms = payload.watchProgressMs,
                        recommend_enabled = payload.recommendEnabled,
                        series_id = payload.seriesId,
                        media_level = payload.mediaLevel,
                        actor = payload.actor,
                        publish_date = payload.publishDate,
                        product_company = payload.productCompany,
                        title = payload.title,
                        sub_title = payload.subTitle,
                        description = payload.description,
                        cover_path = payload.coverPath,
                        duration_ms = payload.durationMs,
                        media_width = payload.mediaWidth,
                        media_height = payload.mediaHeight,
                        media_rotation = payload.mediaRotation,
                        source_created_time = payload.sourceCreatedAt,
                        create_time = payload.createTime,
                        update_time = payload.updateTime,
                                            author = payload.author,
                        status = payload.status,
                        play_count = payload.playCount,
                        like_count = payload.likeCount,
                        collect_count = payload.collectCount,
                        play_weight = payload.playWeight
                    )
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
                        privacy = payload.privacy,
                        media_form = payload.mediaForm,
                        user_rating = payload.userRating,
                        rated_at = payload.ratedAt,
                        favorite_at = payload.favoriteAt,
                        last_played_at = payload.lastPlayedAt,
                        watch_progress_ms = payload.watchProgressMs,
                        recommend_enabled = payload.recommendEnabled,
                        series_id = payload.seriesId,
                        media_level = payload.mediaLevel,
                        actor = payload.actor,
                        publish_date = payload.publishDate,
                        product_company = payload.productCompany,
                        title = payload.title,
                        sub_title = payload.subTitle,
                        description = payload.description,
                        cover_path = payload.coverPath,
                        duration_ms = payload.durationMs,
                        media_width = payload.mediaWidth,
                        media_height = payload.mediaHeight,
                        media_rotation = payload.mediaRotation,
                        source_created_time = payload.sourceCreatedAt,
                        create_time = payload.createTime,
                        update_time = payload.updateTime,
                                            author = payload.author,
                        status = payload.status,
                        play_count = payload.playCount,
                        like_count = payload.likeCount,
                        collect_count = payload.collectCount,
                        play_weight = payload.playWeight
                    )
                }
            }
        }
    }

    /**
     * 将文件系统扫描结果按路径幂等同步到媒体表。
     *
     * 已存在的路径只会更新文件名、大小、后缀、MIME 等扫描字段，并恢复为有效状态；
     * 标签、标题、播放次数等业务数据会保留。整批数据在同一事务中提交。
     */
    suspend fun syncScannedFiles(
        payloadList: List<JdcrDBScannedFile>
    ): Result<ScanSyncResult> {
        if (payloadList.isEmpty()) return Result.success(ScanSyncResult(0, 0))

        return runCatching {
            validateScannedFiles(payloadList)
            JdcrDatabaseHelper.withWriteTransaction {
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
                        updatedCount++
                    } else {
                        val existingByUuid =
                            queries.selectByUuid(payload.uuid).executeAsOneOrNull()
                        check(existingByUuid == null) {
                            "媒体 UUID ${payload.uuid} 已绑定其他路径: ${existingByUuid?.file_path}"
                        }
                        insertScannedFile(payload)

                        val inserted = queries.selectByPath(payload.filePath)
                            .executeAsOneOrNull()
                        check(inserted?.uuid == payload.uuid) {
                            "媒体文件写入后校验失败: ${payload.filePath}"
                        }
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
            page_url = "",
            page_host = "",
            platform = "",
            content_id = "",
            download_id = "",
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
            create_time = payload.sourceCreatedAt,
            update_time = payload.scannedAt,
            author = null,
            status = 0L,
            play_count = 0L,
            like_count = 0L,
            collect_count = 0L,
            play_weight = 0L
        )
    }

    fun queryValid(limit: Long, offset: Long): Result<List<Media_list>> = runCatching {
        queries.selectAllValid(limit, offset).executeAsList()
    }

    fun queryByUuid(uuid: String): Result<Media_list?> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        queries.selectByUuid(uuid).executeAsOneOrNull()
    }

    fun queryByPath(filePath: String): Result<Media_list?> = runCatching {
        require(filePath.isNotBlank()) { "filePath 不能为空" }
        queries.selectByPath(filePath).executeAsOneOrNull()
    }

    fun queryByMediaType(mediaType: String, limit: Long, offset: Long): Result<List<Media_list>> = runCatching {
        require(mediaType.isNotBlank()) { "mediaType 不能为空" }
        require(limit > 0L) { "limit 必须大于 0" }
        require(offset >= 0L) { "offset 不能为负数" }
        queries.selectByMediaType(mediaType, limit, offset).executeAsList()
    }

    fun countValid(): Result<Long> = runCatching {
        queries.countAllValid().executeAsOne()
    }

    fun countByMediaType(mediaType: String): Result<Long> = runCatching {
        require(mediaType.isNotBlank()) { "mediaType 不能为空" }
        queries.countByMediaType(mediaType).executeAsOne()
    }





    fun queryBySourceFrom(sourceFrom: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectBySourceFrom(sourceFrom, limit, offset).executeAsList()
        }

    fun queryByPrivacy(privacy: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByPrivacy(privacy, limit, offset).executeAsList()
        }

    fun queryByMediaForm(mediaForm: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByMediaForm(mediaForm, limit, offset).executeAsList()
        }

    fun queryByPlatform(platform: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByPlatform(platform, limit, offset).executeAsList()
        }

    fun queryByPageHost(pageHost: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByPageHost(pageHost, limit, offset).executeAsList()
        }

    fun queryByMinRating(minRating: Double, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByMinRating(minRating, limit, offset).executeAsList()
        }

    suspend fun updateRating(
        uuid: String,
        userRating: Double,
        ratedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        require(userRating in 0.0..10.0) { "评分必须在 0~10" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateRating(userRating, ratedAt, uuid)
        }
    }

    suspend fun updatePrivacy(
        uuid: String,
        privacy: String,
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        require(privacy == JdcrMediaCatalog.Privacy.PUBLIC || privacy == JdcrMediaCatalog.Privacy.PRIVATE) {
            "privacy 仅支持 public/private"
        }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updatePrivacy(privacy, updatedAt, uuid)
        }
    }

    suspend fun updateMediaForm(
        uuid: String,
        mediaForm: String,
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        require(
            mediaForm.isEmpty() ||
                JdcrMediaCatalog.MediaForm.all.any { it.key == mediaForm }
        ) { "未收录的 media_form: $mediaForm" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateMediaForm(mediaForm, updatedAt, uuid)
        }
    }

    suspend fun updateWatchProgress(
        uuid: String,
        watchProgressMs: Long,
        playedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        require(watchProgressMs >= 0L) { "watchProgressMs 不能为负数" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateWatchProgress(watchProgressMs, playedAt, uuid)
        }
    }

    suspend fun markFavorite(
        uuid: String,
        favoriteAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.markFavorite(favoriteAt, uuid)
        }
    }

    suspend fun clearFavorite(
        uuid: String,
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.clearFavorite(updatedAt, uuid)
        }
    }

    suspend fun setRecommendEnabled(
        uuid: String,
        enabled: Boolean,
        updatedAt: Long = System.currentTimeMillis(),
    ): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.setRecommendEnabled(if (enabled) 1L else 0L, updatedAt, uuid)
        }
    }

    fun queryFavorites(limit: Long, offset: Long): Result<List<Media_list>> = runCatching {
        queries.selectFavorites(limit, offset).executeAsList()
    }

    fun queryUnfinished(limit: Long, offset: Long): Result<List<Media_list>> = runCatching {
        queries.selectUnfinished(limit, offset).executeAsList()
    }

    fun queryRecommendPool(limit: Long, offset: Long): Result<List<Media_list>> = runCatching {
        queries.selectRecommendPool(limit, offset).executeAsList()
    }

    fun queryBySeriesId(seriesId: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectBySeriesId(seriesId, limit, offset).executeAsList()
        }

    fun queryByMediaLevel(mediaLevel: Long, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByMediaLevel(mediaLevel, limit, offset).executeAsList()
        }


    fun queryRandomByRoundTarget(roundTarget: Long): Result<Media_list?> = runCatching {
        queries.selectRandomByRoundTarget(roundTarget = roundTarget).executeAsOneOrNull()
    }

    suspend fun increasePlayCount(
        uuid: String,
        updateTime: Long = System.currentTimeMillis()
    ): Result<Unit> {
        // 使用 SQL 原子自增，避免业务层先查后改导致并发覆盖
        return runCatching {
            JdcrDatabaseHelper.withWriteTransaction {
                queries.updatePlayCount(updateTime = updateTime, uuid = uuid)
            }
        }
    }

    suspend fun softDelete(
        uuid: String,
        updateTime: Long = System.currentTimeMillis()
    ): Result<Unit> {
        // 软删除仅改状态位，保留历史统计和可恢复能力
        return runCatching {
            JdcrDatabaseHelper.withWriteTransaction {
                queries.updateStatus(status = 1, updateTime = updateTime, uuid = uuid)
            }
        }
    }

    suspend fun restore(
        uuid: String,
        updateTime: Long = System.currentTimeMillis()
    ): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateStatus(status = 0, updateTime = updateTime, uuid = uuid)
        }
    }

    suspend fun hardDelete(uuid: String): Result<Unit> = runCatching {
        require(uuid.isNotBlank()) { "uuid 不能为空" }
        JdcrDatabaseHelper.withWriteTransaction {
            JdcrDatabaseHelper.db.mediaTagQueries.deleteByMedia(uuid)
            queries.deleteByUuid(uuid)
        }
    }

    suspend fun hardDeleteBatch(uuids: Collection<String>): Result<Int> = runCatching {
        val distinctUuids = uuids.distinct()
        require(distinctUuids.none(String::isBlank)) { "uuid 不能为空" }
        if (distinctUuids.isEmpty()) return@runCatching 0
        JdcrDatabaseHelper.withWriteTransaction {
            val tagQueries = JdcrDatabaseHelper.db.mediaTagQueries
            distinctUuids.forEach { uuid ->
                tagQueries.deleteByMedia(uuid)
                queries.deleteByUuid(uuid)
            }
            distinctUuids.size
        }
    }

    suspend fun pickRandomPlayable(roundTarget: Long): Result<RoundPickResult> {
        if (roundTarget < 1L) {
            return Result.failure(IllegalArgumentException("roundTarget 必须 >= 1"))
        }
        val modeSnapshot = roundMode
        return runCatching {
            JdcrDatabaseHelper.withWriteTransaction {
                val firstPick = queries.selectRandomByRoundTarget(roundTarget).executeAsOneOrNull()
                if (firstPick != null) {
                    return@withWriteTransaction RoundPickResult(
                        item = firstPick,
                        usedRoundTarget = roundTarget,
                        nextRoundTarget = roundTarget,
                        strategyApplied = "use_current_round"
                    )
                }

                when (modeSnapshot) {
                    RoundMode.RESET_PLAY_COUNT -> {
                        val now = System.currentTimeMillis()
                        // 当前轮次播完：重置所有有效媒体计数，重新从第一轮开始
                        queries.resetPlayCountForAllValid(updateTime = now)
                        val resetPick =
                            queries.selectRandomByRoundTarget(roundTarget = 1L).executeAsOneOrNull()
                        RoundPickResult(
                            item = resetPick,
                            usedRoundTarget = 1L,
                            nextRoundTarget = 1L,
                            strategyApplied = "reset_all_play_count"
                        )
                    }

                    RoundMode.ACCUMULATE_TARGET -> {
                        val nextRoundTarget = roundTarget + 1L
                        val nextRoundPick =
                            queries.selectRandomByRoundTarget(roundTarget = nextRoundTarget)
                                .executeAsOneOrNull()
                                ?: queries.selectRandomLeastPlayed().executeAsOneOrNull()
                        RoundPickResult(
                            item = nextRoundPick,
                            usedRoundTarget = nextRoundTarget,
                            nextRoundTarget = nextRoundTarget,
                            strategyApplied = "increase_round_target"
                        )
                    }
                }
            }
        }
    }

}
