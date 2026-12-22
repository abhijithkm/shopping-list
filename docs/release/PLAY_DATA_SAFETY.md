# Google Play: Data safety and related forms

Answers to enter in Play Console (Policy and programs, App content). Based on the code at version 1.0.0, checked 2026-12-22: the manifest requests no permission (the merged release manifest has only an internal, app-private one), so the app cannot use the network; `allowBackup` is false and both backup rule files exclude everything; the dependencies are Android's own libraries (Compose, Room, lifecycle, navigation, coroutines) with no analytics, crash, advertising or other third-party SDK; the sources contain no code that opens links or shares content. **Re-check every answer whenever a library, a permission, a backup option or a network feature is added** (sync and sharing are planned as later options and will change several of them). The owner submits the forms; nothing here has been entered.

## Data safety form

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by the app encrypted in transit? | Not asked once the answer above is No |
| Do you provide a way for users to request that their data be deleted? | Not asked once the answer above is No. The lists stay on the phone and go when the user deletes them or uninstalls |

Why "No": Play counts data as collected only when it is sent off the device. The app has no network access, so it sends nothing. Lists, items and categories are processed and stored on the device only.

If the console lists the data types anyway, tick **none**: not personal info, financial info, health, messages, photos, audio, files, calendar, contacts, location, web browsing, app activity, app info and performance (crash logs, diagnostics), or device or other IDs.

Play shows a "No data collected" label on the store page. The form also asks for the privacy policy link (below).

## Other App content forms

| Form | Answer |
|---|---|
| Privacy policy URL | the hosted [PRIVACY_POLICY](PRIVACY_POLICY.md) |
| Ads | **No**, the app contains no ads |
| App access | **All functionality is available without signing in or any special access**; no test account is needed for review |
| Target audience | **18 and over** (the app is not designed for children; this avoids the Designed for Families requirements). A wider audience is possible later but needs the extra review |
| News app, Government app, Financial features, Health features | No, No, None, None |
| Advertising ID declaration | **No**: the app does not use it and the manifest has no `AD_ID` permission |
| Exact alarms, foreground services, background location, SMS or call log, photo and video, other sensitive permission declarations | **Not applicable**: the app declares none of these permissions |
| Account deletion | **Not applicable**: the app has no accounts. If the console asks whether users can create an account, answer **No** |

## What would change the answers

| Later option | Effect |
|---|---|
| Sign-in and sync | Data safety becomes "Yes" (email, user content), encryption in transit and deletion questions apply, account deletion page and in-app entry are required, privacy policy must be updated first |
| Sharing lists | Same as above, plus the content-rating questionnaire changes (see [PLAY_CONTENT_RATING](PLAY_CONTENT_RATING.md)) |
| Reminders or notifications | Notification permission and its policy; privacy policy section 4 changes |
| Backup to cloud or a file | Privacy policy section 3 changes |
| Any analytics, crash or ad SDK | Data safety "Yes" for the data it collects |
