package org.dablubcat.etb_mc.world.grid.structures;

import net.minecraft.util.math.random.Random;

public class GridPathGeneration {
    public boolean[] generationValues;

    public GridPathGeneration(boolean[] v) {
        this.generationValues = v;
    }

    public static GridPathGeneration random(Random random) {
        return new GridPathGeneration(new boolean[]{
                random.nextBoolean(), random.nextBoolean(), random.nextBoolean(), random.nextBoolean(),
                random.nextBoolean(), random.nextBoolean(), random.nextBoolean(), random.nextBoolean()
        });
    }

    public boolean get(int at) {
        return this.generationValues[at];
    }

    public static final int BOTTOM_LEFT = 0;
    public static final int CENTER_LEFT = 1;
    public static final int TOP_LEFT = 2;
    public static final int TOP_CENTER = 3;
    public static final int TOP_RIGHT = 4;
    public static final int CENTER_RIGHT = 5;
    public static final int BOTTOM_RIGHT = 6;
    public static final int BOTTOM_CENTER = 7;
}
