package com.jdcr.jdcrdatabase.logcache

actual data class JdcrLogData(
    actual val logTag: String,
    actual val message: String,
    actual val level: Long,
    actual val timestamp: Long,
    actual val throwable: Throwable?,
    actual val tagSplit: Triple<String?, String?, String?>?,
    actual val versionCode: Long,
    actual val versionName: String,
    actual val extraData: String?,
)

internal actual fun stackText(error: Throwable): String? = error.stackTraceToString()
internal actual fun reportLogFailure(message: String, error: Throwable) {
    println("jdcr_database $message: $error")
}

actual interface IJdcrLogCache {
    actual suspend fun write(log: JdcrLogData): Result<Unit>
    actual suspend fun write(logs: List<JdcrLogData>): Result<Unit>
    actual suspend fun read(startTs: Long, endTs: Long): Result<List<JdcrLogData>>
    actual suspend fun readTag(tag: String, startTs: Long, endTs: Long): Result<List<JdcrLogData>>
    actual suspend fun readFeature(feat: String, startTs: Long, endTs: Long): Result<List<JdcrLogData>>
    actual suspend fun removeOlder(latestTs: Long): Result<Unit>
}

actual fun createLogData(
    logTag: String, message: String, level: Long, timestamp: Long, throwable: Throwable?,
    tagSplit: Triple<String?, String?, String?>?, versionCode: Long, versionName: String, extraData: String?,
): JdcrLogData = JdcrLogData(
    logTag, message, level, timestamp, throwable, tagSplit, versionCode, versionName, extraData,
)
