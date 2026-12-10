# Crystal Helper (Fabric, Minecraft 1.21.11)

Client-side, information-only helper for end crystal PvP. It never attacks, places, or aims for you.

## Features
- **Crystal HUD**: attack cooldown bar under the crosshair (green when ready), number of end crystals in your inventory, and a "CRYSTAL" label when your crosshair is on one.
- **Clean explosions**: hides the big explosion particles so you can see the next block and target sooner.
- **Hit feedback**: a short sound and a green hit marker when you hit a crystal.
- Press **K** (rebindable under Controls > Misc) to toggle each feature. Settings are saved to `config/crystalhelper.json`.

## Build
Requirements: JDK 21.

1. Add a Gradle wrapper (one time): `gradle wrapper --gradle-version 9.2.1`
   (or generate a fresh project at https://fabricmc.net/develop/template/ and copy this project's `src/` folder and `gradle.properties` over it).
2. `./gradlew build` (Windows: `gradlew.bat build`)
3. Take `build/libs/crystal-helper-1.0.0.jar` (not the `-sources` one) and put it in your `mods` folder with **Fabric API for 1.21.11**.

Versions used: Minecraft 1.21.11, Fabric Loader 0.20.1, Yarn 1.21.11+build.4, Loom 1.14-SNAPSHOT, Fabric API 0.141.1+1.21.11.
If a newer Fabric API build exists, bump `fabric_version` in `gradle.properties`.

## If the build fails
This was written without being compiled, so a method name may be off. Paste the error and it's usually a one-line fix. The most likely spots are `KeyBinding.Category.MISC` in `CrystalHelperClient`, the HUD registration in `CrystalHud`, and the method descriptor in `ParticleManagerMixin`.

## Server rules
It only shows information, but some servers ban any client mod, so check yours.
