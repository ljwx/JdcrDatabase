package com.jdcr.jdcrdatabase.logcache

import com.jdcr.jdcrbase.database.IDevBaseDatabaseLog
import com.jdcr.jdcrbase.exception.toStackTraceText
import com.jdcr.jdcrbase.log.JdcrLogData
import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.exception.JdcrDBException
import com.jdcr.jdcrdatabase.util.JdcrDatabaseLog
import tasksq.Log_cache

object JdcrDBLog : IDevBaseDatabaseLog {
    private val queries by lazy { JdcrDatabaseHelper.db.logCacheQueries }

    suspend fun insert(payload: JdcrLogData): Result<Unit> {
        // 单条写也统一走写事务入口，保证并发策略一致
        return runCatching {
            JdcrDatabaseHelper.withWriteTransaction {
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
                    extra_data = payload.extraData
                )
            }
        }
    }

    suspend fun insertBatch(payloadList: List<JdcrLogData>): Result<Unit> {
        if (payloadList.isEmpty()) return Result.failure(JdcrDBException.DataEmpty)
        // 批量写入必须单事务，避免半成功并降低 IO 次数
        return runCatching {
            JdcrDatabaseHelper.withWriteTransaction {
                payloadList.forEach { payload ->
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
                        extra_data = payload.extraData
                    )
                }
            }
        }
    }

    fun queryRecent(limit: Long, offset: Long): Result<List<JdcrLogData>> =
        runCatching { queries.selectLogs(limit, offset).executeAsList().map { it.toJdcrLogData() } }

    fun queryByFeature(feature: String, limit: Long, offset: Long): Result<List<JdcrLogData>> =
        runCatching {
            queries.selectByFeature(feature, limit, offset).executeAsList()
                .map { it.toJdcrLogData() }
        }

    suspend fun cleanup(retainDays: Int, maxRows: Long) {
        val cutoffTimestamp = System.currentTimeMillis() - retainDays * 24L * 60L * 60L * 1000L
        // 清理操作放同一事务，避免并发下出现“删旧但未限量”的中间态
        JdcrDatabaseHelper.withWriteTransaction {
            queries.deleteOldLogs(cutoffTimestamp)
            queries.deleteLogsOverLimit(maxRows)
        }
    }

    override suspend fun write(log: JdcrLogData): Result<Unit> {
        return insert(log).onFailure { JdcrDatabaseLog.e("日志写入失败", it) }
    }

    override suspend fun write(logs: List<JdcrLogData>): Result<Unit> {
        if (logs.isEmpty()) return Result.failure(JdcrDBException.DataEmpty)
        return insertBatch(logs).onFailure { JdcrDatabaseLog.e("批量日志写入失败", it) }
    }

    override suspend fun read(startTs: Long, endTs: Long): Result<List<JdcrLogData>> {
        return runCatching {
            queries.selectByTimeRange(startTs = startTs, endTs = endTs)
                .executeAsList()
                .map { it.toJdcrLogData() }
        }.onFailure { JdcrDatabaseLog.e("日志读取失败", it) }
    }

    override suspend fun readTag(
        tag: String,
        startTs: Long,
        endTs: Long
    ): Result<List<JdcrLogData>> {
        return runCatching {
            queries.selectByTagAndTimeRange(tag = tag, startTs = startTs, endTs = endTs)
                .executeAsList()
                .map { it.toJdcrLogData() }
        }.onFailure { JdcrDatabaseLog.e("日志读取失败:$tag", it) }
    }

    override suspend fun readFeature(
        feat: String,
        startTs: Long,
        endTs: Long
    ): Result<List<JdcrLogData>> {
        return runCatching {
            queries.selectByFeatureAndTimeRange(feature = feat, startTs = startTs, endTs = endTs)
                .executeAsList()
                .map { it.toJdcrLogData() }
        }.onFailure { JdcrDatabaseLog.e("日志读取失败:$feat", it) }
    }

    override suspend fun removeOlder(latestTs: Long): Result<Unit> {
        return runCatching {
            JdcrDatabaseHelper.withWriteTransaction {
                queries.deleteOldLogs(latestTs)
            }
        }.onFailure { JdcrDatabaseLog.e("清除旧日志失败", it) }
    }

    private fun Log_cache.toJdcrLogData(): JdcrLogData {
        val throwableObj =
            throwable?.takeIf { it.isNotBlank() }?.let { StoredStackTraceThrowable(it) }
        return JdcrLogData(
            logTag = log_tag,
            message = message,
            level = level,
            timestamp = timestamp,
            throwable = throwableObj,
            tagSplit = Triple(prefix, feature, suffix.ifBlank { null }),
            versionCode = version_code,
            versionName = version_name,
            extraData = extra_data
        )
    }

    private class StoredStackTraceThrowable(private val stackTraceText: String) :
        Throwable(stackTraceText) {
        // 已经是持久化字符串，不需要再生成当前调用栈，避免误导排查
        override fun fillInStackTrace(): Throwable = this
        override fun toString(): String = stackTraceText
    }
}
