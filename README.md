# TrueAnti (`trueanti-mod`)

A **Minecraft 1.21.1 (NeoForge & Fabric) & 1.20.1 (Forge & Fabric)** building & shader mod adding **True Shadowless RGB-Colorable Antiblocks** with **32 procedural GLSL skybox & false-infinity shaders**, toggleable light emission (`0` or `15`), affordable **MicroNano Glowstone** crafting, and a **Chroma Wand**.

![32-Shader Gallery](./docs/screenshots/trueanti_01_gallery_32.png)

## Features
- **True Shadowless Rendering**: Zero directional shading, zero ambient occlusion, zero block seams — powered by a custom GLSL core shader.
- **32 Procedural Shaders**:
  - **Pure (0–7):** Pure Flat, Chromatic Gradient, Iridescent Pearl, Neon Pulse, Vantablack Void, Pastel Dream, Hologram Scan, Prism Refraction
  - **Sky (8–15):** Day Skybox, Night Starfield, Sunset Horizon, Aurora Borealis, Storm Lightning, End Void Portal, Overcast Mist, Blood Moon Eclipse
  - **Cosmic (16–23):** Deep Nebula, Black Hole, Warp Hyperspace, Cyber Grid Infinity, Matrix Rain, Quantum Foam, Solar Plasma, Wormspace Tunnel
  - **Illusion (24–31):** Infinite Hallway, Checker Infinity, Mirror Water, Lava Magma Core, Sakura Petals, Firefly Forest, Snowfall Blizzard, Kaleidoscope Mandala
- **24-bit RGB + Toggleable Light**: Freely tint any block via the **Chroma Configurator UI**, quick dye swatches, or right-clicking with any Vanilla/modded dye.
- **Affordable Crafting**: `1 Glowstone Dust` → `16 MicroNano Glowstone` → `16 True Antiblocks` (with Stone or Glass).
- **Mod Integrations**: **Vanilla Stonecutter** (32 shader presets), **JEI**, **Jade**, **Create** (Milling/Crushing/Mixing), **Mekanism**, **Chisel**, **Rechiseled**, **Chipped**, **Domum Ornamentum**, **FramedBlocks**, **Copycats+**, and `#c:tools/wrench`.

## Screenshots
| Walk-In False-Infinity Room | Chroma & Shader Configurator |
|---|---|
| ![Infinity Room](./docs/screenshots/trueanti_02_infinity_room.png) | ![Chroma UI](./docs/screenshots/trueanti_03_chroma_ui.png) |

## Commands & Build
- `/trueanti gallery` — spawns the 32-Shader Gallery Wall (8×4) and a walk-in False-Infinity Skybox Room.
```bash
./gradlew build
./gradlew runVisualTest
```

## Supported Versions & Modloaders

| Minecraft | Loaders | Java | Release Asset |
|---|---|---|---|
| **1.21.1** | NeoForge, Fabric | 21 | `trueanti-1.21.1-neoforge.jar`, `trueanti-1.21.1-fabric.jar` |
| **1.20.1** | Forge, Fabric | 17 | `trueanti-1.20.1-forge.jar`, `trueanti-1.20.1-fabric.jar` |

> **Install**: Download the JAR matching your Minecraft version and modloader from [GitHub Releases](https://github.com/sayore/trueanti-mod/releases) and place it in your `mods/` folder (client & server). Fabric builds require **Fabric API**.

## Building All Targets
```bash
./build-matrix.sh        # Builds all 4 targets (1.21.1 NeoForge/Fabric + 1.20.1 Forge/Fabric)
./collect-jars.sh        # Collects all 4 JARs + SHA256SUMS.txt into dist/
```
