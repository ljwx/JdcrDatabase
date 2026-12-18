package com.jdcr.jdcrdatabase

import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrbase.app.JdcrAppUtils
import com.jdcr.jdcrdatabase.util.JdcrDatabaseLog

internal actual fun openDriver(name: String): SqlDriver = AndroidSqliteDriver(
    schema = JdcrDatabase.Schema,
    context = JdcrAppUtils.getAppContext(),
    name = name,
    callback = object : AndroidSqliteDriver.Callback(JdcrDatabase.Schema) {
        override fun onConfigure(db: SupportSQLiteDatabase) {
            super.onConfigure(db)
            db.setForeignKeyConstraintsEnabled(true)
        }

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            JdcrDatabaseLog.i("数据库已创建，版本 ${JdcrDatabase.Schema.version}")
            JdcrSchemaPatch.applyAndVerify(db)
        }

        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {
            JdcrDatabaseLog.i("数据库开始升级 $oldVersion -> $newVersion")
            super.onUpgrade(db, oldVersion, newVersion)
            JdcrSchemaPatch.applyAndVerify(db)
            JdcrDatabaseLog.i("数据库升级完成 $oldVersion -> $newVersion")
        }

        override fun onCorruption(db: SupportSQLiteDatabase) {
            JdcrDatabaseLog.e(
                "数据库损坏，系统默认处理可能重建空库",
                null,
            )
            super.onCorruption(db)
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            JdcrSchemaPatch.applyAndVerifyIfNeeded(db)
            // WAL 允许读写并发，NORMAL 在断电时可能丢失最近提交。
            db.query("PRAGMA journal_mode=WAL").use { /* no-op */ }
            db.execSQL("PRAGMA synchronous=NORMAL;")
        }
    }
)
