# Shrouded Companion

A comprehensive digital companion application built for players and Game Masters of the **Shrouded** tabletop roleplaying game (TTRPG). **Shrouded Companion** simplifies character creation, inventory tracking, spell and magic object management, and provides printable PDF exports for physical play.

---

## 🌟 Key Features

### 👤 Character Management
* **Character Creation & Profiles:** Full character creation wizard with background story setup, money management, and hybridization scale configuration.
* **Attributes System:** Interactive attribute management with real-time point allocation calculators and built-in help bottom sheets explaining each attribute's impact.
* **Skill Progression:** Deep skill management system with category breakdowns, difficulty modifiers, skill perks, and skill point calculators.

### 🎒 Inventory & Equipment
* **Comprehensive Gear Tracking:** Track weapons, armor, tools, batteries, and accessories in a unified inventory.
* **Custom Item Creator:** Full-screen item creation dialog supporting item tiers, categories, custom traits, and stat modifiers.
* **Sockets & Upgrades:** Install power batteries, inscribe runes, and handle item modifications.
* **Maintenance & Repairs:** Built-in dialogs for repairing overloaded runes and damaged equipment.

### 🔮 Magic & Glyphs
* **Magic Object Builder:** Design custom magic objects, select spell shapes, ranges, durations, and magic types.
* **Rune & Glyph System:** Inscribe runes onto objects, manage glyph definitions, and view interactive glyph helper cards.

### ⚔️ Combat & Crafting
* **Combat Dashboard:** Real-time calculation of Armor Class, Damage Reduction, weapon damage types, and active combat modifiers.
* **Crafting Projects:** Track progress on crafting and engineering projects, complete with resource requirement tracking and repair dialogs.

### 📄 Printable PDF Exports
* **Printable Character Sheets & Cards:** Export characters, weapons, armor, tools, and magic objects directly to printable PDF cards using PDFBox integration.
* **Physical Play Ready:** Generate clean, formatted PDF documents ready to print for tabletop sessions.

### 🛠️ GM Tools & Customization
* **Game Master Utilities:** Built-in GM reference tools for on-the-fly rules and stat verification.
* **Theming:** Full Light and Dark Mode support using Material 3 UI design.

---

## 🛠️ Tech Stack & Architecture

* **Language:** 100% Kotlin
* **UI Framework:** Jetpack Compose with Material 3 components
* **Architecture Pattern:** MVVM (Model-View-ViewModel) with Kotlin Coroutines & `StateFlow`
* **PDF Engine:** [PDFBox Android](https://github.com/TomRoush/PdfBox-Android) (`com.tom_roush:pdfbox-android`)
* **Navigation:** Jetpack Navigation for Compose

---

## 🚀 Getting Started

### Prerequisites

* **Android Studio:** Ladybug (2024.2.1) or newer recommended.
* **JDK:** Java 17 or higher.
* **Android SDK:** API Level 26 (Android 8.0) minimum, targeting API 35+.

### Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/ShroudedCompanion.git
   cd ShroudedCompanion
   ```

2. **Open in Android Studio:**
   * Open Android Studio and select **Open an Existing Project**.
   * Navigate to the cloned `ShroudedCompanion` directory.

3. **Build and Run:**
   * Connect an Android device or launch an emulator.
   * Click **Run** (`Shift + F10`) or run Gradle build:
     ```bash
     ./gradlew assembleDebug
     ```

---

## 🤝 Contributing

Contributions, feature requests, and feedback for **Shrouded Companion** are welcome! Feel free to open an issue or submit a pull request.

---

## 📜 License

This project is created for use with the **Shrouded** TTRPG system.
