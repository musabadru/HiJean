# HiJean — Roadmap

What's built is tracked in [PLAN.md](PLAN.md). This file is what's next, roughly in priority order.
Nothing here is scheduled — pull items forward as you want them.

## Near-term (engagement polish)

- **Achievement badges** — ~15 one-shot pure-function evaluations over completion history (first
  chore, 7-day streak, 100 chores, perfect week, all rooms in one day, early bird). Lives in
  `core/domain`, surfaced as a grid on Progress.
- **Weekly recap** — Monday-morning card on Today: chores done, XP earned, best room, vs. last week.
  Pure function over `CompletionRepository` data, same shape as the achievement evaluator.
- **Icon picker in the add/edit sheet** — currently new chores get a default icon; add a grid picker
  over `ChoreIcons`' key set so users can actually choose per-chore.
- **Area management screen** — add/rename/recolor/delete rooms. Today the six seeded areas are fixed;
  users who don't have a "Laundry" or want a "Garage" have no way to edit that.

## Medium-term

- **Chore reordering / custom sort** — `ChoreEntity.sortIndex` exists but nothing writes to it yet;
  drag-to-reorder within a room on the Chores screen.
- **Search and filter chips on Chores** — the original plan called for this; grouped-by-room is done,
  filtering/search is not.
- **Tags** — the requirements included "tags" alongside rooms/categories; only rooms shipped. Decide
  whether tags are a real second axis (many-to-many) or fold into rooms and drop this from scope.
- **Home-screen widget** — today's due chores + XP ring, since this is meant to be opened daily.
- **Export/import** — the app is local-only by design; a JSON export/import (backed by the same
  DataStore-backup pattern the settings module already has) is the one reasonable escape hatch before
  a factory reset or device change wipes history.

## Later / lower priority

- **Tablet / large-screen layout** — bottom nav plus single-column lists won't hold up on a tablet;
  needs a two-pane layout pass if that's ever a target.
- **Accessibility pass** — TalkBack labels on icon-only controls (archive, FAB), dynamic type scaling
  check beyond what's been eyeballed so far, reduced-motion respecting `Settings.Global.ANIMATOR_DURATION_SCALE`
  for the confetti overlay (called out in the original plan, not yet verified).
- **CI** — no GitHub Actions workflow exists yet (`.github/` is currently empty). At minimum,
  `assembleDebug` + `testDebugUnitTest` + `detekt` on push, mirroring Phase 7's local verification.
- **Play Store packaging** — signing config, release build type tuning, store listing assets —
  only relevant if/when this leaves "device I sideload onto" territory.

## Explicitly out of scope (per original requirements)

- Accounts, sync, or any backend — solo/local-only was a locked decision, not a stopgap.
- Multi-user / sharing chores with others.
