package com.jdcr.jdcrdatabase

import app.cash.sqldelight.db.SqlDriver
import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrdatabase.downloadhistory.JdcrDBFeatDownloadHistory
import com.jdcr.jdcrdatabase.logcache.JdcrDBFeatLog
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaCollection
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaDetails
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaIdentity
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaMetadata
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaPlatform
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaPlaybackHistory
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaProfile
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaSnapshot
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMedia
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaTag
import com.jdcr.jdcrdatabase.media.JdcrDBFeatMediaUserState
import com.jdcr.jdcrdatabase.visithistory.JdcrDBFeatVisitHistory
import kotlin.time.Clock
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal const val DB_NAME = "JdcrDatabase.db"
internal expect fun openDriver(name: String): SqlDriver
internal fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

internal inline fun <T> dbResult(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (failure: Exception) {
    Result.failure(failure)
}

internal val defaultStore = JdcrStore(DB_NAME)

/** 每个实例绑定一个库。首次操作时打开，关闭后不再接收新操作，最后一个操作退出时释放连接。 */
class JdcrStore(name: String) : AutoCloseable {
    init { require(name.isNotBlank()) }

    private val driver = lazy { openDriver(name) }
    internal val db by lazy { JdcrDatabase(driver.value) }
    private val writeMutex = Mutex()
    private val lifecycle = SynchronizedObject()
    private var active = 0
    private var closed = false

    val downloadHistory by lazy { JdcrDBFeatDownloadHistory(this) }
    val log by lazy { JdcrDBFeatLog(this) }
    val media by lazy { JdcrDBFeatMedia(this) }
    val mediaCollection by lazy { JdcrDBFeatMediaCollection(this) }
    val mediaDetails by lazy { JdcrDBFeatMediaDetails(this) }
    val mediaIdentity by lazy { JdcrDBFeatMediaIdentity(this) }
    val mediaMetadata by lazy { JdcrDBFeatMediaMetadata(this) }
    val mediaPlatform by lazy { JdcrDBFeatMediaPlatform(this) }
    val mediaPlaybackHistory by lazy { JdcrDBFeatMediaPlaybackHistory(this) }
    val mediaProfile by lazy { JdcrDBFeatMediaProfile(this) }
    val mediaSnapshot by lazy { JdcrDBFeatMediaSnapshot(this) }
    val mediaTag by lazy { JdcrDBFeatMediaTag(this) }
    val mediaUserState by lazy { JdcrDBFeatMediaUserState(this) }
    val visitHistory by lazy { JdcrDBFeatVisitHistory(this) }

    internal inline fun <T> result(block: () -> T): Result<T> = dbResult {
        synchronized(lifecycle) {
            check(!closed) { "Database is closed" }
            active++
        }
        try {
            block()
        } finally {
            val release = synchronized(lifecycle) {
                active -= 1
                active == 0 && closed
            }
            if (release) closeDriver()
        }
    }

    override fun close() {
        val release = synchronized(lifecycle) {
            if (closed) return
            closed = true
            active == 0
        }
        if (release) closeDriver()
    }

    private fun closeDriver() {
        if (driver.isInitialized()) driver.value.close()
    }

    internal suspend fun <T> withWriteTransaction(block: () -> T): T = withContext(Dispatchers.IO) {
        val context = coroutineContext
        writeMutex.withLock {
            context.ensureActive()
            db.transactionWithResult {
                val result = block()
                // 同步 SQL 没有挂起点，在提交前检查执行期间到达的取消请求。
                context.ensureActive()
                result
            }
        }
    }
}
