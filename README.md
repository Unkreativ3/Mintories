# Mintories 📖✨

> **Vom analogen Fotobuch zum lebendigen, digitalen Erinnerungsbuch.**

Mintories ist eine moderne, native Android-Anwendung zur multimedialen Strukturierung persönlicher Erinnerungen. Fotos, Videos und Notizen werden in stilvollen Kapiteln vereint – interaktiv, 100 % lokal auf dem Gerät und direkt über Startbildschirm-Widgets erreichbar.

---

## 📥 Download & Installation (APK)

Die fertig kompilierte Android-App kann direkt heruntergeladen und auf jedem Android-Smartphone (ab Android 8.0 / API 26) installiert werden:

* 📱 **[Mintories Release-APK herunterladen (app-release.apk)](app/release/app-release.apk?raw=true)** *(Empfohlen)*
* 🛠️ **[Mintories Debug-APK herunterladen (app-debug.apk)](app/release/app-debug.apk?raw=true)**

### Installation auf dem Smartphone:
1. Den obigen Link auf dem Smartphone anklicken und die `.apk`-Datei herunterladen.
2. Im Dateimanager oder Browser auf die heruntergeladene Datei tippen.
3. Falls gefordert: *"Installation aus unbekannten Quellen zulassen"* aktivieren.
4. Die App **Mintories** öffnen und direkt starten!

---

## ✨ Kern-Features

* 📖 **Kapitel-Verwaltung**: Erstellen, einklappen und frei per **Drag & Drop** umsortieren.
* 🎬 **Multimediale Geschichten**: Fotos und Videos vereint mit eigener Galerie-Zeitleiste (Scrubber, Zeitmessung, Mute-Toggle).
* 📝 **Kontext & Notizen**: Persönliche Bildunterschriften und Notizen zu jedem Medium hinzufügen.
* 🏷️ **Smarte Schnellfilter**: Umschalten zwischen *Alle Bilder*, *⭐ Favoriten* und *📁 Ohne Kapitel*.
* 🔍 **Volltextsuche**: Suche über Buchtitel, Kapitel, Notizen und Bildunterschriften mit hervorgehobenen Snippets.
* 📱 **Home Screen Widget**: Ein eigenes Android-Widget bringt Lieblingsmedien direkt auf den Startbildschirm.

---

## 🏛️ Technische Architektur

* **Architektur-Muster**: MVVM (Model - View - ViewModel) + Repository Pattern
* **Datenbank**: Room Database (SQLite, Schema Version 6)
* **Async & UI**: `LiveData`, `ViewPager2`, `RecyclerView` mit `SpanSizeLookup` (3-Spalten-Grid)
* **Gesten**: `ItemTouchHelper` für flüssiges Drag & Drop
* **Code-Umfang**: ~3.800 Zeilen Code, 22 Java-Klassen, durchgehend Javadoc-dokumentiert

---

## 🛠️ Ausführung aus dem Quellcode

1. Projekt in **Android Studio** öffnen.
2. Das Projekt mit Gradle synchronisieren (*Sync Project with Gradle Files*).
3. Auf einem Android-Gerät oder Emulator (API 26+) ausführen.

---
*Mintories – Version 1.0*
