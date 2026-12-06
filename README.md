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
- **Min SDK:** Android 8.0 (API 26) · **Target SDK:** Android 15 (API 35)

## Lokal bauen

```bash
./gradlew assembleDebug
```

Die fertige APK liegt danach unter:
`app/build/outputs/apk/debug/app-debug.apk`

## Automatischer APK-Build (GitHub Actions)

Jeder Push auf `main` baut automatisch eine installierbare Debug-APK über `.github/workflows/build-android.yml` und lädt sie als **GitHub Actions Artifact** (`beatz-of-melody-debug-apk`) hoch.
