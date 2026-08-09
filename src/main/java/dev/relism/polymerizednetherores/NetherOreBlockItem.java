package dev.relism.polymerizednetherores;

import eu.pb4.polymer.core.api.item.PolymerItem;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public final class NetherOreBlockItem extends BlockItem implements PolymerItem {
    private final Identifier modelId;

    public NetherOreBlockItem(Block block, Item.Properties properties, Identifier modelId) {
        super(block, properties);
        this.modelId = modelId;
    }

    @Override
    public Item getPolymerItem(ItemStack itemStack, PacketContext context) {
        return Items.NETHERRACK;
    }

    @Override
    public @Nullable Identifier getPolymerItemModel(ItemStack itemStack, PacketContext context, net.minecraft.core.HolderLookup.Provider lookup) {
        return this.modelId;
    }
}
