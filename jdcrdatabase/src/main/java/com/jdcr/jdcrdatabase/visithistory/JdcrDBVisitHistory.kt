package com.jdcr.jdcrdatabase.visithistory

/**
 * 通用访问记录，可用于 Web 页面、App 页面、媒体详情、搜索结果和外部链接。
 *
 * @property recordKey 业务唯一键；重复写入会更新记录并累加访问次数。
 * @property visitType 访问分类，例如 web_page、app_screen、media_detail。
 * @property targetUri 目标完整 URI；网页填 URL，本地文件可填 content:// URI。
 * @property title 用于历史列表展示和搜索的主标题。
 * @property firstVisitedAt 首次访问时间，Unix 毫秒。
 * @property lastVisitedAt 最近访问时间，Unix 毫秒。
 * @property targetType 目标业务类型，例如 video、folder、route。
 * @property targetId 目标在所属业务中的稳定 ID。
 * @property appRoute App 内路由；非 App 页面可留空。
 * @property appFeature 所属功能，例如 webview、library、upload。
 * @property appModule 所属代码或产品模块。
 * @property sourceUri 发起本次访问的页面或对象 URI。
 * @property referrerUri HTTP Referer 或等价上游 URI。
 * @property parentId 父级业务对象 ID。
 * @property entryMethod 进入方式，例如 navigation、deep_link、notification、search。
 * @property navigationAction 导航动作，例如 open、back、forward、redirect。
 * @property scheme URI scheme。
 * @property host URI 主机名，不包含路径。
 * @property path URI 路径，不包含 query 和 fragment。
 * @property platform 内容所属平台或站点标识。
 * @property contentType 平台内容类型，例如 video、article、profile。
 * @property contentId 内容在平台侧的稳定 ID。
 * @property subtitle 副标题。
 * @property description 内容摘要或页面描述。
 * @property creatorName 作者、发布者或创建者名称。
 * @property thumbnailUri 封面、缩略图或 favicon URI。
 * @property sessionId 一次连续使用过程的会话 ID。
 * @property userId App 业务用户 ID。
 * @property accountId 登录账号 ID。
 * @property deviceId 设备匿名标识，不建议使用硬件序列号。
 * @property visitStatus 访问结果，例如 success、failed、cancelled、blocked。
 * @property statusCode HTTP 状态码或业务结果码；0 表示未提供。
 * @property errorMessage 失败原因；成功时为空。
 * @property endedAt 最近访问结束时间；0 表示未知或尚未结束。
 * @property durationMs 累计停留时长，单位毫秒。
 * @property visitCount 累计访问次数。
 * @property deletedAt 软删除时间；0 表示有效。
 * @property createdAt 数据库记录创建时间，Unix 毫秒。
 * @property updatedAt 数据库记录最近更新时间，Unix 毫秒。
 * @property extraData 低频或业务特有字段的 JSON 对象。
 */
data class JdcrDBVisitHistory(
    val recordKey: String,
    val visitType: String,
    val targetUri: String,
    val title: String,
    val firstVisitedAt: Long,
    val lastVisitedAt: Long,
    val targetType: String = "",
    val targetId: String = "",
    val appRoute: String = "",
    val appFeature: String = "",
    val appModule: String = "",
    val sourceUri: String = "",
    val referrerUri: String = "",
    val parentId: String = "",
    val entryMethod: String = "",
    val navigationAction: String = "",
    val scheme: String = "",
    val host: String = "",
    val path: String = "",
    val platform: String = "",
    val contentType: String = "",
    val contentId: String = "",
    val subtitle: String = "",
    val description: String = "",
    val creatorName: String = "",
    val thumbnailUri: String = "",
    val sessionId: String = "",
    val userId: String = "",
    val accountId: String = "",
    val deviceId: String = "",
    val visitStatus: String = "success",
    val statusCode: Long = 0,
    val errorMessage: String = "",
    val endedAt: Long = 0,
    val durationMs: Long = 0,
    val visitCount: Long = 1,
    val deletedAt: Long = 0,
    val createdAt: Long = firstVisitedAt,
    val updatedAt: Long = lastVisitedAt,
    val extraData: String? = null,
)
