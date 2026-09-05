package com.jdcr.jdcrdatabase.media

import kotlinx.serialization.Serializable

@Serializable
data class JdcrDBDataMedia(
    // 业务唯一 ID，稳定标识同一媒体
    val uuid: String,
    val fileName: String,
    val filePath: String,
    val fileSize: Long,
    // 扩展名，不含点
    val fileSuffix: String,
    // MIME，如 video/mp4
    val mimeType: String,
    // 业务媒体大类，如 video / audio / image
    val mediaType: String = "",
    // 入库来源粗分，如 local / download / remote
    val sourceFrom: String = "",

    // 网页下载溯源；本地扫描可留空
    val pageUrl: String = "",
    val pageHost: String = "",
    // 内容平台；普通网站用 web，具体站点写 pageHost
    val platform: String = "",
    val contentId: String = "",
    // 关联 download_history.download_id
    val downloadId: String = "",

    // public / private
    val privacy: String = JdcrMediaCatalog.Privacy.PUBLIC,
    // 内容形态单选，见 JdcrMediaCatalog.MediaForm
    val mediaForm: String = "",
    // 用户评分 0~10；0 且 ratedAt=0 表示未评分
    val userRating: Double = 0.0,
    val ratedAt: Long = 0L,
    // 收藏时间；0=未收藏
    val favoriteAt: Long = 0L,
    // 最近播放；0=从未播放
    val lastPlayedAt: Long = 0L,
    // 观看进度毫秒，续播/未看完推荐
    val watchProgressMs: Long = 0L,
    // 1=可进入自推荐池
    val recommendEnabled: Long = 1L,
    // 系列/合集 ID
    val seriesId: String = "",

    val mediaLevel: Long = 0L,
    // 出演/角色；创作者见 author
    val actor: String? = null,
    val publishDate: String? = null,
    val productCompany: String? = null,
    val title: String? = null,
    val subTitle: String? = null,
    // 简介
    val description: String? = null,
    // 本地封面路径，不是远程 URL
    val coverPath: String? = null,
    val durationMs: Long = 0L,
    val mediaWidth: Long = 0L,
    val mediaHeight: Long = 0L,
    val mediaRotation: Long = 0L,
    // 源文件创建时间；本表入库时间为 createTime
    val sourceCreatedAt: Long = 0L,
    val createTime: Long = currentTimeMillis(),
    val updateTime: Long = createTime,
    // 作者/UP 主；与 actor 不同
    val author: String? = null,
    // 0:正常 1:不可用/软删除
    val status: Long = 0L,
    val playCount: Long = 0L,
    val likeCount: Long = 0L,
    val collectCount: Long = 0L,
    // 播放排序权重；与 playCount 无关
    val playWeight: Long = 0L,

    // Extensible file/provenance profile. Kept outside media_list by schema v6.
    val rootId: String = "",
    val relativePath: String = "",
    val identityName: String = "",
    val identitySource: String = "",
    val identityUpdatedAt: Long = 0L,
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
    val profileExtensionJson: String = "{}",

    // New user-owned fields live in media_user_state; legacy fields above stay mirrored.
    val userScope: String = JdcrMediaUserScope.LOCAL,
    val completedCount: Long = 0L,
    val hiddenAt: Long = 0L,
    val personalTagsJson: String = "[]",
    val userNote: String? = null,
    val userStateExtensionJson: String = "{}",
    val userStateUpdatedAt: Long = updateTime,
)
