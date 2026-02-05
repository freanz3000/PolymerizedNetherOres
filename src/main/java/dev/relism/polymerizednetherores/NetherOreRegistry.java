package dev.relism.polymerizednetherores;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.rule.BlockMatchRuleTest;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.YOffset;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.placementmodifier.CountPlacementModifier;
import net.minecraft.world.gen.placementmodifier.HeightRangePlacementModifier;
import net.minecraft.world.gen.placementmodifier.PlacementModifier;
import net.minecraft.world.gen.placementmodifier.SquarePlacementModifier;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public final class NetherOreRegistry {
    private static final Identifier NETHERRACK_TEXTURE = Identifier.of("minecraft", "textures/block/netherrack.png");
    private static final int DEFAULT_VEIN_SIZE = 9;
    private static final int DEFAULT_VEINS_PER_CHUNK = 10;
    private static final int DEFAULT_MIN_Y = 0;
    private static final int DEFAULT_MAX_Y = 128;
    private static final List<NetherOreEntry> ENTRIES = new ArrayList<>();

    private NetherOreRegistry() {
    }

    public static void registerAll(Logger logger) {
        for (var entry : Registries.BLOCK.iterateEntries(ConventionalBlockTags.ORES)) {
            Block oreBlock = entry.value();
            Identifier oreId = Registries.BLOCK.getId(oreBlock);

            String orePath = oreId.getPath();
            if (oreId.getNamespace().equals(PolymerizedNetherOres.MOD_ID) && orePath.startsWith("nether_")) {
                continue;
            }
            if (shouldSkipOrePath(orePath)) {
                continue;
            }

            Identifier netherId = Identifier.of(
                    PolymerizedNetherOres.MOD_ID,
                    "nether_" + oreId.getNamespace() + "_" + orePath
            );

            if (Registries.BLOCK.containsId(netherId)) {
                continue;
            }

            Identifier modelId = Identifier.of(PolymerizedNetherOres.MOD_ID, "block/" + netherId.getPath());
            Block netherBlock = new NetherOreBlock(AbstractBlock.Settings.copy(oreBlock), modelId);
            Registry.register(Registries.BLOCK, netherId, netherBlock);

            Identifier sourceTexture = Identifier.of(
                    oreId.getNamespace(),
                    "textures/block/" + orePath + ".png"
            );

            Identifier generatedTexture = Identifier.of(
                    PolymerizedNetherOres.MOD_ID,
                    "textures/block/" + netherId.getPath() + ".png"
            );

            ENTRIES.add(new NetherOreEntry(
                    oreBlock,
                    oreId,
                    netherBlock,
                    netherId,
                    modelId,
                    sourceTexture,
                    generatedTexture
            ));
        }

        if (ENTRIES.isEmpty()) {
            logger.warn("No ores found via c:ores tag. Generated Nether ores list is empty.");
        } else {
            logger.info("Registered {} polymerized Nether ore blocks.", ENTRIES.size());
        }

        registerResourcePackAssets(logger);
    }

    public static List<NetherOreEntry> getEntries() {
        return ENTRIES;
    }

    public static Identifier getBaseTexture() {
        return NETHERRACK_TEXTURE;
    }

    private static boolean shouldSkipOrePath(String orePath) {
        if (orePath.startsWith("nether_") || orePath.contains("nether_ore") || orePath.endsWith("_nether_ore")) {
            return true;
        }
        return orePath.startsWith("deepslate_") || orePath.contains("deepslate_ore") || orePath.endsWith("_deepslate_ore");
    }

    public static void registerWorldgen(DynamicRegistryManager registryManager, Logger logger) {
        var configuredRegistry = registryManager.getOrThrow(RegistryKeys.CONFIGURED_FEATURE);
        var placedRegistry = registryManager.getOrThrow(RegistryKeys.PLACED_FEATURE);

        for (NetherOreEntry entry : ENTRIES) {
            BlockState blockState = entry.netherBlock().getDefaultState();

            OreFeatureConfig config = new OreFeatureConfig(
                    List.of(OreFeatureConfig.createTarget(
                            new BlockMatchRuleTest(Blocks.NETHERRACK),
                            blockState
                    )),
                    DEFAULT_VEIN_SIZE
            );

            Identifier configuredId = Identifier.of(
                    PolymerizedNetherOres.MOD_ID,
                    entry.netherId().getPath() + "_ore"
            );
            ConfiguredFeature<?, ?> configuredFeature = new ConfiguredFeature<>(Feature.ORE, config);
            RegistryKey<ConfiguredFeature<?, ?>> configuredKey =
                    RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, configuredId);
            Registry.register(configuredRegistry, configuredKey, configuredFeature);
            RegistryEntry<ConfiguredFeature<?, ?>> configuredEntry =
                    configuredRegistry.getEntry(configuredId).orElseThrow();

            Identifier placedId = Identifier.of(
                    PolymerizedNetherOres.MOD_ID,
                    entry.netherId().getPath() + "_ore_placed"
            );

            List<PlacementModifier> modifiers = List.of(
                    CountPlacementModifier.of(DEFAULT_VEINS_PER_CHUNK),
                    SquarePlacementModifier.of(),
                    HeightRangePlacementModifier.uniform(
                            YOffset.fixed(DEFAULT_MIN_Y),
                            YOffset.fixed(DEFAULT_MAX_Y)
                    )
            );

            PlacedFeature placedFeature = new PlacedFeature(
                    configuredEntry,
                    modifiers
            );
            RegistryKey<PlacedFeature> placedKey =
                    RegistryKey.of(RegistryKeys.PLACED_FEATURE, placedId);
            Registry.register(placedRegistry, placedKey, placedFeature);

            BiomeModifications.addFeature(
                    BiomeSelectors.foundInTheNether(),
                    GenerationStep.Feature.UNDERGROUND_ORES,
                    placedKey
            );
        }

        if (!ENTRIES.isEmpty()) {
            logger.info("Registered Nether worldgen for {} polymerized ores.", ENTRIES.size());
        }
    }

    private static void registerResourcePackAssets(Logger logger) {
        PolymerResourcePackUtils.RESOURCE_PACK_CREATION_EVENT.register(
                builder -> NetherOreResources.populatePack(builder, logger)
        );
    }

    public record NetherOreEntry(
            Block sourceBlock,
            Identifier sourceId,
            Block netherBlock,
            Identifier netherId,
            Identifier modelId,
            Identifier sourceTexture,
            Identifier generatedTexture
    ) {
    }
}
