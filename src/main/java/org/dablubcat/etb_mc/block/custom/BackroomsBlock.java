package org.dablubcat.etb_mc.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;

public class BackroomsBlock extends Block {
    public BackroomsBlock(Settings settings) {
        super(settings);
    }

    @Override
    @SuppressWarnings({"deprication"})
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        this.settings.resistance(ModDimensions.isBackroomsDimension(world) ? -1f : this.resistance);
    }
}
