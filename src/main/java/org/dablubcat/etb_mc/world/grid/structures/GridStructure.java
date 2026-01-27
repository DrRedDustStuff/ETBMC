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
    public void generate(World world, GridPosition origin) {
        GridGeneratable.generateDebug(world, origin, this.size);

        GridGeneratable.placeStructure(origin, this.structureTemplate, world, this.structureHeightOffset);
    }
}
