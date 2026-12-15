package com.jdcr.jdcrdatabase.media

import com.jdcr.database.JdcrDatabase
import com.jdcr.jdcrdatabase.JdcrStore
import com.jdcr.jdcrdatabase.defaultStore

open class JdcrDBFeatMediaDetails internal constructor(private val store: JdcrStore) {
    companion object : JdcrDBFeatMediaDetails(defaultStore) {
        @kotlin.jvm.JvmField
        val INSTANCE: JdcrDBFeatMediaDetails = this
    }


    fun query(
        mediaUuid: String,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<JdcrDBMediaDetails?> = store.result {
        requireMediaUuid(mediaUuid)
        requireScope(userScope)
        val db = store.db
        db.transactionWithResult { queryInCurrentTransaction(mediaUuid, userScope, db) }
    }

    fun queryBasicBatch(
        mediaUuids: Collection<String>,
        userScope: String = JdcrMediaUserScope.LOCAL,
    ): Result<Map<String, JdcrDBMediaBasicDetails>> = store.result {
        requireScope(userScope)
        val ids = mediaUuids.distinct().onEach(::requireMediaUuid)
        if (ids.isEmpty()) return@result emptyMap()
        val db = store.db
        db.transactionWithResult {
            val profiles = store.mediaProfile.profilesFor(ids)
            val states = store.mediaUserState.statesFor(ids, userScope)
            val metadata = store.mediaMetadata.queryProfiles(ids).getOrThrow()
            ids.associateWith { id ->
                JdcrDBMediaBasicDetails(
                    fileProfile = profiles[id],
                    userState = states[id],
                    metadataProfile = metadata[id],
                )
            }
        }
    }

    suspend fun upsert(bundle: JdcrDBMediaWriteBundle): Result<Unit> = store.result {
        require(bundle.details.mediaUuid == bundle.media.uuid) {
            "details.mediaUuid must match media.uuid"
        }
        store.withWriteTransaction {
            store.media.upsertInCurrentTransaction(bundle.media)
            upsertDetailsInCurrentTransaction(
                bundle.details,
                bundle.replaceChildLists,
                bundle.timelineMarkerScopesToReplace,
            )
        }
    }

    internal fun queryInCurrentTransaction(
        mediaUuid: String,
        userScope: String,
        db: JdcrDatabase = store.db,
    ): JdcrDBMediaDetails? {
        if (db.mediaListQueries.selectByUuid(mediaUuid).executeAsOneOrNull() == null) return null
        val metadata = db.mediaMetadataQueries
        val identity = db.mediaIdentityQueries
        val collections = db.mediaCollectionQueries
        val platform = db.mediaPlatformQueries
        val selectedUserState = db.mediaUserStateQueries.selectUserState(userScope, mediaUuid)
            .executeAsOneOrNull()?.toModel()
        return JdcrDBMediaDetails(
            mediaUuid = mediaUuid,
            fileProfile = db.mediaProfileQueries.selectFileProfile(mediaUuid)
                .executeAsOneOrNull()?.toModel(),
            userState = selectedUserState,
            userStates = listOfNotNull(selectedUserState),
            metadataProfile = metadata.selectMetadataProfile(mediaUuid)
                .executeAsOneOrNull()?.toModel(),
            tags = db.mediaTagQueries.selectByMedia(mediaUuid).executeAsList().map { it.toModel() },
            externalIds = identity.selectExternalIds(mediaUuid).executeAsList().map { it.toModel() },
            fingerprints = identity.selectFingerprints(mediaUuid).executeAsList().map { it.toModel() },
            relations = identity.selectRelations(mediaUuid).executeAsList().map { it.toModel() },
            extensions = metadata.selectMetadataExtensions(mediaUuid).executeAsList().map { it.toModel() },
            artwork = metadata.selectArtwork(mediaUuid).executeAsList().map { it.toModel() },
            credits = metadata.selectCredits(mediaUuid).executeAsList().map { it.toModel() },
            fileStreams = metadata.selectFileStreams(mediaUuid).executeAsList().map { it.toModel() },
            collections = collections.selectCollectionsForMedia(mediaUuid)
                .executeAsList().map { it.toModel() },
            collectionItems = collections.selectCollectionItemsForMedia(mediaUuid)
                .executeAsList().map { it.toModel() },
            renditions = platform.selectRenditions(mediaUuid).executeAsList().map { it.toModel() },
            localizations = platform.selectLocalizations(mediaUuid).executeAsList().map { it.toModel() },
            timelineMarkers = platform.selectTimelineMarkers(mediaUuid, userScope)
                .executeAsList().map { it.toModel() },
            syncStates = platform.selectSyncStates(mediaUuid).executeAsList().map { it.toModel() },
        )
    }

    internal fun queryBatchInCurrentTransaction(
        mediaUuids: List<String>,
        userScope: String,
        includeAllUserScopes: Boolean = false,
        db: JdcrDatabase = store.db,
    ): Map<String, JdcrDBMediaDetails> {
        if (mediaUuids.isEmpty()) return emptyMap()
        val ids = mediaUuids.distinct()
        require(ids.size <= MAX_BATCH_SIZE) {
            "media detail batch cannot exceed $MAX_BATCH_SIZE items"
        }
        val idSet = ids.toHashSet()
        val metadata = db.mediaMetadataQueries
        val identity = db.mediaIdentityQueries
        val collections = db.mediaCollectionQueries
        val platform = db.mediaPlatformQueries

        val profiles = db.mediaProfileQueries.selectFileProfiles(ids).executeAsList()
            .map { it.toModel() }.associateBy { it.mediaUuid }
        val userStates = if (includeAllUserScopes) {
            db.mediaUserStateQueries.selectAllUserStatesForMediaUuids(ids).executeAsList()
        } else {
            db.mediaUserStateQueries.selectUserStates(userScope, ids).executeAsList()
        }.map { it.toModel() }.groupBy { it.mediaUuid }
        val metadataProfiles = metadata.selectMetadataProfiles(ids).executeAsList()
            .map { it.toModel() }.associateBy { it.mediaUuid }
        val tags = db.mediaTagQueries.selectByMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }
        val externalIds = identity.selectExternalIdsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }
        val fingerprints = identity.selectFingerprintsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }

        val relationRows = (
            identity.selectRelationsForSourceMediaUuids(ids).executeAsList() +
                identity.selectRelationsForTargetMediaUuids(ids).executeAsList()
            ).distinctBy { Triple(it.source_media_uuid, it.target_media_uuid, it.relation_type) }
        val relations = mutableMapOf<String, MutableList<JdcrDBMediaRelation>>()
        relationRows.forEach { row ->
            val relation = row.toModel()
            if (relation.sourceMediaUuid in idSet) {
                relations.getOrPut(relation.sourceMediaUuid, ::mutableListOf).add(relation)
            }
            if (relation.targetMediaUuid in idSet && relation.targetMediaUuid != relation.sourceMediaUuid) {
                relations.getOrPut(relation.targetMediaUuid, ::mutableListOf).add(relation)
            }
        }

        val extensions = metadata.selectMetadataExtensionsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }
        val artwork = metadata.selectArtworkForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }
        val credits = metadata.selectCreditsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }
        val fileStreams = metadata.selectFileStreamsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }

        val collectionItems = collections.selectCollectionItemsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }
        val collectionsById = collections.selectCollectionsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.associateBy { it.collectionId }

        val renditions = platform.selectRenditionsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }
        val localizations = platform.selectLocalizationsForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }
        val markerOwnerScope = if (includeAllUserScopes) "" else userScope
        val timelineMarkers = platform.selectTimelineMarkersForMediaUuids(ids, markerOwnerScope)
            .executeAsList().map { it.toModel() }.groupBy { it.mediaUuid }
        val syncStates = platform.selectSyncStatesForMediaUuids(ids).executeAsList()
            .map { it.toModel() }.groupBy { it.mediaUuid }

        return ids.associateWith { mediaUuid ->
            val items = collectionItems[mediaUuid].orEmpty()
            JdcrDBMediaDetails(
                mediaUuid = mediaUuid,
                fileProfile = profiles[mediaUuid],
                userState = userStates[mediaUuid].orEmpty().firstOrNull { it.userScope == userScope },
                userStates = userStates[mediaUuid].orEmpty(),
                metadataProfile = metadataProfiles[mediaUuid],
                tags = tags[mediaUuid].orEmpty(),
                externalIds = externalIds[mediaUuid].orEmpty(),
                fingerprints = fingerprints[mediaUuid].orEmpty(),
                relations = relations[mediaUuid].orEmpty(),
                extensions = extensions[mediaUuid].orEmpty(),
                artwork = artwork[mediaUuid].orEmpty(),
                credits = credits[mediaUuid].orEmpty(),
                fileStreams = fileStreams[mediaUuid].orEmpty(),
                collections = items.mapNotNull { collectionsById[it.collectionId] }
                    .distinctBy { it.collectionId },
                collectionItems = items,
                renditions = renditions[mediaUuid].orEmpty(),
                localizations = localizations[mediaUuid].orEmpty(),
                timelineMarkers = timelineMarkers[mediaUuid].orEmpty(),
                syncStates = syncStates[mediaUuid].orEmpty(),
            )
        }
    }

    internal fun upsertDetailsInCurrentTransaction(
        details: JdcrDBMediaDetails,
        replaceChildLists: Boolean,
        timelineMarkerScopesToReplace: Set<String> = emptySet(),
    ) {
        details.fileProfile?.let {
            require(it.mediaUuid == details.mediaUuid) { "file profile mediaUuid mismatch" }
            store.mediaProfile.upsertInCurrentTransaction(it)
        }
        details.userState?.let {
            require(it.mediaUuid == details.mediaUuid) { "user state mediaUuid mismatch" }
            store.mediaUserState.upsertInCurrentTransaction(it)
        }
        details.userStates
            .filterNot { it.userScope == details.userState?.userScope }
            .forEach(store.mediaUserState::upsertInCurrentTransaction)
        details.metadataProfile?.let {
            require(it.mediaUuid == details.mediaUuid) { "metadata profile mediaUuid mismatch" }
            store.mediaMetadata.upsertProfileInCurrentTransaction(it)
        }
        validateChildMediaUuids(details)
        if (replaceChildLists) {
            store.mediaTag.deleteByMediaInCurrentTransaction(details.mediaUuid)
            store.mediaIdentity.deleteAllInCurrentTransaction(details.mediaUuid)
            store.mediaMetadata.deleteChildListsInCurrentTransaction(details.mediaUuid)
            store.mediaCollection.deleteItemsForMediaInCurrentTransaction(details.mediaUuid)
            store.mediaPlatform.deleteNonScopedDetailsForMediaInCurrentTransaction(details.mediaUuid)
            timelineMarkerScopesToReplace.forEach { ownerScope ->
                store.mediaPlatform.deleteTimelineMarkersForScopeInCurrentTransaction(
                    details.mediaUuid,
                    ownerScope,
                )
            }
        }
        details.tags.forEach(store.mediaTag::upsertInCurrentTransaction)
        details.externalIds.forEach(store.mediaIdentity::upsertExternalIdInCurrentTransaction)
        details.fingerprints.forEach(store.mediaIdentity::upsertFingerprintInCurrentTransaction)
        details.relations.forEach(store.mediaIdentity::upsertRelationInCurrentTransaction)
        details.extensions.forEach(store.mediaMetadata::upsertExtensionInCurrentTransaction)
        details.artwork.forEach(store.mediaMetadata::upsertArtworkInCurrentTransaction)
        details.credits.forEach(store.mediaMetadata::upsertCreditInCurrentTransaction)
        details.fileStreams.forEach(store.mediaMetadata::upsertFileStreamInCurrentTransaction)
        details.collections.forEach(store.mediaCollection::upsertInCurrentTransaction)
        details.collectionItems.forEach(store.mediaCollection::upsertItemInCurrentTransaction)
        details.renditions.forEach(store.mediaPlatform::upsertRenditionInCurrentTransaction)
        details.localizations.forEach(store.mediaPlatform::upsertLocalizationInCurrentTransaction)
        details.timelineMarkers.forEach(store.mediaPlatform::upsertTimelineMarkerInCurrentTransaction)
        details.syncStates.forEach(store.mediaPlatform::upsertSyncStateInCurrentTransaction)
    }

    private fun validateChildMediaUuids(details: JdcrDBMediaDetails) {
        val mediaUuid = details.mediaUuid
        require(details.userStates.map { it.userScope }.distinct().size == details.userStates.size) {
            "userStates cannot contain duplicate userScope values"
        }
        details.userStates.forEach { requireScope(it.userScope) }
        details.userState?.let { selected ->
            requireScope(selected.userScope)
            val sameScope = details.userStates.firstOrNull { it.userScope == selected.userScope }
            require(sameScope == null || sameScope == selected) {
                "userState conflicts with userStates for scope ${selected.userScope}"
            }
        }
        require(details.tags.all { it.mediaUuid == mediaUuid }) { "tag mediaUuid mismatch" }
        require(details.userStates.all { it.mediaUuid == mediaUuid }) { "user state mediaUuid mismatch" }
        require(details.externalIds.all { it.mediaUuid == mediaUuid }) { "external ID mediaUuid mismatch" }
        require(details.fingerprints.all { it.mediaUuid == mediaUuid }) { "fingerprint mediaUuid mismatch" }
        require(details.relations.all { it.sourceMediaUuid == mediaUuid || it.targetMediaUuid == mediaUuid }) {
            "relation does not reference details.mediaUuid"
        }
        require(details.extensions.all { it.mediaUuid == mediaUuid }) { "extension mediaUuid mismatch" }
        require(details.artwork.all { it.mediaUuid == mediaUuid }) { "artwork mediaUuid mismatch" }
        require(details.credits.all { it.mediaUuid == mediaUuid }) { "credit mediaUuid mismatch" }
        require(details.fileStreams.all { it.mediaUuid == mediaUuid }) { "file stream mediaUuid mismatch" }
        require(details.collectionItems.all { it.mediaUuid == mediaUuid }) {
            "collection item mediaUuid mismatch"
        }
        require(details.renditions.all { it.mediaUuid == mediaUuid }) { "rendition mediaUuid mismatch" }
        require(details.localizations.all { it.mediaUuid == mediaUuid }) { "localization mediaUuid mismatch" }
        require(details.timelineMarkers.all { it.mediaUuid == mediaUuid }) {
            "timeline marker mediaUuid mismatch"
        }
        require(details.syncStates.all { it.mediaUuid == mediaUuid }) { "sync state mediaUuid mismatch" }
    }

    private val MAX_BATCH_SIZE = 500
}
