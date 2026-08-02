package com.jdcr.jdcrdatabase.util

import android.util.Log

internal object JdcrDatabaseLog {

    private val tag = "jdcr_database"

    fun i(message: String) {
        Log.i(tag, message)
    }

    fun e(message: String, throwable: Throwable?) {
        Log.e(tag, message, throwable)
    }

}