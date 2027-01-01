# homegrown

Android apps I made for myself, and the code they share.

| Folder | What it is |
|---|---|
| [papacti/](papacti/) | Plants: schedule, watering, collection, soil tests, sales |
| [habits/](habits/) | Daily: today's list, home-screen widget, morning reminder |
| [motor/](motor/) | Motor: vehicles, service logs, document expiry dates |
| [cut/](cut/) | CUT: video editor for Instagram Stories |
| [core/](core/) | The rules every app uses. Pure Kotlin, no Android |
| [ui/](ui/) | The theme and components the apps share |
| [signing/](signing/) | The debug key that signs all four apps. Changing it forces an uninstall, which deletes the app's data |
| [docs/](docs/) | [How to build and install](docs/BUILDING.md), plus plans and notes per app |

papacti's application ID and the shared Kotlin packages still say `timebox`, the project's
first name. Leave the ID alone: with a new one, the phone treats papacti as a different app
and its data doesn't carry over.
