package org.dablubcat.etb_mc.world.grid;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.dablubcat.etb_mc.ETBMC;

import java.util.Arrays;
import java.util.Objects;

public final class GridPosition {
    public static final GridPosition ZERO = new GridPosition(0,0);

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

    public GridPosition add(GridSize other) {
        return new GridPosition(
                this.getX() + other.getWidth(),
                this.getY() + other.getHeight()
        );
    }

    public GridPosition add(int x, int y) {
        return new GridPosition(
                this.getX() + x,
                this.getY() + y
        );
    }

    public GridPosition subtract(GridSize other) {
        return new GridPosition(
                this.x_pos - other.getWidth(),
                this.y_pos - other.getHeight()
        );
    }
    public GridPosition subtract(GridPosition other) {
        return new GridPosition(
                this.x_pos - other.x_pos,
                this.y_pos - other.y_pos
        );
    }

    public boolean biggerThan(GridSize size) {
        return (this.x_pos >= size.getWidth()) || (this.y_pos >= size.getHeight());
    }

    public GridPosition invert() {
        return new GridPosition(
                -this.x_pos,
                -this.y_pos
        );
    }

    public GridPosition multiply(int x, int y) {
        return new GridPosition(
                this.getX() * x,
                this.getY() * y
        );
    }

    public GridPosition updscale(int x, int y) {
        if (x > this.x_pos) {
            this.x_pos = x;
        }
        if (y > this.y_pos) {
            this.y_pos = y;
        }
        return this;
    }

    public GridPosition addThis(int x, int y) {
        return this.addX(x).addY(y);
    }

    public GridPosition addX(int x) {
        this.x_pos += x;
        return this;
    }

    public GridPosition addY(int y) {
        this.y_pos += y;
        return this;
    }

    public BlockPos blockPosition(int y) {
        return new BlockPos(
                this.getX() * 8,
                y,
                this.getY() * 8
        );
    }

    public static GridPosition fromChunkPosition(ChunkPos pos) {
        return new GridPosition(
                pos.x * 2,
                pos.z * 2
        );
    }

    public static GridPosition fromBlockPosition(BlockPos pos) {
        return new GridPosition(
                pos.getX() / 8,
                pos.getZ() / 8
        );
    }

    @Override
    public String toString() {
        return "["+ this.x_pos +":"+ this.y_pos +"]";
    }

    public static GridPosition fromString(String s) {
        if (s.isBlank()) {
            ETBMC.LOGGER.warn("Grid position {} is blank", s);
            return ZERO;
        }
        String[] XY = s.substring(1, s.length() - 1).split(":");
        return new GridPosition(
                !XY[0].isBlank() ? Integer.parseInt(XY[0]) : 0,
                !XY[0].isBlank() ? Integer.parseInt(XY[1]) : 0
        );
    }

    public GridPosition normalize() {
        return new GridPosition(
                Integer.compare(this.x_pos, 0),
                Integer.compare(this.y_pos, 0)
        );
    }
    public int total() {
        return this.x_pos + this.y_pos;
    }
    public int area() {
        return this.x_pos * this.y_pos;
    }
}
