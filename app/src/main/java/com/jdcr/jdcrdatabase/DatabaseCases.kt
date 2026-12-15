package com.jdcr.jdcrdatabase

import android.content.Context
import com.jdcr.jdcrdatabase.downloadhistory.JdcrDBDownloadHistory
import com.jdcr.jdcrdatabase.logcache.createLogData
import com.jdcr.jdcrdatabase.media.*
import com.jdcr.jdcrdatabase.visithistory.JdcrDBVisitHistory
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.UUID

private val video = JdcrDBDataMedia(
    uuid = "a", fileName = "film", filePath = "/film.mp4", fileSize = 1024,
    fileSuffix = "mp4", mimeType = "video/mp4", sourceUrl = "https://example.org/film",
)

internal fun databaseCases(context: Context): List<DemoCase> {
    fun scenario(group: String, name: String, expected: String, run: suspend JdcrStore.(String) -> String) =
        DemoCase(group, name, expected) {
            val file = "demo-${UUID.randomUUID()}.db"
            try {
                JdcrStore(file).use { it.run(file) }
            } finally {
                context.deleteDatabase(file)
            }
        }

    return listOf(
        scenario("媒体与检索", "分页与搜索", "批写 3 条，按名称、位置、来源核对结果") {
            media.upsertBatch(List(3) { video.copy(uuid = "m$it", fileName = "film$it", filePath = "/film$it.mp4") }).getOrThrow()
            check(media.countValid().getOrThrow() == 3L)
            check(media.page(2, 2).getOrThrow().size == 1)
            check(media.queryByFileName("film1").getOrThrow().total == 1L)
            check(media.searchByFileName("film").getOrThrow().total == 3L)
            check(media.searchByFilePath("film2").getOrThrow().total == 1L)
            check(media.queryByPath("/film1.mp4").getOrThrow() != null)
            check(media.queryByUuid("m2").getOrThrow() != null)
            check(media.queryBySourceUrlExact(video.sourceUrl).getOrThrow().total == 3L)
            check(mediaDetails.queryBasicBatch(listOf("m1", "m2")).getOrThrow().size == 2)
            "3 条媒体，末页 1 条，批量详情 2 条"
        },
        scenario("媒体与检索", "收藏、评分与进度", "本机标记收藏后，另一用户看不到该收藏") {
            media.upsert(video).getOrThrow()
            media.markFavorite("a", 9).getOrThrow()
            media.updateRating("a", 4.0).getOrThrow()
            media.updateWatchProgress("a", 1200).getOrThrow()
            check(media.queryFavorites(10, 0).getOrThrow().size == 1)
            check(media.queryByMinRating(3.0, 10, 0).getOrThrow().size == 1)
            check(media.find("a", "other").getOrThrow()?.favoriteAt == 0L)
            check(media.find("a").getOrThrow()?.watchProgressMs == 1200L)
            media.clearFavorite("a").getOrThrow()
            check(media.queryFavorites(10, 0).getOrThrow().isEmpty())
            "进度 1200 ms，收藏已取消"
        },
        scenario("媒体与检索", "删除与恢复", "软删除隐藏，恢复后可查，永久删除后查不到") {
            media.upsert(video).getOrThrow()
            media.softDelete("a").getOrThrow()
            check(media.queryValid(10, 0).getOrThrow().isEmpty())
            media.restore("a").getOrThrow()
            check(media.countValid().getOrThrow() == 1L)
            media.hardDelete("a").getOrThrow()
            check(media.find("a").getOrThrow() == null)
            "可见条数 1 → 0 → 1 → 0"
        },
        scenario("关联与快照", "标签与集合", "正反向查找关联，移除后再次核对") {
            media.upsert(video).getOrThrow()
            with(mediaTag) {
                addTag("a", JdcrMediaCatalog.MovieGenre.NAMESPACE, JdcrMediaCatalog.MovieGenre.ACTION).getOrThrow()
                check(queryByMedia("a").getOrThrow().size == 1 && countByTag(JdcrMediaCatalog.MovieGenre.NAMESPACE, JdcrMediaCatalog.MovieGenre.ACTION).getOrThrow() == 1L)
                removeTag("a", JdcrMediaCatalog.MovieGenre.NAMESPACE, JdcrMediaCatalog.MovieGenre.ACTION).getOrThrow()
                check(queryByMediaAndNamespace("a", JdcrMediaCatalog.MovieGenre.NAMESPACE).getOrThrow().isEmpty())
            }
            with(mediaCollection) {
                upsert(JdcrDBMediaCollection("list", kind = "playlist", title = "示例")).getOrThrow()
                upsertItem(JdcrDBMediaCollectionItem("list", "a")).getOrThrow()
                check(queryForMedia("a").getOrThrow().single().title == "示例")
                check(queryItems("list").getOrThrow().single().mediaUuid == "a")
                deleteItem("list", "a").getOrThrow()
                check(queryItemsForMedia("a").getOrThrow().isEmpty())
                delete("list").getOrThrow()
                check(query("list").getOrThrow() == null)
            }
            "标签、集合和成员已移除"
        },
        scenario("关联与快照", "播放历史与导出", "写入历史并校验 JSON Lines 清单与两类数据") {
            media.upsert(video).getOrThrow()
            mediaPlaybackHistory.upsert(JdcrDBMediaPlaybackHistory("play-1", "a", startedAt = 10, lastEventAt = 20)).getOrThrow()
            check(mediaPlaybackHistory.query("play-1").getOrThrow()?.mediaUuid == "a")
            check(mediaPlaybackHistory.queryForMedia("a").getOrThrow().size == 1)
            val lines = mutableListOf<String>()
            mediaSnapshot.exportConsistentJsonLines({ lines.add(it) }, pageSize = 1).getOrThrow()
            check(lines.size >= 3 && lines.any { "play-1" in it } && lines.any { "film" in it })
            "导出 ${lines.size} 帧，共 ${lines.sumOf { it.length }} 字符"
        },
        scenario("历史与日志", "并发访问去重", "同时写入 20 次访问，同一键只保留一条") {
            val visit = JdcrDBVisitHistory("key", "web", "https://example.org", "测试", 1, 2)
            coroutineScope { repeat(20) { launch { visitHistory.upsert(visit).getOrThrow() } } }
            check(visitHistory.queryByVisitType("web", 10, 0).getOrThrow().single().visitCount == 20L)
            visitHistory.clearByVisitType("web").getOrThrow()
            check(visitHistory.queryRecent(10, 0).getOrThrow().isEmpty())
            "1 条记录，累计 20 次，按类型清理成功"
        },
        scenario("历史与日志", "下载与上传状态", "按来源和任务查询，更新进度并确认域名归一化") {
            with(downloadHistory) {
                upsert(JdcrDBDownloadHistory("demo", downloadId = "task", sourceUrl = "https://example.org/a",
                    mediaKind = "video", fileName = "a", sizeBytes = 100, completedAt = 0,
                    pageUrl = "https://Example.ORG.:8443/a", platform = "lab", contentId = "content",
                    title = "示例")).getOrThrow()
                updateDownloadProgress("demo", 30, 100).getOrThrow()
                updateUploadStatus("demo", "pending").getOrThrow()
                check(queryBySourceKey("demo").getOrThrow()?.downloadedBytes == 30L)
                check(queryByDownloadId("task").getOrThrow()?.pageHost == "example.org")
                check(queryByContent("lab", "content").getOrThrow()?.sourceKey == "demo")
                check(queryByExactTitle("示例").getOrThrow() != null)
                check(queryByPageHost("example.org", 10, 0).getOrThrow().size == 1)
                check(queryByDownloadStatus("downloading", 10, 0).getOrThrow().size == 1)
                check(queryUnfinished().getOrThrow().size == 1)
            }
            "example.org · 未完成 1 项 · 30/100"
        },
        scenario("历史与日志", "日志读写和清理", "按标签、时间、等级查询，截断至两条后清空") {
            val entries = (1L..5L).map { createLogData("lab_media", "消息 $it", 4, it, null, Triple("lab", "media", null), 1, "v1", null) }
            with(log) {
                insert(entries.first()).getOrThrow()
                insertBatch(entries.drop(1)).getOrThrow()
                check(count().getOrThrow() == 5L && queryPage(limit = 2).getOrThrow().hasMore)
                check(queryByFeature("media").getOrThrow().size == 5)
                check(queryByPrefix("lab").getOrThrow().size == 5)
                check(queryByMinLevel(5).getOrThrow().isEmpty())
                check(readFeature("media", 1, 2).getOrThrow().size == 2)
                check(readTag("lab_media", 1, 3).getOrThrow().size == 3)
                prune(2).getOrThrow()
                check(clearByFeature("media").getOrThrow() == 2L && count().getOrThrow() == 0L)
            }
            "写入 5 条，截断至 2 条，剩余 0 条"
        },
        scenario("资料与身份", "文件索引", "按来源、内容摘要和名称反查同一媒体，清理后复查") {
            media.upsert(video).getOrThrow()
            with(mediaProfile) {
                val hash = "a".repeat(64)
                upsert(JdcrDBMediaFileProfile(mediaUuid = "a", sourceKey = "cloud",
                    contentHash = "hash", checksumSha256 = hash, sourceUrl = video.sourceUrl)).getOrThrow()
                setIdentity("a", "title").getOrThrow()
                check(queryBatch(listOf("a")).getOrThrow().size == 1)
                check(queryBySourceKey("cloud").getOrThrow().single().mediaUuid == "a")
                check(queryByContentHash("hash").getOrThrow().size == 1)
                check(queryByChecksum(hash).getOrThrow().size == 1)
                check(queryBySourceUrl(video.sourceUrl).getOrThrow().size == 1)
                check(queryByIdentityName("title").getOrThrow().size == 1)
                clearIdentity("a").getOrThrow()
                check(queryByIdentityName("title").getOrThrow().isEmpty())
                delete("a").getOrThrow()
                check(query("a").getOrThrow() == null)
            }
            "5 种索引指向同一条目"
        },
        scenario("资料与身份", "标识、指纹和关系", "创建两条媒体，验证关联、反查和删除") {
            media.upsertBatch(listOf(video, video.copy(uuid = "b", filePath = "/other.mp4"))).getOrThrow()
            with(mediaIdentity) {
                val id = JdcrDBMediaExternalId(mediaUuid = "a", provider = "lab", externalId = "42")
                val fp = JdcrDBMediaFingerprint(mediaUuid = "a", fingerprintType = "audio", algorithm = "sha256", fingerprintValue = "b".repeat(64))
                val relation = JdcrDBMediaRelation("a", "b", "related")
                upsertExternalId(id).getOrThrow()
                upsertFingerprint(fp).getOrThrow()
                upsertRelation(relation).getOrThrow()
                check(findByExternalId("lab", id.idType, "42").getOrThrow().single().mediaUuid == "a")
                check(findByFingerprint(fingerprintType = fp.fingerprintType, algorithm = fp.algorithm, fingerprintValue = fp.fingerprintValue).getOrThrow().size == 1)
                check(queryRelations("a").getOrThrow().size == 1)
                deleteRelation(relation).getOrThrow()
                deleteExternalId(id).getOrThrow()
                deleteFingerprint(fp).getOrThrow()
                check(queryExternalIds("a").getOrThrow().isEmpty() && queryFingerprints("a").getOrThrow().isEmpty())
            }
            "外部 ID、指纹、关联均可写入和移除"
        },
        scenario("资料与身份", "元数据与扩展", "验证详情、扩展、封面、演职员和轨道") {
            media.upsert(video).getOrThrow()
            with(mediaMetadata) {
                upsertProfile(JdcrDBMediaMetadataProfile("a")).getOrThrow()
                check(queryProfile("a").getOrThrow() != null && queryProfiles(listOf("a")).getOrThrow().size == 1)
                upsertExtension(JdcrDBMediaMetadataExtension("a", "test")).getOrThrow()
                check(queryExtension("a", "test").getOrThrow() != null && queryExtensions("a").getOrThrow().size == 1)
                upsertArtwork(JdcrDBMediaArtwork("poster", "a", "cover", localPath = "/poster.jpg")).getOrThrow()
                upsertCredit(JdcrDBMediaCredit(creditId = "star", mediaUuid = "a", personName = "示例", roleType = "actor")).getOrThrow()
                upsertFileStream(JdcrDBMediaFileStream("a", 0L, "video")).getOrThrow()
                check(queryArtwork("a").getOrThrow().size == 1 && queryCredits("a").getOrThrow().size == 1)
                check(queryFileStreams("a").getOrThrow().single().streamIndex == 0L)
                deleteArtwork("poster").getOrThrow()
                deleteCredit("star").getOrThrow()
                replaceArtwork("a", emptyList()).getOrThrow()
                replaceCredits("a", emptyList()).getOrThrow()
                replaceFileStreams("a", emptyList()).getOrThrow()
                deleteExtension("a", "test").getOrThrow()
                deleteProfile("a").getOrThrow()
                check(queryProfile("a").getOrThrow() == null && queryFileStreams("a").getOrThrow().isEmpty())
            }
            "5 组资料写入、查询、清理完成"
        },
        scenario("资料与身份", "媒体库与同步", "核对不同清晰度、语言、时间标记和待同步记录") {
            media.upsert(video).getOrThrow()
            with(mediaPlatform) {
                upsertLibrary(JdcrDBMediaLibrary(libraryId = "lib", libraryType = "local", displayName = "本机", rootUri = "file:///lab")).getOrThrow()
                check(queryLibrary("lib").getOrThrow() != null && queryLibraries().getOrThrow().size == 1)
                upsertRendition(JdcrDBMediaRendition(renditionId = "hd", mediaUuid = "a", uri = video.sourceUrl)).getOrThrow()
                check(queryRenditions("a").getOrThrow().size == 1 && queryRendition("hd").getOrThrow() != null)
                upsertLocalization(JdcrDBMediaLocalization("a", "zh", title = "影片")).getOrThrow()
                check(queryLocalization("a", "zh").getOrThrow()?.title == "影片" && queryLocalizations("a").getOrThrow().size == 1)
                upsertTimelineMarker(JdcrDBMediaTimelineMarker(markerId = "intro", mediaUuid = "a", markerType = "chapter", startMs = 0)).getOrThrow()
                check(queryTimelineMarkers("a").getOrThrow().size == 1)
                upsertSyncState(JdcrDBMediaSyncState("a", "cloud")).getOrThrow()
                check(querySyncState("a", "cloud").getOrThrow() != null && querySyncStates("a").getOrThrow().size == 1)
                check(queryPendingSyncStates("cloud").getOrThrow().size == 1)
                deleteSyncState("a", "cloud").getOrThrow()
                deleteTimelineMarker("intro").getOrThrow()
                deleteLocalization("a", "zh").getOrThrow()
                deleteRendition("hd").getOrThrow()
                deleteLibrary("lib").getOrThrow()
                check(queryLibraries().getOrThrow().isEmpty())
            }
            "媒体库 1 个、版本 1 个、语言 1 种、章节 1 个、待同步 1 条"
        },
        scenario("生命周期", "关闭与重开", "关闭后旧实例拒绝读，重新打开文件可恢复数据") { file ->
            media.upsert(video).getOrThrow()
            close()
            check(media.page(1, 0).isFailure)
            JdcrStore(file).use { check(it.media.find("a").getOrThrow()?.filePath == video.filePath) }
            "旧实例已失效，新实例读到 /film.mp4"
        }
    )
}
