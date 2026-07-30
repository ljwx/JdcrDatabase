package com.jdcr.jdcrdatabase.downloadhistory

data class JdcrDBDownloadHistory(
    // 来源标识
    val sourceKey: String,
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
    val deletedAt: Long = 0,
    val serverId: String = "",
    val remoteUrl: String = "",
    val uploadStatus: String = "pending",
    val uploadedAt: Long = 0,

    // 下载状态与统计
    val downloadStatus: String = "completed",
    val downloadedBytes: Long = sizeBytes,
    val errorMessage: String = "",
    val retryCount: Long = 0,
    val downloadCount: Long = 1,

    // 时间与扩展数据
    val firstCompletedAt: Long = completedAt,
    val createdAt: Long = completedAt,
    val updatedAt: Long = completedAt,
    val extraData: String? = null,
)
