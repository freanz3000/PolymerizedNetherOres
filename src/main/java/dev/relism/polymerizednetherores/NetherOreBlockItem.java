package dev.relism.polymerizednetherores;

import eu.pb4.polymer.core.api.item.PolymerItem;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import xyz.nucleoid.packettweaker.PacketContext;

public class NetherOreBlockItem extends BlockItem implements PolymerItem {
    private final Identifier modelId;

    public NetherOreBlockItem(Block block, Settings settings, Identifier modelId) {
        super(block, settings);
        this.modelId = modelId;
    }

    @Override
    public Item getPolymerItem(ItemStack itemStack, PacketContext context) {
        return Items.NETHERRACK;
    }

    @Override
    public Identifier getPolymerItemModel(ItemStack itemStack, PacketContext context) {
        return this.modelId;
    }
}
