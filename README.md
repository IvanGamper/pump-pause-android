# Pump & Pause

Ein Android-Spiel von Python Fitness. Sammle in sieben Tagen zehn Trainingspunkte und teile deine Aktionen zwischen Training, Essen und Schlaf auf. Die App speichert deinen Spielstand lokal auf dem Gerät.

## App starten

1. Öffne diesen Projektordner in Android Studio und warte auf die Gradle-Synchronisierung.
2. Wähle einen Android-Emulator oder ein verbundenes Handy und starte die Konfiguration `app`.

Die App unterstützt Android 6.0 und neuer. Für den Build brauchst du das Android SDK 35 und Java 17 oder neuer.

Die Test-APK kannst du auch im Terminal bauen. Führe unter Windows im Projektordner `.\gradlew.bat :app:assembleDebug` aus, unter macOS oder Linux `./gradlew :app:assembleDebug`. Die Datei liegt anschließend unter `app/build/outputs/apk/debug/app-debug.apk`.

## Quellcode

- `PumpGame.java` berechnet den Spielstand und prüft, welche Aktionen erlaubt sind.
- `MainActivity.java` verbindet die Buttons mit dem Spiel und speichert den Zustand.
- `TrainingScene.java` zeichnet die Figur und ihre Posen.
- `activity_main.xml` beschreibt die Oberfläche.
