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
