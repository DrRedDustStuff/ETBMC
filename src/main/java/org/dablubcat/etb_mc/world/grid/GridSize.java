package org.dablubcat.etb_mc.world.grid;

public class GridSize {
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
}
