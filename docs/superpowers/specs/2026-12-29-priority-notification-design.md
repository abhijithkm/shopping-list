# Priority lists with a pinned notification

Date: 2026-12-29. Branch: `feature/priority-notification`.

## Intent

A list marked as priority stays in the notification shade until everything on it is ticked. The parked Phase 5 design recorded the same wish.

## Behaviour

- Lists screen, a list's menu: **Mark as priority** / **Remove priority**. Any number of lists.
- Priority lists sort above the others and show a star.
- One notification per priority list that has open items: title `Weekly shop · 5 of 12 left`, up to five open items in category order, then `+N more`.
- Ongoing, silent, low importance. Tapping opens that list. No action buttons.
- Swiped away (possible on Android 14+): it comes straight back. The owner chose this on 2026-12-29.
- Gone when all items are ticked, priority is removed, or the list is deleted. Back when an item is added or unticked, or a deleted list is restored.
- Restored after a reboot and after an app update.
- Notification permission (Android 13+) is asked when a list is marked. If refused, the list still sorts first and a message offers the settings screen.

## Not in scope

Timed reminders, sounds, ticking from the notification, widgets, a foreground service.

## Approaches

| Way to keep the notification current | Trade-off |
|---|---|
| **One app-wide observer of the database (chosen)** | Every change goes through the database, so none can be missed. Reads the database on each process start. |
| Call the notifier after each repository write | Explicit, but a new write path can forget it. |
| Foreground service | Still swipeable on Android 14+, and needs a Play declaration. |

## How

- `shopping_lists.priority INTEGER NOT NULL DEFAULT 0`; database version 2 with a Room auto-migration, so installed users keep their lists.
- `domain/Pinned.kt`: pure function from open-item rows to notification contents.
- `notify/PriorityNotifier.kt` posts and cancels. `notify/PriorityReceiver.kt` handles swipe, boot and app update; each one just re-syncs.
- `ShoppingListApp` watches the rows, with a 300 ms pause because Android drops very fast updates.
- New permissions: `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`. Still no internet.

## Checks

Unit test for the pure function. Instrumented tests for the 1 to 2 migration, ordering, post and cancel, and re-post after dismissal. By hand on the emulator: swipe, reboot, tap, permission refused, upgrade over version 1.

## Before release

Version 1.1.0 (`versionCode` 2). Update the privacy policy page on abhijithkm.space too: it is the URL Play shows.
