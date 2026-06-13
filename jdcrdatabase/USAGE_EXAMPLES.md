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

## 2. upsert 媒体数据（JdcrDBMedia）

```kotlin
import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.media.JdcrDBMedia

JdcrDatabaseHelper.launchDb("biz_media_upsert") {
    val now = System.currentTimeMillis()
    val payload = JdcrDBMedia.MediaPayload(
        uuid = "media_demo_001",
        fileName = "funny_cat.mp4",
        filePath = "/sdcard/Movies/funny_cat.mp4",
        fileSize = 5L * 1024L * 1024L,
        fileSuffix = "mp4",
        mimeType = "video/mp4",
        mediaType = "local_video",
        sourceFrom = "local",
        mediaLevel = 1L,
        title = "搞笑猫咪",
        subTitle = "翻跟头合集",
        description = "一只会翻跟头的猫",
        coverPath = null,
        durationMs = 15_000L,
        createTime = now,
        updateTime = now,
        category = "funny",
        categoryChild = "cat",
        tagRoot = "pet",
        tagMain = "funny",
        tagSub = "cat",
        author = "user_123",
        status = 0L,
        playCount = 0L,
        likeCount = 0L,
        collectCount = 0L,
        playWeight = 100L
    )
    JdcrDBMedia.upsert(payload)
}
```

## 3. 媒体查询示例

```kotlin
val page = JdcrDBMedia.queryValid(limit = 20, offset = 0).getOrElse { emptyList() }
val byCategory = JdcrDBMedia.queryByCategory(category = "funny", limit = 20, offset = 0).getOrElse { emptyList() }
val byTagRoot = JdcrDBMedia.queryByTagRoot(tagRoot = "pet", limit = 20, offset = 0).getOrElse { emptyList() }
val byTagMain = JdcrDBMedia.queryByTagMain(tagMain = "funny", limit = 20, offset = 0).getOrElse { emptyList() }
val byTagSub = JdcrDBMedia.queryByTagSub(tagSub = "cat", limit = 20, offset = 0).getOrElse { emptyList() }
val bySource = JdcrDBMedia.queryBySourceFrom(sourceFrom = "local", limit = 20, offset = 0).getOrElse { emptyList() }
val byLevel = JdcrDBMedia.queryByMediaLevel(mediaLevel = 1L, limit = 20, offset = 0).getOrElse { emptyList() }
val byCombo = JdcrDBMedia.queryByTagMainSourceLevel(
    tagMain = "funny",
    sourceFrom = "local",
    mediaLevel = 1L,
    limit = 20,
    offset = 0
)
```

## 4. 随机播放轮次策略

```kotlin
JdcrDBMedia.setRoundMode(JdcrDBMedia.RoundMode.ACCUMULATE_TARGET)

JdcrDatabaseHelper.launchDb("biz_media_random_play") {
    val pickResult = JdcrDBMedia.pickRandomPlayable(roundTarget = 1L).getOrNull() ?: return@launchDb
    val media = pickResult.item ?: return@launchDb

    // 播放成功后再累加
    JdcrDBMedia.increasePlayCount(uuid = media.uuid, updateTime = System.currentTimeMillis())
}
```

重置模式示例：

```kotlin
JdcrDBMedia.setRoundMode(JdcrDBMedia.RoundMode.RESET_PLAY_COUNT)
```

## 5. 软删除示例

```kotlin
JdcrDatabaseHelper.launchDb("biz_media_soft_delete") {
    JdcrDBMedia.softDelete(uuid = "media_demo_001")
}
```
