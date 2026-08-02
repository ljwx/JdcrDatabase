package com.jdcr.jdcrdatabase.media

/**
 * 从文件系统扫描得到的最小媒体元数据。
 *
 * [uuid] 应由调用方使用稳定规则生成；对本地文件建议使用规范化绝对路径的 SHA-256。
 */
data class JdcrDBScannedFile(
    val uuid: String,
    val fileName: String,
    val filePath: String,
    val fileSize: Long,
    val fileSuffix: String,
    val mimeType: String,
    val mediaType: String = "",
    val sourceFrom: String = "local",
    val pageUrl: String = "",
    val pageHost: String = "",
    val platform: String = "",
    val contentId: String = "",
    val downloadId: String = "",
    val durationMs: Long = 0L,
    val mediaWidth: Long = 0L,
    val mediaHeight: Long = 0L,
    val mediaRotation: Long = 0L,
    val sourceCreatedAt: Long = 0L,
    val scannedAt: Long = System.currentTimeMillis()
)
