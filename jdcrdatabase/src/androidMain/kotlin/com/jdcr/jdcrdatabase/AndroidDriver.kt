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
