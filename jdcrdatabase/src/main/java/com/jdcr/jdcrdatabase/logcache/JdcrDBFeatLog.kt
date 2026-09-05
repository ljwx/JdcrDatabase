package com.jdcr.jdcrdatabase.logcache

import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrbase.database.IJdcrLogCache
import com.jdcr.jdcrbase.exception.toStackTraceText
import com.jdcr.jdcrbase.log.JdcrLogData
import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.exception.JdcrDBException
import com.jdcr.jdcrdatabase.util.JdcrDatabaseLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tasksq.Log_cache

object JdcrDBFeatLog : IJdcrLogCache {
    private val queries by lazy { JdcrDatabaseHelper.db.logCacheQueries }

    suspend fun insert(payload: JdcrLogData): Result<Unit> = runCatching {
        validateLog(payload)
        JdcrDatabaseHelper.withWriteTransaction { insertInCurrentTransaction(payload) }
    }

    suspend fun insertBatch(payloadList: List<JdcrLogData>): Result<Unit> {
        if (payloadList.isEmpty()) return Result.failure(JdcrDBException.DataEmpty)
        return runCatching {
            payloadList.forEach(::validateLog)
            JdcrDatabaseHelper.withWriteTransaction {
                payloadList.forEach(::insertInCurrentTransaction)
            }
        }
    }

    /** Flexible paged query for log viewers, diagnostics and local export. */
    suspend fun queryPage(
        filter: JdcrDBLogFilter = JdcrDBLogFilter(),
        limit: Long = DEFAULT_PAGE_SIZE,
        offset: Long = 0L,
    ): Result<JdcrDBLogPage> = withContext(Dispatchers.IO) {
        runCatching {
            val db = JdcrDatabaseHelper.db
            db.transactionWithResult {
                queryPageInCurrentTransaction(db, filter, limit, offset)
            }
        }
    }

    suspend fun count(filter: JdcrDBLogFilter = JdcrDBLogFilter()): Result<Long> =
        withContext(Dispatchers.IO) {
            runCatching { countInCurrentTransaction(JdcrDatabaseHelper.db, filter) }
        }

    fun queryRecent(
        limit: Long = DEFAULT_PAGE_SIZE,
        offset: Long = 0L,
    ): Result<List<JdcrLogData>> = runCatching {
        requirePaging(limit, offset)
        queries.selectLogs(limit, offset).executeAsList().map { it.toJdcrLogData() }
    }

    fun queryByFeature(
        feature: String,
        limit: Long = DEFAULT_PAGE_SIZE,
        offset: Long = 0L,
    ): Result<List<JdcrLogData>> = runCatching {
        require(feature.isNotBlank()) { "feature cannot be blank" }
        requirePaging(limit, offset)
        queries.selectByFeature(feature.trim(), limit, offset)
            .executeAsList()
            .map { it.toJdcrLogData() }
    }

    fun queryByPrefix(
        prefix: String,
        limit: Long = DEFAULT_PAGE_SIZE,
        offset: Long = 0L,
    ): Result<List<JdcrLogData>> = runCatching {
        require(prefix.isNotBlank()) { "prefix cannot be blank" }
        requirePaging(limit, offset)
        queries.selectByPrefix(prefix.trim(), limit, offset)
            .executeAsList()
            .map { it.toJdcrLogData() }
    }

    fun queryByMinLevel(
        minLevel: Long,
        limit: Long = DEFAULT_PAGE_SIZE,
        offset: Long = 0L,
    ): Result<List<JdcrLogData>> = runCatching {
        requirePaging(limit, offset)
        queries.selectByLevel(minLevel, limit, offset)
            .executeAsList()
            .map { it.toJdcrLogData() }
    }

    suspend fun cleanup(
        retainDays: Int,
        maxRows: Long,
        now: Long = System.currentTimeMillis(),
    ): Result<JdcrDBLogCleanupResult> = runCatching {
        require(retainDays > 0) { "retainDays must be greater than 0" }
        require(maxRows > 0L) { "maxRows must be greater than 0" }
        require(now >= 0L) { "now cannot be negative" }
        val cutoffTimestamp = (now - retainDays * MILLIS_PER_DAY).coerceAtLeast(0L)
        JdcrDatabaseHelper.withWriteTransaction {
            cleanupInCurrentTransaction(JdcrDatabaseHelper.db, cutoffTimestamp, maxRows)
        }
    }

    suspend fun deleteBefore(timestamp: Long): Result<Long> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            deleteBeforeInCurrentTransaction(JdcrDatabaseHelper.db, timestamp)
        }
    }

    suspend fun prune(maxRows: Long): Result<Long> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            pruneInCurrentTransaction(JdcrDatabaseHelper.db, maxRows)
        }
    }

    suspend fun clearByTag(tag: String): Result<Long> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            clearByTagInCurrentTransaction(JdcrDatabaseHelper.db, tag)
        }
    }

    suspend fun clearByPrefix(prefix: String): Result<Long> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            clearByPrefixInCurrentTransaction(JdcrDatabaseHelper.db, prefix)
        }
    }

    suspend fun clearByFeature(feature: String): Result<Long> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            clearByFeatureInCurrentTransaction(JdcrDatabaseHelper.db, feature)
        }
    }

    suspend fun clearAll(): Result<Long> = runCatching {
        JdcrDatabaseHelper.withWriteTransaction {
            val dbQueries = JdcrDatabaseHelper.db.logCacheQueries
            dbQueries.clearAll()
            dbQueries.selectChanges().executeAsOne()
        }
    }

    override suspend fun write(log: JdcrLogData): Result<Unit> =
        insert(log).onFailure { JdcrDatabaseLog.e("日志写入失败", it) }

    override suspend fun write(logs: List<JdcrLogData>): Result<Unit> =
        insertBatch(logs).onFailure { JdcrDatabaseLog.e("批量日志写入失败", it) }

    /** Compatibility API. Prefer queryPage for large ranges. */
    override suspend fun read(startTs: Long, endTs: Long): Result<List<JdcrLogData>> =
        withContext(Dispatchers.IO) {
            runCatching {
                requireTimeRange(startTs, endTs)
                queries.selectByTimeRange(startTs, endTs)
                    .executeAsList()
                    .map { it.toJdcrLogData() }
            }.onFailure { JdcrDatabaseLog.e("日志读取失败", it) }
        }

    /** Compatibility API. Prefer queryPage for large ranges. */
    override suspend fun readTag(
        tag: String,
        startTs: Long,
        endTs: Long,
    ): Result<List<JdcrLogData>> = withContext(Dispatchers.IO) {
        runCatching {
            require(tag.isNotBlank()) { "tag cannot be blank" }
            requireTimeRange(startTs, endTs)
            queries.selectByTagAndTimeRange(tag.trim(), startTs, endTs)
                .executeAsList()
                .map { it.toJdcrLogData() }
        }.onFailure { JdcrDatabaseLog.e("日志读取失败:$tag", it) }
    }

    /** Compatibility API. Prefer queryPage for large ranges. */
    override suspend fun readFeature(
        feat: String,
        startTs: Long,
        endTs: Long,
    ): Result<List<JdcrLogData>> = withContext(Dispatchers.IO) {
        runCatching {
            require(feat.isNotBlank()) { "feature cannot be blank" }
            requireTimeRange(startTs, endTs)
            queries.selectByFeatureAndTimeRange(feat.trim(), startTs, endTs)
                .executeAsList()
                .map { it.toJdcrLogData() }
        }.onFailure { JdcrDatabaseLog.e("日志读取失败:$feat", it) }
    }

    override suspend fun removeOlder(latestTs: Long): Result<Unit> =
        deleteBefore(latestTs)
            .map { Unit }
            .onFailure { JdcrDatabaseLog.e("清除旧日志失败", it) }

    internal fun queryPageInCurrentTransaction(
        db: JdcrDatabase,
        filter: JdcrDBLogFilter,
        limit: Long,
        offset: Long,
    ): JdcrDBLogPage {
        requirePaging(limit, offset)
        val normalized = filter.normalizedAndValidated()
        val dbQueries = db.logCacheQueries
        val items = dbQueries.selectFilteredLogs(
            logTag = normalized.logTag,
            prefix = normalized.prefix,
            feature = normalized.feature,
            suffix = normalized.suffix,
            minLevelEnabled = normalized.minLevel.enabled,
            minLevel = normalized.minLevel.value,
            startTs = normalized.startTimestamp,
            endTs = normalized.endTimestamp,
            versionCodeEnabled = normalized.versionCode.enabled,
            versionCode = normalized.versionCode.value,
            versionName = normalized.versionName,
            keyword = normalized.keyword,
            limit = limit,
            offset = offset,
        ).executeAsList().map { it.toJdcrLogData() }
        val total = countNormalized(db, normalized)
        return JdcrDBLogPage(items = items, total = total, limit = limit, offset = offset)
    }

    internal fun countInCurrentTransaction(
        db: JdcrDatabase,
        filter: JdcrDBLogFilter,
    ): Long {
        val normalized = filter.normalizedAndValidated()
        return countNormalized(db, normalized)
    }

    private fun countNormalized(
        db: JdcrDatabase,
        normalized: NormalizedFilter,
    ): Long {
        return db.logCacheQueries.countFilteredLogs(
            logTag = normalized.logTag,
            prefix = normalized.prefix,
            feature = normalized.feature,
            suffix = normalized.suffix,
            minLevelEnabled = normalized.minLevel.enabled,
            minLevel = normalized.minLevel.value,
            startTs = normalized.startTimestamp,
            endTs = normalized.endTimestamp,
            versionCodeEnabled = normalized.versionCode.enabled,
            versionCode = normalized.versionCode.value,
            versionName = normalized.versionName,
            keyword = normalized.keyword,
        ).executeAsOne()
    }

    internal fun cleanupInCurrentTransaction(
        db: JdcrDatabase,
        cutoffTimestamp: Long,
        maxRows: Long,
    ): JdcrDBLogCleanupResult {
        require(cutoffTimestamp >= 0L) { "cutoffTimestamp cannot be negative" }
        require(maxRows > 0L) { "maxRows must be greater than 0" }
        val dbQueries = db.logCacheQueries
        dbQueries.deleteOldLogs(cutoffTimestamp)
        val deletedByAge = dbQueries.selectChanges().executeAsOne()
        val deletedByLimit = pruneInCurrentTransaction(db, maxRows)
        return JdcrDBLogCleanupResult(deletedByAge, deletedByLimit)
    }

    internal fun deleteBeforeInCurrentTransaction(db: JdcrDatabase, timestamp: Long): Long {
        require(timestamp >= 0L) { "timestamp cannot be negative" }
        val dbQueries = db.logCacheQueries
        dbQueries.deleteOldLogs(timestamp)
        return dbQueries.selectChanges().executeAsOne()
    }

    internal fun pruneInCurrentTransaction(db: JdcrDatabase, maxRows: Long): Long {
        require(maxRows > 0L) { "maxRows must be greater than 0" }
        val dbQueries = db.logCacheQueries
        dbQueries.deleteLogsOverLimit(maxRows)
        return dbQueries.selectChanges().executeAsOne()
    }

    internal fun clearByTagInCurrentTransaction(db: JdcrDatabase, tag: String): Long {
        require(tag.isNotBlank()) { "tag cannot be blank" }
        val dbQueries = db.logCacheQueries
        dbQueries.deleteByTag(tag.trim())
        return dbQueries.selectChanges().executeAsOne()
    }

    internal fun clearByPrefixInCurrentTransaction(db: JdcrDatabase, prefix: String): Long {
        require(prefix.isNotBlank()) { "prefix cannot be blank" }
        val dbQueries = db.logCacheQueries
        dbQueries.deleteByPrefix(prefix.trim())
        return dbQueries.selectChanges().executeAsOne()
    }

    internal fun clearByFeatureInCurrentTransaction(db: JdcrDatabase, feature: String): Long {
        require(feature.isNotBlank()) { "feature cannot be blank" }
        val dbQueries = db.logCacheQueries
        dbQueries.deleteByFeature(feature.trim())
        return dbQueries.selectChanges().executeAsOne()
    }

    private fun insertInCurrentTransaction(payload: JdcrLogData) {
        queries.insertLog(
            log_tag = payload.logTag,
            message = payload.message,
            level = payload.level,
            timestamp = payload.timestamp,
            throwable = payload.throwable?.toStackTraceText(),
            prefix = payload.tagSplit?.first ?: "",
            feature = payload.tagSplit?.second ?: "",
            suffix = payload.tagSplit?.third ?: "",
            version_code = payload.versionCode,
            version_name = payload.versionName,
            extra_data = payload.extraData,
        )
    }

    private fun validateLog(payload: JdcrLogData) {
        require(payload.logTag.isNotBlank()) { "logTag cannot be blank" }
        require(payload.timestamp >= 0L) { "timestamp cannot be negative" }
    }

    private fun requirePaging(limit: Long, offset: Long) {
        require(limit in 1L..MAX_PAGE_SIZE) {
            "limit must be between 1 and $MAX_PAGE_SIZE"
        }
        require(offset >= 0L) { "offset cannot be negative" }
    }

    private fun requireTimeRange(startTs: Long, endTs: Long) {
        require(startTs >= 0L) { "startTs cannot be negative" }
        require(endTs >= startTs) { "endTs cannot be before startTs" }
    }

    private fun JdcrDBLogFilter.normalizedAndValidated(): NormalizedFilter {
        requireTimeRange(startTimestamp, endTimestamp)
        versionCode?.let { require(it >= 0L) { "versionCode cannot be negative" } }
        return NormalizedFilter(
            logTag = logTag.trim(),
            prefix = prefix.trim(),
            feature = feature.trim(),
            suffix = suffix.trim(),
            minLevel = OptionalLong.from(minLevel),
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            versionCode = OptionalLong.from(versionCode),
            versionName = versionName.trim(),
            keyword = keyword.trim(),
        )
    }

    private data class NormalizedFilter(
        val logTag: String,
        val prefix: String,
        val feature: String,
        val suffix: String,
        val minLevel: OptionalLong,
        val startTimestamp: Long,
        val endTimestamp: Long,
        val versionCode: OptionalLong,
        val versionName: String,
        val keyword: String,
    )

    private data class OptionalLong(val enabled: Long, val value: Long) {
        companion object {
            fun from(value: Long?) = OptionalLong(
                enabled = if (value == null) 0L else 1L,
                value = value ?: 0L,
            )
        }
    }

    private fun Log_cache.toJdcrLogData() = JdcrLogData(
        logTag = log_tag,
        message = message,
        level = level,
        timestamp = timestamp,
        throwable = throwable?.takeIf { it.isNotBlank() }?.let(::StoredStackTraceThrowable),
        tagSplit = Triple(prefix, feature, suffix.ifBlank { null }),
        versionCode = version_code,
        versionName = version_name,
        extraData = extra_data,
    )

    private class StoredStackTraceThrowable(private val stackTraceText: String) :
        Throwable(stackTraceText) {
        override fun fillInStackTrace(): Throwable = this
        override fun toString(): String = stackTraceText
    }

    private const val DEFAULT_PAGE_SIZE = 100L
    private const val MAX_PAGE_SIZE = 1_000L
    private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1_000L
}
