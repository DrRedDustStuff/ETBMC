package org.dablubcat.etb_mc.world.grid;

import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;

public final class ClaimedGrid extends GridGeneratable {
    /*
    This class has no value except claiming an area and keeping other Generatables from generating there
    */

    public final GridGeneratable claimer;

    public ClaimedGrid(GridPosition position, GridGeneratable claimer) {
        this.position = position;
        this.claimer = claimer;
        this.size = new GridSize(0,0);
    }

    @Override
    public void generate(World world, GridPosition origin) {
        ETBMC.LOGGER.info("Generated Claimed at {}", origin);
    }

    public final boolean CLAIM = true;
}
