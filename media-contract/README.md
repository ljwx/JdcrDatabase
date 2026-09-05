# Media Contract

`media-contract` is the Kotlin Multiplatform contract shared by Android media storage and JVM server importers.

It contains media models, catalog constants, query parameters, snapshot pages, and the versioned JSON frame codec. It intentionally contains no Android API, SQLDelight generated row, database driver, transaction, or server job model.

## Snapshot stream

A snapshot is newline-delimited JSON:

1. One `manifest` frame.
2. Zero or more `media_page` frames.
3. Zero or more `playback_history_page` frames.

Use `JdcrMediaSnapshotCodec` for every line. Importers must count accepted records and compare them with the manifest before committing the import transaction.

Unknown JSON fields are ignored for forward-compatible readers. An unsupported `formatVersion`, mismatched payload type, invalid media identity, or broken cursor order is rejected.

`selectedUserScope` defines the only user state and playback-history scope included in a transfer. Other local profiles are not serialized into that snapshot. Importers map the selected scope to their authenticated user instead of trusting it as an authorization identity.

## Ownership

- `media-contract`: shared meaning and transfer format.
- `jdcrdatabase`: Android SQLite schema, migration, query, and transaction behavior.
- Server: JVM database schema, authorization, scan/scrape jobs, and snapshot import orchestration.

## JitPack coordinates

For a published tag such as `0.4.4`, Android applications use the database module:

```kotlin
implementation("com.github.ljwx.JdcrDatabase:database:0.4.4")
```

JVM servers that only need shared models and the transfer protocol use the KMP root module. Gradle selects its JVM variant:

```kotlin
implementation("com.github.ljwx.JdcrDatabase:media-contract:0.4.4")
```

The root contract publication carries Gradle module metadata for Android and JVM variants. Consumers should not depend directly on the generated `media-contract-android` or `media-contract-jvm` publications.
