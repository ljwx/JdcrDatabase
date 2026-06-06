package com.jdcr.jdcrdatabase.util

import android.util.Log

internal object LocalLog {

    private val tag = "jdcr_db"

    fun d(message: String) {
        Log.d(tag, message)
    }

}