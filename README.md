# JdcrDatabase

媒体库、下载历史、访问历史和日志缓存使用一份 SQLite 表结构。Android、iOS 和 JVM 共享查询、映射、事务与快照导出逻辑。只需要交换媒体数据的客户端可以单独使用媒体协议。

## 接入

在消费端仓库列表中加入 `maven("https://jitpack.io")`，将 `<version>` 换成同一个已发布版本。

| 使用位置 | Maven 坐标 |
| --- | --- |
| 已有 Android 工程 | `com.github.ljwx.JdcrDatabase:database:<version>` |
| Android、iOS、JVM 共享的数据库源集 | `com.github.ljwx.JdcrDatabase:jdcrdatabase:<version>` |
| Android、iOS、JVM、JS、Wasm JS 共用的媒体模型和快照协议 | `com.github.ljwx.JdcrDatabase:media-contract:<version>` |

数据库已经对外提供媒体协议。若项目同时构建 Web 端，可在 `commonMain` 引入 `media-contract`，将 `jdcrdatabase` 放在只覆盖 SQLite 目标的源集。Web 端没有同步 SQLite 驱动。

### 生命周期

数据库按进程首次使用时打开，随后复用。各平台都启用 SQLite 外键。

- Android 继续使用应用上下文和 `JdcrDatabase.db`，保留原有建库、升级、旧表结构修复和校验回调。日志仍可通过 `JdcrLogBase.dbServer = JdcrDBFeatLog` 接入，底层类型沿用 JdcrDevBase。
- iOS ARM64 使用 NativeSqliteDriver 的默认数据库目录，库名为 `JdcrDatabase.db`。
- JVM 使用 JDBC SQLite，默认在工作目录创建 `JdcrDatabase.db`。首次访问前可以用 JVM 参数 `-Djdcr.database.path=/path/to/file.db` 指定路径。测试进程单独使用内存数据库。

### 调用

使用原有的 `JdcrDBFeatMedia`、`JdcrDBFeatMediaDetails`、`JdcrDBFeatMediaSnapshot`、`JdcrDBFeatDownloadHistory`、`JdcrDBFeatVisitHistory` 和 `JdcrDBFeatLog` 等业务入口。

```kotlin
import com.jdcr.jdcrdatabase.visithistory.JdcrDBFeatVisitHistory
import com.jdcr.jdcrdatabase.visithistory.JdcrDBVisitHistory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

suspend fun recordVisit(visit: JdcrDBVisitHistory): List<JdcrDBVisitHistory> {
    JdcrDBFeatVisitHistory.upsert(visit).getOrThrow()
    return withContext(Dispatchers.IO) {
        JdcrDBFeatVisitHistory.queryRecent(limit = 20, offset = 0).getOrThrow()
    }
}
```

原有同步查询在调用线程执行，界面调用时应切换到 I/O 线程。挂起写入使用同一把互斥锁，事务内同步执行 SQL。常规异常通过 `Result.failure` 返回，协程取消和系统级错误向上传播。同步 SQL 执行中不会被强制打断，提交前检查到取消会回滚。已经提交的数据不会因调用方随后取消而撤回。

快照导出保持同一读事务，按页检查取消。回调只写本地输出，网络传输应在事务结束后进行。取消不会清除回调已经写出的内容。

## 从 Android 0.4.6 升级

- 保持 V6 表结构及原有 1 至 5 号迁移脚本。Android 旧数据库继续走原有修复逻辑。iOS 和 JVM 使用标准迁移链。
- 本次保留 Android 业务入口和包名。SQLDelight 从 1.5.5 升到 2.3.2，直接依赖旧驱动、生成的 Queries 或 `com.squareup.sqldelight` 的代码需迁到 `app.cash.sqldelight` 并重新编译。手写绑定参数从下标 0 开始。不要混用不同版本的数据库与媒体协议。
- 仓库使用 Kotlin 2.4.21、Gradle 9.5.0、AGP 9.3.1、JDK 17 和 Android SDK 37.1，最低 Android API 24。旧 Kotlin 1.7 编译器无法直接消费新版 Kotlin 元数据。
- 新增字段时同步维护建表 SQL、增量迁移、旧库修复与测试。媒体快照的协议版本与 SQLite 版本分开管理。

## 验证

```sh
./gradlew :jdcrdatabase:jvmTest :media-contract:jvmTest :media-contract:testAndroidHostTest :app:assembleDebug
./gradlew :jdcrdatabase:compileKotlinIosArm64 :media-contract:compileKotlinJs :media-contract:compileKotlinWasmJs
./gradlew -Dmaven.repo.local="$(mktemp -d)" -Pversion=local-check :jdcrdatabase:publishToMavenLocal :media-contract:publishToMavenLocal
```

JVM 集成测试覆盖并发访问、下载回读、日志批写与筛选、取消和回滚。迁移测试覆盖 V5 到 V6、历史列顺序和新增列。Android 原库升级回调和 iOS 真机读写仍需在设备上验证。本地 Maven 解析无法代替远端发布验证。
