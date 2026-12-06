# Beatz of Melody — Native Android App

Die offizielle, native Android-Hörer-App für **Beatz of Melody** (`https://beatz-of-melody.de`) — gebaut mit **Kotlin**, **Jetpack Compose**, **Material 3** und **AndroidX Media3 (ExoPlayer)** im kosmischen Dark-Glass-Design der Website.

## Features

- **Live-Radio-Player (Media3 / ExoPlayer)**
  - Direkter Livestream von `https://stream.beatz-of-melody.de/live.mp3`
  - Hintergrund-Wiedergabe als `MediaSessionService` inkl. Sperrbildschirm- & Benachrichtigungssteuerung
  - Automatische Live-Track- & ON-AIR-Anzeige (ICY-Metadaten + Live-Status)
  - Animierter Cosmic-Vinyl-Visualizer, Lautstärkeregler, Mute-Toggle & Floating Mini-Player
- **Musikwünsche**
  - Direktes Senden von Musikwünschen ins Studio während moderierter Live-Sendungen
- **Live-Hörer-Chat**
  - Echtzeit-Community-Chat mit gespeichertem Nickname, farbigen Avataren & Pull-to-Refresh
- **7-Tage-Sendeplan**
  - Interaktive Tagesauswahl (`HEUTE`-Highlight) mit allen geplanten Sendungen & Moderatoren
- **Team & Bewerbung**
  - Team-Galerie mit Profilfotos und Bio-Detailansicht
  - Natives Bewerbungsformular inkl. automatischer Erziehungsberechtigten-Abfrage unter 18 Jahren
  - Links zu Impressum & Datenschutz

## Tech-Stack

- **Sprache:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3 (Edge-to-Edge, Dark Cosmic Theme)
- **Audio:** AndroidX Media3 (`media3-exoplayer`, `media3-session`)
- **Netzwerk:** OkHttp 4 (mit Session-CookieJar für CSRF-Schutz) + Kotlinx Serialization
- **Bilder:** Coil Compose
- **Min SDK:** Android 13 (API 33) · **Target & Compile SDK:** Android 17 (API 37)

## Lokal bauen

### Debug-APK
```bash
./gradlew assembleDebug
```
Ausgabe: `app/build/outputs/apk/debug/app-debug.apk`

### Signierte Release-APK & Play-Store-AAB
Erstelle eine git-ignorierte `keystore.properties` im Projekt-Root (niemals committen!) oder setze die Umgebungsvariablen `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` und `ANDROID_KEY_PASSWORD`:

```properties
storeFile=/pfad/zu/beatz-of-melody-release.jks
storePassword=DEIN_PASSWORT
keyAlias=bom-release
keyPassword=DEIN_PASSWORT
```

Danach bauen:
```bash
./gradlew assembleRelease bundleRelease
```
Ausgaben:
- Signierte APK: `app/build/outputs/apk/release/app-release.apk`
- Signierte Play-Store-AAB: `app/build/outputs/bundle/release/app-release.aab`

## Automatische Builds (GitHub Actions)

- **Debug-Build (`.github/workflows/build-android.yml`):** Baut bei jedem Push auf `main` eine Debug-APK (`beatz-of-melody-debug-apk`).
- **Signierter Release-Build (`.github/workflows/release-android.yml`):** Baut bei jedem Git-Tag (`v*`, z. B. `v1.0.0`) oder manuellem Start eine **signierte Release-APK** + **Play-Store-AAB** und veröffentlicht bei Tags automatisch ein **GitHub Release** mit direktem APK-Download.
  Erforderliche GitHub-Secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.
