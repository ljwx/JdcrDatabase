package com.jdcr.jdcrdatabase.logcache

expect class JdcrLogData {
    val logTag: String
    val message: String
    val level: Long
    val timestamp: Long
    val throwable: Throwable?
    val tagSplit: Triple<String?, String?, String?>?
    val versionCode: Long
    val versionName: String
    val extraData: String?
}

internal expect fun stackText(error: Throwable): String?
internal expect fun reportLogFailure(message: String, error: Throwable)

expect interface IJdcrLogCache {
    suspend fun write(log: JdcrLogData): Result<Unit>
    suspend fun write(logs: List<JdcrLogData>): Result<Unit>
    suspend fun read(startTs: Long, endTs: Long): Result<List<JdcrLogData>>
    suspend fun readTag(tag: String, startTs: Long, endTs: Long): Result<List<JdcrLogData>>
    suspend fun readFeature(feat: String, startTs: Long, endTs: Long): Result<List<JdcrLogData>>
    suspend fun removeOlder(latestTs: Long): Result<Unit>
}

expect fun createLogData(
    logTag: String, message: String, level: Long, timestamp: Long, throwable: Throwable?,
    tagSplit: Triple<String?, String?, String?>?, versionCode: Long, versionName: String, extraData: String?,
): JdcrLogData
