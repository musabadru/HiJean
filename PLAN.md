# HiJean — Build Plan

Status snapshot as of this document: Phases 1–7 below are **done and verified on-device**. This file
records what was actually built and why, so future work (mine or the user's) starts from ground truth
instead of the original proposal. See [ROADMAP.md](ROADMAP.md) for what's next.

## Context

HiJean is a **solo, local-only chore tracker** for Android, built on top of
[musabadru/android-compose-template](https://github.com/musabadru/android-compose-template), with the
engagement loop of Duolingo: daily XP goal, streaks, levels, celebratory feedback, and a reminder that
nags you back in.

Locked decisions: **solo / single user**, **local-only** (no accounts, no backend, no network
permission), all four feature areas (recurring schedules, reminders, streaks & gamification, rooms &
categories & tags), **Material Symbols rounded** iconography, **modular** — separate Gradle feature
modules per screen rather than one monolith.

Package: `com.musabadru.hijeans`. Repo: [musabadru/HiJean](https://github.com/musabadru/HiJean)
(public, `main` is default).

## Module map (as built)

```
app                     — application module, manifest, MainActivity

feature/root            — Decompose RootComponent, ChildStack, ChildProvider, NavigationChild
feature/today           — Today screen (start destination): due/overdue/done, add-chore sheet, goal ring
feature/chores          — All Chores: grouped by room, edit sheet, archive
feature/progress        — Progress: level card, streak, 7-day XP chart, per-room breakdown
feature/settings        — goal/reminder/theme settings (template-original module, extended)

core/domain             — pure Kotlin: entities, repository interfaces, calculators (unit-tested)
core/data               — Room database, DAOs, repository impls, WorkManager reminders, Hilt modules
core/ui                 — shared composables: HiJeanBottomBar, ChoreIcons, Screen navigation model
core/resources          — icons, strings
core/settings           — DataStore-backed settings domain (template-original)
core/di, core/crash, core/utils — template-original infra, unchanged

lib/dynamic-theme, lib/colors, lib/modalsheet, lib/gesture — template-original, reused as-is
```

Stripped from the template: `feature:media-picker`, `feature:easter-egg`, `lib:snowfall`,
`lib:zoomable`, `lib:image`, `benchmark` — all image-editing-specific, irrelevant to a chore tracker.

## Data layer (`core/domain`, `core/data`)

Domain model (`core/domain/.../chores/`):
- `Chore`, `ChoreArea` ("room" in UI, `Area` in code to avoid colliding with androidx Room), `Completion`, `Progress`
- `Recurrence` — `RecurrenceType` (ONCE/DAILY/WEEKLY/MONTHLY/CUSTOM_DAYS) + interval/daysOfWeek/dayOfMonth
- `Difficulty` — EASY(10)/MEDIUM(25)/HARD(50) XP
- Pure calculators, unit-tested in `core/domain/src/test/`:
  - `RecurrenceCalculator.nextDueDate(recurrence, completedOn)`
  - `StreakCalculator` — advance/hold/break, freeze consumption (max 2 freezes), risk detection
  - `LevelCurve` — quadratic-ish curve, `XP_STEP = 50`, `levelFor`/`xpToNextLevel`/`xpIntoCurrentLevel`

Persistence (`core/data/.../chores/`): Room entities (`AreaEntity`, `ChoreEntity`, `CompletionEntity`,
`ProgressEntity` as a single row), DAOs exposing `Flow`, repository impls, mappers, seeded default areas
(Kitchen/Bathroom/Bedroom/Living Room/Laundry/Outdoor) with hue-based `colorSeed`s for tonal theming.

## Iconography (`core/ui/.../chores/ChoreIcons.kt`)

Material Symbols Rounded throughout. Chores store a stable string `iconKey`, never a resource ID;
`ChoreIcons.resolve(key)` is the single place that maps key → `ImageVector`, shared by list rows, the
add/edit sheets, and notifications.

## Feature modules (`feature/*`)

Each screen is a Decompose component (`@AssistedInject` constructor, `@AssistedFactory` interface)
registered as a `Screen` subtype in `core/ui/.../navigation/Screen.kt` and wired into
`feature/root`'s `ChildProvider`/`NavigationChild`. Bottom navigation (`HiJeanBottomBar`, in
`core/ui`) is shared across Today/Chores/Progress/Settings; tab switches call
`RootComponent.navigateToNew`, which **replaces** the stack rather than pushing, so tabbing back and
forth never grows it.

## The Duolingo layer

- Daily XP goal (default 50, adjustable in Settings), animated ring on Today
- Streak with flame icon, up to 2 banked freezes for missed days
- Levels via `LevelCurve`, XP awarded per completion by `Difficulty`
- Confetti + haptic celebration on goal-met (`AppToastHost.showConfetti()`), collected from a
  `Channel<Unit>` of goal-celebration events in `TodayComponent`

## Reminders (`core/data/.../reminders/`)

`WorkManager` + Hilt-Work: `DailyReminderWorker` (`@HiltWorker`, `CoroutineWorker`) checks goal/streak
state and posts to one of two channels (`DAILY_REMINDER_CHANNEL`, `STREAK_ALERT_CHANNEL`) so either can
be silenced independently. `ReminderScheduler` reschedules on settings change. `POST_NOTIFICATIONS` is
requested from Settings when the user enables the reminder toggle, not on cold start.

## Verification performed

`./gradlew assembleDebug testDebugUnitTest` green. On-device (via adb): first run seeding, add/complete
chore, goal-met confetti, streak increment, app kill/relaunch persistence, all four bottom-nav tabs
render real data, edit-chore sheet pre-fills correctly, dark/AMOLED/dynamic-color toggles.
