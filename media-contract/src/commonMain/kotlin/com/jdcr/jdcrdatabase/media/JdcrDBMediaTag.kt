package com.jdcr.jdcrdatabase.media

import kotlinx.serialization.Serializable

@Serializable
data class JdcrDBMediaTag(
    val mediaUuid: String,
    val namespace: String,
    val tag: String,
    val createdAt: Long = currentTimeMillis(),
    val updatedAt: Long = createdAt,
)
