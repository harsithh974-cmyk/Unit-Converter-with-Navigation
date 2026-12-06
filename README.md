# ConvertX – Smart Unit Converter

**ConvertX** is an Android unit conversion application written in **Java** and **XML**, designed with a clean **blue, cyan, and white** Material interface, stack-style `Navigator.push()` / `Navigator.pop()` activity transitions, custom-styled `Spinner` dropdowns, animated result readouts, and `SharedPreferences`-backed history, favorites, and settings.

---

## Features

- **Core Categories**:
  - **Length**: Meter (`m`), Kilometer (`km`), Centimeter (`cm`), Millimeter (`mm`), Mile (`mi`), Foot (`ft`)
  - **Weight**: Kilogram (`kg`), Gram (`g`), Milligram (`mg`), Pound (`lb`)
  - **Temperature**: Celsius (`°C`), Fahrenheit (`°F`), Kelvin (`K`)
- **Other Converters**:
  - **Area**: Square Meter (`m²`), Square Kilometer (`km²`), Square Centimeter (`cm²`), Square Foot (`ft²`), Acre (`ac`), Hectare (`ha`)
  - **Volume**: Liter (`L`), Milliliter (`mL`), Cubic Meter (`m³`), US Gallon (`gal`), US Cup (`cup`), US Fluid Ounce (`fl oz`)
  - **Speed**: Meter per Second (`m/s`), Kilometer per Hour (`km/h`), Mile per Hour (`mph`), Knot (`kn`), Foot per Second (`ft/s`)
- **Advanced Features**:
  - Live unit search on the Home dashboard, Other Converters hub, and inside converter dropdowns
  - One-tap animated **Swap Units** button
  - **Animated result display** using `ValueAnimator` and smooth scale/fade transitions
  - **Copy Result** to Android `ClipboardManager`
  - **Favorite unit pairs** persisted in `SharedPreferences`
  - **Conversion History** persisted in `SharedPreferences` (with auto-save toggle, delete, clear all, and tap-to-reopen)
  - **Configurable decimal precision** (`2`, `4`, `6`, or `8` decimal places) in Settings
  - Input validation for empty/malformed values, negative physical magnitudes, and temperatures below absolute zero

---

## Screens

1. **Home Dashboard** (`MainActivity`) – Hero search bar, category cards, workspace counters, and recent conversions preview
2. **Length Converter** (`LengthConverterActivity`)
3. **Weight Converter** (`WeightConverterActivity`)
4. **Temperature Converter** (`TemperatureConverterActivity`)
5. **Other Converters** (`OtherConvertersActivity` + `CategoryConverterActivity` for Area, Volume, Speed)
6. **Favorites** (`FavoritesActivity`)
7. **History** (`HistoryActivity`)
8. **Settings** (`SettingsActivity`)

---

## Project Architecture

```text
app/src/main/java/com/convertx/unitconverter/
├── conversion/
│   └── ConversionEngine.java          # Exact conversion formulas, formatting, search, validation
├── model/
│   ├── CategoryType.java              # Category enum (Length, Weight, Temperature, Area, Volume, Speed)
│   ├── UnitDefinition.java            # Unit metadata and base conversion factor
│   ├── ConversionResult.java          # Result + formula + error state
│   ├── HistoryEntry.java              # JSON-serializable history record
│   └── FavoritePair.java              # JSON-serializable favorite unit pair
├── navigation/
│   └── Navigator.java                 # Navigator.push() and Navigator.pop() Activity stack helpers
├── storage/
│   └── PreferencesManager.java        # SharedPreferences persistence for history, favorites, settings
└── ui/
    ├── activities/                    # All 8 screen Activities + CategoryConverterActivity
    ├── adapters/                      # Spinner & RecyclerView adapters
    └── base/BaseConverterActivity.java
```

---

## Running Unit Tests

Unit tests are located in [ConversionEngineTest.java](app/src/test/java/com/convertx/unitconverter/ConversionEngineTest.java).

```powershell
# Using Gradle
.\gradlew testDebugUnitTest
```

---

## Building the APK

1. Open the project folder in **Android Studio**, or verify `local.properties` points to your Android SDK:
   ```properties
   sdk.dir=C\:\\Users\\<YourUser>\\AppData\\Local\\Android\\Sdk
   ```
2. Build a **Debug APK** from Android Studio (**Build > Build Bundle(s) / APK(s) > Build APK(s)**) or via CLI:
   ```powershell
   .\gradlew assembleDebug
   ```
   Output APK path:
   `app/build/outputs/apk/debug/app-debug.apk`
3. Build a **Release APK**:
   ```powershell
   .\gradlew assembleRelease
   ```
   (Configure a signing key in `app/build.gradle` before distributing release builds.)
