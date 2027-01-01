# Privacy policy — At A Glance Widget community fork

Last updated: 1 January 2027

This policy describes the behavior of the fork of At A Glance Widget maintained at [bociprian/at-a-glance-widget](https://github.com/bociprian/at-a-glance-widget), which is based on Another Widget. The original upstream app's privacy policy may describe services that are no longer present in this fork; this document supersedes those statements for this source tree. The project is open source and is not affiliated with Google or the original developer.

## Information stored on your device

The app stores your chosen settings and widget configuration locally. Depending on features you enable and permissions you grant, it can read calendar events, approximate location, media playback, notifications, alarms, and/or activity information so it can display the corresponding widget content. These inputs are used by the app on your device. Android permissions and provider settings can be changed or revoked in system settings.

## Backup and restore

You can save your settings to a file at a location you choose. The file can include your custom location, custom notes and other preferences. It leaves out weather API keys and cached weather, event, notification and media data. The file is not encrypted, so share it only with people you trust. The app does not send it to the developer. If you save it to a cloud storage service, that service's privacy terms apply.

Android's own backup or device-transfer features may also copy app data, depending on your phone's settings.

## Fonts

If you search for or use a downloadable font, the app contacts Google Fonts and Google Play services. Google's privacy terms apply.

## Weather and network requests

When weather is enabled, the app sends the selected location's coordinates or location query to the configured weather provider to retrieve forecasts. The provider and network infrastructure may receive the request's IP address and standard connection metadata. The optional rain/snow forecast alert requests Open-Meteo data for the configured coordinates even if a different provider is selected for current weather. Each provider has its own terms and privacy practices; consult those providers directly.

Some optional weather providers require user-supplied API credentials. Credentials and preferences are stored by the app on-device; do not include credentials in public issue reports.

Open-Meteo's free API is limited to non-commercial use and its data is licensed with CC BY 4.0 attribution. Provider availability, accuracy, and terms may change. The precipitation forecast is informational and is not an official severe-weather warning or emergency-alert service.

## Analytics and crash reports

This source build does not include Firebase Crashlytics or an app-operated analytics service. The app may use Google Play services for optional integrations, such as location or fitness features; Google's own privacy terms apply when those services are used.

## Children and contact

The project does not knowingly collect personal information from children or operate a server that stores widget data. For privacy questions or to report an issue, use the repository's [GitHub issues](https://github.com/bociprian/at-a-glance-widget/issues). Do not post personal data, access tokens, or API keys in issues.

This policy may be updated as the project changes. It is an informational description of this source tree, not legal advice; users and distributors should review the app's current behavior and applicable laws before release.
