# Google Play: Data safety and related forms

Answers to enter in Play Console (App content). Based on the code at version 0.1.0: no analytics, crash, advertising or other third-party SDKs (see `gradle/libs.versions.toml`), `allowBackup=false`, guest mode never uses the network, signed-in sync talks only to the owner's AppHub over HTTPS. **Re-check these answers whenever a library or an endpoint is added, and for Phase 4 (sharing).** The owner submits the forms; nothing here has been entered.

## Data safety form

| Question | Answer |
|---|---|
| Does the app collect or share any of the required user data types? | **Yes** (only for the optional account) |
| Is all of the user data collected by the app encrypted in transit? | **Yes** (HTTPS only; release builds refuse cleartext) |
| Do you provide a way for users to request that their data be deleted? | **Yes**: the hosted page from [ACCOUNT_DELETION](ACCOUNT_DELETION.md) (public URL required) |
| Data shared with third parties | **None** |

### Data types collected

| Play category | Data type | Collected | Shared | Optional | Purpose | Notes |
|---|---|---|---|---|---|---|
| Personal info | Email address | Yes | No | **Yes** (the account is optional) | Account management | sign-in identifier |
| Personal info | Name | Yes | No | **Yes** | Account management, App functionality | optional display name |
| App activity | Other user-generated content | Yes | No | **Yes** (only with an account) | App functionality | shopping lists, items, categories, tags |

The password is sent to the server to sign in. Play has no separate "password" data type; it is covered by the email address and account management entries above. If the console asks about credentials, say they are used only for authentication.

Not collected: location, contacts, calendar, photos and videos, audio, files, health, financial info, web browsing, messages, device or other IDs, advertising ID, app interactions, crash logs, diagnostics.

Account data is stored on the server until it is deleted, so it is not "processed ephemerally".

## Other App content forms

| Form | Answer |
|---|---|
| Privacy policy URL | the hosted [PRIVACY_POLICY](PRIVACY_POLICY.md) |
| Ads | **No**, the app contains no ads |
| App access | **All functionality is available without signing in** (guest mode); no test account is needed for review. State that sign-in is optional |
| Target audience | **18 and over** (the app is not designed for children; this avoids the Designed for Families requirements). A wider audience is possible later but needs the extra review |
| News app, Government app, Financial features, Health features | No, No, None, None |
| Advertising ID declaration | **No**: the app does not use it and the manifest has no `AD_ID` permission |
| Exact alarms permission declaration | **Not needed**: the app uses inexact alarms and declares no `SCHEDULE_EXACT_ALARM` |
| Foreground service declarations | **check in the console**: the app starts no foreground service itself, but the merged manifest contains `FOREGROUND_SERVICE` and `WAKE_LOCK` from the WorkManager library (verified in the release manifest). If Play asks for a declaration, answer that the permission comes from WorkManager and is not used for a user-visible service; if it insists, I can remove it with `tools:node="remove"` after checking nothing needs it |

## Account deletion requirement

Google Play requires apps that let people create accounts to offer deletion **in the app and on the web**. The web path is the page above. **The app has no in-app deletion entry yet** (AppHub has no endpoint). Decide before submitting: add a "Delete my account" link in Settings, Account that opens the hosted deletion page (a small Phase 6 change that I can make), or explain the manual process in the console.
