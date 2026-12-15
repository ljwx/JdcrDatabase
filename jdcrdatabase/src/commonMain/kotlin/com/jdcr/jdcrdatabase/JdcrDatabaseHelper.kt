package com.jdcr.jdcrdatabase

import app.cash.sqldelight.db.SqlDriver
import com.jdcr.database.JdcrDatabase
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal const val DB_NAME = "JdcrDatabase.db"
internal expect fun openDriver(): SqlDriver
internal fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

internal inline fun <T> dbResult(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (failure: Exception) {
    Result.failure(failure)
}

internal object JdcrDatabaseHelper {
    private val writeMutex = Mutex()
    val db by lazy { JdcrDatabase(openDriver()) }

    suspend fun <T> withWriteTransaction(block: () -> T): T = withContext(Dispatchers.IO) {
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
