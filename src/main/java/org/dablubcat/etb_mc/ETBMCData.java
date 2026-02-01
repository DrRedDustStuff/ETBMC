package org.dablubcat.etb_mc;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public class ETBMCData {
    public static class BlockStates {
        public static final BlockState GREEN_WOOL = Blocks.GREEN_WOOL.getDefaultState();
        public static final BlockState ORANGE_WOOL = Blocks.ORANGE_WOOL.getDefaultState();
        public static final BlockState YELLOW_WOOL = Blocks.YELLOW_WOOL.getDefaultState();
        public static final BlockState RED_WOOL = Blocks.RED_WOOL.getDefaultState();
    }

    public static boolean IS_DEDICATED_SERVER;

    public static boolean SHOWCASE_ENABLED = false;
}
