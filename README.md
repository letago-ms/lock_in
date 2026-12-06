# Bible Focus

Bible Focus is an Android app that opens YouVersion and redirects away from other apps during scheduled focus periods.

## Schedule

- **Morning:** The first phone unlock each day from 6:00am up to noon opens YouVersion and starts a 15-minute focus period.
- **Evening:** At 10:00pm, YouVersion opens and the 15-minute focus period begins.
- Times use the phone’s local timezone.

During a focus period, the app redirects launches of other apps to YouVersion. The morning period is recorded once per day.

## Setup

1. Install YouVersion (package ID: `com.sirma.mobile.bible.android`).
2. Install and open Bible Focus.
3. Enable **Bible Focus app lock** in Android’s Accessibility settings.
4. For more reliable background operation, allow Bible Focus to run without battery optimization.

The Accessibility Service is required to detect unlocks and redirect app launches. If the service is disabled or stopped by Android, scheduled behavior may not work reliably. This approach redirects apps; it is not a system-level kiosk lock and may not block every Android screen or system surface.

## Build and tests

Build the debug APK and run unit tests with:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
The app is implemented in Kotlin with Jetpack Compose. Scheduling and daily morning-trigger logic are covered by unit tests.
