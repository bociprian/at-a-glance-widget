# At A Glance Widget

A customizable Android home-screen widget showing the time, date, weather and calendar events at a glance.

This is a fork of [nascentt/at-a-glance-widget](https://github.com/nascentt/at-a-glance-widget), which continues [Another Widget](https://github.com/tommasoberlose/another-widget) by Tommaso Berlose. It is not affiliated with Google or the Pixel At a Glance feature.

## What this fork changes

- **Widget styles:** seven ready-made looks (Default, Classic, Big clock, Minimal, Card, Left aligned, Right aligned). New installs start with Default.
- Weather and calendar updates run through Android's WorkManager, with no sync notifications.
- Far fewer widget redraws before calendar events, to save battery.
- Only approximate location is requested. Weather works without an API key.
- **Back up and restore settings** to a file, with the date and time in its name. API keys and cached data are left out. A custom location is included.
- Fixes for crashes related to exact alarms on recent Android versions.
- Back gesture returns to the previous screen instead of closing the app.
- Tighter spacing between the clock, date and weather.
- Updated Realm library for devices with 16 KB memory pages.

![At A Glance Widget on the Android home screen, cropped to focus on the widget](docs/images/at-a-glance-widget-home.jpg)

## Download

Download the ready-to-install APK from [GitHub Releases](https://github.com/bociprian/at-a-glance-widget/releases). Requires Android 6.0 (API 23) or newer.

## Features

- Date, time, weather, and upcoming calendar events.
- Optional glance providers for music, next alarm, battery, custom notes, notifications, greetings, and events.
- Optional rain/snow forecast alert with an estimated time to onset, using Open-Meteo forecast data.
- Customizable layout, fonts, colors, date formats, and weather icon sets.
- Multiple weather providers, including no-key Open-Meteo, Bright Sky, and MET Norway options, plus configurable providers that may require API keys.
- Minimum Android version: 6.0 (API 23).

## Build

Open the project in a recent Android Studio, or build from this directory with the Gradle wrapper. Use Android Studio's bundled JDK and install Android SDK platform/build tools 37.

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

The application ID for this fork is `com.nascentt.ataglancewidget`, the same as the fork it is based on. It can be installed alongside the original Another Widget. Optional API configuration belongs in the ignored `apikey.properties` file. Searching Google Fonts needs `GOOGLE_API_KEY="your_key"` there, with the Web Fonts Developer API enabled. Never commit API keys, signing keys, or local build artifacts.

## Weather data and attribution

Weather requests use the provider and location configured in the app. The optional precipitation alert specifically uses Open-Meteo forecast data, even when another provider supplies the current conditions. Review each provider's terms and privacy policy. Open-Meteo's free API is for non-commercial use and its data requires CC BY 4.0 attribution; see [Open-Meteo's terms](https://open-meteo.com/en/terms) and the in-app attribution. Weather is a forecast, not an official emergency warning service.

## Privacy

See [privacy-policy.md](privacy-policy.md) for information about local data and third-party weather/location services.

## Credits and license

This project is based on the original MIT-licensed Another Widget source. See [LICENSE](LICENSE) for copyright and fork attribution details, and the in-app acknowledgements for adapted contributions. Translations are in `app/src/main/res/values-*/strings.xml`.
