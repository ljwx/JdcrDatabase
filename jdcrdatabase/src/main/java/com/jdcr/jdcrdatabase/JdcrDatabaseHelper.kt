package com.jdcr.jdcrdatabase

import androidx.sqlite.db.SupportSQLiteDatabase
import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrbase.app.JdcrAppUtils
import com.jdcr.jdcrbase.coroutine.JdcrSafeCoroutineScope
import com.jdcr.jdcrdatabase.util.JdcrDatabaseLog
import com.squareup.sqldelight.android.AndroidSqliteDriver
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal object JdcrDatabaseHelper {
    private const val DB_NAME = "JdcrDatabase.db"
    private val writeMutex = Mutex()

    private val dbScope by lazy {
        JdcrSafeCoroutineScope(
            defaultDispatcher = Dispatchers.IO,
            tag = "jdcr_database_scope"
        ) { throwable ->
            JdcrDatabaseLog.e("数据库协程任务异常", throwable)
        }
    }

    private val driver by lazy {
        AndroidSqliteDriver(
            schema = JdcrDatabase.Schema,
            context = JdcrAppUtils.getAppContext(),
            name = DB_NAME,
            callback = object : AndroidSqliteDriver.Callback(JdcrDatabase.Schema) {
                override fun onConfigure(db: SupportSQLiteDatabase) {
                    super.onConfigure(db)
                    db.setForeignKeyConstraintsEnabled(true)
                }

                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    JdcrDatabaseLog.i("database created, schema=${JdcrDatabase.Schema.version}")
                    JdcrSchemaPatch.applyAndVerify(db)
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {
                    JdcrDatabaseLog.i("database upgrade $oldVersion -> $newVersion")
                    super.onUpgrade(db, oldVersion, newVersion)
                    JdcrSchemaPatch.applyAndVerify(db)
                    JdcrDatabaseLog.i("database upgrade finished $oldVersion -> $newVersion")
                }

                override fun onCorruption(db: SupportSQLiteDatabase) {
                    JdcrDatabaseLog.e(
                        "database corrupted: ${db.path}. default handler may recreate empty db",
                        null,
                    )
                    super.onCorruption(db)
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    JdcrSchemaPatch.applyAndVerifyIfNeeded(db)
                    // 关键步骤：WAL + NORMAL 在移动端可兼顾并发和落盘性能
                    db.query("PRAGMA journal_mode=WAL").use { /* no-op */ }
                    db.execSQL("PRAGMA synchronous=NORMAL;")
                }
            }
        )
    }

    val db by lazy { JdcrDatabase(driver) }

    suspend fun <T> withWriteTransaction(block: () -> T): T {
        // 关键步骤：串行化写入，降低并发写锁冲突概率
        return withContext(Dispatchers.IO) {
            writeMutex.withLock {
                db.transactionWithResult { block() }
            }
        }
    }

    fun launchDb(
        taskName: String = "db_task",
        block: suspend CoroutineScope.() -> Unit
    ): Job {
        return dbScope.launch(context = CoroutineName(taskName), block = block)
    }

    fun <T> asyncDb(
        taskName: String = "db_async_task",
        block: suspend CoroutineScope.() -> T
    ): Deferred<T> {
        return dbScope.async(context = CoroutineName(taskName), block = block)
    }

}
