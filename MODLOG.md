# MODLOG — New Zealand Natives Mod

Fabric mod, 15-node Stonecutter matrix: 1.21, 1.21.1,
1.21.3–1.21.8, 1.21.10, 1.21.11, 26.1–26.3. (`1.20.x` support dropped
entirely.) `1.21.2` and `1.21.9` are skipped — GeckoLib publishes no
fabric build for them. Route: loader API
(Fabric + Fabric API, GeckoLib entities). No game code in the repo.

## Current state

`./gradlew build` produces all 15 jars. Nodes: 1.21, 1.21.1, 1.21.3,
1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.10, 1.21.11, 26.1, 26.1.1,
26.1.2, 26.2, 26.3.

src/ holds the active version's fully-morphed state (yarn-1.21.1). `<26.1`
band in `stonecutter.gradle` converts that forward for yarn; `>=26.1` band
inverts it for mojang. Both bands see the FULL band rule set — the stitcher
merges everything before validating, so no source may share a target string
with another rule.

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

## Verified

`./gradlew build` = 15 jars, main + client sources compiled on every node.
Node-specific APIs (spawn eggs, registry calls, entity builders, renderers,
client screens) verified per-node against the yarn/mojmap tiny + jar.

Version resource trees for the new nodes were copied from the nearest
committed sibling (1.21/1.21.3/1.21.4 ← 1.21.1;
1.21.5–1.21.10 ← 1.21.11; 26.1.x ← 26.2). Builds pass and jars carry the
expected assets; in-game asset behaviour on those nodes has not been
separately verified.

## Next

Commit and push; the YAML CI is at .github/workflows/.
