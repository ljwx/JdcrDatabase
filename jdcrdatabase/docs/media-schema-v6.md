# 媒体数据库 v6

`jdcrdatabase` 负责本地媒体数据的表结构、迁移、事务、CRUD、查询、去重线索、播放状态、播放历史和可传输快照。App 只负责界面、用户输入、扫描/刮削参数、网络上传和结果展示；Server 负责接收快照、冲突策略和服务端数据库写入。

快照模块是只读适配层。删除 `JdcrDBFeatMediaSnapshot` 不会影响任何媒体写入、查询或播放逻辑。

## 数据分层

| 数据域 | 主要表 | 用途 |
|---|---|---|
| 核心媒体 | `media_list` | 文件名、路径、类型、来源、基础标题、基础技术参数 |
| 文件档案 | `media_file_profile` | 目录根、相对路径、手动身份、哈希、来源 URL、编码和扩展数据 |
| 用户状态 | `media_user_state` | 多用户评分、收藏、进度、播放次数、隐藏、笔记和个人标签 |
| 身份与去重 | `media_external_id`、`media_fingerprint`、`media_relation` | 外部 ID、文件/内容指纹、重复或版本关系 |
| 刮削元数据 | `media_metadata_*`、`media_artwork`、`media_credit` | 电影、剧集、音乐的通用元数据、海报、演职员和扩展命名空间 |
| 文件流 | `media_file_stream` | 视频、音频、字幕流信息 |
| 合集 | `media_collection*` | 系列、季、歌单、专辑等集合及顺序 |
| 播放行为 | `media_playback_history` | 每次播放会话；与当前播放进度分开保存 |
| 可选平台能力 | `media_library`、`media_rendition`、`media_localization`、`media_timeline_marker`、`media_sync_state` | 媒体库根目录、多版本、国际化、时间点和同步状态 |

`media_list` 作为兼容核心被冻结，新能力进入独立表，避免以后持续给大表补列。通用但不常用的数据可放入各域的 `extension_json` 或 `metadata_json`，调用方负责 JSON 序列化格式和版本。

## 主要 API

| 对象 | 职责 |
|---|---|
| `JdcrDBFeatMedia` | 核心媒体增删改、扫描同步、分页、目录浏览和多字段搜索 |
| `JdcrDBFeatMediaProfile` | 文件档案、手动身份、来源键、哈希和目录查询 |
| `JdcrDBFeatMediaUserState` | 多用户播放进度、收藏、评分、笔记和隐藏状态 |
| `JdcrDBFeatMediaIdentity` | 外部 ID、指纹和媒体关系 |
| `JdcrDBFeatMediaMetadata` | 刮削资料、扩展、海报、演职员和流信息 |
| `JdcrDBFeatMediaCollection` | 合集及成员关系 |
| `JdcrDBFeatMediaPlaybackHistory` | 播放会话、最近/活跃记录、软删除和保留期清理 |
| `JdcrDBFeatMediaDetails` | 单媒体完整聚合和原子写入 |
| `JdcrDBFeatMediaSnapshot` | 游标分页导出媒体、标签、详情和播放历史 |

## 手动身份

真实文件名、手动身份和刮削标题是三个不同概念。扫描或重新刮削不会覆盖手动身份。

```kotlin
JdcrDBFeatMediaProfile.setIdentity(
    mediaUuid = mediaUuid,
    identityName = "稻香.mp4",
    identitySource = "manual",
).getOrThrow()

val matches = JdcrDBFeatMediaProfile
    .queryByIdentityName("稻香.mp4")
    .getOrThrow()
```

清空身份必须显式调用 `clearIdentity`。`JdcrDBFeatMedia.upsert` 中空的身份字段不会意外擦除已有身份。

## 分页和搜索

```kotlin
val result = JdcrDBFeatMedia.search(
    JdcrDBMediaSearchQuery(
        keyword = "稻香",
        field = JdcrMediaSearchField.FILE_NAME,
        rootId = "music-library",
        limit = 50,
        offset = 0,
    )
).getOrThrow()

val exactFile = JdcrDBFeatMedia.queryByFileName("稻香.mp4").getOrThrow()
val exactUrl = JdcrDBFeatMedia.queryBySourceUrlExact(sourceUrl).getOrThrow()
val folder = JdcrDBFeatMedia.queryByFolder(
    rootId = "music-library",
    relativePath = "concert/2025",
    recursive = false,
    limit = 50,
    offset = 0,
).getOrThrow()
```

搜索字段支持 `any`、`file_name`、`file_path`、`identity`、`source_url`、`title`、`creator` 和 `external_id`。包含搜索按字面量处理 `%`、`_`，不会把 URL 字符误当 SQL 通配符。

性能约束：

- 文件路径、精确文件名、精确来源 URL、目录根、手动身份、来源键、内容哈希、SHA-256、外部 ID 和指纹都有索引查询入口。
- 模糊包含搜索需要扫描候选行，适合用户主动搜索，不应用于后台逐文件去重。中文文件名采用字面包含匹配，暂不引入分词规则不稳定的 FTS。
- 普通列表使用 `limit/offset`；大规模快照使用单调自增行 ID 的游标分页，不受深分页退化影响。
- 批量写入应由调用方按 200 至 500 条分批。库在每批内使用单事务，避免逐条提交。
- 快照详情按整页批量查询各子表，不随媒体条数产生 N+1 查询。
- 所有库内写事务自动调度到 `Dispatchers.IO`；同步读 API 由调用方避免在 UI 主线程执行大查询。

## 播放状态和历史

`media_user_state` 保存“现在播到哪里”；`media_playback_history` 保存“每次怎么播放”。写历史时是否同步当前状态由调用方明确决定，不内置自动完成判定。

```kotlin
JdcrDBFeatMediaPlaybackHistory.upsert(
    JdcrDBMediaPlaybackWrite(
        history = history,
        userStatePatch = JdcrDBMediaUserStatePatch(
            watchProgressMs = history.endPositionMs,
            lastPlayedAt = history.lastEventAt,
        ),
    )
).getOrThrow()
```

历史支持按用户、媒体、媒体类型查询，支持活跃会话、软删除、整用户清空和按时间保留期物理清理。

## App 到 Server 的数据迁移

1. App 调用 `exportConsistent`。该 API 在一个读事务中捕获 manifest、全部媒体页和全部播放历史页，是真正的时点一致快照。
2. 回调中只应将 DTO 序列化到 App 本地临时文件，不得进行网络请求或调用其他数据库 API，避免长时间占用事务。
3. `exportConsistent` 返回后，App 再上传本地快照文件；数据库库不依赖网络或具体序列化框架。
4. Server 校验 `formatVersion`，先幂等写入媒体核心和合集，再写子记录、关系及播放历史。

如果业务更看重断点重试，也可先调用 `createManifest()`，再将 `maxMediaCursor` / `maxPlaybackHistoryCursor` 传给 `exportPage` / `exportPlaybackHistoryPage`。这种模式会排除 manifest 之后新增的行，但页与页之间的更新或删除仍可见，不等同于时点一致快照。

建议的服务端幂等键：媒体用 `uuid`，历史用 `historyId`，外部 ID、指纹和合集成员使用各自复合主键。跨媒体关系可能指向后续页面，因此 Server 应先完成所有媒体核心写入，再处理关系和合集成员。冲突策略由 Server 按 `updatedAt`、来源优先级或用户选择决定，不硬编码进本地数据库。

媒体快照包含媒体标签、全部用户作用域的状态和时间点、刮削资料、身份、指纹、合集、多版本和播放历史。它有意不包含下载任务内部数据、通用网页访问历史、请求头、Cookie、令牌或账号信息，防止迁移媒体资料时连带上传敏感运行数据。

`JdcrDBMediaWriteBundle.replaceChildLists = true` 只替换非用户作用域的子列表。时间点必须通过 `timelineMarkerScopesToReplace` 显式指定要替换的 `ownerScope`，未列出的其他用户数据不会被删除。

## 升级和兼容

数据库版本从 v5 升到 v6 时创建分层表，并一次性回填文件档案、本地用户状态、平台内容 ID 和基础元数据。旧的孤儿标签会在升级时清理，新标签通过外键级联到媒体。`jdcr_schema_state` 记录回填和结构校验状态，正常启动不会重复扫描全部表。升级只有在表、列、关键索引、外键和 SQLite 完整性全部验证通过后才会提交。

迁移脚本、幂等修复逻辑和真实 SQLite v5→v6 回归测试必须同时保留。发布新依赖前至少运行：

```shell
./gradlew :jdcrdatabase:verifySqlDelightMigration \
  :jdcrdatabase:testDebugUnitTest \
  :jdcrdatabase:assembleRelease
```
