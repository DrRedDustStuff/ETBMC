package org.dablubcat.etb_mc.world.grid;

import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;

public final class ClaimedGrid extends GridGeneratable {
    /*
    This class has no value except claiming an area and keeping other Generatables from generating there
    */

    public static final ClaimedGrid claim = new ClaimedGrid();

    public ClaimedGrid() {
        this.size = new GridSize(0,0);
    }

    public static GridGenerator.GeneratableEntry create(GridPosition position) {
        return new GridGenerator.GeneratableEntry(claim, position);
    }

    @Override
    public void generate(World world, GridPosition origin) {}

    public final boolean CLAIM = true;
}
