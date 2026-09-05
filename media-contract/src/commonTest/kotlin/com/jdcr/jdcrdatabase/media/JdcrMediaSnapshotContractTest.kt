package com.jdcr.jdcrdatabase.media

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JdcrMediaSnapshotContractTest {

    @Test
    fun mediaPageRoundTripsAndIgnoresFutureFields() {
        val media = JdcrDBDataMedia(
            uuid = "media-1",
            fileName = "sample.mp4",
            filePath = "/library/sample.mp4",
            fileSize = 1_024L,
            fileSuffix = "mp4",
            mimeType = "video/mp4",
            rootId = "library-1",
            relativePath = "movies/sample.mp4",
            identityName = "sample",
        )
        val page = JdcrDBMediaSnapshotPage(
            records = listOf(
                JdcrDBMediaSnapshotRecord(
                    rowCursor = 7L,
                    media = media,
                    details = JdcrDBMediaDetails(
                        mediaUuid = media.uuid,
                        fileProfile = JdcrDBMediaFileProfile(
                            mediaUuid = media.uuid,
                            rootId = media.rootId,
                            relativePath = media.relativePath,
                        ),
                    ),
                ),
            ),
            nextCursor = 7L,
        )
        val encoded = JdcrMediaSnapshotCodec.encode(JdcrMediaSnapshotFrame.mediaPage(page))
        val withFutureField = encoded.dropLast(1) + ",\"futureField\":\"ignored\"}"

        assertEquals(JdcrMediaSnapshotFrame.mediaPage(page), JdcrMediaSnapshotCodec.decode(withFutureField))
    }

    @Test
    fun manifestAndPlaybackPageRoundTrip() {
        val manifest = JdcrDBMediaSnapshotManifest(
            createdAt = 100L,
            mediaCount = 1L,
            playbackHistoryCount = 1L,
            maxMediaCursor = 7L,
            maxPlaybackHistoryCursor = 9L,
            selectedUserScope = "profile-a",
            userScopes = listOf("local"),
        )
        val playbackPage = JdcrDBMediaPlaybackSnapshotPage(
            records = listOf(
                JdcrDBMediaPlaybackSnapshotRecord(
                    rowCursor = 9L,
                    history = JdcrDBMediaPlaybackHistory(
                        historyId = "history-1",
                        mediaUuid = "media-1",
                    ),
                ),
            ),
            nextCursor = null,
        )

        listOf(
            JdcrMediaSnapshotFrame.manifest(manifest),
            JdcrMediaSnapshotFrame.playbackHistoryPage(playbackPage),
        ).forEach { frame ->
            assertEquals(frame, JdcrMediaSnapshotCodec.decode(JdcrMediaSnapshotCodec.encode(frame)))
        }
        assertEquals("profile-a", manifest.selectedUserScope)
    }

    @Test
    fun invalidTypePayloadAndCursorOrderAreRejected() {
        val media = JdcrDBDataMedia("id", "a.mp4", "/a.mp4", 1L, "mp4", "video/mp4")
        val details = JdcrDBMediaDetails(media.uuid)
        val invalidPayload = JdcrMediaSnapshotFrame(
            type = JdcrMediaSnapshotFrameType.MANIFEST,
            mediaPage = JdcrDBMediaSnapshotPage(records = emptyList(), nextCursor = null),
        )
        val invalidOrder = JdcrMediaSnapshotFrame.mediaPage(
            JdcrDBMediaSnapshotPage(
                records = listOf(
                    JdcrDBMediaSnapshotRecord(2L, media, details),
                    JdcrDBMediaSnapshotRecord(1L, media, details),
                ),
                nextCursor = 1L,
            ),
        )

        assertTrue(runCatching { JdcrMediaSnapshotCodec.encode(invalidPayload) }.isFailure)
        assertTrue(runCatching { JdcrMediaSnapshotCodec.encode(invalidOrder) }.isFailure)
    }

    @Test
    fun completeStreamIsAcceptedAndTruncatedStreamIsRejected() {
        val media = JdcrDBDataMedia("id", "a.mp4", "/a.mp4", 1L, "mp4", "video/mp4")
        val manifest = JdcrDBMediaSnapshotManifest(
            createdAt = 1L,
            mediaCount = 1L,
            playbackHistoryCount = 1L,
            maxMediaCursor = 2L,
            maxPlaybackHistoryCursor = 3L,
        )
        val mediaPage = JdcrDBMediaSnapshotPage(
            records = listOf(JdcrDBMediaSnapshotRecord(2L, media, JdcrDBMediaDetails(media.uuid))),
            nextCursor = null,
        )
        val playbackPage = JdcrDBMediaPlaybackSnapshotPage(
            records = listOf(
                JdcrDBMediaPlaybackSnapshotRecord(
                    3L,
                    JdcrDBMediaPlaybackHistory("history", media.uuid),
                ),
            ),
            nextCursor = null,
        )
        val validator = JdcrMediaSnapshotStreamValidator()
        validator.accept(JdcrMediaSnapshotFrame.manifest(manifest))
        validator.accept(JdcrMediaSnapshotFrame.mediaPage(mediaPage))
        validator.accept(JdcrMediaSnapshotFrame.playbackHistoryPage(playbackPage))

        val summary = validator.finish()
        assertEquals(1L, summary.mediaCount)
        assertEquals(1L, summary.playbackHistoryCount)

        val truncated = JdcrMediaSnapshotStreamValidator()
        truncated.accept(JdcrMediaSnapshotFrame.manifest(manifest))
        truncated.accept(JdcrMediaSnapshotFrame.mediaPage(mediaPage))
        assertTrue(runCatching { truncated.finish() }.isFailure)
    }

    @Test
    fun playbackScopeMustMatchSelectedManifestScope() {
        val validator = JdcrMediaSnapshotStreamValidator()
        validator.accept(
            JdcrMediaSnapshotFrame.manifest(
                JdcrDBMediaSnapshotManifest(
                    mediaCount = 0,
                    playbackHistoryCount = 1,
                    maxMediaCursor = 0,
                    maxPlaybackHistoryCursor = 1,
                    selectedUserScope = "profile-a",
                ),
            ),
        )

        val result = runCatching {
            validator.accept(
                JdcrMediaSnapshotFrame.playbackHistoryPage(
                    JdcrDBMediaPlaybackSnapshotPage(
                        records = listOf(
                            JdcrDBMediaPlaybackSnapshotRecord(
                                rowCursor = 1,
                                history = JdcrDBMediaPlaybackHistory(
                                    historyId = "history",
                                    mediaUuid = "media",
                                    userScope = "profile-b",
                                ),
                            ),
                        ),
                        nextCursor = null,
                    ),
                ),
            )
        }

        assertTrue(result.isFailure)
    }
}
