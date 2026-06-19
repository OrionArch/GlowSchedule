<!-- Parent: ../../AGENTS.md -->

# app/src/androidTest/

Instrumented tests run on a device/emulator (via `./gradlew connectedAndroidTest`). These exercise real Android framework APIs — Room database, Compose UI, app `Context`.

## Layout

The package tree mirrors `src/main/java/com/example/schday/`:

| Directory | Test File | Covers |
|-----------|-----------|--------|
| `.../data/` | `DataRepositoryTest.kt` | Room CRUD through `DataRepository` (real in-memory DB) |
| `.../parser/` | `GlowCodeManagerTest.kt` | `GlowCodeManager` encode/decode with Android resources |
| `.../ui/main/` | `MainScreenTest.kt` | `MainScreen` Compose UI via `createAndroidComposeRule` |

## For AI Agents

- Requires a connected device or emulator; use the `androidx.test` runner.
- Room tests use an in-memory database (`Room.inMemoryDatabaseBuilder`).
- Run with `./gradlew connectedAndroidTest` (JBR must be on `JAVA_HOME`; see root `CLAUDE.md`).
