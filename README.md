# Shopping List

A simple, offline shopping list app for Android. No account, no network, no permissions.

## What it does

- Keep several named shopping lists.
- Add items with an optional quantity. Items are grouped under category headers.
- Pick a category for each item. Eleven built-in categories ship with the app (Fruit & vegetables, Dairy & eggs, Meat & fish, Bakery, Pantry, Frozen, Drinks, Snacks, Household, Personal care, Other). You can add, rename and delete categories.
- Tick items off. Ticked items drop below the open ones in their category.
- Edit or delete an item. Swipe an item left to delete it; Undo brings it back.
- Rename or delete a list (Undo restores a deleted list with its items). Uncheck all, or remove all ticked items, from the list menu.
- Deleting a category moves its items to "Other". "Other" itself cannot be deleted.

All data stays on the device in a Room (SQLite) database. Backups and device transfer are switched off, so nothing leaves the phone.

Not in this version: sharing, sync, accounts, widgets, reminders. They are planned as later options.

## Build and run

Requirements: JDK 17 or newer and the Android SDK (compile SDK 37). Gradle comes from the wrapper.

```powershell
.\gradlew.bat installDebug
```

`minSdk` is 24, `targetSdk` is 36. Package: `space.abhijithkm.shoppinglist`.

## Tests

```powershell
.\gradlew.bat testDebugUnitTest          # fast, on the JVM
.\gradlew.bat lintDebug                  # Android lint
.\gradlew.bat connectedDebugAndroidTest  # needs an emulator or phone
```

- Unit tests cover name validation and category grouping.
- Device tests cover the repository on an in-memory Room database and the main screens with Compose UI tests.
- `connectedDebugAndroidTest` uninstalls the app when it finishes; run `installDebug` again afterwards.

## Release build

A release build is signed with an upload key that is never stored in the repository. Pass it as Gradle properties, for example in `~/.gradle/gradle.properties`:

```properties
SL_UPLOAD_STORE_FILE=C:/path/to/upload.jks
SL_UPLOAD_STORE_PASSWORD=...
SL_UPLOAD_KEY_ALIAS=...
SL_UPLOAD_KEY_PASSWORD=...
```

Then:

```powershell
.\gradlew.bat bundleRelease
```

The build refuses to make a release without these properties. R8 shrinking is on. Uploading to Google Play is a manual step.

## Code layout

```
app/src/main/kotlin/space/abhijithkm/shoppinglist/
  data/      Room entities, DAO, database, ShoppingRepository
  domain/    name validation and grouping rules (plain Kotlin, unit tested)
  ui/        Compose screens and ViewModels: lists, list detail, categories, theme
```

The architecture is MVVM with a hand-built ViewModel factory (`ui/AppViewModelProvider.kt`). There is no dependency-injection framework.

The Room schema is exported to `app/schemas/`. Commit the new JSON whenever the database version changes.

## History

The earlier version of this app had accounts, cloud sync, a widget and reminders. That work is kept on the local branch `feature/phase-6-release` and on the older `feature/phase-*` branches. This version is a fresh start with the same package name.
