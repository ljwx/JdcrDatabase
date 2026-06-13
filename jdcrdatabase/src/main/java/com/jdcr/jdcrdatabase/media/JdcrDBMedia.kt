package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import tasksq.Media_list

object JdcrDBMedia {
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

    suspend fun upsert(payload: JdcrDBMediaData) {
        // 单条写统一走写事务入口，避免未来并发策略分叉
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

    suspend fun upsertBatch(payloadList: List<JdcrDBMediaData>) {
        if (payloadList.isEmpty()) return
        // 批量同步单事务提交：要么全成功，要么全回滚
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

    fun queryValid(limit: Long, offset: Long) = queries.selectAllValid(limit, offset).executeAsList()

    fun queryByCategory(category: String, limit: Long, offset: Long) =
        queries.selectByCategory(category, limit, offset).executeAsList()

    fun queryByTagRoot(tagRoot: String, limit: Long, offset: Long) =
        queries.selectByTagRoot(tagRoot, limit, offset).executeAsList()

    fun queryByTagMain(tagMain: String, limit: Long, offset: Long) =
        queries.selectByTagMain(tagMain, limit, offset).executeAsList()

    fun queryByTagSub(tagSub: String, limit: Long, offset: Long) =
        queries.selectByTagSub(tagSub, limit, offset).executeAsList()

    fun queryBySourceFrom(sourceFrom: String, limit: Long, offset: Long) =
        queries.selectBySourceFrom(sourceFrom, limit, offset).executeAsList()

    fun queryByMediaLevel(mediaLevel: Long, limit: Long, offset: Long) =
        queries.selectByMediaLevel(mediaLevel, limit, offset).executeAsList()

    fun queryByTagMainSourceLevel(
        tagMain: String,
        sourceFrom: String,
        mediaLevel: Long,
        limit: Long,
        offset: Long
    ) = queries.selectByTagMainSourceLevel(
        tagMain = tagMain,
        sourceFrom = sourceFrom,
        mediaLevel = mediaLevel,
        limit = limit,
        offset = offset
    ).executeAsList()

    fun queryRandomByRoundTarget(roundTarget: Long): Media_list? {
        return queries.selectRandomByRoundTarget(roundTarget = roundTarget).executeAsOneOrNull()
    }

    suspend fun increasePlayCount(uuid: String, updateTime: Long = System.currentTimeMillis()) {
        // 使用 SQL 原子自增，避免业务层先查后改导致并发覆盖
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updatePlayCount(updateTime = updateTime, uuid = uuid)
        }
    }

    suspend fun softDelete(uuid: String, updateTime: Long = System.currentTimeMillis()) {
        // 软删除仅改状态位，保留历史统计和可恢复能力
        JdcrDatabaseHelper.withWriteTransaction {
            queries.updateStatus(status = 1, updateTime = updateTime, uuid = uuid)
        }
    }

    suspend fun pickRandomPlayable(roundTarget: Long): RoundPickResult {
        require(roundTarget >= 1L) { "roundTarget 必须 >= 1" }
        val modeSnapshot = roundMode
        return JdcrDatabaseHelper.withWriteTransaction {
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
                    val resetPick = queries.selectRandomByRoundTarget(roundTarget = 1L).executeAsOneOrNull()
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
                        queries.selectRandomByRoundTarget(roundTarget = nextRoundTarget).executeAsOneOrNull()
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
