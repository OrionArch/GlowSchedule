<!-- Parent: ../../AGENTS.md -->

# app/src/test/

Local JVM unit tests (run via `./gradlew test`). No Android framework — pure logic tests using JUnit.

## Layout

The package tree mirrors `src/main/java/com/example/schday/`:

| Directory | Test File | Covers |
|-----------|-----------|--------|
| `.../parser/` | `ExcelParserTest.kt` | `ExcelParser` CSV parsing |
| `.../ui/main/` | `MainScreenViewModelTest.kt` | `MainScreenViewModel` state logic |
| `.../utils/` | `DateUtilsTest.kt` | `DateUtils` week/day calculations |
| `.../utils/` | `ScheduleClashDetectorTest.kt` | `ScheduleClashDetector.findClashes` |

## For AI Agents

- Add a `<Name>Test.kt` alongside the source class's mirrored package path.
- Keep tests framework-free (no `Context`, no Room) — use fakes/stubs for repository dependencies.
- Run with `./gradlew test` (JBR must be on `JAVA_HOME`; see root `CLAUDE.md`).
