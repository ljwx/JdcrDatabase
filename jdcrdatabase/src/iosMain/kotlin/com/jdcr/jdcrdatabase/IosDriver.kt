package com.jdcr.jdcrdatabase

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.jdcr.database.JdcrDatabase

internal actual fun openDriver(name: String): SqlDriver = NativeSqliteDriver(
    schema = JdcrDatabase.Schema,
    name = name,
    onConfiguration = { config ->
        config.copy(extendedConfig = config.extendedConfig.copy(foreignKeyConstraints = true))
    },
)
