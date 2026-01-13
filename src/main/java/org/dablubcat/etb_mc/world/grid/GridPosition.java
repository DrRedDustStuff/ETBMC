package org.dablubcat.etb_mc.world.grid;

public class GridPosition {
    private int x_pos = 0;
    private int y_pos = 0;

    public GridPosition(int x, int y) {
        this.x_pos = x;
        this.y_pos = y;
    }

    public void setX(int x) { this.x_pos = x; }
    public void setY(int y) { this.y_pos = y; }

    public int getX() { return this.x_pos; }
    public int getY() { return this.y_pos; }

    public GridPosition add(GridPosition other) {
        return new GridPosition(
                this.getX() + other.getX(),
                this.getY() + other.getY()
        );
    }

    public GridPosition add(int x, int y) {
        return new GridPosition(
                this.getX() + x,
                this.getY() + y
        );
    }
}
