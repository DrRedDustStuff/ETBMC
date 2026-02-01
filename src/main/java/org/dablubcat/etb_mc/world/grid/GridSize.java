package org.dablubcat.etb_mc.world.grid;

import net.minecraft.util.math.BlockPos;

public final class GridSize {
    public static final GridSize ZERO = new GridSize(0,0);
    public static final GridSize ONE = new GridSize(1,1);

    private int width = 0;
    private int height = 0;

    public GridSize(int x, int y) {
        this.width = x;
        this.height = y;
    }

    public void setWidth(int x) { this.width = x; }
    public void setHeight(int y) { this.height = y; }

    public int getWidth() { return this.width; }
    public int getHeight() { return this.height; }

    @Override
    public String toString() {
        return "("+this.width+", "+this.height+")";
    }

    public BlockPos toBlockPosition(int y) {
        return new BlockPos(
                this.width*8,
                y,
                this.height*8
        );
    }

    public GridSize multiply(GridSize other) {
        return new GridSize(
                this.width * other.width,
                this.height * other.height
        );
    }

    public GridSize half() {
        return new GridSize(
                this.width / 2,
                this.height / 2
        );
    }

    public int blockX() {
        return this.width*8;
    }
    public int blockZ() {
        return this.height*8;
    }

    public int getArea() { return this.width*this.height; }
}
