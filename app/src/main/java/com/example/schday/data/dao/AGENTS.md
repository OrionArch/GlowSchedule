<!-- Parent: ../AGENTS.md -->

# data/dao/

Room Data Access Object interfaces. See `../AGENTS.md` for the full data-layer overview.

## Key Files

| File | Purpose |
|------|---------|
| `AppDaos.kt` | Four `@Dao` interfaces: `SemesterDao`, `CourseDao`, `HomeworkDao`, `PeriodTimeDao`. Read queries return Kotlin `Flow` for reactive updates. `CourseDao.saveCourseWithSlots()` is a `@Transaction` that inserts a `Course` and its `ScheduleSlot` list atomically. |

## For AI Agents

- Add new queries here, then expose them through `DataRepository` — the UI never calls DAOs directly.
- Insert/update operations use `OnConflictStrategy.REPLACE` unless a custom strategy is required.
