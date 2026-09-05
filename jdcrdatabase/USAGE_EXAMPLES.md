# jdcrdatabase 使用示例

本文件集中放置 `jdcrdatabase` 的调用示例，业务代码可按需复制调整。

## 1. 写入与查询日志（JdcrDBLog）

```kotlin
import com.jdcr.jdcrbase.log.JdcrLogData
import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.logcache.JdcrDBLog

JdcrDatabaseHelper.launchDb("biz_log_write") {
    val payload = JdcrLogData(
        logTag = "ct_camera_qrcode",
        message = "二维码识别成功",
        level = 4,
        timestamp = System.currentTimeMillis(),
        throwable = null,
        tagSplit = Triple("ct", "camera", "qrcode"),
        versionCode = 12001,
        versionName = "1.2.1",
        extraData = """{"source":"scan_page"}"""
    )
    JdcrDBLog.insert(payload)

    val logs = JdcrDBLog.queryByFeature(feature = "camera", limit = 20, offset = 0)
    // TODO: 在这里处理 logs
}
```

批量写入与清理：

```kotlin
JdcrDatabaseHelper.launchDb("biz_log_batch") {
    val now = System.currentTimeMillis()
    val batch = (1..50).map { i ->
        JdcrLogData(
            logTag = "ct_camera_qrcode",
            message = "批量日志-$i",
            level = 4,
            timestamp = now + i,
            throwable = null,
            tagSplit = Triple("ct", "camera", "qrcode"),
            versionCode = 12001,
            versionName = "1.2.1",
            extraData = null
        )
    }
    JdcrDBLog.insertBatch(batch)
    JdcrDBLog.cleanup(retainDays = 7, maxRows = 10_000L)
}
```

组合筛选与分页：

```kotlin
val page = JdcrDBFeatLog.queryPage(
    filter = JdcrDBLogFilter(
        feature = "network",
        minLevel = 5,
        startTimestamp = startTime,
        endTimestamp = endTime,
        keyword = "timeout",
    ),
    limit = 100,
    offset = 0,
).getOrThrow()

val cleanup = JdcrDBFeatLog.cleanup(retainDays = 7, maxRows = 10_000L)
    .getOrThrow()
// cleanup.deletedByAge / deletedByLimit / totalDeleted
```

`queryPage` 可组合 `logTag`、`prefix`、`feature`、`suffix`、`minLevel`、时间范围、版本和关键词，并返回当前页与总数。旧的 `read/readTag/readFeature` 为兼容接口，大时间范围应优先使用 `queryPage`。维护 API 还包括 `deleteBefore`、`prune`、`clearByTag`、`clearByPrefix`、`clearByFeature` 和 `clearAll`。

## 2. upsert 媒体数据（JdcrDBFeatMedia）

分类请用 `media_form` + `JdcrDBFeatMediaTag`，完整示例见 `docs/media-catalog.md`。

```kotlin
import com.jdcr.jdcrdatabase.media.JdcrDBDataMedia
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMedia
import com.jdcr.jdcrdatabase.media.JdcrMediaCatalog

suspend fun upsertDemo() {
    val now = System.currentTimeMillis()
    JdcrDBFeatMedia.upsert(
        JdcrDBDataMedia(
            uuid = "media_demo_001",
            fileName = "funny_cat.mp4",
            filePath = "/sdcard/Movies/funny_cat.mp4",
            fileSize = 5L * 1024L * 1024L,
            fileSuffix = "mp4",
            mimeType = "video/mp4",
            mediaType = "video",
            sourceFrom = "local",
            privacy = JdcrMediaCatalog.Privacy.PUBLIC,
            mediaForm = JdcrMediaCatalog.MediaForm.SHORT_VIDEO,
            title = "搞笑猫咪",
            durationMs = 15_000L,
            createTime = now,
            updateTime = now,
            playWeight = 100L,
        )
    ).getOrThrow()
}
```

## 3. 媒体查询示例

```kotlin
val page = JdcrDBFeatMedia.queryValid(limit = 20, offset = 0).getOrElse { emptyList() }
val byForm = JdcrDBFeatMedia.queryByMediaForm(
    mediaForm = JdcrMediaCatalog.MediaForm.FOOD,
    limit = 20,
    offset = 0,
).getOrElse { emptyList() }
val bySource = JdcrDBFeatMedia.queryBySourceFrom(sourceFrom = "local", limit = 20, offset = 0)
    .getOrElse { emptyList() }
val byLevel = JdcrDBFeatMedia.queryByMediaLevel(mediaLevel = 1L, limit = 20, offset = 0)
    .getOrElse { emptyList() }
val recommend = JdcrDBFeatMedia.queryRecommendPool(limit = 20, offset = 0).getOrElse { emptyList() }
```

## 4. 随机播放轮次策略

```kotlin
JdcrDBFeatMedia.setRoundMode(JdcrDBFeatMedia.RoundMode.ACCUMULATE_TARGET)

JdcrDatabaseHelper.launchDb("biz_media_random_play") {
    val pickResult = JdcrDBFeatMedia.pickRandomPlayable(roundTarget = 1L).getOrNull() ?: return@launchDb
    val media = pickResult.item ?: return@launchDb

    // 播放成功后再累加
    JdcrDBFeatMedia.increasePlayCount(uuid = media.uuid, updateTime = System.currentTimeMillis())
}
```

重置模式示例：

```kotlin
JdcrDBFeatMedia.setRoundMode(JdcrDBFeatMedia.RoundMode.RESET_PLAY_COUNT)
```

## 5. 软删除示例

```kotlin
JdcrDatabaseHelper.launchDb("biz_media_soft_delete") {
    JdcrDBFeatMedia.softDelete(uuid = "media_demo_001")
}
```

## 6. v6 媒体库能力

完整的数据分层、性能边界和 App→Server 快照流程见 [`docs/media-schema-v6.md`](docs/media-schema-v6.md)。

```kotlin
// 文件名、路径、手动身份、来源 URL、标题、作者和外部 ID 均可分页搜索。
val page = JdcrDBFeatMedia.searchByFileName("稻香", limit = 50, offset = 0)
    .getOrThrow()

// 手工身份独立于真实文件名和刮削标题，重扫不会覆盖。
JdcrDBFeatMediaProfile.setIdentity(
    mediaUuid = "media_demo_001",
    identityName = "稻香.mp4",
).getOrThrow()

// 大数据迁移在单个读事务内生成一致快照。
// snapshotWriter 只写 App 本地临时文件，回调中不要访问网络或数据库。
val manifest = JdcrDBFeatMediaSnapshot.exportConsistent(
    pageSize = 100,
    userScope = JdcrMediaUserScope.LOCAL,
    onManifest = snapshotWriter::writeManifest,
    onMediaPage = snapshotWriter::writeMediaPage,
    onPlaybackHistoryPage = snapshotWriter::writePlaybackHistoryPage,
).getOrThrow()

val snapshotFile = snapshotWriter.finish(manifest)
upload(snapshotFile) // 事务结束后再上传
```

也可以直接按行写入版本化 JSON 快照，避免在内存中组装整个媒体库：

```kotlin
val manifest = outputFile.bufferedWriter().use { writer ->
    JdcrDBFeatMediaSnapshot.exportConsistentJsonLines(
        onLine = { line ->
            writer.appendLine(line)
        },
        pageSize = 100,
        userScope = JdcrMediaUserScope.LOCAL,
    ).getOrThrow()
}

upload(outputFile) // 导出事务完成后再上传
```

Server 按行使用 `JdcrMediaSnapshotCodec.decode`，将每一帧交给
`JdcrMediaSnapshotStreamValidator.accept`；全部写入暂存事务后调用 `finish`，校验数量和游标无误再提交。共享契约模块不包含 Android、SQLDelight 行类型或 Server 任务模型。
每个快照只包含 `userScope` 指定用户的状态、时间线和播放历史；不会把其他本地用户的私有数据一起上传。
