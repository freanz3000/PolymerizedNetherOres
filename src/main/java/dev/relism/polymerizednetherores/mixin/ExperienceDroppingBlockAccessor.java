package dev.relism.polymerizednetherores.mixin;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.DropExperienceBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DropExperienceBlock.class)
public interface ExperienceDroppingBlockAccessor {
    @Accessor("xpRange")
    IntProvider polymerizednetherores$getExperienceDropped();
}