package org.dablubcat.etb_mc.world.grid.structures;

import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.world.grid.GridBuffer;
import org.dablubcat.etb_mc.world.grid.GridGeneratable;
import org.dablubcat.etb_mc.world.grid.GridPosition;
import org.dablubcat.etb_mc.world.grid.GridSize;
import org.jetbrains.annotations.Nullable;

public class GridStackingStructure extends GridStructure {
    public GridSize stacking;

    public GridStackingStructure(@Nullable Identifier structure, GridSize size, GridSize stacking, int structureHeightOffset, float weight) {
        super(structure, size, structureHeightOffset, weight);
        this.stacking = stacking;
    }

    @Override
    public GridGeneratable alternativeMakeNew(GridPosition position) {
        return new GridStackingStructure(this.structure, this.size, this.stacking, this.structureHeightOffset, this.WEIGHT);
    }

    @Override
    public void generate(World world, GridPosition origin) {
        GridGeneratable.generateDebug(world, this.position, this.size.multiply(this.stacking));

        for (int ix = 0; ix < this.stacking.getWidth(); ix++) {
            GridGeneratable.placeStructure(origin.add(ix*this.size.getWidth(), 0), this.structure, world, this.structureHeightOffset);
            for (int iy = 0; iy < this.stacking.getHeight(); iy++) {
                GridGeneratable.placeStructure(origin.add(ix*this.size.getWidth(), iy*this.size.getHeight()), this.structure, world, this.structureHeightOffset);
            }
        }
    }

    @Override
    public boolean claim(GridBuffer buffer, GridPosition origin) {
        return buffer.claimArea(origin, this.size.multiply(this.stacking), this);
    }
}
