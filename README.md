# AL TV Launcher

Premium Android TV Launcher built from scratch on Kotlin + native Android Views.

## Project Status

**Etapa 1-2:** Basic launcher skeleton complete — home screen with app grid, D-pad navigation, app detection via PackageManager, settings persistence.

## Build

Requires JDK 17 and Android SDK (API 34, build-tools 34.0.0).

```bash
# Using Gradle Wrapper
chmod +x gradlew
./gradlew :app:assembleDebug

# APK output:
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

Push to `main`/`master` triggers automatic debug APK build. Artifact: `al-tv-launcher-debug-apk`.

## Installation on X96Q

1. Enable "Unknown sources" / "Install unknown apps" on the X96Q
2. Transfer APK to the device (USB, ADB, or local network)
3. Install: `adb install app-debug.apk`
4. Press Home button and select AL TV Launcher as default launcher (or use Settings → Apps → Default apps → Launcher)
5. To return to the stock launcher: Settings → Apps → AL TV Launcher → Clear defaults, then press Home and select the stock launcher

## License

Proprietary (AL TV Launcher). Third-party libraries are used under their respective licenses (see dependencies).

## Architecture

Clean Architecture Lite on Kotlin + native Android Views:
- UI layer (Fragments + ViewModel)
- Domain layer (Repository interfaces)
- Data layer (Room + SharedPreferences)

No Flutter, no Jetpack Compose, no heavy DI frameworks — optimised for 2 GB RAM TV boxes.