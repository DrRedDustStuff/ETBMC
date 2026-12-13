package org.dablubcat.util;

import net.minecraft.util.math.BlockPos;

public class Format {
    public static String blockPos(BlockPos pos) {
        return "(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
    }

    public static String colored(String text, String color) {
        return Colors.check(color) + text;
    }
}
