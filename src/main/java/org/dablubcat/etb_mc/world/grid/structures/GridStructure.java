package org.dablubcat.etb_mc.world.grid.structures;

import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.world.grid.GridPosition;
import org.dablubcat.etb_mc.world.grid.GridSize;
import org.jetbrains.annotations.Nullable;
import org.dablubcat.etb_mc.world.grid.GridGeneratable;

public class GridStructure extends GridGeneratable {
    public final int structureHeightOffset;

    public GridStructure(@Nullable Identifier structure, GridSize size, int structureHeightOffset, float weight) {
        this.structure = structure;
        this.size = size;
        this.WEIGHT = weight;
        this.structureHeightOffset = structureHeightOffset;
    }

    @Override
    public GridGeneratable alternativeMakeNew(GridPosition position) {
        return new GridStructure(this.structure, this.size, this.structureHeightOffset, this.WEIGHT).setPosition(position);
    }

    @Override
    public void generate(World world, GridPosition origin) {
        GridGeneratable.generateDebug(world, this.position, this.size);

        GridGeneratable.placeStructure(origin, this.structure, world, this.structureHeightOffset);
    }
}
