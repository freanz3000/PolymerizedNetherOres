package dev.relism.polymerizednetherores.mixin;

import dev.relism.polymerizednetherores.NetherOreRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Holder.Reference.class)
public abstract class RegistryEntryReferenceMixin<T> {
    @Shadow
    public abstract T value();

    @Inject(method = "is", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void polymerizednetherores$isIn(TagKey<T> tag, CallbackInfoReturnable<Boolean> cir) {
        Object value = this.value();

        if (value instanceof Item item) {
            NetherOreRegistry.NetherOreEntry entry =
                    NetherOreRegistry.getEntryByNetherItem(item);
            if (entry == null) {
                return;
            }

            Item sourceItem = entry.sourceBlock().asItem();
            if (sourceItem == Items.AIR) {
                return;
            }

            if (sourceItem.builtInRegistryHolder().is((TagKey) tag)) {
                cir.setReturnValue(true);
            }
            return;
        }

        if (value instanceof Block block) {
            NetherOreRegistry.NetherOreEntry entry =
                    NetherOreRegistry.getEntryByNetherBlock(block);
            if (entry == null) {
                return;
            }

            if (entry.sourceBlock().builtInRegistryHolder().is((TagKey) tag)) {
                cir.setReturnValue(true);
            }
        }
    }
}
