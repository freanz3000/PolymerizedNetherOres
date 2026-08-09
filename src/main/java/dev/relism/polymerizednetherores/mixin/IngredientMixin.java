package dev.relism.polymerizednetherores.mixin;

import dev.relism.polymerizednetherores.NetherOreRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ingredient.class)
public abstract class IngredientMixin {
    @Shadow
    public abstract boolean acceptsItem(Holder<Item> holder);

    @Inject(method = "test", at = @At("HEAD"), cancellable = true)
    private void polymerizednetherores$acceptNetherOres(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        NetherOreRegistry.NetherOreEntry entry =
                NetherOreRegistry.getEntryByNetherItem(stack.getItem());

        if (entry == null) {
            return;
        }

        Item sourceItem = entry.sourceBlock().asItem();
        if (sourceItem == null) {
            return;
        }

        cir.setReturnValue(this.acceptsItem(sourceItem.builtInRegistryHolder()));
    }
}
