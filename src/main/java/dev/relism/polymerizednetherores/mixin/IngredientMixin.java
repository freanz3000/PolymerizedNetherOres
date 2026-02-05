package dev.relism.polymerizednetherores.mixin;

import dev.relism.polymerizednetherores.NetherOreRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ingredient.class)
public abstract class IngredientMixin {
    @Shadow
    public abstract boolean acceptsItem(RegistryEntry<Item> entry);

    @Inject(method = "test(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void polymerizednetherores$acceptNetherOres(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        NetherOreRegistry.NetherOreEntry entry = NetherOreRegistry.getEntryByNetherItem(stack.getItem());
        if (entry == null) {
            return;
        }
        Item sourceItem = entry.sourceBlock().asItem();
        if (sourceItem == Items.AIR) {
            return;
        }
        if (this.acceptsItem(Registries.ITEM.getEntry(sourceItem))) {
            cir.setReturnValue(true);
        }
    }
}
