package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.util.LocalLog

object JdcrDBMedia {

    private val queries by lazy { JdcrDatabaseHelper.db.mediaListQueries }

    fun add() {
        queries.insertMedia("test1", "/sd/funny/abc", 6, "mp4", "video", "111")
        queries.insertMedia("test2", "/sd/funny/abc", 7, "mp4", "video", "112")
        queries.insertMedia("test3", "/sd/funny/abc", 8, "mp4", "video", "113")
    }

    fun query() {
        val tasks = queries.selectAll().executeAsList()
        LocalLog.d("数据库数据量:" + tasks.size)
    }

    fun find() {
        queries.selectByUuid("112").executeAsList().apply {
            LocalLog.d("查询结果:${first().file_name}")
        }
    }

}