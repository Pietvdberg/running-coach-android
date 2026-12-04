# Local reminders

In Settings, enable reminders and choose a local HH:mm time. Android 13 and later asks for notification permission. Denying permission leaves planning and reporting usable; Settings shows the permission/channel status and offers system settings. Tapping a reminder opens that workout's current instructions without changing the saved Day/Week/All preference.

Reminders use Android's inexact `setAndAllowWhileIdle` alarms. Delivery is approximate: battery management, sleep, force-stop, powered-off devices and manufacturer restrictions may delay or prevent it. The app does not request exact-alarm permission. A separate Monday alarm requests weekly review; opening the app catches up missed reviews without accumulating increases.

Plan changes, reports, moves, skips and imports reconcile stable workout identities, cancel obsolete alarms and update posted instructions. Each workout/date is delivered at most once. Reconciliation schedules current/future intentions and does not replay a backlog of past reminders. Reboot, package replacement, date, clock and timezone broadcasts request reconciliation; local reminder times follow the device timezone. Resume retries scheduling failures and displays a recoverable status.

Waydroid Android 13 / API 33 verification covers permission granted and denied, native AlarmManager registration, controlled delayed receiver delivery, deduplication, notification navigation, obsolete notification cancellation and controlled boot/timezone receiver calls. These checks do not claim a physical reboot, wall-clock delivery precision or reliability on every manufacturer's device. Force-stopping Android apps suppresses background work until the app is opened again.
