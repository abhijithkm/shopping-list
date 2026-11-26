# Privacy policy: Shopping List

> **Owner to complete before publishing:** replace `[DEVELOPER NAME]` and `[CONTACT EMAIL]`, host this text at a public web page (Google Play needs a URL), and confirm the two lines marked **(confirm)** against the production AppHub server. Last review of the app behaviour behind these statements: 2026-11-26, app version 0.1.0.

Effective date: `[DATE OF PUBLICATION]`

Shopping List ("the app") is published by `[DEVELOPER NAME]` ("I", "me"). This page says what the app does with your information. The short version: the app works fully on your phone without an account, and it collects nothing about you unless you choose to create an account and sync.

## 1. Using the app without an account (guest mode)

* Your lists, items, categories, tags, reminders and settings are stored **only on your phone**.
* The app does not contact any server in guest mode.
* Nothing is sent to me or to anyone else. I cannot see your lists.
* Android's cloud backup is switched off for this app, so the data is not copied to your Google account backup either.

## 2. If you create an account (optional)

An account lets you keep your lists on a server and use them on more than one device. If you create one, the app sends this to the server:

| Information | Why |
|---|---|
| Email address | to sign you in and to identify your account |
| Password | to sign you in. It is sent over an encrypted connection and the server stores it in hashed form **(confirm: AppHub's password hashing)**, not as readable text |
| Display name (optional, up to 60 characters) | shown in your account |
| Your lists, items (name, quantity, unit, notes, bought state, order), categories and tags | so that they can be restored and synced between your devices |

Reminders, widget choices and notification settings stay on your phone and are never sent.

The server is the AppHub service operated by `[DEVELOPER NAME]` at `132-226-190-156.sslip.io`. **(confirm: hosting provider and country of the server)** The connection is always encrypted (HTTPS). The app keeps a sign-in token on your phone, encrypted with a key held in the Android Keystore.

## 3. What the app does not do

* No advertising, no ad identifiers, no analytics, no crash-reporting service, no tracking.
* No third-party software development kits that collect data.
* No location, contacts, camera, microphone, photos or files are accessed.
* Your information is not sold and is not shared with third parties.
* There is no push-notification service. Reminders and the "shopping mode" notification are created on your phone by Android itself.

## 4. Permissions

| Permission | Use |
|---|---|
| Internet, network state | only to sign in and sync when you have an account |
| Notifications (Android 13 and later) | to show reminders and the shopping-mode notification, asked only when you switch one on |
| Run at startup | to set your reminder alarms again after the phone restarts |
| Keep the device awake, foreground service | added automatically by Android's background-work library (WorkManager) so that syncing can finish; the app does not use them for anything else |

## 5. How long information is kept, and deleting it

* **On your phone:** until you delete the lists, clear the app's storage or uninstall the app.
* **On the server (account only):** while your account exists. When you delete a list or item in the app, it is marked as deleted and the marked row stays on the server; it is not shown again. Deleting everything for good needs an account deletion request.
* **Deleting your account and its data:** see [ACCOUNT_DELETION](ACCOUNT_DELETION.md) or the page `[PUBLIC URL OF THE DELETION PAGE]`. The app has no "delete my account" button yet, so you send a request by email and I delete the account and all its lists, items, categories and tags, normally within 30 days.

## 6. Security

Data travels only over HTTPS. Sign-in tokens are encrypted on the phone. No system is perfectly secure, so please use a password you do not use anywhere else.

## 7. Children

The app is a general shopping-list tool and is not aimed at children. It does not knowingly collect information from anyone under 13, and a guest needs no personal information at all.

## 8. Your rights

You can ask me to give you a copy of, correct or delete the information tied to your account. Write to `[CONTACT EMAIL]` from the address you registered with. If you live where data-protection law applies (for example the EU/EEA, the UK or India), you also have the rights that law gives you, including the right to complain to your data-protection authority.

## 9. Changes

If I change this policy I will update the date at the top and, for a material change, say so in the app's release notes.

## 10. Contact

`[DEVELOPER NAME]`, `[CONTACT EMAIL]`
