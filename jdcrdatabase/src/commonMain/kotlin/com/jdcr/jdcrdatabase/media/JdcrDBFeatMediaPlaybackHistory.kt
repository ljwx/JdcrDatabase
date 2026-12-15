package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.defaultStore
import com.jdcr.jdcrdatabase.nowMillis

open class JdcrDBFeatMediaPlaybackHistory internal constructor(private val store: JdcrStore) {
    companion object : JdcrDBFeatMediaPlaybackHistory(defaultStore) {
        @kotlin.jvm.JvmField
        val INSTANCE: JdcrDBFeatMediaPlaybackHistory = this
    }

    private val queries get() = store.db.mediaPlaybackHistoryQueries

    suspend fun upsert(history: JdcrDBMediaPlaybackHistory): Result<Unit> = store.result {
        validate(history)
        store.withWriteTransaction { upsertInCurrentTransaction(history) }
    }

    /** Atomically stores one playback session and an explicit resume-state patch. */
    suspend fun upsert(write: JdcrDBMediaPlaybackWrite): Result<JdcrDBMediaUserState?> = store.result {
        validate(write.history)
        store.withWriteTransaction {
            upsertInCurrentTransaction(write.history)
            write.userStatePatch?.let {
                store.mediaUserState.patchInCurrentTransaction(
                    mediaUuid = write.history.mediaUuid,
                    userScope = write.history.userScope,
                    patch = it,
                )
            }
        }
    }

    fun query(historyId: String): Result<JdcrDBMediaPlaybackHistory?> = store.result {
        require(historyId.isNotBlank()) { "historyId cannot be blank" }
        queries.selectPlaybackHistory(historyId).executeAsOneOrNull()?.toModel()
    }

    fun queryRecent(
        userScope: String = JdcrMediaUserScope.LOCAL,
        mediaType: String = "",
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaPlaybackHistory>> = store.result {
        requireScope(userScope)
        requirePaging(limit, offset)
        queries.selectRecentPlaybackHistory(userScope, mediaType.trim(), limit, offset)
            .executeAsList()
            .map { it.toModel() }
    }

    fun queryForMedia(
        mediaUuid: String,
        userScope: String = JdcrMediaUserScope.LOCAL,
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaPlaybackHistory>> = store.result {
        requireMediaUuid(mediaUuid)
        requireScope(userScope)
        requirePaging(limit, offset)
        queries.selectPlaybackHistoryForMedia(userScope, mediaUuid, limit, offset)
            .executeAsList()
            .map { it.toModel() }
    }

    fun queryActive(
        userScope: String = JdcrMediaUserScope.LOCAL,
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaPlaybackHistory>> = store.result {
        requireScope(userScope)
        requirePaging(limit, offset)
        queries.selectActivePlaybackHistory(userScope, limit, offset)
            .executeAsList()
            .map { it.toModel() }
    }

    fun count(userScope: String = JdcrMediaUserScope.LOCAL): Result<Long> = store.result {
        requireScope(userScope)
        queries.countPlaybackHistory(userScope).executeAsOne()
    }

    suspend fun softDelete(
        historyId: String,
        deletedAt: Long = nowMillis(),
    ): Result<Unit> = store.result {
        require(historyId.isNotBlank()) { "historyId cannot be blank" }
        require(deletedAt >= 0L) { "deletedAt cannot be negative" }
        store.withWriteTransaction {
            queries.softDeletePlaybackHistory(deletedAt, historyId)
        }
    }

    suspend fun clear(
        userScope: String = JdcrMediaUserScope.LOCAL,
        deletedAt: Long = nowMillis(),
    ): Result<Unit> = store.result {
        requireScope(userScope)
        require(deletedAt >= 0L) { "deletedAt cannot be negative" }
        store.withWriteTransaction {
            queries.clearPlaybackHistory(deletedAt, userScope)
        }
    }

    suspend fun deleteBefore(
        beforeTimestamp: Long,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<Unit> = store.result {
        requireScope(userScope)
        require(beforeTimestamp >= 0L) { "beforeTimestamp cannot be negative" }
        store.withWriteTransaction {
            queries.deletePlaybackHistoryBefore(userScope, beforeTimestamp)
        }
    }

    internal fun upsertInCurrentTransaction(value: JdcrDBMediaPlaybackHistory) {
        validate(value)
        queries.updatePlaybackHistory(
            user_scope = value.userScope,
            media_uuid = value.mediaUuid,
            started_at = value.startedAt,
            last_event_at = value.lastEventAt,
            ended_at = value.endedAt,
            start_position_ms = value.startPositionMs,
            end_position_ms = value.endPositionMs,
            watched_duration_ms = value.watchedDurationMs,
            media_duration_ms = value.mediaDurationMs,
            playback_speed = value.playbackSpeed,
            completed = value.completed.asLong(),
            device_id = value.deviceId,
            client_id = value.clientId,
            context_type = value.contextType,
            context_id = value.contextId,
            source_uri = value.sourceUri,
            stop_reason = value.stopReason,
            extension_json = value.extensionJson,
            deleted_at = value.deletedAt,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
            history_id = value.historyId,
        )
        queries.insertPlaybackHistoryIfAbsent(
            history_id = value.historyId,
            user_scope = value.userScope,
            media_uuid = value.mediaUuid,
            started_at = value.startedAt,
            last_event_at = value.lastEventAt,
            ended_at = value.endedAt,
            start_position_ms = value.startPositionMs,
            end_position_ms = value.endPositionMs,
            watched_duration_ms = value.watchedDurationMs,
            media_duration_ms = value.mediaDurationMs,
            playback_speed = value.playbackSpeed,
            completed = value.completed.asLong(),
            device_id = value.deviceId,
            client_id = value.clientId,
            context_type = value.contextType,
            context_id = value.contextId,
            source_uri = value.sourceUri,
            stop_reason = value.stopReason,
            extension_json = value.extensionJson,
            deleted_at = value.deletedAt,
            created_at = value.createdAt,
            updated_at = value.updatedAt,
        )
    }

    internal fun deleteForMediaInCurrentTransaction(mediaUuid: String) {
        queries.deletePlaybackHistoryForMedia(mediaUuid)
    }

    private fun validate(value: JdcrDBMediaPlaybackHistory) {
        require(value.historyId.isNotBlank()) { "historyId cannot be blank" }
        requireMediaUuid(value.mediaUuid)
        requireScope(value.userScope)
        require(
            value.startedAt >= 0L && value.lastEventAt >= 0L && value.endedAt >= 0L &&
                value.startPositionMs >= 0L && value.endPositionMs >= 0L &&
                value.watchedDurationMs >= 0L && value.mediaDurationMs >= 0L &&
                value.deletedAt >= 0L && value.createdAt >= 0L && value.updatedAt >= 0L
        ) { "playback history values cannot be negative" }
        require(value.playbackSpeed > 0.0) { "playbackSpeed must be positive" }
        require(value.endedAt == 0L || value.endedAt >= value.startedAt) {
            "endedAt cannot be before startedAt"
        }
        value.extensionJson.requireStoredJson("extensionJson")
    }

    private fun Boolean.asLong() = if (this) 1L else 0L
}
