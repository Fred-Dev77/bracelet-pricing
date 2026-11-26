# 📿 Bracelet Pricing, Sizing & History Calculator (Android)

A modern, standalone native Android app designed for jewelry and handmade bracelet artisans. It automates production costing, mixed-bead calculations, markup & Rand (R) rounding, physical wrist sizing estimation, and saves all calculations to an offline **Room SQLite database**.

---

## 🌟 Key Features

1. **Mixed Bead Set Costing**:
   - Add unlimited bead types with individual pack costs, pack quantities, bead mm diameters, and counts used.
   - Calculates per-bead unit cost and set subtotals automatically.

2. **Cord & Packaging**:
   - Input elastic/wire cord cost, packaging pouches/backing cards, and assembly labor time.

3. **Markup & Rand (R) Rounding Engine**:
   - Slider and quick chips for **50%**, **100% (2x)**, **150%**, **200% (3x)**, or **300%** markup.
   - **Rounding Modes**:
     - `Exact`: Unrounded decimal price.
     - `Next R1`: Round up to next whole Rand ($\lceil \text{Price} \rceil$).
     - `Next R5`: Round up to next R5 increment (e.g. R34.20 $\rightarrow$ R35.00).
     - `Next R10`: Round up to next R10 increment (e.g. R34.20 $\rightarrow$ R40.00).
     - `Custom Nth Rand`: Round up to any custom multiple (e.g., next R20, R50).

4. **Wrist Sizing & Component Breakdown**:
   - Calculates total bracelet circumference in **mm** and **cm** from bead mm diameters ($4\text{mm}, 6\text{mm}, 8\text{mm}, 10\text{mm}, 12\text{mm}$) and charm widths.
   - Categorizes fit: **Extra Small** (14–15.5cm), **Small** (15.5–16.5cm), **Medium** (16.5–18cm), **Large** (18–19.5cm), **Extra Large** (19.5–21.5cm).

5. **Local SQLite Database & History Log (100% Offline)**:
   - Save bracelet designs with titles, SKU/notes, and timestamps.
   - Full history screen with real-time search filtering.
   - Tap any past calculation to view, modify parameters, and **Save Changes** or **Duplicate as New Copy**.
   - Delete unwanted records with a single tap.

---

## 🏗️ Architecture & Tech Stack

- **Language**: Kotlin 2.0+
- **UI Framework**: Jetpack Compose + Material 3
- **Local Persistence**: Room SQLite Database (`androidx.room`) with Flow streams
- **Architecture Pattern**: MVVM (Model-View-ViewModel) + Clean Domain Calculation Engines
- **Minimum SDK**: Android 8.0 (API 26)
- **Target SDK**: Android 15 (API 35)

---

## 📂 Project Structure

```
bracelet/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/com/bracelet/pricing/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── BraceletApplication.kt
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/
│   │   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   │   ├── dao/BraceletHistoryDao.kt
│   │   │   │   │   │   └── entity/
│   │   │   │   │   │       ├── BraceletEntity.kt
│   │   │   │   │   │       ├── BeadItemEntity.kt
│   │   │   │   │   │       ├── CharmItemEntity.kt
│   │   │   │   │   │       └── BraceletWithItems.kt
│   │   │   │   │   └── repository/BraceletRepository.kt
│   │   │   │   ├── domain/
│   │   │   │   │   ├── engine/
│   │   │   │   │   │   ├── PricingCalculatorEngine.kt
│   │   │   │   │   │   └── BraceletSizingEngine.kt
│   │   │   │   │   └── model/
│   │   │   │   │       ├── BeadSet.kt
│   │   │   │   │       ├── CharmItem.kt
│   │   │   │   │       ├── RoundingMode.kt
│   │   │   │   │       ├── SizingResult.kt
│   │   │   │   │       ├── CalculationSummary.kt
│   │   │   │   │       └── BraceletCalculation.kt
│   │   │   │   ├── ui/
│   │   │   │   │   ├── theme/
│   │   │   │   │   ├── calculator/
│   │   │   │   │   │   ├── CalculatorScreen.kt
│   │   │   │   │   │   ├── CalculatorViewModel.kt
│   │   │   │   │   │   └── components/
│   │   │   │   │   ├── history/
│   │   │   │   │   │   ├── HistoryScreen.kt
│   │   │   │   │   │   ├── HistoryViewModel.kt
│   │   │   │   │   │   └── components/
│   │   │   │   │   └── navigation/
│   │   │   │   └── util/CurrencyFormatter.kt
│   │   │   └── res/
│   │   └── test/java/com/bracelet/pricing/
│   │       └── domain/engine/
│   │           ├── PricingCalculatorEngineTest.kt
│   │           └── BraceletSizingEngineTest.kt
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## 🚀 How to Run in Android Studio

1. Open **Android Studio** (Koala / Ladybug or newer recommended).
2. Click **File -> Open...** and select `/home/frederick/Projects/SideProjects/bracelet`.
3. Let Gradle sync project dependencies.
4. Select an Android device or emulator (API 26+) and click **Run (Shift + F10)**.
