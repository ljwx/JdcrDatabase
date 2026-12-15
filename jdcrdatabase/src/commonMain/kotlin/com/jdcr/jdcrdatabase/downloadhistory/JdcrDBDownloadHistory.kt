package com.jdcr.jdcrdatabase.downloadhistory

data class JdcrDBDownloadHistory(
    // 来源标识
    val sourceKey: String,
    /** 后台下载任务 ID，用于跨进程恢复和关联 Media3 任务。 */
    val downloadId: String = "",
    /** download、offline、transcode、export 等任务类型。 */
    val taskType: String = "download",
    val taskGroupId: String = "",
    val parentDownloadId: String = "",
    /** web、offline_page、retry、share 等触发来源。 */
    val taskOrigin: String = "",
    val sourceUrl: String,
    val mediaKind: String,
    val fileName: String,
    val sizeBytes: Long,
    val completedAt: Long,
    val pageUrl: String = "",
    val pageHost: String = "",
    val platform: String = "",
    val contentId: String = "",
    val contentHash: String = "",

    // 内容展示信息
    val title: String = "",
    val creatorName: String = "",
    val thumbnailUrl: String = "",
    val publishedAt: Long = 0,

    // 媒体技术参数
    val mimeType: String = "",
    val containerFormat: String = "",
    val durationMs: Long = 0,
    val bitrate: Long = 0,
    val mediaWidth: Long = 0,
    val mediaHeight: Long = 0,
    val videoQuality: String = "",
    val videoCodec: String = "",
    val frameRate: Double = 0.0,
    val audioLanguage: String = "",
    val audioCodec: String = "",

    // 本地文件与服务端同步状态
    val localUri: String = "",
    val destinationUri: String = "",
    val temporaryUri: String = "",
    val cacheKey: String = "",
    /** 下载引擎的可选断点信息，不应包含敏感凭据。 */
    val resumeData: String = "",
    val deletedAt: Long = 0,
    val serverId: String = "",
    val remoteUrl: String = "",
    val uploadStatus: String = "pending",
    val uploadedAt: Long = 0,

    // HTTP 响应与缓存协商；requestHeaders 只能保存脱敏内容
    val requestMethod: String = "GET",
    val requestHeaders: String = "",
    val responseCode: Long = 0,
    val etag: String = "",
    val lastModified: String = "",
    val acceptRanges: Boolean = false,

    // 下载状态与统计
    val downloadStatus: String = "completed",
    val downloadedBytes: Long = sizeBytes,
    /** 下载总字节数；服务端未提供时为 0。 */
    val totalBytes: Long = sizeBytes,
    val errorMessage: String = "",
    /** 机器可读错误码，例如 HTTP_403、MUXING_TIMEOUT。 */
    val errorCode: String = "",
    /** 异常类名或错误类别。 */
    val errorType: String = "",
    val retryCount: Long = 0,
    val downloadCount: Long = 1,
    /** 最近一次真正提交下载或重试的 Unix 毫秒时间戳。 */
    val lastAttemptAt: Long = completedAt,
    val networkConstraint: String = "any",
    val allowMetered: Boolean = true,
    val requiresCharging: Boolean = false,
    val priority: Long = 0,
    val workerId: String = "",
    val stateReason: String = "",

    // 时间与扩展数据
    val firstCompletedAt: Long = completedAt,
    val queuedAt: Long = completedAt,
    val startedAt: Long = 0,
    val pausedAt: Long = 0,
    val failedAt: Long = 0,
    /** 最近一次状态采样时间；不要求实时更新。 */
    val lastProgressAt: Long = 0,
    val createdAt: Long = completedAt,
    val updatedAt: Long = completedAt,
    val extraData: String? = null,
)
