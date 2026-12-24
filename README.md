# Lumen Visuals: step 1 (Minecraft Java 26.4.1, Fabric)

Client-side visuals and HUD. **Right Shift** opens the menu.

## Project setup

| Piece | Choice |
|---|---|
| Loader | Fabric Loader 0.20.1 |
| Fabric API | 0.170.0+26.4.1 |
| Build | Loom 1.20-SNAPSHOT, Gradle 9.9.4 (wrapper included), JDK 25 |
| Mappings | None to add: 26.x is unobfuscated (official names) |
| Libraries | Gson (ships with the game), MixinExtras (ships with Fabric Loader) |
| Shaders | Vanilla post/core shader system only. No raw OpenGL (the game also has a Vulkan backend), no Iris or Sodium dependency |

## Build

1. Install JDK 25.
2. `./gradlew build` (Windows: `gradlew.bat build`).
3. Put `build/libs/lumen-0.1.0.jar` and Fabric API in your `mods` folder.

Or push the folder to GitHub: the included workflow builds the jar.

## Verification status (read before first build)

**This has not been compiled or run.** The environment it was written in could not download Minecraft.
Only a Java syntax pass and JSON validation were done. API names were checked against the Fabric API
26.4.1 source, NeoForge's 26.4 patches and Fabric's 26.4 notes where those cover them.

Least certain, so look here first if something fails:

| What | Where | If wrong |
|---|---|---|
| `options.vignette()`, `options.toggleSprint()` | NoVignette, AutoSprint | compile error |
| `getResourcePackRepository()`, `addPack`, `updateResourcePacks`, built-in pack id | DeepslateBedrock | compile error, or bedrock stays unchanged |
| `getFps()`, `getCurrentServer().ip` | InfoHud, ModuleManager | compile error |
| `FogData.renderDistanceStart/End`, `environmentalStart/End` | FogRendererMixin | compile error |
| `setupFog`, `Projection.setupPerspective` | two mixins (`require = 0`) | that feature does nothing |
| `submitFire` parameter list, `submitArmWithItem` locals, `Entity.turn`, `Camera.setRotation` | mixins | crash at launch naming the mixin |

`./gradlew genSources` lets you look up the real names. Send me the first error log and I can fix from it.

## Test checklist

Right Shift opens and closes. Drag sliders and the color picker. Rebind Freelook, restart, check it stuck.
Then in a world: each module on and off, underwater, on fire, holding a shield, F1, F5.

## DonutSMP

The official rules (rules.donutsmp.net, updated November 26, 2026) ban freecam, movement mods and anything
giving an unfair advantage, publish no allowed list, and do not pre-approve mods. You are responsible for
what you run. The **server-safe lock** (on by default) disables Freelook and Clear Water on addresses
containing "donutsmp". That is a cautious choice of mine, not a ruling. The lock does not cover Auto Sprint:
it only holds the vanilla sprint key, but leave it off if unsure.

## Architecture

    src/main/java/dev/lumen/
      LumenClient, Keys
      config/    ConfigManager (config/lumen.json)
      setting/   Bool, Number, Mode, Color, Key
      module/    Module, ModuleManager, Category, impl/
      gui/       ClickGuiScreen, Draw
      mixin/     one class per vanilla target
    planned:
      render/    sky/ (procedural skyboxes), post/ (motion blur), waypoint/, model/ (knives, glass)
      media/     spotify/ (OAuth, playback), lyrics/, filter/
      integration/ voicechat/, pvptiers/

## Done in step 1

ClickGUI, config, Clear Water, No Vignette, Low Fire, No Bedrock, Stretched Resolution, Keystrokes,
Info HUD, Low Shield, Freelook, Auto Sprint.

## Roadmap and limits

- **Step 2:** custom skies (Aurora, Milky Way, Snowy Mountains, Sunset Nebula, Blood Moon), waypoints, item physics.
- **Step 3:** enchant glint, motion blur, glass players (should sit behind the server-safe lock), knife models
  (need original models and textures), mining swing animation (animation only, never break speed).
- **Step 4, Spotify:** controls go through the Spotify Web API. You register your own developer app, and
  playback control needs Premium. Spotify's public API has no lyrics, so synced lyrics would come from LRCLIB,
  and some songs will have none.
- **Streamer mode:** can filter chat and timed lyric lines (bleep, or briefly lower Spotify volume). It cannot
  reliably hear swear words in live audio, so it cannot guarantee a stream stays clean.
- **Voice chat:** integrate with an existing mod such as Simple Voice Chat rather than writing a new one.
- **PvP tiers:** needs a data source or manual entry. In the common MCTiers scheme HT1 is highest and LT5 lowest.
