package org.dablubcat.etb_mc.atlas;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public final class Constant {
    public static final class PermissionLevel {
        public static final int EVERYONE = 0;
        public static final int OPERATORS = 1;
        public static final int FULL_OPS = 2;
        public static final int SENIOR_OPS = 3;
        public static final int OWNER = 4;
    }
    public static final class WoolColors {
        public static final BlockState WHITE  = Blocks.WHITE_WOOL.getDefaultState();
        public static final BlockState BLACK  = Blocks.BLACK_WOOL.getDefaultState();
        public static final BlockState GREEN  = Blocks.GREEN_WOOL.getDefaultState();
        public static final BlockState RED    = Blocks.RED_WOOL.getDefaultState();
        public static final BlockState ORANGE = Blocks.ORANGE_WOOL.getDefaultState();
        public static final BlockState YELLOW = Blocks.YELLOW_WOOL.getDefaultState();
    }
}
