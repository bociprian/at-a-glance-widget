# At A Glance Widget

A community-maintained continuation of [Another Widget](https://github.com/tommasoberlose/another-widget), the open-source Android home-screen widget originally created by Tommaso Berlose. This fork modernizes the build and continues development while preserving the original widget's customizable, glanceable design. It is not affiliated with Google or the Pixel At a Glance feature.

![At A Glance Widget on the Android home screen, cropped to focus on the widget](docs/images/at-a-glance-widget-home.jpg)

## Download

Download the ready-to-install APK from [GitHub Releases](https://github.com/nascentt/at-a-glance-widget/releases/latest). Requires Android 6.0 (API 23) or newer.

## Features

- Date, time, weather, and upcoming calendar events.
- Optional glance providers for music, next alarm, battery, custom notes, notifications, greetings, and events.
- Optional rain/snow forecast alert with an estimated time to onset, using Open-Meteo forecast data.
- Customizable layout, fonts, colors, date formats, and weather icon sets.
- Multiple weather providers, including no-key Open-Meteo, Bright Sky, and MET Norway options, plus configurable providers that may require API keys.
- Minimum Android version: 6.0 (API 23). The modernized build has been tested on Android 9 and newer.

## Build

Open the project in a recent Android Studio, or build from this directory with the Gradle wrapper. Use Android Studio's bundled JDK and install Android SDK platform/build tools 37.

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

The application ID for this fork is `com.nascentt.ataglancewidget`; it can be installed alongside the original app. Optional API configuration belongs in the ignored `apikey.properties` file. Never commit API keys, signing keys, or local build artifacts.

## Weather data and attribution

Weather requests use the provider and location configured in the app. The optional precipitation alert specifically uses Open-Meteo forecast data, even when another provider supplies the current conditions. Review each provider's terms and privacy policy. Open-Meteo's free API is for non-commercial use and its data requires CC BY 4.0 attribution; see [Open-Meteo's terms](https://open-meteo.com/en/terms) and the in-app attribution. Weather is a forecast, not an official emergency warning service.

## Privacy

See [privacy-policy.md](privacy-policy.md) for information about local data and third-party weather/location services.

## Credits and license

This project is based on the original MIT-licensed Another Widget source. See [LICENSE](LICENSE) for copyright and fork attribution details, and the in-app acknowledgements for adapted contributions. Translations are in `app/src/main/res/values-*/strings.xml`.
