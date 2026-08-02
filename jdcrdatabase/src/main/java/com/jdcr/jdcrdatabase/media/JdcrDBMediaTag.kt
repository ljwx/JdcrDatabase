package com.jdcr.jdcrdatabase.media

data class JdcrDBMediaTag(
    val mediaUuid: String,
    val namespace: String,
    val tag: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
)
