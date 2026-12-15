package com.jdcr.jdcrdatabase

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jdcr.database.JdcrDatabase
import java.util.Properties

internal actual fun openDriver(name: String): SqlDriver = JdbcSqliteDriver(
    url = "jdbc:sqlite:" + if (name == DB_NAME) System.getProperty("jdcr.database.path", name) else name,
    properties = Properties().apply { setProperty("foreign_keys", "true") },
    schema = JdcrDatabase.Schema,
)
