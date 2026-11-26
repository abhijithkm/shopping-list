# Delete your Shopping List account and data

> **Owner to complete:** replace `[CONTACT EMAIL]`, host this text at a public web page and give that URL to Google Play ("Data deletion" field of the Data safety form). AppHub has no delete-account endpoint (the app's roles cannot delete rows), so this is a manual process; the operator steps are at the end.

## If you only use the app as a guest

You have no account and nothing is stored on a server. To remove your data, delete your lists in the app, or clear the app's storage (Android Settings, Apps, Shopping List, Storage, Clear storage), or uninstall the app.

## If you created an account

1. Send an email to `[CONTACT EMAIL]` **from the address you registered with**. Use the subject "Delete my Shopping List account". No other detail is needed; please do not send your password.
2. I confirm the request by replying to that address. If I cannot match the sender to an account I will say so and will not delete anything.
3. Within 30 days I delete:
   * your account (email address, display name, sign-in sessions), and
   * every list, item, category and tag that belongs to it, including the ones you had already deleted in the app.
4. I reply when it is done.

What stays: nothing tied to you. Server logs, if any, are kept only as long as the hosting needs for security and are not linked to your lists. **(confirm against the server's log settings)**

Data already on your phone is not touched by the server deletion. After the account is gone, signing out of the app removes the sign-in on the phone, and the lists on the phone can be kept or deleted as in the guest section above.

## Operator steps (owner only, not published)

Run on the production app `shoppinglist` after confirming the requester controls the registered address.

1. In the AppHub panel, open Tables and note the account's `users.id`.
2. Delete that user's rows in `shopping_items`, `shopping_lists`, `categories` and `tags` (`WHERE user_id = <id>`), in that order. The panel's SQL runner with the MySQL admin login is needed because the app roles have no delete permission. Never paste the admin login in chat or the repository.
3. Delete or deactivate the `users` row (AppHub's own user tools).
4. Verify no rows remain: `SELECT COUNT(*)` on each table for that `user_id`.
5. Reply to the requester and keep a record of the date and request (not the content).
