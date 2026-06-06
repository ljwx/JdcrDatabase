package com.jdcr.jdcrdatabase

import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrbase.JdcrAppUtils
import com.squareup.sqldelight.android.AndroidSqliteDriver

internal object JdcrDatabaseHelper {
    private val driver by lazy {
        AndroidSqliteDriver(
            schema = JdcrDatabase.Schema,
            context = JdcrAppUtils.getAppContext(),
            name = "JdcrDatabase.db" // 数据库文件名
        )
    }

    val db by lazy { JdcrDatabase(driver) }

}