package org.dablubcat.etb_mc.world.grid.structures;

import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.world.grid.GridBuffer;
import org.dablubcat.etb_mc.world.grid.GridGeneratable;
import org.dablubcat.etb_mc.world.grid.GridPosition;
import org.dablubcat.etb_mc.world.grid.GridSize;
import org.jetbrains.annotations.Nullable;

public class GridShapeStructure extends GridGeneratable {
    public final int structureHeightOffset;
    public final GridPosition[] shape;

    public GridShapeStructure(@Nullable Identifier structure, GridPosition[] shape, int structureHeightOffset, float weight) {
        this.structure = structure;
        this.size = new GridSize(0,0);
        this.shape = shape;
        this.WEIGHT = weight;
        this.structureHeightOffset = structureHeightOffset;
    }

    @Override
    public GridGeneratable alternativeMakeNew(GridPosition position) {
        return new GridShapeStructure(this.structure, this.shape, this.structureHeightOffset, this.WEIGHT).setPosition(position);
    }

    @Override
    public boolean claim(GridBuffer buffer, GridPosition origin) {
        for (GridPosition offset : this.shape) {
            if (buffer.isClaimed(origin.add(offset))) {
                return false;
            }
            buffer.claimAt(origin.add(offset), this);
        }
        return true;
    }

    @Override
    public void generate(World world, GridPosition origin) {
        GridGeneratable.generateDebug(world, origin, this.size);

        GridGeneratable.placeStructure(this.position, this.structure, world, this.structureHeightOffset);
    }
}
