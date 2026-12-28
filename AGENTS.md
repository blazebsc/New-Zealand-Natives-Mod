# AGENTS.md — New Zealand Natives Mod

Fabric Minecraft mods (Java, GeckoLib entities, ModMenu config) ported from the Bedrock addon in `bedrock_code/` (`convert_bedrock.py` assists the port; Bedrock behavior is the spec when in doubt).

## Branches — the version matrix

- `main` — the Stonecutter tree; 45 nodes: 15 Fabric + 15 Quilt + 15 NeoForge
  (1.21, 1.21.1, 1.21.3–1.21.8, 1.21.10, 1.21.11, 26.1–26.3).
  Quilt nodes are named `<mc>-quilt`; NeoForge `<mc>-neoforge`.
  (`1.20.x` support was dropped entirely; `1.21.2`/`1.21.9` skipped:
  GeckoLib publishes no fabric build for them.)
- `bedrock` — upstream Bedrock reference, not Java.

## Stonecutter rules (whole tree)

- Plugin 0.9.8, Groovy DSL (`kotlinController = false`, `centralScript = "build.gradle"`).
- Nodes: 15 Fabric + 15 Quilt aliases using `build.quilt.gradle` + 15 NeoForge aliases using `build.neoforge.gradle`.
- **Shared `src/` is yarn-1.21.1 mapped.** The `<26.1` bands convert it forward per yarn version; the `>=26.1` bands invert it for Mojang names. Bands in `stonecutter.gradle`: `>1.21.1 || project.contains('neoforge')` drops the `GENERIC_` attribute prefix; the `>1.21.1 && <26.1` window covers yarn drift; the shared band `>=26.1 || project.contains('neoforge')` holds Yarn→Mojang renames that are identical on every Mojang version (forward for 26.x + NeoForge, backward for Fabric <26.1); the `>=26.1` band holds 26.x-only renames (`GuiGraphics`→`GuiGraphicsExtractor`, geckolib package move, etc.). **The stitcher shields any text matching a rule's target from other rules** — never add a band whose target contains another band's source; put such rewrites in `//? if` hand-gates. A rule whose target differs per loader belongs in `build.neoforge.gradle`, not the shared band.
- **NeoForge nodes:** `build.neoforge.gradle` uses ModDevGradle (`net.neoforged.moddev`), `constants fabric=false/neoforge=true`, and a `<26.1`-only `replacements.string(true)` band for names whose Mojang target differs from 26.x (`ResourceLocation`, `ServerLevelAccessor`, `FleeSunGoal`, `isInSittingPose`, …). The Yarn-drift and 26.x controller bands are wrapped in Groovy `if`s so they don't run on NeoForge (a `string` predicate only flips direction, it never skips). Client sources compile into `main` via a dummy `client` sourceset + `srcDir("build/generated/stonecutter/client/java")`; `createMinecraftArtifacts` depends on `stonecutterGenerate` and uses `StonecutterTaskMutexService`. Fabric-only files (ModMenu, datagen, Fabric entrypoints, `NativesItemGroups`, `NativesSpawns`) are excluded; `NeoForgeMod.java` in each node registers everything via `DeferredRegister`. **Vanilla registries are frozen during mod construction** — shared classes are only touched inside `DeferredRegister` suppliers (`buildShared()`), never in the `@Mod` constructor. Spawns/worldgen live in `data/newzealandnatives/neoforge/biome_modifier/*.json` + `RegisterSpawnPlacementsEvent`. Config: `NativesConfigScreen` registered via `IConfigScreenFactory` in the client-only `NeoForgeClientConfig` hook (dist-guarded; `FMLEnvironment.dist` ≤1.21.8, `getDist()` ≥1.21.10). Spawn JSONs use the custom `newzealandnatives:config_spawns` biome modifier (same fields as `neoforge:add_spawns`, applies category toggles and weight scaling by `spawnRate` including >1); `kowhaiTrees` uses `newzealandnatives:config_features`; `fallenLogs` is checked in `FallenLogFeature`. `NativesConfig.spawnMonsters` is the canonical field name everywhere; `@SerializedName` alternate accepts legacy `spawnHostileEntitys` (string literals split so the HostileEntity→Monster band cannot rewrite them). 1.21.5–1.21.10 use `neoForge.interfaceInjectionData` for GeckoLib's `GeoRenderState`. 1.21.2+ `BlockItem`s need `Item.Properties.setId(ResourceKey)`; 1.21.6+ uses `ChunkSectionLayer` (26.x needs no render-layer call). 26.x GeckoLib is downloaded from Modrinth into gitignored `libs/` (Cloudsmith has none); 26.1.1 uses the 26.1 jar. 26.3 registers the feature codec via `FEATURE_TYPE` and uses flat spawn JSONs (`{type,count,weight}` with an `IntProvider` count).
- Per-version deps live in `versions/<mc>/gradle.properties`, never root. 26.x pulls geckolib/modmenu from Modrinth maven (`geckolib_version`/`modmenu_modrinth`); 1.21.x uses geckolib_artifact/modmenu_version — `build.gradle` switches on `hasProperty`. `1.21.3` pins GeckoLib 4.7.1 (4.7.3 on cloudsmith is an empty jar).
- **Quilt nodes:** `build.quilt.gradle` uses the same Fabric Loom build and stock Fabric API + Fabric GeckoLib (Quilt runs Fabric mods). QSL/QFAPI was retired in 26.1 — do NOT add it. `quilt-loader` + `quilt-loader-dependencies` are runtime deps; `net.fabricmc:fabric-loader` is excluded (Knot signature clash). `configureLaunch` aliases Loom's `fabric.*` launch keys to Quilt's `loader.*`; the empty client mixin config is shipped from main resources (excluded from client resources to avoid duplicates). Use Quilt Loader `0.31.0-beta.6` — 0.30.2 loads 1.21.x but does not initialize mods on 26.x. Quilt Loom itself has no 26.x support, so don't switch back to it.
- `build.gradle` also feeds Loom an augmented `fabric.mod.json` (`loom:injected_interfaces` for `EntityRenderState`) on 1.21.5–1.21.10 — GeckoLib 5.1–5.4.5 never declares it, and the `GeoEntityRenderer<T, EntityRenderState>` bound needs it. Compile-time only; see MODLOG for the stale-cache escape hatch.
- Era-specific resources (worldgen JSON, loot tables, `items/` item models, geckolib assets, lang) live in `versions/<mc>/src/main/resources`; only byte-identical files stay in shared `src/*/resources`.
- Version deltas in shared `src/` use `//? if <predicate> { … //?}` sibling gates — flat, never nested (an inactive outer gate mangles inner markers). Common bands: `<=1.21.1`, `<=1.21.4`, `<=1.21.5`, `>=1.21.5 && <1.21.11`, `<=1.21.8`, `<26.1`, `>=1.21.6 && <26.1`, `>=1.21.10`, `>=26.1`, `>=26.3`. Loader deltas use `//? if fabric { … //?}` / `//? if neoforge { … //?}`. Raw file state must compile for the ACTIVE node: true-branch code plain, false branches inside `/* */`.
- Jars are named `{mod_version}+{mc}` via `sc.current.version` — keep it, releases depend on it.
- **Switch active version before building/running a target** (`Set active project to …` task); **run `Reset active project` before committing** or diffs carry the wrong morphed state.
- Never commit `versions/*/build` (generated, gitignored). `stonecutter.gradle` IS committed — but only in its reset state.

## Build

- `./gradlew build` (root task builds all 45 Stonecutter nodes on `main`).
- Target one version: `./gradlew :1.21.1:build :1.21.5:build`; run client: `:1.21.1:runClient`.
- **Run Gradle on Temurin 25 for the whole tree** (`/home/blake7/.jdks/`) — Loom refuses 26.x nodes on a Java 21 daemon. Older nodes still compile at `release=21`. CI mirrors this.
- Mappings: yarn for `<26.1` nodes, Mojang-native for `26.x` (fabric: `loomx` picks the Loom). Client code lives under both `src/client/java/blake7/client/` and `.../newzealandnativesmod/` — check which package a file belongs to before moving it.
- Dependency versions come from `gradle.properties` (per-node under `versions/`) — check https://modmuss50.me/fabric.html for current sets. GeckoLib is v4 on ≤1.21.1 (plus 1.21.3/1.21.4), v5 on 1.21.5+; ModMenu versions also differ per MC — don't unify them.

## Release flow (CI)

- `build.yml` (every push/PR incl. tags): build all 45 nodes + upload non-sources jars.
- `publish.yml` (tag `v*` only): builds all 45 nodes, collects non-sources jars into `dist/`, and publishes **one** combined release; `v0.*` tags publish as pre-release.
- To cut a release: bump `mod_version` in root `gradle.properties`, commit/push, then `git tag vX && git push origin vX`.

## In-game verification

- Run the client headless: `Xvfb :NN -screen 0 1280x800x24`, then `DISPLAY=:NN ... ./gradlew runClient` (prefix `:1.21.1:` etc. on the tree). Drive menus/chat with `xdotool`, screenshot with `import -window root /tmp/*.png`, assert via server log output — not screenshots.
- Each node has its own `run/` dir (gitignored). Never reuse a save across MC versions without expecting an upgrade prompt.
- Keep screenshot reads to a minimum per session; image-heavy sessions hit provider limits — prefer log assertions (`Summoned…`, `Placed …`, `Changed the block …`).

## Stack decisions (don't relitigate without new evidence)

- Stonecutter + Fabric Loom (+ NeoGradle if NeoForge ever happens). No Architectury anything — the Stonecutter org archived its Architectury template; the maintained multiloader template is Loom + NeoGradle.
