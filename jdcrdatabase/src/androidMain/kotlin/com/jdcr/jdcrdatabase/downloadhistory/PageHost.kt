package com.jdcr.jdcrdatabase.downloadhistory

import android.net.Uri

internal actual fun extractPageHost(pageUrl: String): String =
    Uri.parse(pageUrl).host.orEmpty().lowercase().trimEnd('.')
