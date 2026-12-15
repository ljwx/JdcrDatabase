package com.jdcr.jdcrdatabase

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.jdcr.database.JdcrDatabase

internal actual fun openDriver(): SqlDriver = NativeSqliteDriver(
    schema = JdcrDatabase.Schema,
    name = DB_NAME,
    onConfiguration = { config ->
        config.copy(extendedConfig = config.extendedConfig.copy(foreignKeyConstraints = true))
    },
)
