# Google Play: store listing text

Texts for Play Console (Grow, Store presence, Main store listing). Everything below describes what version 0.1.0 does today; sharing lists with other people is **not** in this version and is not mentioned. Character limits are Play's.

## App name (max 30)

`Shopping List` (13). Check availability in the console; a fallback is `Shopping List: Offline` (22).

## Short description (max 80)

`A simple shopping list that works offline, with widgets and reminders.` (70)

## Full description (max 4000)

```
Shopping List is a simple, fast list for the things you need to buy. It works fully on your phone without an account. Sign in only if you want your lists on more than one device.

MAKE LISTS YOUR WAY
• Create as many lists as you like, pin the important ones and archive the finished ones
• Add items with quantity, unit, notes, category and tags
• Drag to reorder, swipe to delete and undo if you slip
• Tick items off as you shop; finished items move out of the way, and you can show or hide them

HOME-SCREEN WIDGET
• Put any list on your home screen, one list per widget
• Tick items off and add new ones without opening the app
• Follows light and dark themes

REMINDERS AND SHOPPING MODE
• A reminder per list: once, every day or on chosen weekdays, at the time you pick
• Optionally remind only when the list still has items left
• Shopping mode keeps a quiet notification with what is left to buy; mark everything done from it
• Reminders come back after you restart the phone

WORKS OFFLINE
• Everything is stored on your phone first, so the app is as fast in the supermarket basement as at home
• Optional account: your lists sync when you are online and wait patiently when you are not

PRIVATE BY DESIGN
• No ads, no tracking, no analytics
• Guest mode never contacts a server
• Light, dark or system theme

Questions or feedback? Write to [CONTACT EMAIL].
```

## What's new (max 500), version 0.1.0

```
First release: lists and items, categories and tags, home-screen widget, timed reminders and a shopping-mode notification. Works offline; account sync is optional.
```

## Categories and contact

| Field | Value |
|---|---|
| App category | Productivity (alternative: Lifestyle) |
| Tags | pick from the console's fixed list, for example To-do lists |
| Email (public) | `[CONTACT EMAIL]` |
| Website | optional; the privacy policy page can double as it |
| Privacy policy | hosted [PRIVACY_POLICY](PRIVACY_POLICY.md) |

## Graphics (owner, or a later step)

| Asset | Requirement | State |
|---|---|---|
| App icon | 512 x 512 PNG, 32-bit, max 1 MB | **not made**: produce it from the final launcher icon |
| Feature graphic | 1024 x 500 PNG or JPEG | **not made** |
| Phone screenshots | 2 to 8, 16:9 or 9:16, 320 to 3840 px | **not taken**: capture from the release build: lists, a list with items, the widget on the home screen, the reminder editor, the shopping-mode notification, dark theme |
| Tablet screenshots | optional | not taken |

## Release settings reminders (owner, Play Console)

* App signing: enrol in Play App Signing and upload the AAB signed with your upload key (generated outside the repository, credentials never committed).
* Pricing: free. Countries: your choice; the app needs no restriction.
* Release the first build to **internal testing** (no review wait) before production. A new personal developer account may also need a **closed test with at least 12 testers for 14 days** before it can publish to production; check the current rule in the console.
* Production happens only after you press **Send for review** and then **Start rollout**.
