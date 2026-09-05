package com.jdcr.jdcrdatabase.logcache

import com.jdcr.jdcrbase.log.JdcrLogData

data class JdcrDBLogFilter(
    val logTag: String = "",
    val prefix: String = "",
    val feature: String = "",
    val suffix: String = "",
    val minLevel: Long? = null,
    val startTimestamp: Long = 0L,
    val endTimestamp: Long = Long.MAX_VALUE,
    val versionCode: Long? = null,
    val versionName: String = "",
    val keyword: String = "",
)

data class JdcrDBLogPage(
    val items: List<JdcrLogData>,
    val total: Long,
    val limit: Long,
    val offset: Long,
) {
    val hasMore: Boolean
        get() = offset + items.size < total
}

data class JdcrDBLogCleanupResult(
    val deletedByAge: Long,
    val deletedByLimit: Long,
) {
    val totalDeleted: Long
        get() = deletedByAge + deletedByLimit
}
