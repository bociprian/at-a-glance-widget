# At A Glance Widget

A customizable Android home-screen widget showing the time, date, weather and calendar events at a glance.

This is a fork of [nascentt/at-a-glance-widget](https://github.com/nascentt/at-a-glance-widget), which continues Another Widget by Tommaso Berlose. It is not affiliated with Google or the Pixel At a Glance feature.

![At A Glance Widget on the Android home screen](docs/images/at-a-glance-widget-home.jpg)

## What this fork changes

- **Five ready-made widget styles.**
- **Back up and restore settings** to a file, with the date and time in its name. API keys and cached data are left out. A custom location is included.
- Calendar and weather updates run through WorkManager.
- The widget redraws less often before calendar events.
- Only approximate location is requested.
- The wallpaper option is hidden on Android 13 and newer.
- Fixes for crashes related to background services and exact alarms on recent Android versions.
- The back gesture returns to the previous screen instead of closing the app.
- Tighter spacing between the clock, date and weather.
- Icons for the Widget style, Backup and Restore settings.
- Updated Realm library for devices with 16 KB memory pages.

## Download

Download the ready-to-install APK from [GitHub Releases](https://github.com/bociprian/at-a-glance-widget/releases). Requires Android 6.0 (API 23) or newer.

## Features

- Date, time, weather and upcoming calendar events.
- Optional glance providers for music, next alarm, battery, custom notes, notifications, greetings and events.
- Optional rain or snow forecast alert with an estimated time to onset, using Open-Meteo forecast data.
- Customizable layout, fonts, colors, date formats and weather icon sets.
- Multiple weather providers, including Open-Meteo, Bright Sky and MET Norway (no key needed), plus providers that may require API keys.

## Build

Open the project in a recent Android Studio, or build from the project folder with the Gradle wrapper. Use Android Studio's bundled JDK and install Android SDK platform and build tools 37.

```
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

The application ID is `com.nascentt.ataglancewidget`, the same as the fork this is based on. It can be installed alongside the original Another Widget.

Optional API configuration belongs in the ignored `apikey.properties` file. Searching Google Fonts needs `GOOGLE_API_KEY="your_key"` there, with the Web Fonts Developer API enabled. Never commit API keys, signing keys or local build artifacts.

## Weather data and attribution

Weather requests use the provider and location configured in the app. The optional precipitation alert always uses Open-Meteo forecast data, even when another provider supplies the current conditions. Review each provider's terms and privacy policy.

Open-Meteo's free API is for non-commercial use and its data requires CC BY 4.0 attribution; see [Open-Meteo's terms](https://open-meteo.com/en/terms) and the in-app attribution. Weather is a forecast, not an official emergency warning service.

## Privacy

See [privacy-policy.md](privacy-policy.md) for information about local data and third-party weather and location services.

## License

See [LICENSE](LICENSE).
