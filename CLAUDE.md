# GlowSchedule - Project Guide

Android class schedule app built with Kotlin, Jetpack Compose, and Room.

## Build & Run

```bash
./gradlew assembleDebug      # Debug APK
./gradlew assembleRelease    # Release APK
./gradlew lintDebug          # Lint checks
```

## Test

```bash
./gradlew test                      # Unit tests
./gradlew connectedAndroidTest      # Instrumented tests (requires device/emulator)
```

## Architecture

MVVM + Repository pattern, single `:app` module.

```
app/src/main/java/.../
├── data/
│   ├── entity/          # Room entities
│   ├── dao/             # Room DAOs
│   ├── AppDatabase.kt   # Room database singleton
│   └── DataRepository.kt# Single repository
├── ui/
│   ├── screens/         # Compose screens (one file per tab)
│   ├── main/
│   │   └── MainScreen.kt  # NavHost (Navigation 3)
│   └── theme/           # Material 3 (Color.kt, Theme.kt, Type.kt)
└── widget/
    └── ScheduleWidget.kt  # Glance widget
```

## Code Conventions

- Kotlin official code style
- Material 3 components throughout
- Compose state hoisting pattern
- Kotlin `Flow` for reactive data streams
- KAPT for Room annotation processing

## SDK & Toolchain

- minSdk 24 / targetSdk 36 / compileSdk 36
- **Build/runtime JDK: JetBrains Runtime (JBR) 21** — the JDK bundled with Android Studio,
  located at `~/.local/share/android-studio/jbr` (NOT Temurin; no standalone JDK is installed).
  Verify with `~/.local/share/android-studio/jbr/bin/java -version` → `openjdk version "21..."`
  with `IMPLEMENTOR="JetBrains s.r.o."` in its `release` file. Gradle, KAPT, and all tooling run on
  this JBR; there is no other `java` on the system and no `JAVA_HOME` set.
- **Java/Kotlin bytecode target: 17** — set via `sourceCompatibility/targetCompatibility = VERSION_17`
  in `app/build.gradle.kts`. This is the *output* level only; the build itself still runs on JBR 21.
  Do not conflate the two — "17" is not the JDK that runs the build.
- **CLI Gradle note**: `./gradlew` works from inside Android Studio (which injects its JBR). From a
  bare terminal it will fail with "no java found" unless you export
  `JAVA_HOME=~/.local/share/android-studio/jbr` first.

## Git Branching Strategy

GitFlow with `develop` as the integration branch.

**Long-lived branches**: `main` (production-ready) and `develop` (integration).

| Type | Naming | Target | Lifetime | Example |
|---|---|---|---|---|
| Feature | `feature/<name>` | `develop` | 1-3 days, merge & delete | `feature/week-view` |
| Bugfix | `fix/<name>` | `develop` | Hours, merge & delete | `fix/date-picker-crash` |
| Chore | `chore/<name>` | `develop` | Short, merge & delete | `chore/upgrade-compose` |
| Release | `release/v<semver>` | `main` | During stabilization, delete after deploy | `release/v1.1.0` |
| Hotfix | `hotfix/v<semver>` | `main` + `develop` | Emergency, delete after deploy | `hotfix/v1.0.1` |

**Rules**:
- All new features branch from and merge into `develop` via PR (code review on GitHub)
- `develop` → `main` merges require PR review on GitHub
- Feature branches live max 2-3 days; split longer work into smaller pieces
- Release branches are cut from `develop`, merged into `main`, tagged, and deleted after deploy
- Hotfixes: fix on `main` first via PR, then merge `main` back into `develop`
- Version tags: `v<MAJOR>.<MINOR>.<PATCH>` (Semantic Versioning)
- Commit messages: Conventional Commits (`feat:`, `fix:`, `refactor:`, `chore:`, `docs:`)

## Constraints

- Do NOT add new Gradle modules
- Do NOT switch Room compiler from KAPT to KSP
- Do NOT modify ProGuard rules without testing a release build

## Common Tasks

### Add a new tab screen
1. Create composable function in `ui/screens/<name>/<Name>Tab.kt`
2. Add NavKey data class in `NavigationKeys.kt`
3. Register route in `Navigation.kt` entryProvider
4. Add tab to MainScreen.kt bottom navigation

### Add a new database entity
1. Define @Entity data class in `data/entity/Entities.kt`
2. Add @Dao interface methods in `data/dao/AppDaos.kt`
3. Add entity to AppDatabase.kt entities array (increment version + add migration)
4. Add repository methods in `DataRepository.kt`

### Modify the Glance widget
1. Edit `widget/ScheduleWidget.kt` for UI changes
2. Update Glance state provider if needed
3. Widget metadata in `res/xml/schedule_widget_info.xml`

### Add a new alarm action
1. Define action string constant in `scheduler/ClassAlarmReceiver.kt`
2. Add handling case in onReceive()
3. Schedule via AlarmScheduler methods

## Known Gotchas

- UI strings are hardcoded in Chinese — not in `strings.xml` (only `app_name` exists there)
- Package name is `com.example.schday` — not a proper reverse-domain name
- Room schema version is 1 — entity changes require a Migration class
- Room uses KAPT (not KSP) — do not switch (project constraint)
- ProGuard minification is enabled for release builds — test release builds before shipping
- Build uses Android Studio's bundled **JBR** (JetBrains Runtime 21 at `~/.local/share/android-studio/jbr`), not a system JDK — see "SDK & Toolchain". A bare-terminal `./gradlew` needs `JAVA_HOME` pointed at the JBR.

## Key Patterns

- **Navigation 3**: NavKey sealed class + `rememberNavBackStack` + `NavDisplay` with `entryProvider` mapping
- **Glance Widget**: `GlanceAppWidget` subclass + `GlanceAppWidgetReceiver` + state management via `updateAppWidgetState`
- **AlarmManager**: Exact alarms via `AlarmManager.setAlarmClock()` with `PendingIntent` to `BroadcastReceiver` + `BootReceiver` for reschedule on reboot
- **Reactive Data**: Kotlin `Flow` from Room DAO → DataRepository interface → ViewModel `StateFlow` → Compose collection
