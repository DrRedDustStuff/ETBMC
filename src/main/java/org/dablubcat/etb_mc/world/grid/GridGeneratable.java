package org.dablubcat.etb_mc.world.grid;

public abstract class GridGeneratable {
    public GridPosition position = new GridPosition(0,0);

    public GridPosition getPosition() { return this.position; }
    public void setPosition(int x, int y) {
        this.position.setX(x);
        this.position.setY(y);
    }
    public void setPosition(GridPosition position) { this.position = position; }
}
