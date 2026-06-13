package com.jdcr.jdcrdatabase.logcache

import android.util.Log
import com.jdcr.jdcrbase.database.IDevBaseDatabaseLog
import com.jdcr.jdcrbase.log.JdcrLogData
import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import kotlinx.coroutines.runBlocking
import tasksq.Log_cache

internal fun Throwable?.toStackTraceText(): String? {
    if (this == null) return null
    return Log.getStackTraceString(this)
}

object JdcrDBLog : IDevBaseDatabaseLog {
    private val queries by lazy { JdcrDatabaseHelper.db.logCacheQueries }

    suspend fun insert(payload: JdcrLogData) {
        // 单条写也统一走写事务入口，保证并发策略一致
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

    suspend fun insertBatch(payloadList: List<JdcrLogData>) {
        if (payloadList.isEmpty()) return
        // 批量写入必须单事务，避免半成功并降低 IO 次数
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

    fun queryRecent(limit: Long, offset: Long) = queries.selectLogs(limit, offset).executeAsList()

    fun queryByFeature(feature: String, limit: Long, offset: Long) =
        queries.selectByFeature(feature, limit, offset).executeAsList()

    suspend fun cleanup(retainDays: Int, maxRows: Long) {
        val cutoffTimestamp = System.currentTimeMillis() - retainDays * 24L * 60L * 60L * 1000L
        // 清理操作放同一事务，避免并发下出现“删旧但未限量”的中间态
        JdcrDatabaseHelper.withWriteTransaction {
            queries.deleteOldLogs(cutoffTimestamp)
            queries.deleteLogsOverLimit(maxRows)
        }
    }

    override fun write(log: JdcrLogData) {
        // 接口语义为 write 即写入，使用阻塞语义保证返回前已提交
        runBlocking {
            insert(log)
        }
    }

    override fun write(logs: List<JdcrLogData>) {
        if (logs.isEmpty()) return
        runBlocking {
            insertBatch(logs)
        }
    }

    override fun read(startTs: Long, endTs: Long): List<JdcrLogData> {
        return queries.selectByTimeRange(startTs = startTs, endTs = endTs)
            .executeAsList()
            .map { it.toJdcrLogData() }
    }

    override fun readTag(tag: String, startTs: Long, endTs: Long): List<JdcrLogData> {
        return queries.selectByTagAndTimeRange(tag = tag, startTs = startTs, endTs = endTs)
            .executeAsList()
            .map { it.toJdcrLogData() }
    }

    override fun readFeature(feat: String, startTs: Long, endTs: Long): List<JdcrLogData> {
        return queries.selectByFeatureAndTimeRange(feature = feat, startTs = startTs, endTs = endTs)
            .executeAsList()
            .map { it.toJdcrLogData() }
    }

    override fun removeOlder(latestTs: Long) {
        runBlocking {
            JdcrDatabaseHelper.withWriteTransaction {
                queries.deleteOldLogs(latestTs)
            }
        }
    }

    private fun Log_cache.toJdcrLogData(): JdcrLogData {
        val throwableObj = throwable?.takeIf { it.isNotBlank() }?.let { StoredStackTraceThrowable(it) }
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

    private class StoredStackTraceThrowable(private val stackTraceText: String) : Throwable(stackTraceText) {
        // 已经是持久化字符串，不需要再生成当前调用栈，避免误导排查
        override fun fillInStackTrace(): Throwable = this
        override fun toString(): String = stackTraceText
    }
}
