# Implementation Plan: HabitTracker Feature Updates

This plan outlines the implementation for four requested features in HabitTracker:
1. **Colors & Icons (UI/UX)**: Add LIME and BROWN colors (with strong/pastel shades and strings) and 4 new icons (BIKE, PRAY, PHONE, FAMILY).
2. **Offline Kazakh Proverbs (Backend/API)**: Create `OfflineQuotes.kt` with 15 Kazakh proverbs selected deterministically by date, displayed when Room has no quotes and network load fails.
3. **Habit Archive (Database)**: Add `isArchived` to `HabitEntity`, database migration 3->4, filter archived habits from home/calendar/stats/widgets/reminders, add UI buttons for archiving/restoring.
4. **Days of the week (Logic & Database)**: Add `daysBitmask` to `HabitEntity` (default 127), database migration 4->5, update streak calculation, statistics, milestones, reports, calendar, widgets, reminders, and edit screen UI.

## User Review Required

> [!IMPORTANT]
> - Database version will be bumped from 3 to 4 (archive) and then 4 to 5 (days bitmask). Migrations (3->4 and 4->5) are implemented without destructive migration.
> - New enum values (`LIME`, `BROWN`, `BIKE`, `PRAY`, `PHONE`, `FAMILY`) are added without renaming or removing existing ones.

## Proposed Changes

### 1. Colors & Icons (UI/UX)
#### [MODIFY] [TrackedHabit.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/domain/TrackedHabit.kt)
- Add `LIME` and `BROWN` to `HabitColor`.
- Add `BIKE`, `PRAY`, `PHONE`, `FAMILY` to `HabitIcon`.

#### [MODIFY] [HabitStyle.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/ui/theme/HabitStyle.kt)
- Add color mappings (`strong` and `pastel` for light and dark themes) for `HabitColor.LIME` and `HabitColor.BROWN`.
- Add string label mappings for `HabitColor` and `HabitIcon`.

#### [MODIFY] [strings.xml](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/res/values/strings.xml)
- Add string resources for new colors and icons in Kazakh.

### 2. Offline Kazakh Proverbs (Backend/API)
#### [NEW] [OfflineQuotes.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/data/local/OfflineQuotes.kt)
- Create list of 15 Kazakh proverbs with author «Қазақ халық мақалы».
- Implement deterministic date-based selection function.

#### [MODIFY] [QuoteRepository.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/data/repository/QuoteRepository.kt)
- Integrate offline fallback check or support fallback retrieval when database is empty and load fails.

#### [MODIFY] [QuoteCard.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/ui/components/QuoteCard.kt) & ViewModels
- Display offline proverb when `quote == null` and network load resulted in error/failure.

### 3. Habit Archive (Database & UI)
#### [MODIFY] [HabitEntity.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/data/local/HabitEntity.kt)
- Add `isArchived: Boolean` with `@ColumnInfo(defaultValue = "0")`.

#### [MODIFY] [AppDatabase.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/data/local/AppDatabase.kt)
- Bump version to 4.

#### [MODIFY] [Migrations.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/data/local/Migrations.kt)
- Add `MIGRATION_3_4` (`ALTER TABLE habits ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0`).

#### [MODIFY] Repositories & UI Screens
- Update `HabitRepository`, `HabitDao`, `TrackedHabit`, and UI (Home, Calendar, Stats, Widgets, Reminders, HabitsScreen, EditHabitScreen) to filter out archived habits and support archiving/restoring.

### 4. Days of the week (Logic & Database)
#### [MODIFY] [HabitEntity.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/data/local/HabitEntity.kt)
- Add `daysBitmask: Int` with `@ColumnInfo(defaultValue = "127")`.

#### [MODIFY] [AppDatabase.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/data/local/AppDatabase.kt)
- Bump version to 5.

#### [MODIFY] [Migrations.kt](file:///C:/Users/user/AndroidStudioProjects/HabitTracker/app/src/main/java/com/example/habittracker/data/local/Migrations.kt)
- Add `MIGRATION_4_5` (`ALTER TABLE habits ADD COLUMN daysBitmask INTEGER NOT NULL DEFAULT 127`).

#### [MODIFY] Domain logic (`TrackedHabit`, `StreakCalculator`, `HabitStatistics`, etc.)
- Update `isActiveOn` and check whether a habit is scheduled for a specific day of the week using bitmask (`(daysBitmask and (1 shl (date.dayOfWeek.value - 1))) != 0`).
- Ensure unselected days don't break streaks, don't count towards percentages, and don't count as missed days.
- Update EditHabitScreen to allow selecting days of the week (minimum one required).

## Verification Plan

### Automated Tests
- Run Gradle unit tests (`gradle_build("app:testDebugUnitTest")`) including new offline quote tests, migration tests (3->4, 4->5), and DAO tests.
- Run UI/logic tests.

### Manual Verification
- Deploy and verify UI changes (new colors/icons, archive/restore in habits screen, days of the week selection in edit screen, offline proverb fallback).
