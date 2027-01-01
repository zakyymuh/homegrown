# motor — next up

Motor is about **mobility in general**, not only the motorcycle: your vehicles (motorcycle, car, …), your own driving documents, and the small chores that come with them.

Pick these up in order once the current task is done. Each one ships on its own.

Where things stand: motor only keeps a service log (`ServiceEntity`: date, place, price, work, odometer). It has no launcher icon, no vehicle record, and no permissions at all (see the comment in `AndroidManifest.xml`).

## 1. Motorcycle app icon

- Add a motorcycle launcher icon (`mipmap/ic_launcher` + adaptive icon), and set `android:icon` in `motor/src/main/AndroidManifest.xml`. Papacti does this in `papacti/src/main/AndroidManifest.xml`.
- Done when: the home screen shows a motorcycle instead of the default Android icon.

## 2. Add a vehicle

- New `VehicleEntity`: type (motorcycle / car / other), name or nickname, plate number (plat nomor), optional photo. Needs a Room migration in `MotorDatabase`.
- Screens: list your vehicles, add one, edit one, delete one (with a confirm dialog).
- Link service records to a vehicle (`ServiceEntity.vehicleId`). Existing records go to the first vehicle in the migration.

## 3. Personal data and expiry dates

Two kinds of things expire:

- **Yours (the person):** SIM A (car), SIM C (motorcycle), maybe passport or international licence.
- **Each vehicle's:** STNK yearly tax (pajak tahunan), STNK 5-year renewal (ganti plat), insurance (asuransi), KIR.

How it works:
- Keep both as one list of `(owner: me | vehicleId, name, expiryDate)` rather than fixed columns, so adding a new kind needs no migration.
- Show each one as "STNK Avanza: expires 12 Mar 2027 · in 4 months", red once it's overdue.
- After renewing: one tap moves the date forward (STNK +1 year, SIM +5 years).

## 4. Expiry notifications: 1 month and 1 week before

- For every expiry date (personal and vehicle), notify **30 days before** and **7 days before**, e.g. "SIM C expires in 1 week, 12 Mar".
- Needs `POST_NOTIFICATIONS`, an exact or daily alarm, and `RECEIVE_BOOT_COMPLETED` so it survives a reboot. Update the "no permissions" comment in the manifest.
- Reuse papacti's pattern: `app/.../nudge/DailyAlarm`, `EveningReminder`, `BootReceiver`. A daily check that compares today against each date is simplest, and it reschedules itself.
- Don't post the same reminder twice. Store which reminders already went out (expiry id + "30d"/"7d").

## 5. Random events

Like Daily's "Last time": log irregular mobility chores with one tap, then see how long ago each one happened and get a random line about one of them.

- Example events: **SIM for car**, **Cuci motor**, **Tambah angin**.
- An event can be tied to a vehicle (Cuci motor, Tambah angin) or to nobody in particular (SIM for car).
- Reuse `core/.../lastdone/LastDone.kt` (`Mark`, `Event`, `funFact`) and Daily's `LastTime.kt` UI (`FunFactCard`, `LastTimeSheet`).
- Sample line: "Your last 'Tambah angin' was 12 days ago."
