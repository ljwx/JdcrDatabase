package com.jdcr.jdcrdatabase.media

import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.defaultStore

open class JdcrDBFeatMediaIdentity internal constructor(private val store: JdcrStore) {
    companion object : JdcrDBFeatMediaIdentity(defaultStore) {
        @kotlin.jvm.JvmField
        val INSTANCE: JdcrDBFeatMediaIdentity = this
    }

    private val queries get() = store.db.mediaIdentityQueries

    suspend fun upsertExternalId(value: JdcrDBMediaExternalId): Result<Unit> = store.result {
        val normalized = value.normalized()
        validate(normalized)
        store.withWriteTransaction { upsertExternalIdInCurrentTransaction(normalized) }
    }

    fun queryExternalIds(mediaUuid: String): Result<List<JdcrDBMediaExternalId>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectExternalIds(mediaUuid).executeAsList().map { it.toModel() }
    }

    fun findByExternalId(
        provider: String,
        idType: String,
        externalId: String,
    ): Result<List<JdcrDBMediaExternalId>> = store.result {
        require(provider.isNotBlank() && idType.isNotBlank() && externalId.isNotBlank()) {
            "provider, idType and externalId cannot be blank"
        }
        queries.findByExternalId(provider.normalizedKey(), idType.normalizedKey(), externalId.trim())
            .executeAsList()
            .map { it.toModel() }
    }

    suspend fun deleteExternalId(value: JdcrDBMediaExternalId): Result<Unit> = store.result {
        val normalized = value.normalized()
        validate(normalized)
        store.withWriteTransaction {
            queries.deleteExternalId(
                normalized.mediaUuid,
                normalized.provider,
                normalized.idType,
                normalized.externalId,
            )
        }
    }

    suspend fun upsertFingerprint(value: JdcrDBMediaFingerprint): Result<Unit> = store.result {
        val normalized = value.normalized()
        validate(normalized)
        store.withWriteTransaction { upsertFingerprintInCurrentTransaction(normalized) }
    }

    fun queryFingerprints(mediaUuid: String): Result<List<JdcrDBMediaFingerprint>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectFingerprints(mediaUuid).executeAsList().map { it.toModel() }
    }

    fun findByFingerprint(
        fingerprintType: String,
        algorithm: String,
        algorithmVersion: String = "",
        fingerprintValue: String,
    ): Result<List<JdcrDBMediaFingerprint>> = store.result {
        require(fingerprintType.isNotBlank() && algorithm.isNotBlank() && fingerprintValue.isNotBlank()) {
            "fingerprintType, algorithm and fingerprintValue cannot be blank"
        }
        queries.findByFingerprint(
            fingerprintType.normalizedKey(),
            algorithm.normalizedKey(),
            algorithmVersion.trim(),
            fingerprintValue.trim().lowercase(),
        ).executeAsList().map { it.toModel() }
    }

    suspend fun deleteFingerprint(value: JdcrDBMediaFingerprint): Result<Unit> = store.result {
        val normalized = value.normalized()
        validate(normalized)
        store.withWriteTransaction {
            queries.deleteFingerprint(
                normalized.mediaUuid,
                normalized.fingerprintType,
                normalized.algorithm,
                normalized.algorithmVersion,
            )
        }
    }

    suspend fun upsertRelation(value: JdcrDBMediaRelation): Result<Unit> = store.result {
        val normalized = value.copy(
            relationType = value.relationType.normalizedKey(),
            source = value.source.trim(),
        )
        validate(normalized)
        store.withWriteTransaction { upsertRelationInCurrentTransaction(normalized) }
    }

    fun queryRelations(mediaUuid: String): Result<List<JdcrDBMediaRelation>> = store.result {
        requireMediaUuid(mediaUuid)
        queries.selectRelations(mediaUuid).executeAsList().map { it.toModel() }
    }

    suspend fun deleteRelation(value: JdcrDBMediaRelation): Result<Unit> = store.result {
        requireMediaUuid(value.sourceMediaUuid)
        requireMediaUuid(value.targetMediaUuid)
        require(value.relationType.isNotBlank()) { "relationType cannot be blank" }
        store.withWriteTransaction {
            queries.deleteRelation(
                value.sourceMediaUuid,
                value.targetMediaUuid,
                value.relationType.normalizedKey(),
            )
        }
    }

    internal fun upsertExternalIdInCurrentTransaction(value: JdcrDBMediaExternalId) {
        val normalized = value.normalized()
        validate(normalized)
        queries.updateExternalId(
            canonical_url = normalized.canonicalUrl,
            confidence = normalized.confidence,
            metadata_json = normalized.metadataJson,
            updated_at = normalized.updatedAt,
            media_uuid = normalized.mediaUuid,
            provider = normalized.provider,
            id_type = normalized.idType,
            external_id = normalized.externalId,
        )
        queries.insertExternalIdIfAbsent(
            media_uuid = normalized.mediaUuid,
            provider = normalized.provider,
            id_type = normalized.idType,
            external_id = normalized.externalId,
            canonical_url = normalized.canonicalUrl,
            confidence = normalized.confidence,
            metadata_json = normalized.metadataJson,
            updated_at = normalized.updatedAt,
        )
    }

    internal fun upsertFingerprintInCurrentTransaction(value: JdcrDBMediaFingerprint) {
        val normalized = value.normalized()
        validate(normalized)
        queries.updateFingerprint(
            fingerprint_value = normalized.fingerprintValue,
            sample_size_bytes = normalized.sampleSizeBytes,
            confidence = normalized.confidence,
            metadata_json = normalized.metadataJson,
            created_at = normalized.createdAt,
            media_uuid = normalized.mediaUuid,
            fingerprint_type = normalized.fingerprintType,
            algorithm = normalized.algorithm,
            algorithm_version = normalized.algorithmVersion,
        )
        queries.insertFingerprintIfAbsent(
            media_uuid = normalized.mediaUuid,
            fingerprint_type = normalized.fingerprintType,
            algorithm = normalized.algorithm,
            algorithm_version = normalized.algorithmVersion,
            fingerprint_value = normalized.fingerprintValue,
            sample_size_bytes = normalized.sampleSizeBytes,
            confidence = normalized.confidence,
            metadata_json = normalized.metadataJson,
            created_at = normalized.createdAt,
        )
    }

    internal fun upsertRelationInCurrentTransaction(value: JdcrDBMediaRelation) {
        validate(value)
        queries.updateRelation(
            confidence = value.confidence,
            source = value.source,
            metadata_json = value.metadataJson,
            created_at = value.createdAt,
            source_media_uuid = value.sourceMediaUuid,
            target_media_uuid = value.targetMediaUuid,
            relation_type = value.relationType,
        )
        queries.insertRelationIfAbsent(
            source_media_uuid = value.sourceMediaUuid,
            target_media_uuid = value.targetMediaUuid,
            relation_type = value.relationType,
            confidence = value.confidence,
            source = value.source,
            metadata_json = value.metadataJson,
            created_at = value.createdAt,
        )
    }

    internal fun deleteAllInCurrentTransaction(mediaUuid: String) {
        queries.deleteRelationsForMedia(mediaUuid)
        queries.deleteFingerprintsForMedia(mediaUuid)
        queries.deleteExternalIdsForMedia(mediaUuid)
    }

    private fun JdcrDBMediaExternalId.normalized() = copy(
        provider = provider.normalizedKey(),
        idType = idType.normalizedKey(),
        externalId = externalId.trim(),
    )

    private fun JdcrDBMediaFingerprint.normalized() = copy(
        fingerprintType = fingerprintType.normalizedKey(),
        algorithm = algorithm.normalizedKey(),
        algorithmVersion = algorithmVersion.trim(),
        fingerprintValue = fingerprintValue.trim().lowercase(),
    )

    private fun validate(value: JdcrDBMediaExternalId) {
        requireMediaUuid(value.mediaUuid)
        require(value.provider.isNotBlank() && value.idType.isNotBlank() && value.externalId.isNotBlank()) {
            "provider, idType and externalId cannot be blank"
        }
        requireConfidence(value.confidence)
        require(value.updatedAt >= 0L) { "updatedAt cannot be negative" }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun validate(value: JdcrDBMediaFingerprint) {
        requireMediaUuid(value.mediaUuid)
        require(value.fingerprintType.isNotBlank() && value.algorithm.isNotBlank()) {
            "fingerprintType and algorithm cannot be blank"
        }
        require(value.fingerprintValue.isNotBlank()) { "fingerprintValue cannot be blank" }
        require(value.sampleSizeBytes >= 0L && value.createdAt >= 0L) {
            "fingerprint numeric values cannot be negative"
        }
        requireConfidence(value.confidence)
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun validate(value: JdcrDBMediaRelation) {
        requireMediaUuid(value.sourceMediaUuid)
        requireMediaUuid(value.targetMediaUuid)
        require(value.sourceMediaUuid != value.targetMediaUuid) { "a media item cannot relate to itself" }
        require(value.relationType.isNotBlank()) { "relationType cannot be blank" }
        requireConfidence(value.confidence)
        require(value.createdAt >= 0L) { "createdAt cannot be negative" }
        value.metadataJson.requireStoredJson("metadataJson")
    }

    private fun String.normalizedKey() = trim().lowercase()
}
