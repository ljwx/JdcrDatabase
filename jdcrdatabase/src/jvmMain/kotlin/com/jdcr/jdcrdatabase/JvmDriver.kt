package com.jdcr.jdcrdatabase

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jdcr.database.JdcrDatabase
import java.util.Properties

internal actual fun openDriver(): SqlDriver = JdbcSqliteDriver(
    url = "jdbc:sqlite:" + System.getProperty("jdcr.database.path", DB_NAME),
    properties = Properties().apply { setProperty("foreign_keys", "true") },
    schema = JdcrDatabase.Schema,
)
