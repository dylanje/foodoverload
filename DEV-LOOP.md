# Dev loop (VS Code)

One codebase, two jars: `common` holds shared code, `fabric` and `neoforge` are thin loaders.
Targets Minecraft 26.3 and Java 25. `gradle\gradle-daemon-jvm.properties` makes Gradle find an installed
JDK 25 (or download one), so the system JAVA_HOME can stay on anything.

## Start a new mod
From `minecraft-mods`:

    .\template-mod\new-mod.ps1 -Id betterbeds -Name "Better Beds" -Description "Beds, but better."

This copies `template-mod` to `minecraft-mods\betterbeds`, renames the package to
`com.sleepydylon.betterbeds`, the main class to `BetterBeds`, sets the mod id, name, homepage
(`https://sleepydylon.com/mcmods/betterbeds`), then builds it once. Add `-NoBuild` to skip that.
Mod ids are lowercase letters and digits, no separators.

Shared defaults (author, license, homepage base, versions) live in `template-mod\gradle.properties`;
change them there and every new mod picks them up.

## On another PC
Clone into `minecraft-mods\template-mod` and open it. Everything in `.vscode` is relative, so F5 works as-is.
If JDK 25 is installed somewhere other than `C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot`,
fix the paths in `.vscode\settings.json` (Gradle itself finds JDK 25 on its own).

## Open
Open the mod's own folder in VS Code (not the parent `minecraft-mods`).
Wait for the Java status bar item to say ready; the first Gradle import takes a minute.
Disable Oracle's Java extension for the workspace (it conflicts with Red Hat's).

## Build
`Ctrl+Shift+B` (or `.\gradlew build`). Jars land in:
- `fabric\build\libs\<modid>-fabric-26.3-<version>.jar`
- `neoforge\build\libs\<modid>-neoforge-26.3-<version>.jar`

## Test in game (F5, Run and Debug panel)
Pick **Fabric Client** or **NeoForge Client** and press F5. VS Code runs `.\gradlew :<loader>:runClient --debug-jvm`
(a Gradle build, exactly like `Ctrl+Shift+B`), waits for the game's debug port (127.0.0.1:5005), then attaches.
- Breakpoints work, including in mod init (the game waits for the debugger before starting).
- Stop the debugger (Shift+F5) to close the game, or close the game window.
- Small edits inside a method body hot-swap into the running game when you save (VS Code asks, or does it
  automatically with `java.debug.settings.hotCodeReplace`). New methods, fields, classes, mixins, and resource
  changes (textures, lang, recipes) need a restart: stop and press F5 again.
- Game files live in `<loader>\runs\client`. One game at a time: both configs use port 5005.
- Why not VS Code's own launcher? It runs VS Code's separate compile output in `bin\main`, which skips Gradle's
  steps (resource expansion, merging `common`), so it can break when Gradle builds fine. The loaders' own
  IDE run configs are turned off for that reason (`ideConfigGenerated(false)`, `disableIdeRun()`).

## Updating Minecraft
Bump `minecraft_version`, `minecraft_version_range`, `neo_form_version`, `fabric_version`,
`fabric_loader_version`, `neoforge_version` in `gradle.properties`. Check
https://fabricmc.net/develop/ and https://projects.neoforged.net/neoforged/neoforge
(or the upstream template's new branch: github.com/jaredlll08/MultiLoader-Template).

## Mod metadata
`fabric.mod.json` and `neoforge.mods.toml` live in `<loader>\src\main\templates`, not `resources`. Every Gradle
build expands their `${...}` values (from `gradle.properties`) into `<loader>\src\generated\templates`.
Edit the templates, not the generated copies.
