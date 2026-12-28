package blake7.neoforge;

import blake7.newzealandnativesmod.client.renderer.*;
import blake7.newzealandnativesmod.entity.HaastsEagleEntity;
import blake7.newzealandnativesmod.entity.HectorsDolphinEntity;
import blake7.newzealandnativesmod.entity.KatipoEntity;
import blake7.newzealandnativesmod.entity.KiwiEntity;
import blake7.newzealandnativesmod.entity.NativesEntity;
import blake7.newzealandnativesmod.entity.RuruEntity;
import blake7.newzealandnativesmod.registry.NativesBlocks;
import blake7.newzealandnativesmod.registry.NativesConfig;
import blake7.newzealandnativesmod.registry.NativesEntities;
import blake7.newzealandnativesmod.registry.NativesItems;
import blake7.newzealandnativesmod.registry.NativesSounds;
import blake7.newzealandnativesmod.registry.SpeciesEntities;
import blake7.newzealandnativesmod.worldgen.FallenLogFeature;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import blake7.newzealandnativesmod.entity.NativesAnimRegistry;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

// NeoForge entrypoint. Shared registry classes build raw instances here;
// DeferredRegisters below attach them to the vanilla registries.
// Spawns/worldgen: biome-modifier JSONs under
// data/newzealandnatives/neoforge/biome_modifier/ (static; the JSON config
// toggles in NativesConfig are Fabric-only for spawns).
@Mod(NeoForgeMod.MOD_ID)
public class NeoForgeMod {
    public static final String MOD_ID = "newzealandnatives";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Vanilla registries are frozen during mod construction, so no shared
    // registry class may be class-loaded here (their statics build EntityTypes,
    // Items, Blocks). buildShared() runs inside the first DeferredRegister
    // supplier, i.e. inside a RegisterEvent where construction is legal.
    private static boolean sharedBuilt;

    private static void buildShared() {
        if (sharedBuilt) return;
        sharedBuilt = true;
        NativesEntities.register();
        NativesItems.register();
        NativesBlocks.register();
        NativesSounds.register();
        LOGGER.info("New Zealand Natives Mod initialized — {} entities, {} items registered.",
                NativesEntities.size(), NativesItems.size());
    }

    public NeoForgeMod(IEventBus modBus) {
        NativesConfig.load();
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
            NeoForgeClientConfig.register();
        }

        DeferredRegister.Blocks blocks = DeferredRegister.createBlocks(MOD_ID);
        blocks.register("rotten_log", () -> { buildShared(); return NativesBlocks.ROTTEN_LOG; });
        blocks.register("kowhai_log", () -> { buildShared(); return NativesBlocks.KOWHAI_LOG; });
        blocks.register("kowhai_leaves", () -> { buildShared(); return NativesBlocks.KOWHAI_LEAVES; });
        blocks.register("kowhai_sapling", () -> { buildShared(); return NativesBlocks.KOWHAI_SAPLING; });
        blocks.register(modBus);

        DeferredRegister.Items items = DeferredRegister.createItems(MOD_ID);
        items.register("rotten_log", () -> blockItem("rotten_log", NativesBlocks.ROTTEN_LOG));
        items.register("kowhai_log", () -> blockItem("kowhai_log", NativesBlocks.KOWHAI_LOG));
        items.register("kowhai_leaves", () -> blockItem("kowhai_leaves", NativesBlocks.KOWHAI_LEAVES));
        items.register("kowhai_sapling", () -> blockItem("kowhai_sapling", NativesBlocks.KOWHAI_SAPLING));
        items.register("huhu_grub", () -> { buildShared(); return NativesItems.HUHU_GRUB; });
        for (NativesEntities.Entry e : NativesEntities.SPECIES) {
            String eggId = e.shortId() + "_spawn_egg";
            items.register(eggId, () -> { buildShared(); return NativesItems.spawnEggs().get(e.shortId()); });
        }
        items.register(modBus);

        DeferredRegister<EntityType<?>> entityTypes = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
        for (int i = 0; i < NativesEntities.SPECIES.length; i++) {
            String id = NativesEntities.SPECIES[i].shortId();
            int index = i;
            entityTypes.register(id, () -> { buildShared(); return NativesEntities.all().get(index); });
        }
        entityTypes.register(modBus);

        DeferredRegister<SoundEvent> soundEvents = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);
        for (String path : NativesSounds.ALL) {
            soundEvents.register(path, () -> { buildShared(); return NativesSounds.byPath(path); });
        }
        soundEvents.register(modBus);

        DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
        tabs.register("natives", () -> {
            buildShared();
            return CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.newzealandnatives.natives"))
                .icon(() -> new ItemStack(NativesItems.KIWI_SPAWN_EGG))
                .displayItems((params, output) -> {
                    for (var egg : NativesItems.spawnEggs().values()) {
                        output.accept(new ItemStack(egg));
                    }
                    output.accept(new ItemStack(NativesItems.HUHU_GRUB));
                    output.accept(new ItemStack(NativesBlocks.ROTTEN_LOG));
                    output.accept(new ItemStack(NativesBlocks.KOWHAI_LOG));
                    output.accept(new ItemStack(NativesBlocks.KOWHAI_LEAVES));
                    output.accept(new ItemStack(NativesBlocks.KOWHAI_SAPLING));
                })
                .build();
        });
        tabs.register(modBus);

        DeferredRegister<MapCodec<? extends BiomeModifier>> biomeModifierSerializers = DeferredRegister.create(
                NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MOD_ID);
        biomeModifierSerializers.register("config_features", () -> ConfigFeaturesBiomeModifier.CODEC);
        biomeModifierSerializers.register("config_spawns", () -> ConfigSpawnsBiomeModifier.CODEC);
        biomeModifierSerializers.register(modBus);

        DeferredRegister<Feature<?>> features = DeferredRegister.create(Registries.FEATURE, MOD_ID);
        features.register("fallen_log", () -> new FallenLogFeature(NoneFeatureConfiguration.CODEC));
        features.register(modBus);

        modBus.addListener(this::addAttributes);
        modBus.addListener(this::registerRenderers);
        modBus.addListener(this::registerSpawnPlacements);
        modBus.addListener(this::clientSetup);
    }

    private static BlockItem blockItem(String id, Block block) {
        return new BlockItem(block, new Item.Properties().setId(
                ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, id))));
    }

    private static final java.util.Set<String> WATER_SPECIES = java.util.Set.of(
            "eel", "hectors_dolphin", "humpback_whale", "kina",
            "kokopu", "koura", "papaka", "tamure");
    private static final java.util.Set<String> MONSTER_SPECIES = java.util.Set.of("katipo");
    private static final java.util.Set<String> PLANT_SPECIES = java.util.Set.of(
            "basket_fungus", "harakeke", "pohutukawa", "ponga");

    private static boolean spawnAllowed(String id) {
        NativesConfig cfg = NativesConfig.INSTANCE;
        if (WATER_SPECIES.contains(id)) return cfg.spawnWater;
        if (MONSTER_SPECIES.contains(id)) return cfg.spawnMonsters;
        if (PLANT_SPECIES.contains(id)) return cfg.spawnPlants;
        return cfg.spawnLand;
    }

    // Config-driven replacement for neoforge:add_spawns: applies the spawn
    // category toggles and scales weights by spawnRate (including > 1).
    public record ConfigSpawnsBiomeModifier(HolderSet<Biome> biomes,
            net.minecraft.util.random.WeightedList<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> spawners)
            implements BiomeModifier {
        public static final MapCodec<ConfigSpawnsBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
                inst.group(
                        Biome.LIST_CODEC.fieldOf("biomes").forGetter(ConfigSpawnsBiomeModifier::biomes),
                        net.minecraft.util.random.WeightedList
                                .codec(net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData.CODEC)
                                .fieldOf("spawners").forGetter(ConfigSpawnsBiomeModifier::spawners)
                ).apply(inst, ConfigSpawnsBiomeModifier::new));

        @Override
        public void modify(Holder<Biome> biome, Phase phase,
                ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase != Phase.ADD || !biomes.contains(biome)) return;
            var spawns = builder.getMobSpawnSettings();
            for (var entry : spawners.unwrap()) {
                var data = entry.value();
                if (!spawnAllowed(NativesAnimRegistry.getId(data.type()))) continue;
                int weight = Math.max(1, (int) Math.round(
                        entry.weight() * NativesConfig.INSTANCE.spawnRate));
                spawns.addSpawn(data.type().getCategory(), weight, data);
            }
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return CODEC;
        }
    }

    // Config-gated equivalent of neoforge:add_features for kowhai trees.
    public record ConfigFeaturesBiomeModifier(
            HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, GenerationStep.Decoration step)
            implements BiomeModifier {
        public static final MapCodec<ConfigFeaturesBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
                inst.group(
                        Biome.LIST_CODEC.fieldOf("biomes").forGetter(ConfigFeaturesBiomeModifier::biomes),
                        PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(ConfigFeaturesBiomeModifier::features),
                        GenerationStep.Decoration.CODEC.fieldOf("step").forGetter(ConfigFeaturesBiomeModifier::step)
                ).apply(inst, ConfigFeaturesBiomeModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase,
            ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && NativesConfig.INSTANCE.kowhaiTrees && biomes.contains(biome)) {
            for (Holder<PlacedFeature> feature : features) {
                builder.getGenerationSettings().addFeature(step, feature);
            }
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
    }

    private void addAttributes(EntityAttributeCreationEvent event) {
        event.put(KiwiEntity.TYPE,
                KiwiEntity.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 4.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.2D)
                        .add(Attributes.FOLLOW_RANGE, 16.0D)
                        .build());
        event.put(KatipoEntity.TYPE, KatipoEntity.createAttributes().build());
        event.put(HectorsDolphinEntity.TYPE,
                HectorsDolphinEntity.createAttributes().build());
        event.put(RuruEntity.TYPE,
                RuruEntity.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 6.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.4D)
                        .add(Attributes.FOLLOW_RANGE, 16.0D)
                        .add(Attributes.FLYING_SPEED, 0.4D)
                        .build());

        var allTypes = NativesEntities.all();
        var allSpecies = NativesEntities.SPECIES;
        for (int i = 0; i < allSpecies.length && i < allTypes.size(); i++) {
            String id = allSpecies[i].shortId();
            if (id.equals("kiwi") || id.equals("katipo") || id.equals("hectors_dolphin") || id.equals("ruru")) continue;
            @SuppressWarnings("unchecked")
            EntityType<? extends LivingEntity> livingType =
                    (EntityType<? extends LivingEntity>) allTypes.get(i);
            double[] stats = SpeciesEntities.statsFor(allSpecies[i]);
            var builder = NativesEntity.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, stats[0])
                    .add(Attributes.MOVEMENT_SPEED, stats[1])
                    .add(Attributes.FOLLOW_RANGE, id.equals("haasts_eagle") ? 64.0D : 16.0D)
                    .add(Attributes.FLYING_SPEED, 0.4D);
            if (id.equals("haasts_eagle")) {
                builder.add(Attributes.ATTACK_DAMAGE, 6.0D);
            }
            event.put(livingType, builder.build());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(KiwiEntity.TYPE, KiwiRenderer::new);
        event.registerEntityRenderer(KatipoEntity.TYPE, KatipoRenderer::new);
        event.registerEntityRenderer(HectorsDolphinEntity.TYPE, HectorsDolphinRenderer::new);
        event.registerEntityRenderer(RuruEntity.TYPE, RuruRenderer::new);

        var allTypes = NativesEntities.all();
        var allSpecies = NativesEntities.SPECIES;
        for (int i = 0; i < allSpecies.length && i < allTypes.size(); i++) {
            String id = allSpecies[i].shortId();
            if (id.equals("kiwi") || id.equals("katipo") || id.equals("hectors_dolphin") || id.equals("ruru")) continue;
            EntityType<? extends NativesEntity> type =
                    (EntityType<? extends NativesEntity>) allTypes.get(i);
            if (id.equals("albatross")) {
                event.registerEntityRenderer(type, AlbatrossRenderer::new);
            } else if (id.equals("basket_fungus")) {
                event.registerEntityRenderer(type, BasketFungusRenderer::new);
            } else if (id.equals("bat")) {
                event.registerEntityRenderer(type, BatRenderer::new);
            } else if (id.equals("eel")) {
                event.registerEntityRenderer(type, EelRenderer::new);
            } else if (id.equals("falcon")) {
                event.registerEntityRenderer(type, FalconRenderer::new);
            } else if (id.equals("fantail")) {
                event.registerEntityRenderer(type, FantailRenderer::new);
            } else if (id.equals("frog")) {
                event.registerEntityRenderer(type, FrogRenderer::new);
            } else if (id.equals("gecko")) {
                event.registerEntityRenderer(type, GeckoRenderer::new);
            } else if (id.equals("haasts_eagle")) {
                event.registerEntityRenderer(type, HaastsEagleRenderer::new);
            } else if (id.equals("harakeke")) {
                event.registerEntityRenderer(type, HarakekeRenderer::new);
            } else if (id.equals("harvestman")) {
                event.registerEntityRenderer(type, HarvestmanRenderer::new);
            } else if (id.equals("hoiho")) {
                event.registerEntityRenderer(type, HoihoRenderer::new);
            } else if (id.equals("huhu")) {
                event.registerEntityRenderer(type, HuhuRenderer::new);
            } else if (id.equals("huia")) {
                event.registerEntityRenderer(type, HuiaRenderer::new);
            } else if (id.equals("humpback_whale")) {
                event.registerEntityRenderer(type, HumpbackWhaleRenderer::new);
            } else if (id.equals("hura")) {
                event.registerEntityRenderer(type, HuraRenderer::new);
            } else if (id.equals("kakapo")) {
                event.registerEntityRenderer(type, KakapoRenderer::new);
            } else if (id.equals("kea")) {
                event.registerEntityRenderer(type, KeaRenderer::new);
            } else if (id.equals("kereru")) {
                event.registerEntityRenderer(type, KereruRenderer::new);
            } else if (id.equals("kina")) {
                event.registerEntityRenderer(type, KinaRenderer::new);
            } else if (id.equals("king_shag")) {
                event.registerEntityRenderer(type, KingShagRenderer::new);
            } else if (id.equals("kokako")) {
                event.registerEntityRenderer(type, KokakoRenderer::new);
            } else if (id.equals("kokopu")) {
                event.registerEntityRenderer(type, KokopuRenderer::new);
            } else if (id.equals("korora")) {
                event.registerEntityRenderer(type, KororaRenderer::new);
            } else if (id.equals("kotare")) {
                event.registerEntityRenderer(type, KotareRenderer::new);
            } else if (id.equals("kotuku")) {
                event.registerEntityRenderer(type, KotukuRenderer::new);
            } else if (id.equals("koura")) {
                event.registerEntityRenderer(type, KouraRenderer::new);
            } else if (id.equals("kunekune")) {
                event.registerEntityRenderer(type, KunekuneRenderer::new);
            } else if (id.equals("moa")) {
                event.registerEntityRenderer(type, MoaRenderer::new);
            } else if (id.equals("monarch")) {
                event.registerEntityRenderer(type, MonarchRenderer::new);
            } else if (id.equals("papaka")) {
                event.registerEntityRenderer(type, PapakaRenderer::new);
            } else if (id.equals("pateke")) {
                event.registerEntityRenderer(type, PatekeRenderer::new);
            } else if (id.equals("pohutukawa")) {
                event.registerEntityRenderer(type, PohutukawaRenderer::new);
            } else if (id.equals("ponga")) {
                event.registerEntityRenderer(type, PongaRenderer::new);
            } else if (id.equals("pukeko")) {
                event.registerEntityRenderer(type, PukekoRenderer::new);
            } else if (id.equals("puriri")) {
                event.registerEntityRenderer(type, PuririRenderer::new);
            } else if (id.equals("red_admiral")) {
                event.registerEntityRenderer(type, RedAdmiralRenderer::new);
            } else if (id.equals("saddleback")) {
                event.registerEntityRenderer(type, SaddlebackRenderer::new);
            } else if (id.equals("sea_lion")) {
                event.registerEntityRenderer(type, SeaLionRenderer::new);
            } else if (id.equals("skink")) {
                event.registerEntityRenderer(type, SkinkRenderer::new);
            } else if (id.equals("snail")) {
                event.registerEntityRenderer(type, SnailRenderer::new);
            } else if (id.equals("takahe")) {
                event.registerEntityRenderer(type, TakaheRenderer::new);
            } else if (id.equals("tamure")) {
                event.registerEntityRenderer(type, TamureRenderer::new);
            } else if (id.equals("tawaki")) {
                event.registerEntityRenderer(type, TawakiRenderer::new);
            } else if (id.equals("tuatara")) {
                event.registerEntityRenderer(type, TuataraRenderer::new);
            } else if (id.equals("tui")) {
                event.registerEntityRenderer(type, TuiRenderer::new);
            } else if (id.equals("wasp")) {
                event.registerEntityRenderer(type, WaspRenderer::new);
            } else if (id.equals("weevil")) {
                event.registerEntityRenderer(type, WeevilRenderer::new);
            } else if (id.equals("weka")) {
                event.registerEntityRenderer(type, WekaRenderer::new);
            } else if (id.equals("weta")) {
                event.registerEntityRenderer(type, WetaRenderer::new);
            } else if (id.equals("whio")) {
                event.registerEntityRenderer(type, WhioRenderer::new);
            }
        }
    }

    // Port of NativesSpawns.gate(): Bedrock brightness filters as light gates.
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        Map<String, EntityType<?>> byId = new HashMap<>();
        var species = NativesEntities.SPECIES;
        var types = NativesEntities.all();
        for (int i = 0; i < species.length && i < types.size(); i++) {
            byId.put(species[i].shortId(), types.get(i));
        }
        String[] day = {"falcon", "fantail", "frog", "huia", "hura", "kokako", "kotare",
                "kunekune", "pateke", "pukeko", "saddleback", "wasp", "weevil", "whio",
                "kiwi", "moa", "haasts_eagle", "harvestman", "kakapo", "kereru", "puriri",
                "ruru", "takahe", "tui", "weka", "pohutukawa", "ponga", "harakeke",
                "kea", "basket_fungus", "kotuku", "monarch", "red_admiral", "albatross",
                "king_shag", "hoiho", "korora", "tawaki", "eel", "kokopu", "kina", "papaka",
                "tamure", "humpback_whale"};
        for (String id : day) {
            gate(event, byId, id, true);
        }
        gate(event, byId, "bat", false);
        gate(event, byId, "katipo", false);
        // Ungated on Fabric too (default restriction); NeoForge still wants an
        // explicit placement or it warns for every entity with a spawn entry.
        for (String id : new String[]{"snail", "huhu", "tuatara", "hectors_dolphin",
                "skink", "gecko", "sea_lion", "weta", "koura"}) {
            EntityType type = byId.get(id);
            if (type == null) continue;
            SpawnPlacementType loc = type.getCategory() == MobCategory.WATER_AMBIENT
                    || type.getCategory() == MobCategory.WATER_CREATURE
                    ? SpawnPlacementTypes.IN_WATER : SpawnPlacementTypes.ON_GROUND;
            event.register(type, loc, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (t, world, reason, pos, random) -> true,
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void gate(RegisterSpawnPlacementsEvent event, Map<String, EntityType<?>> byId, String id, boolean day) {
        EntityType type = byId.get(id);
        if (type == null) return;
        boolean water = type.getCategory() == MobCategory.WATER_AMBIENT
                || type.getCategory() == MobCategory.WATER_CREATURE;
        SpawnPlacementType loc = water ? SpawnPlacementTypes.IN_WATER : SpawnPlacementTypes.ON_GROUND;
        // ponytail: no light gate underwater — sunlight rarely reaches depth, vanilla fish have none.
        if (water && day) {
            event.register(type, loc, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (t, world, reason, pos, random) -> true,
                    RegisterSpawnPlacementsEvent.Operation.REPLACE);
            return;
        }
        event.register(type, loc, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, world, reason, pos, random) -> day
                        ? world.getMaxLocalRawBrightness(pos) >= 7
                        : world.getMaxLocalRawBrightness(pos) <= 7,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(NativesBlocks.KOWHAI_LEAVES, ChunkSectionLayer.CUTOUT);
            ItemBlockRenderTypes.setRenderLayer(NativesBlocks.KOWHAI_SAPLING, ChunkSectionLayer.CUTOUT);
        });
    }
}
