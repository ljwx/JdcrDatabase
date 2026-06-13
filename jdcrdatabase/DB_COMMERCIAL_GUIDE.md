# jdcrdatabase 商用落地指南

本指南对应 `jdcrdatabase` 当前实现，目标是：高并发可用、可迁移、可维护。

## 1. 现在有哪些商用能力

- 事务：批量写入统一走事务，避免部分成功导致脏数据。
- 并发：写操作串行化（`Mutex`），减少 SQLite 写锁冲突。
- 性能：启用 `WAL` + `synchronous=NORMAL`，读写并发和写入吞吐更稳定。
- 防爆：日志和媒体查询统一分页，日志支持“按天数 + 条数”双重清理。
- 升级：提供 `1.sqm` 迁移脚本，兼容老库字段变更。

## 2. 表语义说明（你关心的）

`log_cache` 保持你的语义：

- `prefix`：日志前缀，用于快速筛选业务域。
- `feature`：功能模块（如 `camera` / `db`）。
- `suffix`：模块内细分动作（如 `qrcode` / `insert`）。
- `log_tag`：完整标识（示例：`ct_camera_qrcode`）。
- `version_code` / `version_name`：App 版本信息。

`media_list` 保持媒体主流程，支持软删除和播放统计。

## 3. dblog 核心 API

核心 API 在 `JdcrDBLog`：

- `suspend fun insert(payload: JdcrLogData)`
- `suspend fun insertBatch(payloadList: List<JdcrLogData>)`
- `fun queryRecent(limit, offset)`
- `fun queryByFeature(feature, limit, offset)`
- `suspend fun cleanup(retainDays, maxRows)`

完整调用示例见 `USAGE_EXAMPLES.md`。

## 4. dbmedia 核心 API

核心 API 在 `JdcrDBMedia`：

- `suspend fun upsert(payload: MediaPayload)`
- `suspend fun upsertBatch(payloadList: List<MediaPayload>)`
- `fun queryValid(limit, offset)`
- `fun queryByCategory(category, limit, offset)`
- `suspend fun increasePlayCount(uuid)`
- `suspend fun softDelete(uuid)`

完整调用示例见 `USAGE_EXAMPLES.md`。

## 5. `.sq` 语法和用法（重点）

下面是 SQLDelight 在本库里最常用的写法，看懂这几条就能自己改 `tasksq`。

### 5.1 查询命名语法

在 `.sq` 里，先写“方法名 + 冒号”，下一行开始写 SQL：

```sql
selectByUuid:
SELECT * FROM media_list
WHERE uuid = :uuid;
```

生成后 Kotlin 会有同名方法 `selectByUuid(uuid)`。

### 5.2 参数写法

- 位置参数：`?`
- 命名参数（本库当前使用）：`:name`

示例：

```sql
selectPage:
SELECT * FROM log_cache
ORDER BY timestamp DESC
LIMIT :limit OFFSET :offset;
```

### 5.3 常见 CRUD 模板

插入：

```sql
insertLog:
INSERT INTO log_cache(log_tag, message, level, timestamp)
VALUES (:log_tag, :message, :level, :timestamp);
```

更新：

```sql
updateStatus:
UPDATE media_list
SET status = :status, update_time = :updateTime
WHERE uuid = :uuid;
```

删除：

```sql
deleteByUuid:
DELETE FROM media_list
WHERE uuid = :uuid;
```

分页查询：

```sql
selectAllValid:
SELECT * FROM media_list
WHERE status = 0
ORDER BY create_time DESC
LIMIT :limit OFFSET :offset;
```

### 5.4 索引和查询顺序

- where 里高频过滤字段放索引前缀（如 `feature`、`category`）。
- order by 字段尽量跟在组合索引后缀（如 `timestamp DESC`）。
- 先用真实业务 SQL 看执行计划，再决定是否加索引，避免过度索引拖慢写入。

### 5.5 `.sq` 修改后的工作流

1. 修改 `tasksq/*.sq`（或迁移 `*.sqm`）。
2. 执行构建，让 SQLDelight 重新生成代码。
3. 在 Kotlin 调用新方法并补测试。

## 6. SQL 文件怎么读（tasksq）

- `LogCache.sq`
  - `insertLog`：单条写入。
  - `selectLogs/selectByFeature/selectByPrefix/selectByLevel`：全部是分页查询。
  - `deleteOldLogs + deleteLogsOverLimit`：日志生命周期管理。
- `MediaList.sq`
  - `insertMedia`：`INSERT OR REPLACE`，处理同步冲突。
  - `selectAllValid/selectByCategory`：默认只查 `status=0` 有效数据。
  - `updateStatus`：软删除/恢复。
  - `updatePlayCount`：播放量原子递增。
  - `selectRandomByRoundTarget`：按轮次阈值随机取（`play_count < roundTarget`）。
  - `selectRandomLeastPlayed`：兜底取最少播放项并随机。
  - `resetPlayCountForAllValid`：重置模式下全量清零。

SQL 文件里我已经加了关键注释，按“建表 -> 索引 -> 查询/更新语句”顺序阅读即可。

## 7. 迁移注意事项

- 迁移文件：`src/main/sqldelight/tasksq/1.sqm`
- 作用：把旧结构升级到新结构，保留历史数据并重建索引。
- 建议上线前做三类测试：
  1. 空库安装测试（新装）
  2. 老版本升级测试（带历史数据）
  3. 大数据量压测（日志 5w+、媒体 2w+）

## 8. 线上参数建议（可按业务调整）

- 日志保留天数：`7` 天
- 日志最大条数：`10_000`
- 列表分页：`20~50` 条/页

如果你后面要加“按用户/设备维度分库”或“日志上报队列”，可以在现有结构上直接扩展，不需要推倒重来。

## 9. 随机播放轮次策略（你这次的需求）

### 9.1 目标

- 第 1 轮：优先取 `play_count < 1`（即未播放）。
- 第 2 轮：若采用累加策略，则取 `play_count < 2`。
- 第 N 轮：同理取 `play_count < N`。

### 9.2 两种模式

- `RESET_PLAY_COUNT`
  - 当前轮次播完后，执行全量清零，再从第 1 轮开始。
- `ACCUMULATE_TARGET`
  - 当前轮次播完后，不清零，直接把 `roundTarget + 1`。

### 9.3 代码入口

`JdcrDBMedia` 提供：

- `suspend fun pickRandomPlayable(roundTarget)`
- `fun setRoundMode(mode)`

### 9.4 验证示例

完整验证代码见 `USAGE_EXAMPLES.md`。

你可以观察日志中的：

- `usedRound`：本次真正用于筛选的轮次阈值
- `nextRound`：建议下一次调用时携带的轮次阈值
- `playCountAfter`：本次播放成功后+1的结果
