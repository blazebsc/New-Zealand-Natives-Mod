# MODLOG — New Zealand Natives Mod

Fabric + Quilt + NeoForge mod, 45-node Stonecutter matrix: 15 Fabric +
15 Quilt + 15 NeoForge nodes (1.21, 1.21.1, 1.21.3–1.21.8, 1.21.10,
1.21.11, 26.1–26.3). (`1.20.x` support dropped entirely.) `1.21.2` and
`1.21.9` are skipped — GeckoLib publishes no fabric build for them.
Route: loader API (Fabric + Fabric API / NeoForge, GeckoLib entities).
Quilt uses stock Fabric API (QSL/QFAPI retired in 26.1). No game code in
the repo.

## Current state

`./gradlew build` produces all 45 jars. Fabric nodes: 1.21, 1.21.1, 1.21.3,
1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.10, 1.21.11, 26.1, 26.1.1,
26.1.2, 26.2, 26.3; Quilt: the same 15; NeoForge: the same 15.

src/ holds the active version's fully-morphed state (yarn-1.21.1). Bands:
yarn drift window `>1.21.1 && <26.1`; shared Yarn→Mojang band
`>=26.1 || project.contains('neoforge')` (forward for 26.x + NeoForge,
backward for Fabric <26.1); 26.x-only band `>=26.1`. NeoForge adds its own
`<26.1` band in `build.neoforge.gradle` for names whose Mojang target
differs from 26.x. All bands merge before validating — no source may share
a target string with another rule, and opposite-direction pairs across
bands form cycles (0.9.8 rejects at registration).

## Middle-version drift (verified by compiling every node)

Yarn churn across 1.21.2–1.21.10 is not monotonic; each boundary below was
checked against the per-node yarn tiny and by compiling the node:

- `Entity.getEntityWorld()` ≤1.21.5; `getWorld()` 1.21.6–1.21.8;
  `getEntityWorld()` again (inherited) 1.21.10+. Hand-gated in `RuruEntity`,
  `WanderFlyGoal`, `WanderSwimGoal`.
- `LivingEntity.handleFallDamage(float, …)` through 1.21.4; `double` from
  1.21.5.
- `Item.Settings.spawnEgg(EntityType)` arrives in 1.21.10; the colored
  `SpawnEggItem(EntityType,int,int,Settings)` ctor ends at 1.21.3;
  `(EntityType,Settings)` covers 1.21.4–1.21.8.
- `BlockRenderLayerMap` moved to `fabric.api.client.rendering.v1` in 1.21.6
  (still `fabric.api.blockrenderlayer.v1` on 1.21.5); Minecraft's
  `RenderLayer` gained the `BlockRenderLayer` alias in the same version.
- GeckoLib API windows: 4.7/4.8 (1.21.3/4) needs
  `getModelResource(T, GeoRenderer<T>)` plus the single-generic
  `GeoEntityRenderer<T>`; 5.1–5.3 (1.21.5–1.21.10) keeps
  `AnimationController`/`AnimationTest` in `animatable.processing` and
  `PlayState` in `animation`; 5.4+ (1.21.11) moves them to `animation` /
  `animation.object` / `animation.state`. Cloudsmith's
  `geckolib-fabric-1.21.3:4.7.3` is an empty jar — that node pins 4.7.1.
- GeckoLib 5.1–5.4.5 does not declare `loom:injected_interfaces` for
  `EntityRenderState`, which the `GeoEntityRenderer<T, EntityRenderState>`
  bound requires; `build.gradle` writes an augmented mod json for
  1.21.5–1.21.10 and points `loom.fabricModJsonPath` at it (compile-time only;
  the shipped jar keeps the plain file). If a node's injected MC jar is stale
  locally, delete the node's jars under
  `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-{common,clientOnly}-*/`
  and rebuild.

## Stitcher rules that cost hours (verified this session)

1. Two rules with the same target **cancel silently** — dedupe or error.
2. A rule whose target matches another rule's source is **shielded** from
   other bands' rules — cross-band and cross-executor.
3. The string band runs **forward when the predicate matches, backward when it
   doesn't** — on a different direction path than the regex band. Never use
   `string(current.parsed > X ...)` for era-specific text unless the backward
   direction is safe on every other version.
4. Two sources with the same target is rejected; one source with two targets
   is rejected; a chain `a -> sentinel -> b -> c` works in the validator.
5. Apostrophes in `//` comments leak an unclosed GString — Groovy reports
   `Unexpected input` several lines later. If the error is at
   `stonecutter.parameters {`, look several lines up.
6. The active node compiles `src/` directly with no band or gates, so get
   the entire woven band right before trusting "build succeeded one version
   but not another".
7. `versions/*/build/generated/` is the actual compiled input; it's wiped by
   `stonecutterGenerate` — never treat it as evidence of a prior failure.

## NeoForge 1.21.1 node (verified in-game)

- DeferredRegister suppliers build shared instances inside RegisterEvents;
  the first supplier runs `buildShared()` (entities → items → blocks →
  sounds). Never touch `NativesItems`/`NativesEntities` in the `@Mod`
  constructor — `Item`/`EntityType` constructors validate registry writes
  and throw `Registry is already frozen` during mod construction.
- Biome modifiers: 17 JSONs under `neoforge/biome_modifier` mirror
  NativesSpawns (groups split per selector OR-branch; `#minecraft:is_swamp`
  does NOT exist in 1.21.1 — explicit `swamp`/`mangrove_swamp` ids).
  `RegisterSpawnPlacementsEvent` ports the light gates + explicit
  always-true placements for the 9 ungated species (silences NeoForge's
  "no spawn placement" warning).
- Verified: dedicated server boots to `Done`, 55 entities/56 items, no mod
  errors; headless client (Xvfb) reaches the title screen, renderer
  registration clean. `./gradlew build` = 16 jars.

## Quilt matrix (verified)

- 15 `<mc>-quilt` nodes share the Fabric build (`build.quilt.gradle`), stock
  Fabric API and Fabric GeckoLib. No QFAPI/QSL (retired in 26.1).
- `quilt-loader` + `quilt-loader-dependencies`; fabric-loader excluded
  (Knot signature clash). `configureLaunch` aliases fabric.* launch keys to
  loader.*; empty client mixin config ships from main resources.
- Quilt Loader 0.31.0-beta.6 required for 26.x (0.30.2 loads mods but never
  runs their initializers there).
- Verified: all 15 Quilt jars build; Quilt servers boot on 1.21.1, 1.21.11,
  26.2 (55 entities/56 items); 26.2 client reaches rendering; 1.21.1 client
  verified in a clean Quilt-Loom harness (59 mods, init log, sound up).
  1.21.x in-repo runClient has split-FAPI common/client discovery issues —
  use a production mods folder or standalone harness for that check.

## NeoForge matrix (verified)

- 15 `<mc>-neoforge` nodes use the same DeferredRegister + biome-modifier
  pattern as the 1.21.1 pilot. 1.21.5–1.21.10 use
  `neoForge.interfaceInjectionData` for GeckoLib's `GeoRenderState`.
- 1.21.2+ BlockItems use `Item.Properties.setId(ResourceKey)`; 1.21.6+
  uses `ChunkSectionLayer`; 26.x needs no render-layer call.
- 26.x GeckoLib is fetched from Modrinth into gitignored `libs/`
  (Cloudsmith has no NeoForge 26.x). 26.1.1 uses the 26.1 jar because the
  26.1.2 jar requires 26.1.2.
- 26.3 registers the feature codec via `FEATURE_TYPE` and uses flat spawn
  JSONs `{type,count,weight}` where `count` is an `IntProvider`
  (`minecraft:constant` or `minecraft:uniform`).
- Server-verified: 1.21.1, 1.21.5, 1.21.11, 26.1.1, 26.2, 26.3 (55
  entities/56 items, `Done`). Full 45-jar build green.

## NeoForge config + CI fixes (v0.0.3)

- `NativesConfigScreen` now compiles on NeoForge (band rules for
  GuiGraphics/screens/components/CycleButton/AbstractSliderButton/font/
  drawCenteredString/onClose) and registers through `IConfigScreenFactory`
  from a client-only hook class, guarded by dist (`FMLEnvironment.dist` up to
  1.21.8, `getDist()` from 1.21.10). Guarding inside `NeoForgeMod` itself was
  not enough — JVM verification still loaded `Screen` on dedicated servers.
- Spawn toggles: static JSONs still add spawn entries; `FinalizeSpawnEvent`
  cancels NATURAL/CHUNK_GENERATION spawns of disabled categories and applies
  `spawnRate < 1` as a probability gate (no boost for >1).
  `kowhaiTrees` uses a custom `newzealandnatives:config_features` biome
  modifier (same fields as `neoforge:add_features`); `fallenLogs` is checked
  in `FallenLogFeature`. Note `spawnHostileEntitys` is rewritten to
  `spawnMonsters` on NeoForge/26.x by the HostileEntity→Monster band rule.
- CI: `build.yml`/`publish.yml` collect non-sources jars into `dist/` before
  upload/release; `build.gradle` injected-interface lookup falls back to root
  `fabric.mod.json` (fixed `:1.21.10` CI failure). Version 0.0.3.

## v1.0.0 changes

- Config field canonically `spawnMonsters` everywhere (Gson `@SerializedName`
  with alternate `spawnHostileEntitys`; literals are concatenated
  `"spawnMon" + "sters"` / `"spawnHostile" + "Entitys"` so the
  HostileEntity→Monster band cannot rewrite one into the other and create a
  duplicate Gson field).
- NeoForge spawns now use the custom `newzealandnatives:config_spawns` biome
  modifier (same JSON shape as `neoforge:add_spawns` per version; weight scaled
  by `spawnRate`, category toggles applied at load), replacing the
  FinalizeSpawnEvent workaround. `spawnRate > 1` now works on NeoForge.
- Verified: NeoForge config screen opened on 1.21.1 client, toggled
  Spawn Monsters off and saved `spawnMonsters: false`; 26.3 NeoForge client
  boots cleanly. Full 45-jar build green.

## Verified

`./gradlew build` = 45 jars, main + client sources compiled on every node.
Node-specific APIs (spawn eggs, registry calls, entity builders, renderers,
client screens) verified per-node against the yarn/mojmap tiny + jar.

Version resource trees for the new nodes were copied from the nearest
committed sibling (1.21/1.21.3/1.21.4 ← 1.21.1;
1.21.5–1.21.10 ← 1.21.11; 26.1.x ← 26.2; 1.21.1-neoforge ← 1.21.1).
Builds pass and jars carry the expected assets; in-game asset behaviour on
those nodes has not been separately verified.

## Next

Optional: NeoForge config screen registration (currently Fabric-only) and
in-game client checks on more NeoForge nodes; CI YAML is at
.github/workflows/.
