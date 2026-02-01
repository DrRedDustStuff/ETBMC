package org.dablubcat.etb_mc.block.custom;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import org.dablubcat.etb_mc.ETBMCData;

public class ShowcaseHiddenBlock extends BackroomsBlock {
    public ShowcaseHiddenBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected boolean isSideInvisible(BlockState state, BlockState stateFrom, Direction direction) {
        if (ETBMCData.SHOWCASE_ENABLED) {
            return true;
        } else {
            return super.isSideInvisible(state, stateFrom, direction);
        }
    }
}
