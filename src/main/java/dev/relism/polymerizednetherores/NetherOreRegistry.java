package dev.relism.polymerizednetherores;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public final class NetherOreRegistry {
    private static final Identifier NETHERRACK_TEXTURE = Identifier.fromNamespaceAndPath("minecraft", "textures/block/netherrack.png");
    private static final List<NetherOreEntry> ENTRIES = new ArrayList<>();

    private NetherOreRegistry() {
    }

    public static void registerAll(Logger logger) {
        if (!ENTRIES.isEmpty()) {
            return;
        }

        for (Block oreBlock : BuiltInRegistries.BLOCK) {
            Identifier oreId = BuiltInRegistries.BLOCK.getResourceKey(oreBlock).orElseThrow().identifier();
            String path = oreId.getPath();

            if (!isOre(oreId, path) || shouldSkipOrePath(path)) {
                continue;
            }

            Identifier netherId = Identifier.fromNamespaceAndPath(
                    Polymerizednetherores.MOD_ID,
                    "nether_" + oreId.getNamespace() + "_" + path
            );

            if (BuiltInRegistries.BLOCK.containsKey(netherId)) {
                continue;
            }

            ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, netherId);
            Identifier modelId = Identifier.fromNamespaceAndPath(
                    Polymerizednetherores.MOD_ID,
                    "block/" + netherId.getPath()
            );

            Block netherBlock = new NetherOreBlock(
                    BlockBehaviour.Properties.ofFullCopy(oreBlock).setId(blockKey),
                    modelId
            );
            Registry.register(BuiltInRegistries.BLOCK, netherId, netherBlock);

            ResourceKey<Item> itemKey = ResourceKey.create(
                    Registries.ITEM,
                    netherId
            );
            Identifier sourceTexture = Identifier.fromNamespaceAndPath(
                    oreId.getNamespace(),
                    "textures/block/" + path + ".png"
            );
            Identifier generatedTexture = Identifier.fromNamespaceAndPath(
                    Polymerizednetherores.MOD_ID,
                    "textures/block/" + netherId.getPath() + ".png"
            );

            Item.Properties itemProperties = new Item.Properties()
                    .useBlockDescriptionPrefix()
                    .setId(itemKey);
            Item item = new NetherOreBlockItem(netherBlock, itemProperties, modelId);
            Registry.register(BuiltInRegistries.ITEM, netherId, item);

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
            logger.warn("No conventional ore blocks were found. No Nether ores were generated.");
        } else {
            logger.info("Registered {} Polymerized Nether ore blocks.", ENTRIES.size());
        }

        PolymerResourcePackUtils.RESOURCE_PACK_CREATION_EVENT.register(
                builder -> NetherOreResources.populatePack(builder, logger)
        );
    }

    private static boolean isOre(Identifier id, String path) {
        return path.endsWith("_ore") || path.equals("ore") || path.contains("_ore_");
    }

    private static boolean shouldSkipOrePath(String path) {
        return path.startsWith("nether_")
                || path.contains("nether_ore")
                || path.endsWith("_nether_ore")
                || path.startsWith("deepslate_")
                || path.contains("deepslate_ore")
                || path.endsWith("_deepslate_ore");
    }

    public static List<NetherOreEntry> getEntries() {
        return List.copyOf(ENTRIES);
    }

    public static Identifier getBaseTexture() {
        return NETHERRACK_TEXTURE;
    }

    public static NetherOreEntry getEntryByNetherBlock(Block block) {
        for (NetherOreEntry entry : ENTRIES) {
            if (entry.netherBlock() == block) {
                return entry;
            }
        }
        return null;
    }

    public static NetherOreEntry getEntryByNetherItem(Item item) {
        for (NetherOreEntry entry : ENTRIES) {
            if (entry.netherBlock().asItem() == item) {
                return entry;
            }
        }
        return null;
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
