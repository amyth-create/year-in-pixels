# Year in Pixels

A mood tracker: every day gets one colored square, from red (rough) through blue (meh) to green (great), with a few words about why.

## Build and run

1. Clone this repository and open its folder in Android Studio (File > Open).
2. Settings > Build Tools > Gradle > Gradle JDK: choose the bundled `jbr-17`.
3. Let Gradle sync, then press Run with a phone or an emulator connected (Android 8.0 or later).

To make an installable file: Build > Build App Bundle(s) / APK(s) > Build APK(s). It lands in `app/build/outputs/apk/debug/`.

## What is inside

- **Year screen**: the grid (12 months across, 31 days down), a tally per color, the year switcher and "Color today".
- **Day screen**: five color chips and a note of up to 160 characters. It saves as you go.
- **Settings**: the nightly reminder (a notification at the time you choose, only on nights with no color yet) and "Share the year as CSV".
- **Home screen widget**: touch and hold the home screen > Widgets > Year in Pixels. Tap a chip to color today.

Days are stored in a Room database on the phone (`data/`), screens are Fragments with ViewModels (`ui/`), the reminder uses AlarmManager (`reminder/`), the widget is an AppWidgetProvider (`widget/`).
