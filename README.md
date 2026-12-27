![Skyrim Compass Banner](skyrim_compass_banner.png)

# 🧭 Skyrim Compass — Skyrim-Style Compass for Minecraft 26.2

> A **client-side** mod for **Minecraft 26.2** (**Fabric** & **NeoForge**) that adds a sleek horizontal compass bar inspired by *The Elder Scrolls V: Skyrim* to the top of your HUD, along with a full-featured persistent waypoint system and a real-time configuration menu.

**Download:** [CurseForge](https://www.curseforge.com/minecraft/mc-mods/skyrim-compass) · [GitHub Releases](https://github.com/gstemmelin/Skyrim-Compass/releases)

---

## 📸 Screenshots

![Compass with pink house icon at 14m distance](docs/screenshots/compass_pink_house.jpg)

![Compass with green star icon and elevation arrow at 24m distance](docs/screenshots/compass_green_star.jpg)

![Interactive HUD Layout Editor](docs/screenshots/hud_layout_editor.jpg)

---

## ✨ Features

### 🧭 Skyrim-Style Horizontal Compass
An elegant, minimalist navigation bar at the top of your screen displaying all **8 cardinal and intercardinal directions** (`N`, `NE`, `E`, `SE`, `S`, `SW`, `W`, `NW` in English · `N`, `NE`, `E`, `SE`, `S`, `SO`, `O`, `NO` in Spanish) with intermediate tick marks every 15°. Elements smoothly fade out near the edges of the bar for an immersive visual effect — just like in Skyrim.

### 📍 Full Waypoint System
- **Quick Waypoint** — Press `B` to instantly create a marker at your current position.
- **Create from Menu** — Press `N` to open the full editor where you can set a name, exact coordinates (X/Y/Z), dimension, icon, and color.
- **Waypoint Manager** — Press `M` to open the complete waypoint list with live search, dimension filter, and controls to toggle visibility, edit, or delete each waypoint.
- **Per-World Storage** — Waypoints are automatically saved separately for each singleplayer world and multiplayer server in `config/skyrimcompass/waypoints/`.
- **Multi-Dimension Support** — Works across Overworld, Nether, and The End. Each waypoint is linked to its dimension and only shows up when you're in it.

### 🎨 Customizable Icons with Any Color You Want
Every waypoint has an **icon** and a **fully customizable color**:

- **8 available icons**: Diamond 💎, Home 🏠, Mine ⛏️, Village 🏘️, Portal 🌀, Skull 💀, Star ⭐, and Flag 🚩.
- **Free color choice** — Pick any color via hex code or use one of the **8 built-in presets** (Gold, Red, Cyan, Green, Purple, Orange, White, and Pink).
- Icons are **dynamically tinted at runtime** with your chosen color (preserving outlines and non-tintable details such as the flag pole), so you can have a pink home icon, a green star, a red skull... whatever you want!

> As shown in the screenshots above: icons can be tinted pink, green, or any other hex color you choose.

### ↕️ Elevation Arrows
When a waypoint is **more than 5 blocks above or below** your position, an **elevation arrow** (`↑` up / `↓` down) appears next to the icon on the compass. This way you always know whether you need to go up or down to reach your destination.

### 📏 Real-Time Distances
Below each waypoint icon, the **distance in meters** (or kilometers if over 1000m) is displayed. Icons progressively fade the farther away they are, giving you an intuitive sense of proximity.

### 💀 Automatic Death Waypoint
Died and can't remember where? No problem. The mod **automatically** creates a waypoint with a red skull icon at your exact death location. This feature can be toggled off in the settings menu.

### 🖱️ Interactive Visual Editor (HUD Layout Editor)
Press `H` or access it from the config menu to open the **visual compass editor**, where you can:

- **Drag the bar** to move it anywhere on the screen.
- **Drag the edges** (left, right, or bottom) to resize the bar's width and height.
- **Drag the corner** or use the **mouse scroll wheel** to adjust the compass **scale** (`0.5x` to `2.0x`).
- A **center snap guide** appears when the bar is aligned to the horizontal center.
- Live metrics showing position (`X`, `Y`), dimensions, and scale in real time.
- **Save**, **Reset** (restore defaults), and **Cancel** buttons.

### ⚙️ Full Configuration with YACL (+ Mod Menu on Fabric)
Access all options via **Mod Menu** (Fabric), NeoForge's built-in **Config** button, or directly from the waypoint manager (`M` → **Settings**). Changes are saved to `config/skyrimcompass.json`:

| Category | Options |
|---|---|
| **General** | Enable/disable compass, automatic death waypoint, show distances, max render distance (`0–10,000 m`, `0` = unlimited), icon style (`Skyrim Icons` / `Classic Pin` / `Minimal Dot`) |
| **Appearance & Layout** | Visual mouse editor, X/Y offset (`-300..300` / `0..200`), bar width (`120..480`), bar height (`14..36`), field of view (`90°–360°`), scale (`0.5x–2.0x`), opacity (`10%–100%`) |
| **Colors** | Background color, border/needle color, tick mark color, cardinal direction color, North color (all with full ARGB color picker including alpha channel) |

### 🎨 3 Marker Styles
1. **Skyrim Icons** — Detailed pixel-art textures with dynamic runtime color tinting.
2. **Classic Pin** — Minimalist vertical marker with a colored head.
3. **Minimal Dot** — A simple colored square, clean and functional.

---

## ⌨️ Default Keybinds

| Key | Action |
|:---:|--------|
| `B` | Create a quick waypoint at your position |
| `N` | Open the waypoint creation menu |
| `M` | Open the waypoint manager (search, filter, edit, delete) |
| `K` | Toggle compass visibility |
| `H` | Open the visual compass editor (move & resize with mouse) |

> All keybinds are fully rebindable from Minecraft's controls menu.

---

## 📦 Requirements

### Fabric (`26.2`)
| Dependency | Version |
|---|---|
| **Minecraft** | `26.2` |
| **Java** | `≥ 25` |
| **Fabric Loader** | `≥ 0.19.0` *(built with `0.20.1`)* |
| **Fabric API** | `0.161.0+26.2` |
| **YetAnotherConfigLib (YACL)** | `3.9.7+26.2-fabric` |
| **Mod Menu** | `20.0.0+` *(optional, recommended)* |

### NeoForge (`26.2`)
| Dependency | Version |
|---|---|
| **Minecraft** | `26.2` |
| **Java** | `≥ 25` |
| **NeoForge** | `≥ 26.2` *(built with `26.2.0.95`)* |
| **YetAnotherConfigLib (YACL)** | `≥ 3.9.0` *(built with `3.9.12+26.2-neoforge`)* |

---

## 📥 Installation

Download the JAR for your mod loader from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/skyrim-compass) or [GitHub Releases](https://github.com/gstemmelin/Skyrim-Compass/releases):

### Fabric
1. Install **Fabric Loader** and **Fabric API** for Minecraft `26.2`.
2. Download and install **YACL** and optionally **Mod Menu**.
3. Place `skyrim-compass-1.0.0+26.2-fabric.jar` in your `mods/` folder.
4. Launch the game — the compass will appear automatically!

### NeoForge
1. Install **NeoForge** for Minecraft `26.2`.
2. Download and install **YACL** for NeoForge `26.2`.
3. Place `skyrim-compass-1.0.0+26.2-neoforge.jar` in your `mods/` folder.
4. Launch the game — the compass will appear automatically!

---

## 🛠️ Building from Source

This project uses **Stonecutter** to share a single codebase across mod loaders and prepare future Minecraft version ports (`1.20.1`–`26.2`).

- **JDK 25** (Eclipse Temurin / Oracle JDK 25) for `26.2` targets (`JAVA_HOME` or Gradle toolchain)
- **JDK 21** / **JDK 17** for future `1.20.5–1.21.x` / `1.20.1` targets
- **Gradle 9.8.2** (included via Gradle Wrapper)

> **Note on Forge + YACL:** YetAnotherConfigLib (YACL) publishes official Forge builds only for **1.20.1**. From `1.20.4+` onward (including `1.21.x` and `26.x`), YACL supports **Fabric** and **NeoForge** only.

```bash
# Build all active targets (26.2-fabric and 26.2-neoforge)
./gradlew chiseledBuild

# Build a specific target
./gradlew :26.2-fabric:build
./gradlew :26.2-neoforge:build

# Switch active project in IDE
./gradlew "Set active project to 26.2-neoforge"
./gradlew "Set active project to 26.2-fabric"

# Launch dev client
./gradlew :26.2-fabric:runClient
./gradlew :26.2-neoforge:runClient
```

Compiled JARs are output to:
- `versions/26.2-fabric/build/libs/skyrim-compass-1.0.0+26.2-fabric.jar`
- `versions/26.2-neoforge/build/libs/skyrim-compass-1.0.0+26.2-neoforge.jar`

### Project Structure
- `settings.gradle.kts` / `stonecutter.gradle.kts` — Stonecutter version tree & loader constants (`fabric`, `neoforge`, `forge`, `forgelike`).
- `build.fabric.gradle.kts`, `build.neoforge.gradle.kts`, `build.forge.gradle.kts` — Per-loader Gradle toolchains.
- `src/main/java/com/skyrimcompass/platform/PlatformHelper.java` — Loader-specific helper abstraction (e.g. `getConfigDir()`).
- `src/main/java/com/skyrimcompass/config/CompassConfigScreen.java` — Shared YACL config screen used by Fabric (Mod Menu), NeoForge (`IConfigScreenFactory`), and the waypoint manager.
- `src/main/java/com/skyrimcompass/fabric/` & `neoforge/` — Isolated loader entrypoints.

---

## 🌐 Languages

- 🇺🇸 English (`en_us`)
- 🇪🇸 Spanish (`es_es`)

---

> **Note:** This is a purely **client-side** mod. No server installation required — fully compatible with any vanilla or modded server.

---

*Developed by **gstemmelin** · MIT License*
