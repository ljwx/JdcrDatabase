package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.dbResult
import tasksq.Media_list

object JdcrDBFeatMediaUserState {
    private val queries by lazy { JdcrDatabaseHelper.db.mediaUserStateQueries }

    suspend fun upsert(state: JdcrDBMediaUserState): Result<Unit> = dbResult {
        validate(state)
        JdcrDatabaseHelper.withWriteTransaction { upsertInCurrentTransaction(state) }
    }

    suspend fun patch(
        mediaUuid: String,
        userScope: String = JdcrMediaUserScope.LOCAL,
        patch: JdcrDBMediaUserStatePatch,
    ): Result<JdcrDBMediaUserState> = dbResult {
        requireMediaUuid(mediaUuid)
        requireScope(userScope)
        JdcrDatabaseHelper.withWriteTransaction {
            patchInCurrentTransaction(mediaUuid, userScope, patch)
        }
    }

    internal fun patchInCurrentTransaction(
        mediaUuid: String,
        userScope: String,
        patch: JdcrDBMediaUserStatePatch,
    ): JdcrDBMediaUserState {
        requireMediaUuid(mediaUuid)
        requireScope(userScope)
        val current = queries.selectUserState(userScope, mediaUuid).executeAsOneOrNull()?.toModel()
            ?: defaultStateFromMedia(mediaUuid, userScope)
        val updated = current.copy(
            userRating = patch.userRating ?: current.userRating,
            ratedAt = patch.ratedAt ?: current.ratedAt,
            favoriteAt = patch.favoriteAt ?: current.favoriteAt,
            lastPlayedAt = patch.lastPlayedAt ?: current.lastPlayedAt,
            watchProgressMs = patch.watchProgressMs ?: current.watchProgressMs,
            recommendEnabled = patch.recommendEnabled ?: current.recommendEnabled,
            playCount = patch.playCount ?: current.playCount,
            likeCount = patch.likeCount ?: current.likeCount,
            collectCount = patch.collectCount ?: current.collectCount,
            playWeight = patch.playWeight ?: current.playWeight,
            completedCount = patch.completedCount ?: current.completedCount,
            hiddenAt = patch.hiddenAt ?: current.hiddenAt,
            personalTagsJson = patch.personalTagsJson ?: current.personalTagsJson,
            note = when {
                patch.clearNote -> null
                patch.note != null -> patch.note
                else -> current.note
            },
            extensionJson = patch.extensionJson ?: current.extensionJson,
            updatedAt = patch.updatedAt,
        )
        validate(updated)
        upsertInCurrentTransaction(updated)
        return updated
    }

    fun query(
        mediaUuid: String,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<JdcrDBMediaUserState?> = dbResult {
        requireMediaUuid(mediaUuid)
        requireScope(userScope)
        queries.selectUserState(userScope, mediaUuid).executeAsOneOrNull()?.toModel()
    }

    fun queryBatch(
        mediaUuids: Collection<String>,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<Map<String, JdcrDBMediaUserState>> = dbResult {
        requireScope(userScope)
        val ids = mediaUuids.distinct().onEach(::requireMediaUuid)
        if (ids.isEmpty()) return@dbResult emptyMap()
        ids.chunked(QUERY_BATCH_SIZE)
            .flatMap { queries.selectUserStates(userScope, it).executeAsList() }
            .associate { it.media_uuid to it.toModel() }
    }

    fun queryFavorites(
        userScope: String = JdcrMediaUserScope.LOCAL,
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaUserState>> = dbResult {
        requireScope(userScope)
        requirePaging(limit, offset)
        queries.selectFavoriteUserStates(userScope, limit, offset).executeAsList().map { it.toModel() }
    }

    fun queryRecent(
        userScope: String = JdcrMediaUserScope.LOCAL,
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaUserState>> = dbResult {
        requireScope(userScope)
        requirePaging(limit, offset)
        queries.selectRecentUserStates(userScope, limit, offset).executeAsList().map { it.toModel() }
    }

    fun queryUnfinished(
        userScope: String = JdcrMediaUserScope.LOCAL,
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaUserState>> = dbResult {
        requireScope(userScope)
        requirePaging(limit, offset)
        queries.selectUnfinishedUserStates(userScope, limit, offset).executeAsList().map { it.toModel() }
    }

    fun queryRated(
        userScope: String = JdcrMediaUserScope.LOCAL,
        limit: Long = 100L,
        offset: Long = 0L,
    ): Result<List<JdcrDBMediaUserState>> = dbResult {
        requireScope(userScope)
        requirePaging(limit, offset)
        queries.selectRatedUserStates(userScope, limit, offset).executeAsList().map { it.toModel() }
    }

    suspend fun delete(
        mediaUuid: String,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<Unit> = dbResult {
        requireMediaUuid(mediaUuid)
        requireScope(userScope)
        JdcrDatabaseHelper.withWriteTransaction { queries.deleteUserState(userScope, mediaUuid) }
    }

    internal fun upsertInCurrentTransaction(
        state: JdcrDBMediaUserState,
        mirrorLegacy: Boolean = true,
    ) {
        validate(state)
        queries.updateUserState(
            user_rating = state.userRating,
            rated_at = state.ratedAt,
            favorite_at = state.favoriteAt,
            last_played_at = state.lastPlayedAt,
            watch_progress_ms = state.watchProgressMs,
            recommend_enabled = state.recommendEnabled.asLong(),
            play_count = state.playCount,
            like_count = state.likeCount,
            collect_count = state.collectCount,
            play_weight = state.playWeight,
            completed_count = state.completedCount,
            hidden_at = state.hiddenAt,
            personal_tags_json = state.personalTagsJson,
            note = state.note,
            extension_json = state.extensionJson,
            updated_at = state.updatedAt,
            user_scope = state.userScope,
            media_uuid = state.mediaUuid,
        )
        queries.insertUserStateIfAbsent(
            user_scope = state.userScope,
            media_uuid = state.mediaUuid,
            user_rating = state.userRating,
            rated_at = state.ratedAt,
            favorite_at = state.favoriteAt,
            last_played_at = state.lastPlayedAt,
            watch_progress_ms = state.watchProgressMs,
            recommend_enabled = state.recommendEnabled.asLong(),
            play_count = state.playCount,
            like_count = state.likeCount,
            collect_count = state.collectCount,
            play_weight = state.playWeight,
            completed_count = state.completedCount,
            hidden_at = state.hiddenAt,
            personal_tags_json = state.personalTagsJson,
            note = state.note,
            extension_json = state.extensionJson,
            updated_at = state.updatedAt,
        )
        if (mirrorLegacy && state.userScope == JdcrMediaUserScope.LOCAL) {
            JdcrDatabaseHelper.db.mediaListQueries.updateLegacyUserState(
                userRating = state.userRating,
                ratedAt = state.ratedAt,
                favoriteAt = state.favoriteAt,
                lastPlayedAt = state.lastPlayedAt,
                watchProgressMs = state.watchProgressMs,
                recommendEnabled = state.recommendEnabled.asLong(),
                playCount = state.playCount,
                likeCount = state.likeCount,
                collectCount = state.collectCount,
                playWeight = state.playWeight.toLong(),
                updatedAt = state.updatedAt,
                uuid = state.mediaUuid,
            )
        }
    }

    internal fun syncFromLegacyInCurrentTransaction(mediaUuid: String) {
        val media = JdcrDatabaseHelper.db.mediaListQueries.selectByUuid(mediaUuid).executeAsOneOrNull()
            ?: return
        val current = queries.selectUserState(JdcrMediaUserScope.LOCAL, mediaUuid)
            .executeAsOneOrNull()
            ?.toModel()
        upsertInCurrentTransaction(media.toUserState(current), mirrorLegacy = false)
    }

    internal fun upsertFromCoreInCurrentTransaction(state: JdcrDBMediaUserState) {
        val current = queries.selectUserState(state.userScope, state.mediaUuid)
            .executeAsOneOrNull()
            ?.toModel()
        upsertInCurrentTransaction(
            if (current == null) {
                state
            } else {
                state.copy(
                    completedCount = state.completedCount.takeIf { it != 0L } ?: current.completedCount,
                    hiddenAt = state.hiddenAt.takeIf { it != 0L } ?: current.hiddenAt,
                    personalTagsJson = state.personalTagsJson.takeUnless { it == "[]" }
                        ?: current.personalTagsJson,
                    note = state.note ?: current.note,
                    extensionJson = state.extensionJson.takeUnless { it == "{}" }
                        ?: current.extensionJson,
                    updatedAt = maxOf(state.updatedAt, current.updatedAt),
                )
            },
        )
    }

    internal fun deleteAllInCurrentTransaction(mediaUuid: String) {
        queries.deleteAllUserStates(mediaUuid)
    }

    private fun defaultStateFromMedia(mediaUuid: String, userScope: String): JdcrDBMediaUserState {
        val media = JdcrDatabaseHelper.db.mediaListQueries.selectByUuid(mediaUuid).executeAsOneOrNull()
            ?: error("media does not exist: $mediaUuid")
        return if (userScope == JdcrMediaUserScope.LOCAL) {
            media.toUserState(null)
        } else {
            JdcrDBMediaUserState(mediaUuid = mediaUuid, userScope = userScope)
        }
    }

    private fun Media_list.toUserState(existing: JdcrDBMediaUserState?) = JdcrDBMediaUserState(
        mediaUuid = uuid,
        userScope = JdcrMediaUserScope.LOCAL,
        userRating = user_rating,
        ratedAt = rated_at,
        favoriteAt = favorite_at,
        lastPlayedAt = last_played_at,
        watchProgressMs = watch_progress_ms,
        recommendEnabled = recommend_enabled != 0L,
        playCount = play_count,
        likeCount = like_count,
        collectCount = collect_count,
        playWeight = play_weight.toDouble(),
        completedCount = existing?.completedCount ?: 0L,
        hiddenAt = existing?.hiddenAt ?: 0L,
        personalTagsJson = existing?.personalTagsJson ?: "[]",
        note = existing?.note,
        extensionJson = existing?.extensionJson ?: "{}",
        updatedAt = maxOf(update_time, existing?.updatedAt ?: 0L),
    )

    private fun validate(state: JdcrDBMediaUserState) {
        requireMediaUuid(state.mediaUuid)
        requireScope(state.userScope)
        require(state.userRating in 0.0..10.0) { "userRating must be between 0 and 10" }
        require(state.ratedAt >= 0L && state.favoriteAt >= 0L && state.lastPlayedAt >= 0L) {
            "user state timestamps cannot be negative"
        }
        require(state.watchProgressMs >= 0L) { "watchProgressMs cannot be negative" }
        require(state.playCount >= 0L && state.likeCount >= 0L && state.collectCount >= 0L) {
            "user state counters cannot be negative"
        }
        require(state.completedCount >= 0L && state.hiddenAt >= 0L && state.updatedAt >= 0L) {
            "user state values cannot be negative"
        }
        state.personalTagsJson.requireStoredJson("personalTagsJson")
        state.extensionJson.requireStoredJson("extensionJson")
    }

    private fun Boolean.asLong() = if (this) 1L else 0L

    private const val QUERY_BATCH_SIZE = 400
}
