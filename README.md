# Classic HUD

HUD-Zeilen im klassischen F3-Stil für Minecraft **26.4.1** (Fabric). Jede Zeile lässt sich einzeln ein- und ausschalten und frei auf dem Bildschirm platzieren. Eingestellt wird alles im Spiel über **Mod Menu**.

## Was angezeigt wird

| Zeile | Beispiel | Bedeutung |
|---|---|---|
| Koordinaten | `XYZ: 128 64 -257` | Blockkoordinaten wie bei F3 (immer abgerundet) |
| Nether-Koordinaten | `NC: 16 64 -33` | Deine Position, umgerechnet in den Nether (X und Z geteilt durch 8) |
| Overworld-Koordinaten | `OC: 1028 64 -2052` | Deine Position, umgerechnet in die Overworld (X und Z mal 8) |
| FPS | `FPS: 60` | Bilder pro Sekunde |
| Ping | `Ping: 25 ms` | Latenz zum Server, `Ping: -` wenn sie nicht bekannt ist |
| Blickrichtung | `Blick: NW (-X -Z)` | Himmelsrichtung und wie sich die Koordinaten ändern, wenn du in diese Richtung gehst |
| Neigung | `Neigung: 12.34°` | Vertikale Blickrichtung wie bei F3, mit zwei Nachkommastellen (positiv = nach unten, negativ = nach oben) |

Die Y-Koordinate wird bei der Umrechnung nicht verändert.

Die acht Himmelsrichtungen und ihre Koordinatenänderung:

| N | NO | O | SO | S | SW | W | NW |
|---|---|---|---|---|---|---|---|
| -Z | +X -Z | +X | +X +Z | +Z | -X +Z | -X | -X -Z |

**NC und OC:** Mit der Standardeinstellung „NC/OC je Dimension: An“ erscheint NC nur in der Overworld und OC nur im Nether, denn nur dort ist die jeweilige Umrechnung sinnvoll. Im End (und in anderen Dimensionen) erscheint keine von beiden. Schaltest du die Option aus, werden beide Zeilen immer angezeigt.

Die Zeilen sehen aus wie beim F3-Bildschirm: graue, halbtransparente Balken, helle Schrift ohne Schatten, 9 Pixel Zeilenabstand. Hintergrund und Schatten lassen sich im Menü ändern. Wenn du **F3** drückst, blendet die Mod ihre Zeilen standardmäßig aus (abschaltbar), **F1** blendet sie wie das restliche HUD aus.

## Voraussetzungen

- Minecraft **26.4.1** mit Fabric Loader **0.20.1** oder neuer (Java 25 bringt der Minecraft-Launcher mit)
- **Fabric API**
- Für das Einstellungsmenü: **Mod Menu**. Mod Menu hat selbst Abhängigkeiten, die auf seiner Download-Seite stehen.

Classic HUD läuft nur auf dem Client und funktioniert auf jedem Server, auch auf Vanilla-Servern.

## Installation

Die Datei `classichud-1.0.0.jar` (siehe „Selbst bauen“) in den Ordner `mods` deines Minecraft-Profils legen, zusammen mit Fabric API und Mod Menu.

## Einstellen

Im Spiel: **Mods** (Mod Menu) → **Classic HUD** → **Konfigurieren**.

- **Anzeigen und Stil**: Ein/Aus-Schalter für jede Zeile, dazu „NC/OC je Dimension“, „Hintergrund“, „Textschatten“ und „Bei F3 ausblenden“.
- **Positionen bearbeiten**: Die Zeilen erscheinen so wie im Spiel. Mit der Maus an die gewünschte Stelle ziehen. Eine angeklickte Zeile ist gelb umrandet und lässt sich mit den **Pfeiltasten** pixelgenau verschieben (mit **Umschalt** in 10-Pixel-Schritten). „Positionen zurücksetzen“ fragt einmal nach und setzt dann alles auf die Standardanordnung zurück (welche Zeilen eingeschaltet sind, bleibt dabei erhalten).

Wie die Positionen funktionieren:

- Zeilen, die du nie verschoben hast, stehen automatisch lückenlos untereinander oben links, genau wie bei F3. Schaltest du eine davon aus, rücken die anderen nach.
- Sobald du eine Zeile verschiebst, merkt sich die Mod ihre Position **relativ zum nächsten Bildschirmrand** (links/Mitte/rechts und oben/Mitte/unten). Eine Zeile am rechten Rand bleibt dadurch auch dann am rechten Rand, wenn du das Fenster oder die GUI-Skalierung änderst.
- Der Editor zeigt alle eingeschalteten Zeilen, auch NC oder OC, die im Spiel je nach Dimension ausgeblendet wären.

## Konfigurationsdatei

Alles liegt in `config/classichud.json` und lässt sich auch von Hand bearbeiten. Beispiel für einen Eintrag:

```json
"fps": {
  "enabled": true,
  "custom": true,
  "horizontal": "RIGHT",
  "vertical": "TOP",
  "x": 2,
  "y": 2
}
```

`custom: false` bedeutet „automatisch oben links einsortiert“. Mit `custom: true` zählen `horizontal` (`LEFT`, `CENTER`, `RIGHT`), `vertical` (`TOP`, `MIDDLE`, `BOTTOM`) und die Abstände `x` und `y` in Pixeln zum gewählten Rand. Ist die Datei kaputt, legt die Mod sie als `classichud.json.broken` beiseite und beginnt mit den Standardwerten.

## Texte anpassen

Alle Beschriftungen stehen in `src/main/resources/assets/classichud/lang/` (`de_de.json` und `en_us.json`). Dort lässt sich zum Beispiel `Blick:` in `Richtung:` ändern oder `NO` in `NE`. Danach neu bauen.

## Selbst bauen

1. **JDK 25** installieren (zum Beispiel Microsoft Build of OpenJDK 25 oder Temurin 25).
2. Im Projektordner ausführen:
   - Linux/macOS: `./gradlew build`
   - Windows: `gradlew.bat build`
3. Die fertige Mod liegt in `build/libs/classichud-1.0.0.jar` (nicht die Datei mit `-sources`).

Der erste Build lädt Minecraft und alle Bibliotheken herunter und dauert einige Minuten. Der Gradle Wrapper (9.8.2) ist enthalten.

Ohne lokales JDK geht es auch über GitHub: Projekt in ein GitHub-Repository hochladen. Die mitgelieferte Aktion `.github/workflows/build.yml` baut die Mod dann automatisch, und die JAR-Datei steht unter **Actions** → letzter Lauf → **Artifacts**.

Die Versionen stehen in `gradle.properties`. Passende aktuelle Werte findest du auf <https://fabricmc.net/develop>, falls Gradle eine Version nicht findet.

## Status

Ich konnte die Mod in der Umgebung, in der sie entstanden ist, **nicht gegen Minecraft selbst kompilieren und nicht im Spiel starten**, weil dort der Zugriff auf die Minecraft- und Fabric-Server gesperrt war. Geprüft wurde Folgendes:

- Alle verwendeten Minecraft-, Fabric- und Mod-Menu-Aufrufe wurden mit dem echten Quelltext anderer Mods und von Fabric API für 26.4 abgeglichen.
- Der Mod-Code wurde gegen nachgebaute Schnittstellen kompiliert, und die Logik (Himmelsrichtungen, Umrechnung, Konfigdatei, Zeichnen im F3-Stil, Menüs, Positionseditor) wurde damit ausführlich getestet.

Ob der erste echte Build ohne Fehlermeldung durchläuft und wie die Zeilen im Spiel aussehen, ist deshalb noch nicht bestätigt. Falls Gradle oder das Spiel eine Fehlermeldung zeigt, bitte die Meldung weitergeben, dann lässt sich das gezielt beheben.

## Lizenz

CC0 1.0 (gemeinfrei), siehe `LICENSE`.
