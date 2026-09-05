package com.jdcr.jdcrdatabase.media

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Stable frame names for the newline-delimited App-to-Server snapshot stream. */
object JdcrMediaSnapshotFrameType {
    const val MANIFEST = "manifest"
    const val MEDIA_PAGE = "media_page"
    const val PLAYBACK_HISTORY_PAGE = "playback_history_page"

    val all: Set<String> = setOf(MANIFEST, MEDIA_PAGE, PLAYBACK_HISTORY_PAGE)
}

/**
 * One self-describing line in a media snapshot stream.
 *
 * Encode each frame as one JSON line. A stream starts with exactly one manifest,
 * followed by zero or more media and playback-history pages.
 */
@Serializable
data class JdcrMediaSnapshotFrame(
    val formatVersion: Int = JdcrMediaSnapshotFormat.CURRENT_VERSION,
    val type: String,
    val manifest: JdcrDBMediaSnapshotManifest? = null,
    val mediaPage: JdcrDBMediaSnapshotPage? = null,
    val playbackHistoryPage: JdcrDBMediaPlaybackSnapshotPage? = null,
) {
    companion object {
        fun manifest(value: JdcrDBMediaSnapshotManifest) = JdcrMediaSnapshotFrame(
            formatVersion = value.formatVersion,
            type = JdcrMediaSnapshotFrameType.MANIFEST,
            manifest = value,
        )

        fun mediaPage(value: JdcrDBMediaSnapshotPage) = JdcrMediaSnapshotFrame(
            formatVersion = value.formatVersion,
            type = JdcrMediaSnapshotFrameType.MEDIA_PAGE,
            mediaPage = value,
        )

        fun playbackHistoryPage(value: JdcrDBMediaPlaybackSnapshotPage) =
            JdcrMediaSnapshotFrame(
                formatVersion = value.formatVersion,
                type = JdcrMediaSnapshotFrameType.PLAYBACK_HISTORY_PAGE,
                playbackHistoryPage = value,
            )
    }
}

/** Shared codec so Android exporters and JVM importers use identical JSON behavior. */
object JdcrMediaSnapshotCodec {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(frame: JdcrMediaSnapshotFrame): String =
        json.encodeToString(frame.requireValid())

    fun decode(encoded: String): JdcrMediaSnapshotFrame {
        require(encoded.isNotBlank()) { "snapshot frame cannot be blank" }
        return json.decodeFromString<JdcrMediaSnapshotFrame>(encoded).requireValid()
    }
}

data class JdcrMediaSnapshotValidationSummary(
    val manifest: JdcrDBMediaSnapshotManifest,
    val mediaCount: Long,
    val playbackHistoryCount: Long,
)

/** Stateful validation for a complete stream before an importer commits its transaction. */
class JdcrMediaSnapshotStreamValidator {
    private var manifest: JdcrDBMediaSnapshotManifest? = null
    private var mediaCount = 0L
    private var playbackHistoryCount = 0L
    private var lastMediaCursor = 0L
    private var lastPlaybackCursor = 0L
    private var mediaCompleted = false
    private var playbackCompleted = false
    private var playbackStarted = false

    fun accept(frame: JdcrMediaSnapshotFrame) {
        frame.requireValid()
        when (frame.type) {
            JdcrMediaSnapshotFrameType.MANIFEST -> acceptManifest(checkNotNull(frame.manifest))
            JdcrMediaSnapshotFrameType.MEDIA_PAGE -> acceptMediaPage(checkNotNull(frame.mediaPage))
            JdcrMediaSnapshotFrameType.PLAYBACK_HISTORY_PAGE ->
                acceptPlaybackPage(checkNotNull(frame.playbackHistoryPage))
        }
    }

    fun finish(): JdcrMediaSnapshotValidationSummary {
        val expected = requireNotNull(manifest) { "snapshot manifest is missing" }
        require(mediaCount == expected.mediaCount) {
            "media count mismatch: expected ${expected.mediaCount}, received $mediaCount"
        }
        require(playbackHistoryCount == expected.playbackHistoryCount) {
            "playback count mismatch: expected ${expected.playbackHistoryCount}, received $playbackHistoryCount"
        }
        require(expected.mediaCount == 0L || mediaCompleted) { "media snapshot is incomplete" }
        require(expected.playbackHistoryCount == 0L || playbackCompleted) {
            "playback snapshot is incomplete"
        }
        require(lastMediaCursor == expected.maxMediaCursor) {
            "media max cursor mismatch: expected ${expected.maxMediaCursor}, received $lastMediaCursor"
        }
        require(lastPlaybackCursor == expected.maxPlaybackHistoryCursor) {
            "playback max cursor mismatch: expected ${expected.maxPlaybackHistoryCursor}, received $lastPlaybackCursor"
        }
        return JdcrMediaSnapshotValidationSummary(expected, mediaCount, playbackHistoryCount)
    }

    private fun acceptManifest(value: JdcrDBMediaSnapshotManifest) {
        require(manifest == null) { "snapshot contains more than one manifest" }
        require(mediaCount == 0L && playbackHistoryCount == 0L) {
            "snapshot manifest must be the first frame"
        }
        manifest = value
        mediaCompleted = value.mediaCount == 0L
        playbackCompleted = value.playbackHistoryCount == 0L
    }

    private fun acceptMediaPage(page: JdcrDBMediaSnapshotPage) {
        val expected = requireNotNull(manifest) { "media page received before manifest" }
        require(!playbackStarted) { "media page received after playback pages started" }
        require(!mediaCompleted) { "media page received after the media section completed" }
        val firstCursor = page.records.firstOrNull()?.rowCursor
        require(firstCursor != null && firstCursor > lastMediaCursor) {
            "media cursor does not advance across pages"
        }
        page.records.forEach { record ->
            require(
                record.details.userState == null ||
                    record.details.userState.userScope == expected.selectedUserScope,
            ) {
                "selected media user state does not match manifest scope"
            }
            require(record.details.userStates.all { it.userScope == expected.selectedUserScope }) {
                "media userStates contains a scope other than the selected manifest scope"
            }
        }
        lastMediaCursor = page.records.last().rowCursor
        mediaCount += page.records.size
        require(mediaCount <= expected.mediaCount) { "media record count exceeds manifest" }
        require(lastMediaCursor <= expected.maxMediaCursor) { "media cursor exceeds manifest" }
        mediaCompleted = page.nextCursor == null
    }

    private fun acceptPlaybackPage(page: JdcrDBMediaPlaybackSnapshotPage) {
        val expected = requireNotNull(manifest) { "playback page received before manifest" }
        require(mediaCompleted && mediaCount == expected.mediaCount) {
            "playback section started before the media section completed"
        }
        require(!playbackCompleted) { "playback page received after the playback section completed" }
        playbackStarted = true
        val firstCursor = page.records.firstOrNull()?.rowCursor
        require(firstCursor != null && firstCursor > lastPlaybackCursor) {
            "playback cursor does not advance across pages"
        }
        require(page.records.all { it.history.userScope == expected.selectedUserScope }) {
            "playback user scope does not match manifest scope"
        }
        lastPlaybackCursor = page.records.last().rowCursor
        playbackHistoryCount += page.records.size
        require(playbackHistoryCount <= expected.playbackHistoryCount) {
            "playback record count exceeds manifest"
        }
        require(lastPlaybackCursor <= expected.maxPlaybackHistoryCursor) {
            "playback cursor exceeds manifest"
        }
        playbackCompleted = page.nextCursor == null
    }
}

fun JdcrMediaSnapshotFrame.requireValid(): JdcrMediaSnapshotFrame = apply {
    require(formatVersion == JdcrMediaSnapshotFormat.CURRENT_VERSION) {
        "unsupported snapshot formatVersion: $formatVersion"
    }
    require(type in JdcrMediaSnapshotFrameType.all) { "unsupported snapshot frame type: $type" }

    val payloadCount = listOfNotNull(manifest, mediaPage, playbackHistoryPage).size
    require(payloadCount == 1) { "snapshot frame must contain exactly one payload" }

    when (type) {
        JdcrMediaSnapshotFrameType.MANIFEST -> {
            require(manifest != null && mediaPage == null && playbackHistoryPage == null) {
                "manifest frame payload does not match its type"
            }
            manifest.requireValid()
        }

        JdcrMediaSnapshotFrameType.MEDIA_PAGE -> {
            require(manifest == null && mediaPage != null && playbackHistoryPage == null) {
                "media page frame payload does not match its type"
            }
            mediaPage.requireValid()
        }

        JdcrMediaSnapshotFrameType.PLAYBACK_HISTORY_PAGE -> {
            require(manifest == null && mediaPage == null && playbackHistoryPage != null) {
                "playback-history frame payload does not match its type"
            }
            playbackHistoryPage.requireValid()
        }
    }
}

fun JdcrDBMediaSnapshotManifest.requireValid(): JdcrDBMediaSnapshotManifest = apply {
    require(formatVersion == JdcrMediaSnapshotFormat.CURRENT_VERSION) {
        "unsupported manifest formatVersion: $formatVersion"
    }
    require(createdAt >= 0L) { "manifest createdAt cannot be negative" }
    require(mediaCount >= 0L && playbackHistoryCount >= 0L) {
        "manifest counts cannot be negative"
    }
    require(maxMediaCursor >= 0L && maxPlaybackHistoryCursor >= 0L) {
        "manifest cursors cannot be negative"
    }
    require(selectedUserScope.isNotBlank()) { "selectedUserScope cannot be blank" }
    require(mediaCount == 0L || maxMediaCursor > 0L) {
        "non-empty media snapshot requires a positive maxMediaCursor"
    }
    require(playbackHistoryCount == 0L || maxPlaybackHistoryCursor > 0L) {
        "non-empty playback snapshot requires a positive maxPlaybackHistoryCursor"
    }
}

fun JdcrDBMediaSnapshotPage.requireValid(): JdcrDBMediaSnapshotPage = apply {
    require(formatVersion == JdcrMediaSnapshotFormat.CURRENT_VERSION) {
        "unsupported media page formatVersion: $formatVersion"
    }
    records.forEach { record ->
        require(record.rowCursor > 0L) { "media rowCursor must be positive" }
        require(record.media.uuid.isNotBlank()) { "media uuid cannot be blank" }
        require(record.details.mediaUuid == record.media.uuid) {
            "media details uuid does not match media uuid"
        }
    }
    requireStrictlyIncreasing(records.map(JdcrDBMediaSnapshotRecord::rowCursor), "media")
    requireNextCursor(nextCursor, records.lastOrNull()?.rowCursor, "media")
}

fun JdcrDBMediaPlaybackSnapshotPage.requireValid(): JdcrDBMediaPlaybackSnapshotPage = apply {
    require(formatVersion == JdcrMediaSnapshotFormat.CURRENT_VERSION) {
        "unsupported playback page formatVersion: $formatVersion"
    }
    records.forEach { record ->
        require(record.rowCursor > 0L) { "playback rowCursor must be positive" }
        require(record.history.historyId.isNotBlank()) { "playback historyId cannot be blank" }
        require(record.history.mediaUuid.isNotBlank()) { "playback mediaUuid cannot be blank" }
    }
    requireStrictlyIncreasing(
        records.map(JdcrDBMediaPlaybackSnapshotRecord::rowCursor),
        "playback",
    )
    requireNextCursor(nextCursor, records.lastOrNull()?.rowCursor, "playback")
}

private fun requireStrictlyIncreasing(cursors: List<Long>, label: String) {
    require(cursors.zipWithNext().all { (previous, current) -> current > previous }) {
        "$label row cursors must be strictly increasing"
    }
}

private fun requireNextCursor(nextCursor: Long?, lastCursor: Long?, label: String) {
    require(nextCursor == null || nextCursor > 0L) { "$label nextCursor must be positive" }
    require(nextCursor == null || nextCursor == lastCursor) {
        "$label nextCursor must equal the last row cursor"
    }
}
