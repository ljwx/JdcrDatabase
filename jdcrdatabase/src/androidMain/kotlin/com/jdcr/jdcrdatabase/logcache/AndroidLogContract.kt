package com.jdcr.jdcrdatabase.logcache

import com.jdcr.jdcrbase.exception.toStackTraceText
import com.jdcr.jdcrdatabase.util.JdcrDatabaseLog

actual typealias JdcrLogData = com.jdcr.jdcrbase.log.JdcrLogData
actual typealias IJdcrLogCache = com.jdcr.jdcrbase.database.IJdcrLogCache

internal actual fun stackText(error: Throwable): String? = error.toStackTraceText()
internal actual fun reportLogFailure(message: String, error: Throwable) = JdcrDatabaseLog.e(message, error)

actual fun createLogData(
    logTag: String, message: String, level: Long, timestamp: Long, throwable: Throwable?,
    tagSplit: Triple<String?, String?, String?>?, versionCode: Long, versionName: String, extraData: String?,
): JdcrLogData = JdcrLogData(
    logTag, message, level, timestamp, throwable, tagSplit, versionCode, versionName, extraData,
)
