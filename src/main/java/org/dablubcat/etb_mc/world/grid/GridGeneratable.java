package org.dablubcat.etb_mc.world.grid;

import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.ETBMC;

public abstract class GridGeneratable implements Cloneable {
    public GridPosition position = new GridPosition(0,0);
    public GridSize size = new GridSize(1,1);
    public Identifier structure;
    public WorldChunk chunk;

    public GridPosition getPosition() { return this.position; }
    public void setPosition(int x, int y) {
        this.position.setX(x);
        this.position.setY(y);
    }

    public GridGeneratable makeNew(GridPosition position, WorldChunk chunk) {
        try {
            return this.clone().setPosition(position).setChunk(chunk);
        } catch (Exception e) {
            ETBMC.LOGGER.warn("[GridGeneratable] could not clone");
            return this.alternativeMakeNew(position);
        }
    }

    private GridGeneratable setChunk(WorldChunk chunk) {
        this.chunk = chunk;
        return this;
    }

    public GridGeneratable alternativeMakeNew(GridPosition position) {
        return null;
    }

    public Class<? extends GridGeneratable> getRaw() {
        return this.getClass();
    }

    public GridGeneratable setPosition(GridPosition position) {
        this.position = position;
        return this;
    }

    public void generate(World world) {
        return;
    }

    public void carve(GridSurround surround) {
        return;
    }

    @Override
    protected GridGeneratable clone() throws CloneNotSupportedException {
        GridGeneratable generatable = (GridGeneratable) super.clone();
        generatable.position = this.position;
        return generatable;
    }

    public static void generateDebug(World world, GridPosition origin) {
        world.setBlockState(origin.blockPosition(10).add(0, 0, 0), ETBMCData.BlockStates.GREEN_WOOL);
        world.setBlockState(origin.blockPosition(10).add(1,0,0), ETBMCData.BlockStates.GREEN_WOOL);
        world.setBlockState(origin.blockPosition(10).add(0,0,1), ETBMCData.BlockStates.GREEN_WOOL);

        world.setBlockState(origin.blockPosition(10).add(6,0,1), ETBMCData.BlockStates.GREEN_WOOL);
        world.setBlockState(origin.blockPosition(10).add(1,0,6), ETBMCData.BlockStates.GREEN_WOOL);

        world.setBlockState(origin.blockPosition(10).add(7, 0, 7), ETBMCData.BlockStates.ORANGE_WOOL);
        world.setBlockState(origin.blockPosition(10).add(6, 0, 7), ETBMCData.BlockStates.ORANGE_WOOL);
        world.setBlockState(origin.blockPosition(10).add(7, 0, 6), ETBMCData.BlockStates.ORANGE_WOOL);
    }
}
