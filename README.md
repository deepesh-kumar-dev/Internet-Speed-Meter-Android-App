# Internet Speed Meter - Android App

A lightweight and efficient Android application that displays real-time internet speed on your home screen and in the status bar.

## Features

- **Real-time Speed Monitoring**: Tracks download and upload speeds using the `TrafficStats` API.
- **Home Screen Dashboard**: Shows current download and upload speeds with a modern Jetpack Compose UI.
- **Status Bar Overlay**: A floating overlay that displays internet speed at the top right of your screen, integrated seamlessly with the system status bar.
- **Background Service**: Uses a Foreground Service to keep the speed meter running even when the app is closed.
- **Automatic Scaling**: Automatically converts speed units between B/s, KB/s, MB/s, and GB/s.
- **Professional UI/UX**: Built with Material 3 and Jetpack Compose.
- **Privacy Focused**: No data collection, only uses system APIs to calculate local network traffic.

## Screenshots

*(Add your screenshots here)*

## Permissions Used

- `INTERNET`: To monitor network traffic.
- `FOREGROUND_SERVICE`: To run the speed monitor in the background.
- `SYSTEM_ALERT_WINDOW`: To display the floating speed meter on top of other apps.
- `POST_NOTIFICATIONS`: To show the speed in the notification shade (Android 13+).

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **Background Task**: Foreground Service
- **Network Monitoring**: Android TrafficStats API

## How to Build

1. Clone the repository:
   ```bash
   git clone https://github.com/deepesh-kumar-dev/Internet-Speed-Meter-Android-App.git
   ```
2. Open the project in **Android Studio**.
3. Sync the project with Gradle files.
4. Run the app on an Android device (API 26+).

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
