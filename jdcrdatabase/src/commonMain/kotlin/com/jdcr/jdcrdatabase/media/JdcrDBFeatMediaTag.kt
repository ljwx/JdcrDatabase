package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrDatabaseHelper
import com.jdcr.jdcrdatabase.dbResult
import com.jdcr.jdcrdatabase.nowMillis
import tasksq.Media_tag

object JdcrDBFeatMediaTag {
    private val queries by lazy { JdcrDatabaseHelper.db.mediaTagQueries }

    suspend fun addTag(
        mediaUuid: String,
        namespace: String,
        tag: String,
        now: Long = nowMillis(),
        validateCatalog: Boolean = true,
    ): Result<Unit> = dbResult {
        require(mediaUuid.isNotBlank()) { "mediaUuid 不能为空" }
        require(now >= 0L) { "now 不能为负数" }
        require(namespace.isNotBlank()) { "namespace 不能为空" }
        require(tag.isNotBlank()) { "tag 不能为空" }
        if (validateCatalog) {
            require(JdcrMediaCatalog.contains(namespace, tag)) {
                "未收录的标签: $namespace/$tag"
            }
        }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.insertIfAbsent(mediaUuid, namespace, tag, now, now)
        }
    }

    suspend fun addTags(
        mediaUuid: String,
        tags: List<JdcrDBMediaTag>,
        validateCatalog: Boolean = true,
    ): Result<Unit> = dbResult {
        require(mediaUuid.isNotBlank()) { "mediaUuid 不能为空" }
        require(tags.all { it.mediaUuid == mediaUuid }) { "tag mediaUuid 不一致" }
        require(tags.all { it.createdAt >= 0L && it.updatedAt >= 0L }) {
            "tag 时间不能为负数"
        }
        JdcrDatabaseHelper.withWriteTransaction {
            tags.forEach { item ->
                require(item.namespace.isNotBlank() && item.tag.isNotBlank()) {
                    "namespace/tag 不能为空"
                }
                if (validateCatalog) {
                    require(JdcrMediaCatalog.contains(item.namespace, item.tag)) {
                        "未收录的标签: ${item.namespace}/${item.tag}"
                    }
                }
                queries.insertIfAbsent(
                    media_uuid = mediaUuid,
                    namespace = item.namespace,
                    tag = item.tag,
                    created_at = item.createdAt,
                    updated_at = item.updatedAt,
                )
            }
        }
    }

    suspend fun removeTag(
        mediaUuid: String,
        namespace: String,
        tag: String,
    ): Result<Unit> = dbResult {
        require(mediaUuid.isNotBlank()) { "mediaUuid 不能为空" }
        require(namespace.isNotBlank()) { "namespace 不能为空" }
        require(tag.isNotBlank()) { "tag 不能为空" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.deleteByMediaAndTag(mediaUuid, namespace, tag)
        }
    }

    suspend fun replaceNamespaceTags(
        mediaUuid: String,
        namespace: String,
        tags: Collection<String>,
        now: Long = nowMillis(),
        validateCatalog: Boolean = true,
    ): Result<Unit> = dbResult {
        require(mediaUuid.isNotBlank()) { "mediaUuid 不能为空" }
        require(namespace.isNotBlank()) { "namespace 不能为空" }
        require(now >= 0L) { "now 不能为负数" }
        val distinctTags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (validateCatalog) {
            distinctTags.forEach { tag ->
                require(JdcrMediaCatalog.contains(namespace, tag)) {
                    "未收录的标签: $namespace/$tag"
                }
            }
        }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.deleteByMediaAndNamespace(mediaUuid, namespace)
            distinctTags.forEach { tag ->
                queries.insertIfAbsent(mediaUuid, namespace, tag, now, now)
            }
        }
    }

    suspend fun clearTags(mediaUuid: String): Result<Unit> = dbResult {
        require(mediaUuid.isNotBlank()) { "mediaUuid 不能为空" }
        JdcrDatabaseHelper.withWriteTransaction {
            queries.deleteByMedia(mediaUuid)
        }
    }

    fun queryByMedia(mediaUuid: String): Result<List<JdcrDBMediaTag>> = dbResult {
        require(mediaUuid.isNotBlank()) { "mediaUuid 不能为空" }
        queries.selectByMedia(mediaUuid).executeAsList().map(Media_tag::toModel)
    }

    fun queryByMediaAndNamespace(
        mediaUuid: String,
        namespace: String,
    ): Result<List<JdcrDBMediaTag>> = dbResult {
        require(mediaUuid.isNotBlank()) { "mediaUuid 不能为空" }
        require(namespace.isNotBlank()) { "namespace 不能为空" }
        queries.selectByMediaAndNamespace(mediaUuid, namespace)
            .executeAsList()
            .map(Media_tag::toModel)
    }

    fun queryMediaByTag(
        namespace: String,
        tag: String,
        limit: Long,
        offset: Long,
    ) = dbResult {
        require(namespace.isNotBlank()) { "namespace 不能为空" }
        require(tag.isNotBlank()) { "tag 不能为空" }
        requirePaging(limit, offset)
        queries.selectMediaByTag(namespace, tag, limit, offset).executeAsList()
    }

    fun queryMediaUuidByTag(
        namespace: String,
        tag: String,
        limit: Long,
        offset: Long,
    ): Result<List<String>> = dbResult {
        require(namespace.isNotBlank()) { "namespace 不能为空" }
        require(tag.isNotBlank()) { "tag 不能为空" }
        requirePaging(limit, offset)
        queries.selectMediaUuidByTag(namespace, tag, limit, offset).executeAsList()
    }

    fun countByTag(namespace: String, tag: String): Result<Long> = dbResult {
        require(namespace.isNotBlank()) { "namespace 不能为空" }
        require(tag.isNotBlank()) { "tag 不能为空" }
        queries.countByTag(namespace, tag).executeAsOne()
    }

    internal fun upsertInCurrentTransaction(item: JdcrDBMediaTag) {
        require(item.mediaUuid.isNotBlank()) { "mediaUuid 不能为空" }
        require(item.namespace.isNotBlank()) { "namespace 不能为空" }
        require(item.tag.isNotBlank()) { "tag 不能为空" }
        require(item.createdAt >= 0L && item.updatedAt >= 0L) { "tag 时间不能为负数" }
        queries.insertIfAbsent(
            media_uuid = item.mediaUuid,
            namespace = item.namespace,
            tag = item.tag,
            created_at = item.createdAt,
            updated_at = item.updatedAt,
        )
    }

    internal fun deleteByMediaInCurrentTransaction(mediaUuid: String) {
        queries.deleteByMedia(mediaUuid)
    }
}

internal fun Media_tag.toModel() = JdcrDBMediaTag(
    mediaUuid = media_uuid,
    namespace = namespace,
    tag = tag,
    createdAt = created_at,
    updatedAt = updated_at,
)
