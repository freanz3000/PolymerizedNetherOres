package dev.relism.polymerizednetherores;

import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerBlockModel;
import eu.pb4.polymer.blocks.api.PolymerBlockResourceUtils;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class NetherOreBlock extends Block implements PolymerTexturedBlock {
    private final BlockState polymerBlockState;

    public NetherOreBlock(Properties properties, Identifier modelId) {
        super(properties);
        this.polymerBlockState = PolymerBlockResourceUtils.requestBlock(
                BlockModelType.FULL_BLOCK,
                PolymerBlockModel.of(modelId)
        );
        if (this.polymerBlockState == null) {
            throw new IllegalStateException("Polymer ran out of FULL_BLOCK states while registering " + modelId);
        }
    }

    @Override
    public BlockState getPolymerBlockState(BlockState state, @Nullable PacketContext context) {
        return this.polymerBlockState;
    }
}
