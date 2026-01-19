package org.dablubcat.etb_mc.world.grid;

public final class GridPlane {
    private int bx;
    private int by;
    private int lx;
    private int ly;

    public GridPlane(int bx,int by,int lx,int ly) {
        this.bx = bx;
        this.by = by;
        this.lx = lx;
        this.ly = ly;
    }

    public void setBiggest(int x, int y) {
        this.bx = x;
        this.by = y;
    }
    public void setBiggestX(int x) { this.bx = x; }
    public void setBiggestY(int y) { this.by = y; }

    public void setLowest(int x, int y) {
        this.lx = x;
        this.ly = y;
    }
    public void setLowestX(int x) { this.lx = x; }
    public void setLowestY(int y) { this.ly = y; }

    public void upscale(GridPosition position) {
        if (position.getX() > this.bx) { this.bx = position.getX(); }
        else if (position.getX() < this.lx) { this.lx = position.getX(); }

        if (position.getY() > this.by) { this.by = position.getY(); }
        else if (position.getY() < this.ly) { this.ly = position.getY(); }
    }

    public int getWidth() { return Math.abs(this.lx) + Math.abs(this.bx); }
    public int getHeight() { return Math.abs(this.ly) + Math.abs(this.by); }
}
