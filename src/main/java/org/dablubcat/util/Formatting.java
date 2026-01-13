package org.dablubcat.util;

import net.minecraft.util.math.BlockPos;

public class Formatting {
    public static String blockPos(BlockPos pos) {
        return "(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
    }
}
