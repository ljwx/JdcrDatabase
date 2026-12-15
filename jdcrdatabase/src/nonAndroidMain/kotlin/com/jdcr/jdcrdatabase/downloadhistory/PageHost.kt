package com.jdcr.jdcrdatabase.downloadhistory

internal actual fun extractPageHost(pageUrl: String): String {
    val authority = pageUrl.substringAfter("//", "").takeWhile { it !in "/?#" }.substringAfterLast('@')
    val host = if (authority.startsWith('[')) authority.substringBefore(']') + "]" else authority.substringBefore(':')
    return host.lowercase().trimEnd('.')
}
