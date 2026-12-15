package com.jdcr.jdcrdatabase.media

import tasksq.Media_list

/** Android database result. Shared query parameters live in media-contract. */
data class JdcrDBMediaSearchResult(
    val items: List<Media_list>,
    val total: Long,
)

/** Android database result. Shared folder semantics live in media-contract. */
data class JdcrDBMediaFolderResult(
    val items: List<Media_list>,
    val total: Long,
)
