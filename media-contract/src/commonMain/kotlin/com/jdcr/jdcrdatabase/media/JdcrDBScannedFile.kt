package com.jdcr.jdcrdatabase.media

import kotlinx.serialization.Serializable

/**
 * 从文件系统扫描得到的最小媒体元数据。
 *
 * [uuid] 应由调用方使用稳定规则生成；对本地文件建议使用规范化绝对路径的 SHA-256。
 */
@Serializable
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
    val scannedAt: Long = currentTimeMillis(),
    val rootId: String = "",
    val relativePath: String = "",
    val sourceKey: String = "",
    val sourceUrl: String = "",
    val creatorName: String = "",
    val contentHash: String = "",
    val thumbnailUrl: String = "",
    val publishedAt: Long = 0L,
    val bitrate: Long = 0L,
    val videoQuality: String = "",
    val videoCodec: String = "",
    val audioLanguage: String = "",
    val audioCodec: String = "",
    val frameRate: Double = 0.0,
    val containerFormat: String = "",
    val checksumSha256: String = "",
    val extraData: String? = null,
    val extensionJson: String = "{}",
)
