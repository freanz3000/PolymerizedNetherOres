package dev.relism.polymerizednetherores.mixin;

import dev.relism.polymerizednetherores.NetherOreRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RegistryEntry.Reference.class)
public abstract class RegistryEntryReferenceMixin<T> {
    @Shadow
    public abstract T value();

    @Inject(method = "isIn", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings("unchecked")
    private void polymerizednetherores$isIn(TagKey<T> tag, CallbackInfoReturnable<Boolean> cir) {
        Object value = this.value();
        if (value instanceof Item item) {
            NetherOreRegistry.NetherOreEntry entry = NetherOreRegistry.getEntryByNetherItem(item);
            if (entry == null) {
                return;
            }
            Item sourceItem = entry.sourceBlock().asItem();
            if (sourceItem == Items.AIR) {
                return;
            }
            RegistryEntry<Item> sourceEntry = Registries.ITEM.getEntry(sourceItem);
            if (sourceEntry.isIn((TagKey<Item>) tag)) {
                cir.setReturnValue(true);
            }
            return;
        }
        if (value instanceof Block block) {
            NetherOreRegistry.NetherOreEntry entry = NetherOreRegistry.getEntryByNetherBlock(block);
            if (entry == null) {
                return;
            }
            RegistryEntry<Block> sourceEntry = Registries.BLOCK.getEntry(entry.sourceBlock());
            if (sourceEntry.isIn((TagKey<Block>) tag)) {
                cir.setReturnValue(true);
            }
        }
    }
}
