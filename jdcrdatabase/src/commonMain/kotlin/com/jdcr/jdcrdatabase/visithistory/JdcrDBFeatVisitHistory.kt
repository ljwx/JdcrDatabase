package com.jdcr.jdcrdatabase.visithistory

import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.defaultStore
import com.jdcr.jdcrdatabase.nowMillis
import tasksq.Visit_history

open class JdcrDBFeatVisitHistory internal constructor(private val store: JdcrStore) {
    companion object : JdcrDBFeatVisitHistory(defaultStore) {
        @kotlin.jvm.JvmField
        val INSTANCE: JdcrDBFeatVisitHistory = this
    }

    private val queries get() = store.db.visitHistoryQueries

    suspend fun upsert(record: JdcrDBVisitHistory): Result<Unit> = store.result {
        store.withWriteTransaction {
            queries.updateExisting(
                record_key = record.recordKey,
                visit_type = record.visitType,
                target_type = record.targetType,
                target_id = record.targetId,
                target_uri = record.targetUri,
                app_route = record.appRoute,
                app_feature = record.appFeature,
                app_module = record.appModule,
                source_uri = record.sourceUri,
                referrer_uri = record.referrerUri,
                parent_id = record.parentId,
                entry_method = record.entryMethod,
                navigation_action = record.navigationAction,
                scheme = record.scheme,
                host = record.host,
                path = record.path,
                platform = record.platform,
                content_type = record.contentType,
                content_id = record.contentId,
                title = record.title,
                subtitle = record.subtitle,
                description = record.description,
                creator_name = record.creatorName,
                thumbnail_uri = record.thumbnailUri,
                session_id = record.sessionId,
                user_id = record.userId,
                account_id = record.accountId,
                device_id = record.deviceId,
                visit_status = record.visitStatus,
                status_code = record.statusCode,
                error_message = record.errorMessage,
                last_visited_at = record.lastVisitedAt,
                ended_at = record.endedAt,
                duration_ms = record.durationMs,
                updated_at = record.updatedAt,
                extra_data = record.extraData,
            )
            queries.insertIfAbsent(
                record_key = record.recordKey,
                visit_type = record.visitType,
                target_type = record.targetType,
                target_id = record.targetId,
                target_uri = record.targetUri,
                app_route = record.appRoute,
                app_feature = record.appFeature,
                app_module = record.appModule,
                source_uri = record.sourceUri,
                referrer_uri = record.referrerUri,
                parent_id = record.parentId,
                entry_method = record.entryMethod,
                navigation_action = record.navigationAction,
                scheme = record.scheme,
                host = record.host,
                path = record.path,
                platform = record.platform,
                content_type = record.contentType,
                content_id = record.contentId,
                title = record.title,
                subtitle = record.subtitle,
                description = record.description,
                creator_name = record.creatorName,
                thumbnail_uri = record.thumbnailUri,
                session_id = record.sessionId,
                user_id = record.userId,
                account_id = record.accountId,
                device_id = record.deviceId,
                visit_status = record.visitStatus,
                status_code = record.statusCode,
                error_message = record.errorMessage,
                first_visited_at = record.firstVisitedAt,
                last_visited_at = record.lastVisitedAt,
                ended_at = record.endedAt,
                duration_ms = record.durationMs,
                created_at = record.createdAt,
                updated_at = record.updatedAt,
                extra_data = record.extraData,
            )
        }
    }

    fun queryRecent(limit: Long, offset: Long): Result<List<JdcrDBVisitHistory>> = store.result {
        queries.selectRecent(limit, offset).executeAsList().map(Visit_history::toModel)
    }

    fun queryByVisitType(
        visitType: String,
        limit: Long,
        offset: Long,
    ): Result<List<JdcrDBVisitHistory>> = store.result {
        queries.selectByVisitType(visitType, limit, offset).executeAsList().map(Visit_history::toModel)
    }

    fun searchByTitle(
        keyword: String,
        visitType: String = "",
        limit: Long,
        offset: Long,
    ): Result<List<JdcrDBVisitHistory>> = store.result {
        queries.searchByTitle(visitType, keyword, limit, offset).executeAsList().map(Visit_history::toModel)
    }

    suspend fun markEnded(
        recordKey: String,
        additionalDurationMs: Long,
        endedAt: Long = nowMillis(),
    ): Result<Unit> = store.result {
        store.withWriteTransaction {
            queries.markEnded(endedAt, additionalDurationMs, recordKey)
        }
    }

    suspend fun clearByVisitType(visitType: String): Result<Unit> = store.result {
        store.withWriteTransaction { queries.clearByVisitType(visitType) }
    }

    suspend fun clearAll(): Result<Unit> = store.result {
        store.withWriteTransaction { queries.clearAll() }
    }

    suspend fun prune(maxRecords: Long): Result<Unit> = store.result {
        store.withWriteTransaction { queries.deleteRecordsOverLimit(maxRecords) }
    }
}

private fun Visit_history.toModel() = JdcrDBVisitHistory(
    recordKey = record_key,
    visitType = visit_type,
    targetType = target_type,
    targetId = target_id,
    targetUri = target_uri,
    appRoute = app_route,
    appFeature = app_feature,
    appModule = app_module,
    sourceUri = source_uri,
    referrerUri = referrer_uri,
    parentId = parent_id,
    entryMethod = entry_method,
    navigationAction = navigation_action,
    scheme = scheme,
    host = host,
    path = path,
    platform = platform,
    contentType = content_type,
    contentId = content_id,
    title = title,
    subtitle = subtitle,
    description = description,
    creatorName = creator_name,
    thumbnailUri = thumbnail_uri,
    sessionId = session_id,
    userId = user_id,
    accountId = account_id,
    deviceId = device_id,
    visitStatus = visit_status,
    statusCode = status_code,
    errorMessage = error_message,
    firstVisitedAt = first_visited_at,
    lastVisitedAt = last_visited_at,
    endedAt = ended_at,
    durationMs = duration_ms,
    visitCount = visit_count,
    deletedAt = deleted_at,
    createdAt = created_at,
    updatedAt = updated_at,
    extraData = extra_data,
)
