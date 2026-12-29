# Google Play: store listing text

Texts for Play Console (Grow, Store presence, Main store listing). Everything below describes what version 1.1.0 does today: an offline app with several lists, categories, priority lists with a pinned notification, no account. Accounts, sync, sharing, widgets and reminders are **not** in this version and are not mentioned. Character limits are Play's; the counts below were measured.

## App name (max 30)

`Shopping List` (13). Play app names need not be unique, but many apps use this one. Fallbacks: `Simple Shopping List` (20) or `Shopping List: Offline` (22).

## Short description (max 80)

`A simple offline shopping list with categories. No account, no ads.` (67)

## Full description (max 4000)

```
Shopping List is a simple list for the things you need to buy. It works fully on your phone: no account, no sign-up, no internet, no ads.

MANY LISTS
• Keep as many lists as you like: the weekly shop, a party, the hardware store
• Rename a list any time, or delete it; deleted one by mistake? Tap Undo

ITEMS GROUPED BY CATEGORY
• Add an item with an optional quantity such as "2 kg" or "6"
• Items sit under category headers, so you can pick things up section by section: Fruit & vegetables, Dairy & eggs, Meat & fish, Bakery, Pantry, Frozen, Drinks, Snacks, Household, Personal care and Other
• Tick items off as you shop; ticked items drop to the bottom of their category
• Swipe an item to delete it, or tap the pencil to change its name, quantity or category
• Uncheck everything for next week in one tap, or clear all ticked items and tap Undo if you slip

PRIORITY LISTS
• Mark a list as priority from its menu: it moves to the top and stays in your notification shade, showing how many items are left and the first few, until everything is ticked
• Tap the notification to open that list; it comes back if you swipe it away while items are still left, and after you restart your phone
• Android asks once to allow notifications; if you say no, everything else works the same

YOUR OWN CATEGORIES
• Add categories that fit how you shop, rename them, or delete the ones you never use
• A deleted category never loses items: they move to Other

PRIVATE BY DESIGN
• No account and no internet permission: the app cannot send your lists anywhere
• No ads, no tracking, no analytics
• Your lists live only on this phone and are not backed up, so they do not follow you to a new phone
• Light and dark themes that follow your phone

Questions or feedback? Write to meabhijithkm@gmail.com.
```

## What's new (max 500), version 1.1.0

```
New: priority lists. Mark a list as priority and it moves to the top and stays in your notification shade, with what is left to buy, until you have ticked everything. Tap it to open the list. Android asks once to allow notifications.
```

Version 1.0.0 (first release): several shopping lists, items with quantities grouped by category, your own categories, swipe to delete with Undo. Works offline with no account.

## Categories and contact

| Field | Value |
|---|---|
| App category | Productivity (alternative: Lifestyle) |
| Tags | pick from the console's fixed list, for example To-do lists |
| Email (public) | `meabhijithkm@gmail.com` |
| Developer name (public, from the account) | Envisage Systems Inc |
| Website | optional; the privacy policy page can double as it |
| Privacy policy | hosted [PRIVACY_POLICY](PRIVACY_POLICY.md) |

## Hosting the privacy policy

Play needs a public URL. Fill in the placeholders first, then either:

* use the file in this public repository once it is on `main`: `https://github.com/abhijithkm/shopping-list/blob/main/docs/release/PRIVACY_POLICY.md`, or
* publish it on any page you control (for example GitHub Pages) and paste that URL.

## Graphics (owner, or a later step)

| Asset | Requirement | State |
|---|---|---|
| App icon | 512 x 512 PNG, 32-bit, max 1 MB | **not made**: produce it from the final launcher icon |
| Feature graphic | 1024 x 500 PNG or JPEG | **not made** |
| Phone screenshots | 2 to 8, 16:9 or 9:16, 320 to 3840 px; the longest side may not be more than twice the shortest (check in the console) | **not taken**: the Pixel 6 emulator gives 1080 x 2400, which is slightly too tall, so crop to 1080 x 2160 or use a 2:1 device. Capture: the lists screen, a list with items under several categories, the add bar with category chips, the edit dialog, the categories screen, dark theme |
| Tablet screenshots | optional | not taken |

## Release settings reminders (owner, Play Console)

* App signing: enrol in Play App Signing and upload `app-release.aab` (built and checked 2026-12-22, version code 1), signed with your upload key (kept outside the repository, credentials never committed). Version 1.0.0 was code 1; version 1.1.0 is code 2, and every later upload needs a higher one.
* Pricing: free. Countries: your choice; the app needs no restriction.
* Release the first build to **internal testing** (no review wait) before production. A new personal developer account may also need a **closed test with at least 12 testers for 14 days** before it can publish to production; check the current rule in the console.
* Production happens only after you press **Send for review** and then **Start rollout**.
* Forms to fill: [PLAY_DATA_SAFETY](PLAY_DATA_SAFETY.md) and [PLAY_CONTENT_RATING](PLAY_CONTENT_RATING.md). There is no account deletion text any more because the app has no accounts.
