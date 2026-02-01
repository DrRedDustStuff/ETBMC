package org.dablubcat.etb_mc.block.custom;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import org.dablubcat.etb_mc.ETBMCData;

public class ShowcaseOnlyBlock extends BackroomsBlock {
    public ShowcaseOnlyBlock(Settings settings) {
        super(settings);
    }


    @Override
    protected boolean isSideInvisible(BlockState state, BlockState stateFrom, Direction direction) {
        if (ETBMCData.SHOWCASE_ENABLED) {
            return false;
        } else {
            return super.isSideInvisible(state, stateFrom, direction);
        }
    }
}
