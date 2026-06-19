<!-- Parent: ../AGENTS.md -->

# data/entity/

Room entity classes and relation POJOs. See `../AGENTS.md` for schema notes (foreign keys, `activeWeeks` format, version/migration policy).

## Key Files

| File | Purpose |
|------|---------|
| `Entities.kt` | `@Entity` classes: `Semester`, `Course`, `ScheduleSlot`, `Homework`, `PeriodTime`. Also defines `CourseWithSchedules` — an `@Embedded` + `@Relation` POJO joining a course with its slots and homework. |

## For AI Agents

- Changing any `@Entity` requires incrementing the Room database version in `AppDatabase` and providing a `Migration` (or accepting `fallbackToDestructiveMigration()`).
- `PeriodTime` uses a non-autoincrement `@PrimaryKey` of `periodNumber` (1-based).
- All foreign keys use `onDelete = ForeignKey.CASCADE`; `ScheduleSlot.activeWeeks` is a comma-separated string.
