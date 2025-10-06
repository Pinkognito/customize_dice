# CLAUDE.md - Hundert Spiel (100 Game)

## 🎲 Projektübersicht

**Hundert Spiel** ist ein Würfelspiel-App für Android, entwickelt mit Jetpack Compose und Kotlin. Ziel ist es, als erster Spieler 100 Punkte zu erreichen, indem man mit zwei Würfeln Points sammelt - aber Vorsicht vor der 1!

### Spielregeln
- Spieler würfeln abwechselnd mit 2 Würfeln
- Bei Erscheinen einer 1: Alle Rundenpunkte gehen verloren
- Spieler können stoppen, um Punkte zu sichern
- Schlangenaugen (1-1): Besonderer Fall, automatischer Rundenverlust
- Warnung bei genau 88 Punkten (Totenkopf-Punkte)
- Erster Spieler mit 100+ Punkten gewinnt (andere können weiterspielen)

## 🏗️ Architektur

### MVVM Pattern
```
app/src/main/java/com/example/hundertspiel/
├── data/               # Data layer (Player, GameState, DiceRoll, RoundResult)
├── presentation/       # ViewModel (GameViewModel, GameStats, PlayerStats)
└── ui/                 # Jetpack Compose UI screens
    ├── GameScreen.kt           # Hauptspielbildschirm
    ├── PlayerSetupScreen.kt    # Spieler hinzufügen/entfernen
    ├── RoundHistoryTable.kt    # Rundenhistorie-Tabelle (3 Ansichten)
    ├── StatisticsScreen.kt     # Umfassende Statistiken
    ├── SnakeEyesDialog.kt      # Schlangenaugen-Dialog (Auto-Dismiss 1s)
    ├── Warning88Dialog.kt      # 88-Punkte-Warnung (Auto-Dismiss 1s)
    ├── WinnerDialog.kt         # Gewinner-Dialog mit Optionen
    └── theme/                  # Material3 Theme
```

### State Management
- **StateFlow** für reaktive UI-Updates
- Immutable Data Classes für State
- Single source of truth in `GameViewModel`
- Unidirectional data flow

## 🔧 Build & Deployment

### Build Commands
```bash
# Build debug APK
./gradlew.bat assembleDebug

# Clean build
./gradlew.bat clean

# Build with stacktrace for debugging
./gradlew.bat assembleDebug --stacktrace
```

### Installation auf Gerät
```bash
# Gerät prüfen
adb devices

# APK installieren (ersetzt existierende App)
adb install -r "app/build/outputs/apk/debug/app-debug.apk"

# Logs anzeigen
adb logcat | grep -i hundertspiel
```

### Dependencies (app/build.gradle)
- **Compose BOM**: 2023.10.01
- **Material3**: Compose Material Design 3
- **Activity Compose**: 1.8.1
- **ViewModel**: 2.6.2
- **Kotlin**: 1.9.20
- **AGP**: 8.1.4
- **Compile SDK**: 34, Min SDK: 26

## 📊 Kernkonzepte

### 1. Spielzustand (GameState.kt)
```kotlin
data class GameState(
    val players: List<Player> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val selectedDice: List<Int> = emptyList(),
    val isGameStarted: Boolean = false,
    val showSnakeEyes: Boolean = false,
    val showWarning88: Boolean = false,
    val winner: Player? = null
)
```

### 2. Umfassende Würfel-Tracking
Jeder Wurf wird gespeichert in `Player.allDiceRolls`:
```kotlin
data class DiceRoll(
    val dice1: Int,
    val dice2: Int,
    val playerName: String
) {
    val total: Int get() = dice1 + dice2
    val isSnakeEyes: Boolean get() = dice1 == 1 && dice2 == 1
    val hasOne: Boolean get() = dice1 == 1 || dice2 == 1
}
```
**Wichtig**: Diese Liste wird in `GameViewModel.evaluateDiceRoll()` befüllt und ermöglicht erweiterte Statistiken.

### 3. Rundenhistorie-Tabelle (3 Ansichten)
`RoundHistoryTable.kt` bietet umschaltbare Ansichten:
- **POINTS**: Zeigt Punkte, `/` für eine 1, `//` für Schlangenaugen
- **COMBINATIONS**: Häufigste Würfelkombination pro Runde
- **MIN_MAX_SUM**: Min/Max Würfelsumme pro Runde

**⚠️ WICHTIGER BUG-FIX**: Die Berechnung von `roundRolls` war komplex und führte zu negativen Zahlen (`IllegalArgumentException: Requested element count -27`). Gelöst durch Vereinfachung:
```kotlin
// VERMEIDEN - Komplexe Berechnung führt zu Crashes
val roundRolls = player.allDiceRolls.take(round + 1).takeLast(...)

// VERWENDEN - Einfache, sichere Berechnung
val roundRolls = player.allDiceRolls.takeWhile { true }
```

### 4. Auto-Dismissing Dialogs
Schlangenaugen und 88-Punkte-Warnung schließen automatisch nach 1 Sekunde:
```kotlin
@Composable
fun SnakeEyesDialog(playerName: String, onDismiss: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1000)
        onDismiss()
    }
    // ... Dialog UI
}
```

### 5. Stop-Button Logik
Der Stop-Button ist nur aktiviert wenn:
- Spieler hat Punkte in aktueller Runde (`currentRoundScore > 0`)
- UND keine Würfel sind aktuell ausgewählt (`selectedDice.isEmpty()`)

Dies verhindert Konflikte zwischen Würfelauswahl und Stoppen.

### 6. Statistiken (GameViewModel.getGameStats())
Berechnet umfassende Spielstatistiken:
- Gesamt-Würfe, Schlangenaugen, Einer
- Würfelverteilung (1-6)
- Top 10 Kombinationen
- Per-Spieler-Statistiken (Würfe, Punkte, Snake Eyes)

## 🎨 UI-Besonderheiten

### Kompakte Würfeldarstellung
Alle 6 Würfel sind direkt sichtbar in einer `Row` (nicht `LazyRow`):
```kotlin
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceEvenly
) {
    for (i in 1..6) {
        DiceButton(value = i, enabled = ..., onClick = ...)
    }
}
```

### Ranking-Farben
- 🥇 1. Platz: Gold (`Color(0xFFFFD700)`)
- 🥈 2. Platz: Silber (`Color(0xFFC0C0C0)`)
- 🥉 3. Platz: Bronze (`Color(0xFFCD7F32)`)
- ❤️ Emoji für meiste Schlangenaugen

### Snake Eyes Grafik
Pixel-Art Vector Drawable in `app/src/main/res/drawable/snake_eyes.xml`:
- Grüner Hintergrund
- Gelbe Augen mit vertikalen Pupillen
- Rote Zunge
- Zwei Würfel mit Einser-Punkt

## 🐛 Bekannte Probleme & Lösungen

### Crash: IllegalArgumentException (negative numbers)
**Problem**: Komplexe Berechnung in `RoundHistoryTable.kt` für `roundRolls` führte zu negativen Zahlen.

**Lösung**: Vereinfachung der Berechnung (siehe Abschnitt 3).

### LinearProgressIndicator API Change
**Problem**: Neuere Compose-Versionen benötigen direkte Float-Werte statt Lambda.

**Lösung**:
```kotlin
// ALT (funktioniert nicht)
LinearProgressIndicator(progress = { (percentage / 100).toFloat() })

// NEU (korrekt)
LinearProgressIndicator(progress = (percentage / 100).toFloat())
```

### Missing Icons
Nicht alle Material Icons sind verfügbar. Bei Fehler wie "Unresolved reference: Stop":
- Alternative Icons verwenden (z.B. `Icons.Default.Check` statt `Icons.Default.Stop`)
- Oder Custom Drawable erstellen

## 🎯 Workflow für Änderungen

1. **Änderung in Code machen**
2. **Clean Build** (bei größeren Änderungen): `./gradlew.bat clean`
3. **Build**: `./gradlew.bat assembleDebug`
4. **Install**: `adb install -r "app/build/outputs/apk/debug/app-debug.apk"`
5. **Logs prüfen**: `adb logcat | grep -i hundertspiel`

## 💡 Development Best Practices

### State Updates
Immer `_gameState.update { }` verwenden, niemals direkt mutieren:
```kotlin
// RICHTIG
_gameState.update { state ->
    state.copy(showSnakeEyes = true)
}

// FALSCH
_gameState.value.showSnakeEyes = true
```

### Mutable Lists in Data Classes
`Player.allDiceRolls` und `Player.roundHistory` sind `MutableList`:
- Ermöglicht direktes Hinzufügen ohne vollständige Kopie
- Vorsicht bei Copy-Operationen: `player.copy()` teilt sich die Liste-Referenz!

### Testing auf echtem Gerät
- USB-Debugging aktivieren
- Bei Verbindungsproblemen: `adb kill-server && adb start-server`
- Logs immer sofort nach Crash prüfen

## 🌐 Sprachpräferenzen
- **UI**: Deutsch
- **Code**: Englisch (Data Classes, Funktionsnamen)
- **Kommentare**: Deutsch
- **Commit Messages**: Deutsch bevorzugt

## 📝 Notizen
- Package: `com.example.hundertspiel`
- App Name: "Hundert Spiel"
- Keine Netzwerk-Permissions erforderlich
- Keine Datenbank (alles in Memory)
- Portrait-Modus empfohlen
