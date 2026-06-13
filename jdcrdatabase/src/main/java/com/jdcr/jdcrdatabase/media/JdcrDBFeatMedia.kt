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
                    media_level = payload.mediaLevel,
                    actor = payload.actor,
                    publish_date = payload.publishDate,
                    product_company = payload.productCompany,
                    title = payload.title,
                    sub_title = payload.subTitle,
                    description = payload.description,
                    cover_path = payload.coverPath,
                    duration_ms = payload.durationMs,
                    create_time = payload.createTime,
                    update_time = payload.updateTime,
                    category = payload.category,
                    category_child = payload.categoryChild,
                    tag_root = payload.tagRoot,
                    tag_main = payload.tagMain,
                    tag_sub = payload.tagSub,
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
                    media_level = payload.mediaLevel,
                    actor = payload.actor,
                    publish_date = payload.publishDate,
                    product_company = payload.productCompany,
                    title = payload.title,
                    sub_title = payload.subTitle,
                    description = payload.description,
                    cover_path = payload.coverPath,
                    duration_ms = payload.durationMs,
                    create_time = payload.createTime,
                    update_time = payload.updateTime,
                    category = payload.category,
                    category_child = payload.categoryChild,
                    tag_root = payload.tagRoot,
                    tag_main = payload.tagMain,
                    tag_sub = payload.tagSub,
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
                        media_level = payload.mediaLevel,
                        actor = payload.actor,
                        publish_date = payload.publishDate,
                        product_company = payload.productCompany,
                        title = payload.title,
                        sub_title = payload.subTitle,
                        description = payload.description,
                        cover_path = payload.coverPath,
                        duration_ms = payload.durationMs,
                        create_time = payload.createTime,
                        update_time = payload.updateTime,
                        category = payload.category,
                        category_child = payload.categoryChild,
                        tag_root = payload.tagRoot,
                        tag_main = payload.tagMain,
                        tag_sub = payload.tagSub,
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
                        media_level = payload.mediaLevel,
                        actor = payload.actor,
                        publish_date = payload.publishDate,
                        product_company = payload.productCompany,
                        title = payload.title,
                        sub_title = payload.subTitle,
                        description = payload.description,
                        cover_path = payload.coverPath,
                        duration_ms = payload.durationMs,
                        create_time = payload.createTime,
                        update_time = payload.updateTime,
                        category = payload.category,
                        category_child = payload.categoryChild,
                        tag_root = payload.tagRoot,
                        tag_main = payload.tagMain,
                        tag_sub = payload.tagSub,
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

    fun queryValid(limit: Long, offset: Long): Result<List<Media_list>> = runCatching {
        queries.selectAllValid(limit, offset).executeAsList()
    }

    fun queryByCategory(category: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByCategory(category, limit, offset).executeAsList()
        }

    fun queryByTagRoot(tagRoot: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByTagRoot(tagRoot, limit, offset).executeAsList()
        }

    fun queryByTagMain(tagMain: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByTagMain(tagMain, limit, offset).executeAsList()
        }

    fun queryByTagSub(tagSub: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByTagSub(tagSub, limit, offset).executeAsList()
        }

    fun queryBySourceFrom(sourceFrom: String, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectBySourceFrom(sourceFrom, limit, offset).executeAsList()
        }

    fun queryByMediaLevel(mediaLevel: Long, limit: Long, offset: Long): Result<List<Media_list>> =
        runCatching {
            queries.selectByMediaLevel(mediaLevel, limit, offset).executeAsList()
        }

    fun queryByTagMainSourceLevel(
        tagMain: String,
        sourceFrom: String,
        mediaLevel: Long,
        limit: Long,
        offset: Long
    ): Result<List<Media_list>> = runCatching {
        queries.selectByTagMainSourceLevel(
            tagMain = tagMain,
            sourceFrom = sourceFrom,
            mediaLevel = mediaLevel,
            limit = limit,
            offset = offset
        ).executeAsList()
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
