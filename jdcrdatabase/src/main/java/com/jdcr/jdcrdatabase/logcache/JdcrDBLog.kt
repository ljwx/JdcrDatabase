package com.jdcr.jdcrdatabase.logcache

import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.util.LocalLog

object JdcrDBLog {

    private val queries by lazy { JdcrDatabaseHelper.db.logCacheQueries }

    fun add() {
        queries.insertLog(
            "jdcr",
            "测试",
            3,
            System.currentTimeMillis(),
            null,
            "jdcr",
            "db",
            null,
            1,
            "1.0.0",
            null,
            null
        )
    }

    fun query() {
        queries.selectAll().executeAsList().apply {
            LocalLog.d("数据库数量:$size")
        }
    }

    fun find() {
        queries.selectByFeature("db").executeAsList().apply {
            LocalLog.d(last().timestamp.toString())
        }
    }

}